# 📦 ElysiumExecutive Installation & Deployment Guide

## 🎯 Übersicht

Dieses Dokument enthält alle Schritte zur Installation und Deployment des ElysiumExecutive Moderation Plugins für Velocity Proxy.

## ✅ Voraussetzungen

### Erforderlich
- **Java 17 oder höher** - Runtime Environment
- **Maven 3.8+** - Build Tool
- **Velocity Proxy 3.1.0+** - Server Software
- **MongoDB 4.0+** - Datenbank (lokal oder remote)

### Optional
- Git - Für Versionskontrolle
- Text Editor/IDE - Zur Bearbeitung der config.yml

## 🏗️ Schritt 1: Build durchführen

### Option A: Maven Command Line

```bash
cd C:\Users\Jibril\IdeaProjects\ElysiumExecutive
mvn clean package
```

### Option B: Batch Script verwenden

```bash
C:\Users\Jibril\IdeaProjects\ElysiumExecutive\build-plugin.bat
```

### Erfolgreiches Build Ergebnis
```
[INFO] BUILD SUCCESS
[INFO] Total time: X.XXX s
```

Die JAR-Datei wird erstellt unter:
```
target/elysiumexecutive-1.0-SNAPSHOT.jar
```

## 🚀 Schritt 2: MongoDB Setup

### Windows - Lokal installieren

1. Download von https://www.mongodb.com/try/download/community
2. Run installer und folge den Anweisungen
3. MongoDB läuft standardmäßig auf `localhost:27017`

### Docker - Container verwenden

```bash
docker run -d --name mongodb -p 27017:27017 mongo:latest
```

### Connection verifizieren

```bash
mongosh
> show dbs
```

## 📂 Schritt 3: Plugin Deployment

### 3a. JAR Datei kopieren

```bash
copy target\elysiumexecutive-1.0-SNAPSHOT.jar C:\path\to\velocity\plugins\
```

Alternativ:
```powershell
Copy-Item -Path "target\elysiumexecutive-1.0-SNAPSHOT.jar" -Destination "C:\path\to\velocity\plugins\"
```

### 3b. Velocity neu starten

```bash
# Windows
restart-service velocity

# Linux
systemctl restart velocity

# Manuell
# Velocity-Fenster schließen und neu starten
```

## ⚙️ Schritt 4: Konfiguration

### 4a. Konfigurationsdatei finden

Nach dem ersten Start erstellt das Plugin automatisch:
```
plugins/elysiumexecutive/config.yml
```

### 4b. config.yml bearbeiten

```yaml
# MongoDB Connection
database:
  host: localhost          # MongoDB Server
  port: 27017             # MongoDB Port
  database_name: elysium  # Database name
  username: ""            # Optional
  password: ""            # Optional
  use_auth: false         # Nur auf true setzen mit Auth

# Moderation Settings
moderation:
  default_ban_duration: 0
  tempban_duration: 7
  max_warnings: 3
  log_to_console: true

# Messages
messages:
  ban: "You have been permanently banned."
  tempban: "You have been banned for {duration} days."
  warn: "You have received a warning. {current}/{max}."
  unban: "Your ban has been lifted."
  command_error: "An error occurred."
```

### 4c. Config neu laden

```
/elysium reload
```

## 👥 Schritt 5: Permissions konfigurieren

Bearbeiten Sie `velocity.conf` oder Ihr Permission System:

```hocon
# velocity.conf Beispiel

groups {
  default {
    # Standard Spieler - keine Moderation Permissions
  }

  moderator {
    # Moderatoren können bannen und warnen
    permission = "elysium.moderation.ban"
    permission = "elysium.moderation.warn"
    permission = "elysium.moderation.unban"
  }

  admin {
    # Admins können alles + Config neu laden
    permission = "elysium.moderation.ban"
    permission = "elysium.moderation.warn"
    permission = "elysium.moderation.unban"
    permission = "elysium.admin.reload"
  }
}

users {
  admin_user {
    groups = ["admin"]
  }
  
  moderator_user {
    groups = ["moderator"]
  }
}
```

## 🧪 Schritt 6: Verifizierung

### Test-Befehle ausführen

1. **Login testen**
   ```
   # Spieler verbindet sich normal
   ```

2. **Ban testen**
   ```
   /ban TestPlayer Spamming
   [ElysiumExecutive] Player TestPlayer has been banned.
   ```

3. **Tempban testen**
   ```
   /tempban TestPlayer2 Harassment
   [ElysiumExecutive] Player TestPlayer2 has been temporarily banned.
   ```

4. **Warn testen**
   ```
   /warn TestPlayer3 Inappropriate language
   [ElysiumExecutive] Player TestPlayer3 has been warned.
   ```

5. **History testen**
   ```
   /history <player-uuid>
   [ElysiumExecutive] Punishment History for: ...
   ```

### Logs überprüfen

```
server.log
```

Sollte Einträge enthalten:
```
[INFO] ElysiumExecutive Moderation Plugin successfully loaded!
[INFO] Successfully connected to MongoDB database: elysium
[INFO] Player ... banned by ...
```

