# Mesos (am38) — Istruzioni per eseguire e giocare

## Requisiti

Per eseguire il progetto sono necessari:

- **JDK 21**
- **Maven**
- **MySQL** o **PostgreSQL** *(opzionale, necessario per la leaderboard)*
- **Rete LAN** con porta **UDP 8888** aperta per la discovery automatica del server

---

## File di configurazione importanti

### `src/main/resources/config.properties`

Questo file contiene i principali parametri di rete e di gioco, tra cui socket, RMI, timeout, numero di giocatori e altre impostazioni del gioco.

Valori principali:

```properties
rmi.registry.port=1099
rmi.service.name=RMIMesosGames
rmi.server.port=6969

socket.server.port=5104
socket.service.name=SocketMesosGame

udp.timeout.message=<timeout discovery in ms>
```

Sono inoltre presenti proprietà relative alla configurazione del gioco, come nomi delle partite e numero massimo di giocatori.

---

### `src/main/resources/.env`

Questo file contiene la configurazione del database ed è caricato dalla classe `DatabaseConfigFactory`.

Esempio di configurazione:

```properties
db.host=localhost
db.port=3306
db.type=mysql
db.database=mesos_db
db.user=<tuo_user_db>
db.password=<tua_password_db>
```

Valori supportati per `db.type`:

- `mysql`
- `postgresql`

> Il progetto carica la risorsa `.env` dalla classpath.  
> Assicurarsi quindi di modificare il file `src/main/resources/.env` prima della build.

---

## Database per la leaderboard

La leaderboard richiede un database configurato correttamente.

Lo script SQL per creare il database e la tabella si trova in:

```text
src/main/java/it/polimi/ingsw/am38/database/sql_script.sql
```

Per configurare il database:

1. Eseguire lo script SQL su MySQL o PostgreSQL.
2. Verificare che venga creato il database `mesos_db`.
3. Assicurarsi che esista la tabella `game_results`.
4. Controllare che il file `.env` punti al database corretto.
5. Verificare che l’utente configurato abbia permessi di lettura e scrittura.

---

## Build del progetto

Aprire PowerShell o CMD nella cartella del progetto:

```bash
cd am38
```

Eseguire quindi:

```bash
mvn -DskipTests package
```

Al termine della build, i JAR generati saranno disponibili nella cartella `target`:

```text
target/am38-server.jar
target/am38-client.jar
```

---

## Esecuzione

### 1. Avviare il server

```bash
java -jar target/am38-server.jar
```

All’avvio, il server:

- avvia la discovery UDP sulla porta `8888`;
- avvia il socket server;
- registra il servizio RMI.

---

### 2. Avviare il client

Avviare un client per ogni giocatore:

```bash
java -jar target/am38-client.jar
```

All’avvio, il client richiede:

1. L’interfaccia da utilizzare:
   - `CLI`
   - `GUI`

2. Il protocollo di comunicazione:
   - `SOCKET`
   - `RMI`

Il client cerca automaticamente il server tramite UDP nella LAN.

---

## Flusso per iniziare una partita da CLI

Flusso tipico:

1. Avviare il server.
2. Ogni giocatore avvia il proprio client.
3. Ogni giocatore sceglie interfaccia e protocollo.
4. Un giocatore crea una partita oppure ne seleziona una esistente.
5. Ogni giocatore entra nella lobby con:

```text
join <playerName> <color>
```

6. Ogni giocatore segnala di essere pronto con:

```text
ready
```

7. Quando tutti i requisiti sono soddisfatti, il server avvia automaticamente la partita.

---

## Comandi principali della CLI

### Comandi di lobby e gestione partita

```text
help
```

Mostra la lista dei comandi disponibili.

```text
games
```

Mostra le partite disponibili.

```text
create game <gameName> <numOfPlayers>
```

Crea una nuova partita.

```text
select game <gameName>
```

Seleziona una partita esistente.

```text
colors
```

Mostra i colori disponibili.

```text
join <playerName> <color>
```

Permette a un giocatore di entrare nella lobby.

```text
ready
```

Segnala che il giocatore è pronto.

```text
players
```

Mostra i giocatori presenti nella lobby.

---

### Comandi di gioco

```text
board
```

Mostra il tabellone.

```text
player <playerName>
```

Mostra la tribù di un giocatore.

```text
position <cell>
```

Permette di scegliere una cella del Bidding Trail.

```text
pick
```

Esegue una pescata vuota, ovvero consente al giocatore di non pescare alcuna carta.

Questo comando può essere utilizzato nei seguenti casi:

- non sono presenti carte `Characters` disponibili;
- il giocatore si è posizionato nella prima cella del Bidding Trail, ovvero la cella `A` in una partita da 5 player;
- il giocatore possiede la carta Building `ExtraTurn`, ma sceglie di non effettuare il turno extra.

```text
pick <upper/lower> <n>
```

Prende la carta numero `n` dalla riga indicata.

Esempi:

```text
pick upper 2
pick lower 1
pick lower 2 upper 3
pick upper 4 upper 3
```

---

### Leaderboard

```text
scoring <numOfPlayers>
```

Mostra la leaderboard.

> Questo comando richiede che il database sia configurato correttamente.

---

### Riconnessione e uscita

```text
reconnect
```

Permette di riconnettersi a una partita salvata.

```text
reconnect <gameName> <playerName>
```

Permette di riconnettersi specificando nome della partita e nome del giocatore.

```text
quit
```

Permette di uscire dalla partita e tornare al Main Menu.

---

## GUI

La GUI è realizzata con **JavaFX**.

La logica di gioco è equivalente a quella della CLI.

---

## Riconnessione e sessioni

I token di sessione vengono salvati nel file:

```text
session.json
```

Il nome del file è configurabile in `config.properties`.

I comandi `reconnect` permettono di riprendere partite salvate o interrotte.

---

## Troubleshooting

### Il client non trova il server

Verificare che:

- il server sia in esecuzione;
- client e server siano sulla stessa rete LAN;
- la porta UDP `8888` non sia bloccata;
- il firewall non blocchi le porte usate dal progetto;
- le porte RMI e socket configurate in `config.properties` siano aperte.

---

### Problemi con RMI

Verificare che:

- la porta del registry RMI sia libera;
- la porta del server RMI sia libera;
- le porte RMI siano raggiungibili dal client;
- il firewall non blocchi la comunicazione.

Il server imposta automaticamente:

```text
java.rmi.server.hostname
```

usando l’indirizzo IP locale rilevato.

---

### La leaderboard non funziona

Verificare che:

- il database esista;
- lo script SQL sia stato eseguito correttamente;
- la tabella `game_results` sia presente;
- il file `.env` contenga credenziali corrette;
- l’utente del database abbia permessi di scrittura;
- il valore di `db.type` sia tra quelli supportati:
  - `mysql`
  - `postgresql`

---

## Esempio rapido di avvio

### Terminale 1 — server

```bash
java -jar target/am38-server.jar
```

### Terminale 2 — client giocatore 1

```bash
java -jar target/am38-client.jar
```

### Terminale 3 — client giocatore 2

```bash
java -jar target/am38-client.jar
```
