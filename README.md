# ElysiumExecutive - Velocity Moderation Plugin

Ein professionelles Moderations-Plugin für Velocity Proxy mit MongoDB-Integration.

## Features

- **Ban-System**: Permanente und temporäre Bans
- **Warn-System**: Verwarnungen mit automatischem Ban nach maximaler Anzahl
- **MongoDB Integration**: Asynchrone Datenbankoperationen
- **Reloadbare Konfiguration**: Konfiguration kann zur Laufzeit neu geladen werden
- **Async Operations**: Alle Datenbankoperationen sind asynchron und blockieren den Proxy nicht
- **Detailliertes Logging**: Umfassendes Logging aller Moderation Events

## Installation

1. Laden Sie die JAR-Datei in den Plugins-Ordner des Velocity Proxy
2. Starten Sie den Proxy neu
3. Bearbeiten Sie die `config.yml` im `plugins/elysiumexecutive/` Ordner
4. Laden Sie die Konfiguration mit `/network reload` neu

## Befehle

### Moderation-Befehle (unter /network)
- `/network ban <player> <reason>` - Banniere einen Spieler permanent
- `/network tempban <player> <reason>` - Banniere einen Spieler temporär (7 Tage, konfigurierbar)
- `/network warn <player> <reason>` - Verwarnt einen Spieler
- `/network unban <player_uuid>` - Entfernt den Ban eines Spielers
- `/network history <player_uuid>` - Zeigt die Bestrafungshistorie eines Spielers
- `/network reload` - Ladet die Konfiguration neu

## Berechtigungen

- `elysium.moderation.ban` - Erlaubt Ban und Tempban Befehle
- `elysium.moderation.warn` - Erlaubt Warn Befehle
- `elysium.moderation.unban` - Erlaubt Unban Befehle
- `elysium.admin.reload` - Erlaubt Konfiguration neu zu laden

## Konfiguration

Die `config.yml` sollte wie folgt strukturiert sein:

```yaml
# MongoDB Database Settings
database:
  host: localhost
  port: 27017
  database_name: elysium
  username: ""
  password: ""
  use_auth: false

# Moderation Settings
moderation:
  default_ban_duration: 0
  tempban_duration: 7
  max_warnings: 3
  log_to_console: true

# Messages
messages:
  ban: "You have been banned from this network."
  tempban: "You have been temporarily banned for {duration} days."
  warn: "You have received a warning. {current}/{max} warnings."
  unban: "You have been unbanned from this network."
  command_error: "An error occurred while executing the command."
```

## Datenbankstruktur

Das Plugin speichert Bestrafungen in einer MongoDB-Sammlung `punishments` mit folgenden Feldern:

- `_id` - MongoDB ID
- `targetPlayerUUID` - UUID des bestraften Spielers
- `targetPlayerName` - Name des bestraften Spielers
- `punisherUUID` - UUID des Moderators
- `punisherName` - Name des Moderators
- `type` - Bestrafungstyp (BAN, TEMPBAN, WARNING)
- `reason` - Grund der Bestrafung
- `createdAt` - Erstellungsdatum
- `expiresAt` - Ablaufdatum (für temporäre Bans)
- `active` - Ob die Bestrafung aktiv ist
- `appealed` - Ob Einspruch eingelegt wurde

## Architektur

Das Plugin folgt einer sauberen Architektur mit klaren Verantwortlichkeiten:

- **Models**: Datenstrukturen (PunishmentLog)
- **Config**: Konfigurationsmanagement (ConfigurationManager)
- **Database**: MongoDB-Operationen (MongoDBManager)
- **Service**: Geschäftslogik (ModerationService)
- **Commands**: Benutzerinteraktion (BanCommand, TempbanCommand, etc.)
- **Listener**: Event-Handling (PlayerEventListener)

## Anforderungen

- Java 17+
- Velocity Proxy 3.1.0+
- MongoDB 4.0+

## Lizenz

Alle Rechte vorbehalten.