## 🔐 Schritt 7: MongoDB Authentication (Optional)

### Benutzer in MongoDB erstellen

```javascript
use admin
db.createUser({
  user: "elysium",
  pwd: "password123",
  roles: [{role: "dbOwner", db: "elysium"}]
})
```

### Config anpassen

```yaml
database:
  host: localhost
  port: 27017
  database_name: elysium
  username: elysium
  password: password123
  use_auth: true
```

### Config neu laden

```
/elysium reload
```

## 🌐 Schritt 8: Remote MongoDB (Optional)

### Connection String aktualisieren

```yaml
database:
  host: your-mongodb-server.com    # Remote Server
  port: 27017
  database_name: elysium
  username: elysium
  password: password123
  use_auth: true
```

### Firewall konfigurieren

Stelle sicher, dass Port 27017 erreichbar ist:

```bash
# Test von deinem Server aus
telnet your-mongodb-server.com 27017
```

## 📊 Datenbank Monitoring

### Bestrafungen anzeigen

```javascript
use elysium
db.punishments.find()
```

### Spieler-spezifische Strafen

```javascript
db.punishments.find({targetPlayerUUID: "uuid-here"})
```

### Moderator-Historie

```javascript
db.punishments.find({punisherUUID: "uuid-here"})
```

## ⚠️ Troubleshooting

### Problem: "Cannot connect to MongoDB"

**Lösungen:**
1. MongoDB läuft? `systemctl status mongodb` oder Docker überprüfen
2. Korrekte Host/Port in config.yml
3. Firewall blockiert? Port 27017 öffnen
4. Credentials korrekt? Bei use_auth=true username/password überprüfen

### Problem: Commands funktionieren nicht

**Lösungen:**
1. Permissions in velocity.conf überprüfen
2. Plugin neu laden: `/elysium reload`
3. Velocity neu starten
4. Logs überprüfen: `server.log`

### Problem: Spieler werden nicht gebannt

**Lösungen:**
1. MongoDB Connection überprüfen
2. Logs auf Fehler überprüfen
3. Ban-Befehl Syntax: `/ban <player> <reason>`
4. Player-Name korrekt? `/list` zum Überprüfen

## 🔄 Updates durchführen

### Plugin aktualisieren

```bash
# 1. Neue Version bauen
mvn clean package

# 2. Alte JAR löschen
rm plugins/elysiumexecutive*.jar

# 3. Neue JAR kopieren
cp target/elysiumexecutive-1.0-SNAPSHOT.jar plugins/

# 4. Velocity neu starten
systemctl restart velocity
```

## 📝 Logs

### Wichtige Log-Einträge

```
[INFO] Initializing ElysiumExecutive Moderation Plugin...
[INFO] Configuration manager initialized
[INFO] Database manager initialized
[INFO] Event listeners registered
[INFO] Commands registered
[INFO] ElysiumExecutive Moderation Plugin successfully loaded!

[INFO] Player X banned by Y: Reason
[INFO] Player X warned by Y: Reason
```

### Debug Logging aktivieren

In `velocity.conf`:
```hocon
log-level = DEBUG
```

## 🆘 Support & Hilfe

### Dokumentation
- Siehe `README.md` für Übersicht
- Siehe `QUICKSTART.md` für Quick Start
- Siehe `BUILD_FIXES.md` für Compile Errors
- Siehe `PROJECT_STRUCTURE.md` für Architecture

### Häufige Fragen

**F: Kann ich das Plugin auf mehreren Servern nutzen?**
A: Ja, verwenden Sie eine gemeinsame MongoDB-Instanz für alle Server.

**F: Können Spieler gegen Bans Einspruch erheben?**
A: Noch nicht, aber es ist als zukünftige Erweiterung geplant.

**F: Wo werden die Bans gespeichert?**
A: In der MongoDB `punishments` Collection in der `elysium` Datenbank.

**F: Kann ich das Plugin ohne MongoDB nutzen?**
A: Nein, MongoDB ist erforderlich für die Datenspeicherung.

## ✅ Checkliste für Production Deployment

- [ ] Java 17+ installiert
- [ ] Maven 3.8+ installiert
- [ ] MongoDB läuft und erreichbar
- [ ] Plugin gebaut: `mvn clean package`
- [ ] JAR in Velocity plugins Folder kopiert
- [ ] config.yml konfiguriert
- [ ] Permissions in velocity.conf gesetzt
- [ ] Velocity neu gestartet
- [ ] Commands funktionieren
- [ ] Logs überprüft - keine Fehler
- [ ] Ban/Warn Funktionen getestet
- [ ] MongoDB Connection verifiziert
- [ ] Backups der MongoDB geplant

## 🎉 Fertig!

Das Plugin ist nun einsatzbereit. Viel Erfolg bei der Moderation! 🚀

---

**Status:** ✅ READY FOR PRODUCTION
**Version:** 1.0-SNAPSHOT
**Letztes Update:** 2025-11-11

