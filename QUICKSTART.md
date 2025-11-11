# 🎯 ElysiumExecutive - Velocity Moderation Plugin

## Übersicht

**ElysiumExecutive** ist ein professionelles Moderations-Plugin für **Velocity Proxy** mit folgenden Eigenschaften:

✅ **Asynchrone MongoDB-Integration** - Alle Datenbank-Operationen sind non-blocking
✅ **Ban-System** - Permanente und temporäre Bans mit automatischer Verifikation beim Login
✅ **Warn-System** - Verwarnungen mit automatischem Ban nach max. Anzahl
✅ **Reloadbare Konfiguration** - Konfiguration kann zur Laufzeit neu geladen werden
✅ **Detailliertes Logging** - Alle Moderations-Events werden geloggt
✅ **English Comments** - Der gesamte Code ist auf Englisch dokumentiert
✅ **Clean Architecture** - Klare Separation of Concerns mit Best Practices

## 🚀 Schnellstart

### 1. Voraussetzungen
- Java 17+
- Velocity Proxy 3.1.0+
- MongoDB 4.0+ (lokal oder remote)

### 2. Installation

```bash
# Projekt klonen oder ZIP herunterladen
# Projekt bauen
mvn clean package

# JAR-Datei kopieren
cp target/elysiumexecutive-1.0-SNAPSHOT.jar /path/to/velocity/plugins/

# Velocity neu starten
```

### 3. Konfiguration

Nach dem ersten Start erstellt das Plugin automatisch:
- `plugins/elysiumexecutive/config.yml` - Hauptkonfiguration

Bearbeiten Sie die `config.yml`:

```yaml
database:
  host: localhost
  port: 27017
  database_name: elysium

moderation:
  tempban_duration: 7
  max_warnings: 3
```

### 4. MongoDB Setup

Siehe `MONGODB_SETUP.md` für Anweisungen zur MongoDB-Installation.

## 📋 Befehle

| Befehl | Berechtigung | Beschreibung |
|--------|--------------|-------------|
| `/ban <player> <reason>` | `elysium.moderation.ban` | Permanentes Ban |
| `/tempban <player> <reason>` | `elysium.moderation.ban` | Temporäres Ban (7 Tage) |
| `/warn <player> <reason>` | `elysium.moderation.warn` | Spieler verwarnen |
| `/unban <uuid>` | `elysium.moderation.unban` | Spieler entbannen |
| `/history <uuid>` | `elysium.moderation.warn` | Bestrafungshistorie |
| `/elysium reload` | `elysium.admin.reload` | Config neu laden |

## 🏗️ Architektur

Das Projekt folgt einer Clean Architecture mit klaren Verantwortlichkeiten:

```
┌─────────────────────────────────────────────────────────┐
│               Velocity Proxy API                        │
├─────────────────────────────────────────────────────────┤
│  ElysiumExecutive (Main)                                │
├─────────────────────────────────────────────────────────┤
│  Commands           │  Event Listeners                  │
│  BanCommand         │  PlayerEventListener              │
│  TempbanCommand     │  (Login Ban Checking)             │
│  WarnCommand        │                                   │
│  UnbanCommand       │                                   │
│  HistoryCommand     │                                   │
│  ReloadCommand      │                                   │
├─────────────────────────────────────────────────────────┤
│  ModerationService (Business Logic)                     │
├─────────────────────────────────────────────────────────┤
│  MongoDBManager (Database)                              │
├─────────────────────────────────────────────────────────┤
│  MongoDB (Persistence)                                  │
└─────────────────────────────────────────────────────────┘
```

## 📁 Projektstruktur

```
src/main/java/de/satsuya/elysiumExecutive/
├── ElysiumExecutive.java         - Hauptklasse
├── command/                      - Befehlimplementierungen
│   ├── ModerationCommand.java   - Basis-Klasse
│   ├── BanCommand.java
│   ├── TempbanCommand.java
│   ├── WarnCommand.java
│   ├── UnbanCommand.java
│   ├── HistoryCommand.java
│   └── ReloadCommand.java
├── config/
│   └── ConfigurationManager.java - YAML-Konfiguration
├── database/
│   └── MongoDBManager.java       - Asynchrone Datenbank-Ops
├── listener/
│   └── PlayerEventListener.java  - Login-Event Handling
├── model/
│   └── PunishmentLog.java       - Datenmodell
├── service/
│   └── ModerationService.java   - Geschäftslogik
└── util/
    ├── MessageFormatter.java     - Nachrichtenformatierung
    └── UUIDValidator.java       - UUID-Validierung
```

## 🔒 Berechtigungen

In der Velocity `permissions.conf` setzen:

```
group moderators {
    permission = "elysium.moderation.ban"
    permission = "elysium.moderation.warn"
    permission = "elysium.moderation.unban"
}

group admins {
    permission = "elysium.admin.reload"
}
```

## 💾 Datenbank-Schema

**Collection: `punishments`**

