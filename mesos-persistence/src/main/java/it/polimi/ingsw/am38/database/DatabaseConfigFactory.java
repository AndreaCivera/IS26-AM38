package it.polimi.ingsw.am38.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

/**
 * Factory utility for creating {@link DatabaseConfig} objects from external
 * configuration files and environment variables.
 * <p>
 * Configuration is intentionally loaded from outside the classpath (an external
 * {@code .env} file and/or {@code DB_*} environment variables) so that database
 * credentials are never bundled into compiled artifacts or fat JARs.
 * </p>
 *
 * <p>
 * Supported properties / environment variable equivalents:
 * </p>
 * <ul>
 *     <li>{@code db.type} / {@code DB_TYPE} ({@code mysql} or {@code postgresql})</li>
 *     <li>{@code db.host} / {@code DB_HOST}</li>
 *     <li>{@code db.port} / {@code DB_PORT}</li>
 *     <li>{@code db.database} / {@code DB_DATABASE}</li>
 *     <li>{@code db.user} / {@code DB_USER}</li>
 *     <li>{@code db.password} / {@code DB_PASSWORD}</li>
 * </ul>
 */
public class DatabaseConfigFactory {

    /**
     * System property name allowing an explicit path to an external {@code .env} file.
     */
    public static final String ENV_FILE_PROPERTY = "mesos.db.env";

    /**
     * Environment variable name allowing an explicit path to an external {@code .env} file.
     */
    public static final String ENV_FILE_VAR = "MESOS_ENV_FILE";

    /**
     * Default external configuration file path resolved relative to the working directory.
     */
    public static final String DEFAULT_ENV_FILE = ".env";

    /**
     * Loads database configuration from an external {@code .env} file (if present)
     * and applies {@code DB_*} environment variable overrides.
     *
     * @return the resolved {@link DatabaseConfig}
     * @throws IOException if an explicitly configured or existing {@code .env} file cannot be read
     * @throws DatabaseNotConfiguredException if no external configuration file or {@code DB_*} variables are set
     */
    public static DatabaseConfig fromEnvironmentOrDefaultFile() throws IOException {
        return fromEnvironmentAndFile(resolveDefaultEnvPath(), System.getenv());
    }

    /**
     * Loads database configuration from an external properties file at {@code filePath}.
     *
     * @param filePath filesystem path to the external properties / {@code .env} file
     * @return the loaded {@link DatabaseConfig}
     * @throws IOException if an error occurs while reading the file
     * @throws DatabaseNotConfiguredException if the file does not exist
     */
    public static DatabaseConfig fromProperties(String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new DatabaseNotConfiguredException("Database configuration path is blank.");
        }

        Path path = Path.of(filePath);
        if (!Files.isRegularFile(path)) {
            throw new DatabaseNotConfiguredException("External database configuration file not found: " + path.toAbsolutePath());
        }

        Properties properties = loadExternalProperties(path);
        return buildConfig(properties, Map.of());
    }

    /**
     * Loads database configuration from an optional external file combined with environment overrides.
     *
     * @param envFilePath optional path to an external {@code .env} file (may not exist)
     * @param env environment variable map
     * @return the resolved {@link DatabaseConfig}
     * @throws IOException if the external file exists and cannot be read
     * @throws DatabaseNotConfiguredException if neither file nor {@code DB_*} environment variables configure a database
     */
    static DatabaseConfig fromEnvironmentAndFile(Path envFilePath, Map<String, String> env) throws IOException {
        Properties properties = new Properties();
        boolean hasFile = envFilePath != null && Files.isRegularFile(envFilePath);

        if (hasFile) {
            properties.putAll(loadExternalProperties(envFilePath));
        }

        Map<String, String> safeEnv = (env != null) ? env : Map.of();
        boolean hasEnvConfig = hasAnyDbEnvVar(safeEnv);

        if (!hasFile && !hasEnvConfig) {
            throw new DatabaseNotConfiguredException(
                    "Database not configured. Provide DB_* environment variables or an external .env file."
            );
        }

        return buildConfig(properties, safeEnv);
    }

    private static Path resolveDefaultEnvPath() {
        String configuredPath = System.getProperty(ENV_FILE_PROPERTY);
        if (configuredPath == null || configuredPath.isBlank()) {
            configuredPath = System.getenv(ENV_FILE_VAR);
        }
        if (configuredPath != null && !configuredPath.isBlank()) {
            return Path.of(configuredPath.trim());
        }
        return Path.of(DEFAULT_ENV_FILE);
    }

    private static Properties loadExternalProperties(Path path) throws IOException {
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            properties.load(in);
        }
        return properties;
    }

    private static boolean hasAnyDbEnvVar(Map<String, String> env) {
        return isSet(env.get("DB_TYPE"))
                || isSet(env.get("DB_HOST"))
                || isSet(env.get("DB_PORT"))
                || isSet(env.get("DB_DATABASE"))
                || isSet(env.get("DB_USER"))
                || isSet(env.get("DB_PASSWORD"));
    }

    private static DatabaseConfig buildConfig(Properties properties, Map<String, String> env) {
        String type = resolveValue(properties, env, "db.type", "DB_TYPE");
        if (!isSet(type)) {
            throw new IllegalStateException("Missing property: db.type (or DB_TYPE)");
        }

        DatabaseConfig.DbType dbType = DatabaseConfig.DbType.valueOf(type.trim().toUpperCase());

        String host = requireValue(properties, env, "db.host", "DB_HOST");
        String portRaw = requireValue(properties, env, "db.port", "DB_PORT");
        String database = requireValue(properties, env, "db.database", "DB_DATABASE");
        String user = requireValue(properties, env, "db.user", "DB_USER");
        String password = resolveValue(properties, env, "db.password", "DB_PASSWORD");
        if (password == null) {
            password = "";
        }

        int port = Integer.parseInt(portRaw.trim());

        return new DatabaseConfig(
                dbType,
                host.trim(),
                port,
                database.trim(),
                user.trim(),
                password
        );
    }

    private static String requireValue(Properties properties, Map<String, String> env, String propKey, String envKey) {
        String value = resolveValue(properties, env, propKey, envKey);
        if (!isSet(value)) {
            throw new IllegalStateException("Missing property: " + propKey + " (or " + envKey + ")");
        }
        return value;
    }

    private static String resolveValue(Properties properties, Map<String, String> env, String propKey, String envKey) {
        String envVal = env.get(envKey);
        if (isSet(envVal)) {
            return envVal;
        }
        String propVal = properties.getProperty(propKey);
        if (isSet(propVal)) {
            return propVal;
        }
        return properties.getProperty(envKey);
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }
}
