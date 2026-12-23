package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.DTO.GameResultEntry;
import it.polimi.ingsw.am38.model.API.IGameResultSaver;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class PersistenceHardeningTest {

    @Test
    void serviceLoaderDiscoversDatabaseGameResultSaver() {
        List<IGameResultSaver> providers = ServiceLoader.load(IGameResultSaver.class)
                .stream()
                .map(ServiceLoader.Provider::get)
                .toList();

        assertTrue(
                providers.stream().anyMatch(DatabaseGameResultSaver.class::isInstance),
                "Expected DatabaseGameResultSaver to be registered via ServiceLoader"
        );
    }

    @Test
    void configFactoryLoadsExternalFileAndAppliesEnvOverrides(@TempDir Path tempDir) throws Exception {
        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, """
                db.type=mysql
                db.host=127.0.0.1
                db.port=3306
                db.database=mesos_db
                db.user=file_user
                db.password=file_pass
                """);

        DatabaseConfig fromFile = DatabaseConfigFactory.fromEnvironmentAndFile(envFile, Map.of());
        assertEquals("file_user", fromFile.getUser());
        assertEquals("file_pass", fromFile.getPassword());
        assertTrue(fromFile.getJdbcUrl().startsWith("jdbc:mysql://127.0.0.1:3306/mesos_db"));

        DatabaseConfig overridden = DatabaseConfigFactory.fromEnvironmentAndFile(
                envFile,
                Map.of("DB_USER", "env_user", "DB_PASSWORD", "env_pass")
        );
        assertEquals("env_user", overridden.getUser());
        assertEquals("env_pass", overridden.getPassword());

        Path composeEnvFile = tempDir.resolve(".env.compose");
        Files.writeString(composeEnvFile, """
                DB_TYPE=mysql
                DB_HOST=127.0.0.1
                DB_PORT=3306
                DB_DATABASE=mesos_db
                DB_USER=compose_user
                DB_PASSWORD=compose_pass
                """);

        DatabaseConfig fromComposeEnv = DatabaseConfigFactory.fromEnvironmentAndFile(composeEnvFile, Map.of());
        assertEquals("compose_user", fromComposeEnv.getUser());
        assertEquals("compose_pass", fromComposeEnv.getPassword());
        assertTrue(fromComposeEnv.getJdbcUrl().startsWith("jdbc:mysql://127.0.0.1:3306/mesos_db"));
    }

    @Test
    void configFactoryThrowsNotConfiguredWhenNeitherFileNorEnvExists(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("missing.env");
        assertThrows(
                DatabaseNotConfiguredException.class,
                () -> DatabaseConfigFactory.fromEnvironmentAndFile(missing, Map.of())
        );
    }

    @Test
    void getLeaderboardClosesConnectionOnSuccessAndOnException() throws Exception {
        AtomicBoolean closedOnSuccess = new AtomicBoolean(false);
        Connection successConn = createFakeReadConnection(closedOnSuccess, false);
        ConnectionDBHandler successHandler = new ConnectionDBHandler(null) {
            @Override
            public Connection getConnection() {
                return successConn;
            }
        };

        List<GameResultEntry> entries = DBManager.getLeaderboard(successHandler, 2);
        assertEquals(1, entries.size());
        assertEquals("Alice", entries.getFirst().getNickname());
        assertTrue(closedOnSuccess.get(), "JDBC Connection must be closed after successful leaderboard read");

        AtomicBoolean closedOnError = new AtomicBoolean(false);
        Connection failingConn = createFakeReadConnection(closedOnError, true);
        ConnectionDBHandler failingHandler = new ConnectionDBHandler(null) {
            @Override
            public Connection getConnection() {
                return failingConn;
            }
        };

        assertThrows(SQLException.class, () -> DBManager.getLeaderboard(failingHandler, 2));
        assertTrue(closedOnError.get(), "JDBC Connection must be closed even when query throws SQLException");
    }

    @Test
    void resultSaverCommitsAtomicallyAndRollsBackOnSecondInsertFailure() {
        Map<Totem, Integer> results = new LinkedHashMap<>();
        results.put(new Totem("Alice", ColorType.WHITE), 88);
        results.put(new Totem("Bob", ColorType.BLACK), 72);

        TxState okState = new TxState();
        DatabaseGameResultSaver okSaver = new DatabaseGameResultSaver(() -> createFakeWriteConnection(okState, -1));
        okSaver.save(results);

        assertEquals(2, okState.inserts.get());
        assertTrue(okState.committed.get(), "Successful batch should commit");
        assertFalse(okState.rolledBack.get());
        assertTrue(okState.closed.get());

        TxState failState = new TxState();
        DatabaseGameResultSaver failSaver = new DatabaseGameResultSaver(() -> createFakeWriteConnection(failState, 2));
        failSaver.save(results);

        assertFalse(failState.committed.get(), "Failed batch must not commit");
        assertTrue(failState.rolledBack.get(), "Failure on 2nd insert must trigger transaction rollback");
        assertTrue(failState.closed.get(), "Connection must still be closed after rollback");
    }

    @Test
    void resultSaverSkipsGracefullyWhenDatabaseIsNotConfigured() {
        DatabaseGameResultSaver unconfiguredSaver = new DatabaseGameResultSaver(() -> {
            throw new DatabaseNotConfiguredException("not configured");
        });

        assertDoesNotThrow(() -> unconfiguredSaver.save(Map.of(new Totem("Alice", ColorType.WHITE), 50)));
    }

    private static final class TxState {
        final AtomicInteger inserts = new AtomicInteger();
        final AtomicBoolean committed = new AtomicBoolean();
        final AtomicBoolean rolledBack = new AtomicBoolean();
        final AtomicBoolean closed = new AtomicBoolean();
        boolean autoCommit = true;
    }

    private static Connection createFakeWriteConnection(TxState state, int failOnInsertNumber) {
        PreparedStatement stmt = (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "executeUpdate" -> {
                        int n = state.inserts.incrementAndGet();
                        if (n == failOnInsertNumber) {
                            throw new SQLException("Simulated failure on insert #" + n);
                        }
                        yield 1;
                    }
                    case "close", "setString", "setInt", "setTimestamp" -> null;
                    default -> null;
                }
        );

        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getAutoCommit" -> state.autoCommit;
                    case "setAutoCommit" -> {
                        state.autoCommit = (Boolean) args[0];
                        yield null;
                    }
                    case "prepareStatement" -> stmt;
                    case "commit" -> {
                        state.committed.set(true);
                        yield null;
                    }
                    case "rollback" -> {
                        state.rolledBack.set(true);
                        yield null;
                    }
                    case "close" -> {
                        state.closed.set(true);
                        yield null;
                    }
                    default -> null;
                }
        );
    }

    private static Connection createFakeReadConnection(AtomicBoolean closedFlag, boolean failOnQuery) {
        AtomicInteger rowCursor = new AtomicInteger(0);
        ResultSet rs = (ResultSet) Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(),
                new Class<?>[]{ResultSet.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "next" -> rowCursor.incrementAndGet() == 1;
                    case "getString" -> "Alice";
                    case "getInt" -> "score".equals(args[0]) ? 99 : 2;
                    case "getTimestamp" -> Timestamp.valueOf(LocalDateTime.of(2026, 6, 22, 18, 0));
                    case "close" -> null;
                    default -> null;
                }
        );

        PreparedStatement stmt = (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "executeQuery" -> {
                        if (failOnQuery) {
                            throw new SQLException("Simulated query failure");
                        }
                        yield rs;
                    }
                    case "close", "setInt" -> null;
                    default -> null;
                }
        );

        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "prepareStatement" -> stmt;
                    case "close" -> {
                        closedFlag.set(true);
                        yield null;
                    }
                    default -> null;
                }
        );
    }
}