```javascript
{
  "_id": ObjectId,
  "targetPlayerUUID": "550e8400-e29b-41d4-a716-446655440000",
  "targetPlayerName": "PlayerName",
  "punisherUUID": "550e8400-e29b-41d4-a716-446655440001",
  "punisherName": "Moderator",
  "type": "BAN",  // BAN, TEMPBAN, WARNING
  "reason": "Inappropriate behavior",
  "createdAt": ISODate("2024-01-15T12:30:00Z"),
  "expiresAt": ISODate("2024-01-22T12:30:00Z"),  // Optional
  "active": true,
  "appealed": false
}
```

## 🔄 Asynchrone Operationen

Alle Datenbank-Operationen werden asynchron ausgeführt:

```java
// Beispiel: Ban spielen ohne den Proxy zu blocken
moderationService.banPlayer(playerUUID, playerName, moderatorUUID, moderatorName, reason)
    .thenRun(() -> {
        // Nach erfolgreicher Bestrafung
    })
    .exceptionally(throwable -> {
        // Fehlerbehandlung
        return null;
    });
```

## 📊 Features im Detail

### Ban-System
- Permanente Bans speichern in MongoDB
- Bei Login automatisch Kontrolle auf aktive Bans
- Spieler erhalten aussagekräftige Fehlermeldung
- Ban kann mit `/unban` rückgängig gemacht werden

### Warn-System
- Jede Verwarnung wird geloggt
- Nach maximaler Anzahl (Standard: 3) erfolgt automatisches Ban
- Warnung wird dem Spieler angezeigt
- Warnungen können einzeln gelöscht werden

### Tempban-System
- Temporäre Bans mit konfigurierbarer Dauer (Standard: 7 Tage)
- Ablaufdatum wird in DB gespeichert
- Automatisches Entsperren nach Ablauf

### Reloadbare Konfiguration
- Konfiguration wird beim Start geladen
- Kann mit `/elysium reload` neu geladen werden
- YAML-Format für einfache Bearbeitung

## 🛠️ Entwicklung

### Code-Stil
- Clean Code Prinzipien
- Aussagekräftige Variablennamen
- Englische Kommentare auf allen Methoden
- Try-catch für Fehlerbehandlung

### Logging
- DEBUG: Detaillierte Informationen
- INFO: Wichtige Events
- WARN: Warnungen
- ERROR: Fehler mit Stack Traces

### Dependencies
- **Velocity API** - Proxy Framework
- **MongoDB Driver Sync** - Datenbank
- **SnakeYAML** - YAML Parsing
- **SLF4J** - Logging Interface

## 📝 Beispiele

### Ban ausstellen
```
/ban PlayerName Spamming
> [ElysiumExecutive] Player PlayerName has been banned.
```

### Temporärer Ban
```
/tempban PlayerName Harassment
> [ElysiumExecutive] Player PlayerName has been temporarily banned.
```

### Verwarnung
```
/warn PlayerName Inappropriate language
> [ElysiumExecutive] Player PlayerName has been warned.
```

### Bestrafungshistorie
```
/history 550e8400-e29b-41d4-a716-446655440000
> [ElysiumExecutive] Punishment History for: 550e8400-e29b-41d4-a716-446655440000
> Type: BAN | ACTIVE | Punisher: Moderator
> Reason: Spamming
```

## ⚙️ Konfigurationsoptionen

```yaml
# MongoDB Verbindung
database:
  host: localhost                # MongoDB Server
  port: 27017                   # MongoDB Port
  database_name: elysium        # Datenbankname
  username: ""                  # Optional: Username
  password: ""                  # Optional: Password
  use_auth: false               # Authentifizierung aktivieren

# Moderation Einstellungen
moderation:
  default_ban_duration: 0       # Ban-Dauer in Minuten (0 = permanent)
  tempban_duration: 7           # Tempban-Dauer in Tagen
  max_warnings: 3               # Maximale Verwarnungen
  log_to_console: true          # In Console loggen

# Nachrichten
messages:
  ban: "..."                    # Ban-Nachricht
  tempban: "..."                # Tempban-Nachricht
  warn: "..."                   # Warn-Nachricht
```

## 🐛 Fehlerbehebung

**MongoDB-Verbindung fehlgeschlagen:**
- Überprüfen Sie, dass MongoDB läuft: `systemctl status mongod`
- Korrekte Host/Port in `config.yml`
- Firewall-Einstellungen überprüfen

**Commands funktionieren nicht:**
- Berechtigungen in `permissions.conf` überprüfen
- Plugin mit `/elysium reload` neu laden
- Logs überprüfen für Error Messages

**Spieler werden nicht gebannt:**
- MongoDB Verbindung überprüfen
- Logs überprüfen auf Fehler
- Ban-Befehl Syntax überprüfen

## 📞 Support

Für weitere Informationen siehe:
- `README.md` - Hauptdokumentation
- `MONGODB_SETUP.md` - MongoDB Installation
- `PROJECT_STRUCTURE.md` - Projektstruktur
- `CONFIG_EXAMPLE.yml` - Konfigurationsbeispiel

## 📄 Lizenz

Alle Rechte vorbehalten.

---

**Version:** 1.0-SNAPSHOT
**Autor:** Satsuya
**Plugin ID:** elysiumexecutive

