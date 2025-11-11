# ElysiumExecutive - MongoDB Setup Guide

## Lokal MongoDB installieren

### Windows

1. Laden Sie MongoDB Community Edition von https://www.mongodb.com/try/download/community herunter
2. Führen Sie das Installationsprogramm aus
3. Folgen Sie den Anweisungen zur Installation
4. MongoDB wird als Service installiert und läuft standardmäßig auf Port 27017

### Linux (Ubuntu/Debian)

```bash
# Repository hinzufügen
sudo apt-get install -y mongodb

# Service starten
sudo systemctl start mongodb
sudo systemctl enable mongodb
```

### macOS

```bash
# Mit Homebrew installieren
brew tap mongodb/brew
brew install mongodb-community

# Service starten
brew services start mongodb-community
```

## MongoDB mit Docker

```bash
# Docker Container starten
docker run -d \
  --name mongodb \
  -p 27017:27017 \
  -v mongodb_data:/data/db \
  mongo:latest
```

## MongoDB Connection String

Die Standard-Connection-String ist:
```
mongodb://localhost:27017
```

Für authentifizierte Verbindungen:
```
mongodb://username:password@localhost:27017
```

## ElysiumExecutive konfigurieren

Nach der MongoDB-Installation, bearbeiten Sie die `config.yml`:

```yaml
database:
  host: localhost
  port: 27017
  database_name: elysium
  use_auth: false
```

## Datenbank überprüfen

Mit MongoDB Shell können Sie die Datenbank überprüfen:

```bash
# MongoDB Shell starten
mongosh

# Datenbank wechseln
use elysium

# Sammlungen anzeigen
show collections

# Bestrafungen anzeigen
db.punishments.find()
```

## Performance-Tipps

1. Erstellen Sie Index auf `targetPlayerUUID` für schnellere Ban-Checks:
   ```javascript
   db.punishments.createIndex({ targetPlayerUUID: 1 })
   ```

2. Erstellen Sie Index auf `createdAt` für schnellere zeitbasierte Abfragen:
   ```javascript
   db.punishments.createIndex({ createdAt: -1 })
   ```

3. Verwenden Sie ein separates MongoDB-Instanz auf einem anderen Server für hohe Last

## Fehlerbehebung

**Fehler: "Cannot connect to MongoDB"**
- Überprüfen Sie, dass MongoDB läuft: `sudo systemctl status mongodb`
- Überprüfen Sie den Port: `netstat -an | grep 27017`
- Prüfen Sie die Firewall-Einstellungen

**Fehler: "Authentication failed"**
- Überprüfen Sie Benutzername und Passwort in der Konfiguration
- Stellen Sie sicher, dass `use_auth: true` gesetzt ist, wenn Sie Authentifizierung verwenden

