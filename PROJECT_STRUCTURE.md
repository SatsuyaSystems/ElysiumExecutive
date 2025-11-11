# ElysiumExecutive Project Structure

## Verzeichnisstruktur

```
ElysiumExecutive/
├── src/
│   └── main/
│       ├── java/de/satsuya/elysiumExecutive/
│       │   ├── ElysiumExecutive.java (Main Plugin Class)
│       │   ├── command/
│       │   │   ├── ModerationCommand.java (Base Command Class)
│       │   │   ├── BanCommand.java (Ban Command)
│       │   │   ├── TempbanCommand.java (Temporary Ban Command)
│       │   │   ├── WarnCommand.java (Warning Command)
│       │   │   ├── UnbanCommand.java (Unban Command)
│       │   │   ├── HistoryCommand.java (History Command)
│       │   │   └── ReloadCommand.java (Config Reload Command)
│       │   ├── config/
│       │   │   └── ConfigurationManager.java (Configuration Management)
│       │   ├── database/
│       │   │   └── MongoDBManager.java (MongoDB Operations)
│       │   ├── model/
│       │   │   └── PunishmentLog.java (Punishment Data Model)
│       │   ├── service/
│       │   │   └── ModerationService.java (Moderation Logic)
│       │   ├── listener/
│       │   │   └── PlayerEventListener.java (Event Handling)
│       │   └── util/
│       │       ├── MessageFormatter.java (Message Formatting)
│       │       └── UUIDValidator.java (UUID Validation)
│       └── resources/
│           ├── config.yml (Default Configuration)
│           └── velocity-plugin.json (Plugin Metadata)
├── pom.xml (Maven Configuration)
├── README.md (Main Documentation)
├── CONFIG_EXAMPLE.yml (Configuration Example)
└── MONGODB_SETUP.md (MongoDB Installation Guide)
```

## Klassenübersicht

### Main Plugin
- **ElysiumExecutive**: Hauptplugin-Klasse mit Initialisierung

### Commands
- **ModerationCommand**: Basis-Command-Klasse
- **BanCommand**: Spieler permanent bannen
- **TempbanCommand**: Spieler temporär bannen
- **WarnCommand**: Spieler verwarnen
- **UnbanCommand**: Spieler entbannen
- **HistoryCommand**: Bestrafungshistorie anzeigen
- **ReloadCommand**: Konfiguration neuladen

### Services & Database
- **ModerationService**: Geschäftslogik für Moderationen
- **MongoDBManager**: MongoDB-Operationen (asynchron)
- **ConfigurationManager**: YAML-Konfigurationsverwaltung

### Models & Utilities
- **PunishmentLog**: Bestrafungs-Datenmodell
- **MessageFormatter**: Nachrichtenformatierung
- **UUIDValidator**: UUID-Validierung

### Event Handling
- **PlayerEventListener**: Login-Event Handling für Ban-Checks

## Abhängigkeiten (pom.xml)

```xml
- Velocity API 3.1.1 (provided)
- MongoDB Driver Sync 4.11.1
- BSON 4.11.1
- SLF4J API 2.0.9 (provided)
- SnakeYAML 2.2
- Google Guice 5.1.0 (provided)
```

## Konfigurationsoptionen

Die Konfiguration erfolgt über `config.yml`:

```yaml
database:
  host: localhost
  port: 27017
  database_name: elysium
  username: ""
  password: ""
  use_auth: false

moderation:
  default_ban_duration: 0
  tempban_duration: 7
  max_warnings: 3
  log_to_console: true

messages:
  ban: "..."
  tempban: "..."
  warn: "..."
  unban: "..."
  command_error: "..."
```

## Berechtigungen

- `elysium.moderation.ban` - Ban/Tempban befehle
- `elysium.moderation.warn` - Warn Befehle
- `elysium.moderation.unban` - Unban Befehle
- `elysium.admin.reload` - Config Reload

## Datenbank-Struktur

Collection: `punishments`

Felder:
- `_id` - MongoDB ObjectId
- `targetPlayerUUID` - UUID des Spielers
- `targetPlayerName` - Name des Spielers
- `punisherUUID` - UUID des Moderators
- `punisherName` - Name des Moderators
- `type` - BAN, TEMPBAN oder WARNING
- `reason` - Grund der Bestrafung
- `createdAt` - Erstellungsdatum
- `expiresAt` - Ablaufdatum (optional)
- `active` - Aktiv-Status
- `appealed` - Einspruch-Status

## Best Practices im Code

1. **Asynchrone Operationen**: Alle Datenbankoperationen sind non-blocking
2. **Logging**: Umfassendes Logging auf verschiedenen Levels
3. **Fehlerbehandlung**: Try-catch Blöcke mit aussagekräftigen Fehlermeldungen
4. **Comments**: Englische Kommentare auf allen Klassen und Methoden
5. **Modularität**: Klare Separation of Concerns
6. **Skalierbarkeit**: Nur auf dem Proxy notwendig, MongoDB kann auf separatem Server laufen

## Build & Deployment

```bash
# Projekt bauen
mvn clean package

# JAR-Datei befindet sich in target/
# Kopieren Sie die JAR in den plugins/ Ordner des Velocity Proxy
```

## Weitere Funktionen (optional)

Mögliche zukünftige Verbesserungen:
- Appeal-System für Bans
- Web-Dashboard für Moderation
- Auto-Moderation für Spam/Caps
- Integration mit Discord Webhooks
- Mute-System
- Kick-System

