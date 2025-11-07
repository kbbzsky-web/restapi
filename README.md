# Home Directory File REST API

Eine vollständige REST API in Java mit Spring Boot für die Verwaltung von Dateien und Verzeichnissen im Home-Verzeichnis eines Linux-Servers.

## 🚀 Features

- **Dateiverwaltung**: Auflisten, Lesen, Erstellen, Hochladen, Löschen, Umbenennen
- **Verzeichnisverwaltung**: Erstellen, Auflisten, Löschen
- **Sicherheit**: Schutz vor Path-Traversal-Angriffen
- **API-Dokumentation**: Automatische Swagger/OpenAPI-Dokumentation
- **Fehlerbehandlung**: Umfassende Exception-Behandlung
- **Datei-Upload**: Unterstützung für große Dateien (bis 100MB)

## 📋 Voraussetzungen

- Java 17 oder höher
- Maven 3.6 oder höher
- Linux-Server

## 🔧 Installation

1. **Repository klonen:**
```bash
git clone <repository-url>
cd restapi
```

2. **Projekt bauen:**
```bash
mvn clean install
```

3. **Anwendung starten:**
```bash
mvn spring-boot:run
```

Oder als JAR:
```bash
java -jar target/file-rest-api-1.0.0.jar
```

Die API läuft dann auf `http://localhost:8080`

## ⚙️ Konfiguration

Bearbeite `src/main/resources/application.properties`:

```properties
# Server-Port ändern
server.port=8080

# Home-Verzeichnis festlegen (Standard: Benutzer-Home)
file.home-directory=/home/username

# Maximale Upload-Größe ändern
spring.servlet.multipart.max-file-size=100MB
```

## 📚 API-Endpunkte

### 1. Status prüfen
```
GET /api/files/
```
Prüft, ob die API läuft.

### 2. Dateien auflisten
```
GET /api/files/list?path=Documents
```
Listet alle Dateien und Verzeichnisse im angegebenen Pfad auf.

**Parameter:**
- `path` (optional): Relativer Pfad im Home-Verzeichnis (Standard: Root)

**Beispiel:**
```bash
curl -X GET "http://localhost:8080/api/files/list?path=Documents"
```

### 3. Dateiinformationen abrufen
```
GET /api/files/info?path=Documents/file.txt
```
Gibt detaillierte Informationen über eine Datei oder ein Verzeichnis zurück.

**Beispiel:**
```bash
curl -X GET "http://localhost:8080/api/files/info?path=Documents/test.txt"
```

### 4. Datei herunterladen
```
GET /api/files/download?path=Documents/file.txt
```
Lädt eine Datei herunter.

**Beispiel:**
```bash
curl -X GET "http://localhost:8080/api/files/download?path=Documents/file.txt" -o file.txt
```

### 5. Dateiinhalt lesen
```
GET /api/files/read?path=Documents/file.txt
```
Liest den Inhalt einer Textdatei.

**Beispiel:**
```bash
curl -X GET "http://localhost:8080/api/files/read?path=Documents/test.txt"
```

### 6. Datei hochladen
```
POST /api/files/upload
```
Lädt eine Datei in das angegebene Verzeichnis hoch.

**Parameter:**
- `path`: Zielverzeichnis
- `file`: Hochzuladende Datei (multipart/form-data)

**Beispiel:**
```bash
curl -X POST "http://localhost:8080/api/files/upload?path=Documents" \
  -F "file=@/path/to/local/file.txt"
```

### 7. Datei erstellen
```
POST /api/files/create
```
Erstellt eine neue Datei mit optionalem Inhalt.

**Parameter:**
- `path`: Pfad der neuen Datei
- `content` (optional): Initialer Inhalt

**Beispiel:**
```bash
curl -X POST "http://localhost:8080/api/files/create?path=Documents/newfile.txt&content=Hello%20World"
```

### 8. Verzeichnis erstellen
```
POST /api/files/mkdir
```
Erstellt ein neues Verzeichnis.

**Parameter:**
- `path`: Pfad des neuen Verzeichnisses

**Beispiel:**
```bash
curl -X POST "http://localhost:8080/api/files/mkdir?path=Documents/newfolder"
```

### 9. Datei/Verzeichnis löschen
```
DELETE /api/files/delete
```
Löscht eine Datei oder ein Verzeichnis (inklusive Inhalt).

**Parameter:**
- `path`: Pfad der zu löschenden Datei/Verzeichnis

**Beispiel:**
```bash
curl -X DELETE "http://localhost:8080/api/files/delete?path=Documents/oldfile.txt"
```

### 10. Datei/Verzeichnis umbenennen oder verschieben
```
PUT /api/files/rename
```
Benennt eine Datei/Verzeichnis um oder verschiebt sie.

**Parameter:**
- `source`: Quellpfad
- `target`: Zielpfad

**Beispiel:**
```bash
curl -X PUT "http://localhost:8080/api/files/rename?source=Documents/old.txt&target=Documents/new.txt"
```

## 📖 API-Dokumentation (Swagger)

Nach dem Start der Anwendung ist die interaktive API-Dokumentation verfügbar unter:

```
http://localhost:8080/swagger-ui.html
```

Die OpenAPI-JSON-Spezifikation ist verfügbar unter:
```
http://localhost:8080/api-docs
```

## 🔒 Sicherheit

Die API implementiert folgende Sicherheitsmaßnahmen:

1. **Path Traversal Protection**: Alle Pfade werden validiert und auf das konfigurierte Home-Verzeichnis beschränkt
2. **Input Validation**: Eingabeparameter werden validiert
3. **Exception Handling**: Fehler werden sicher behandelt ohne sensitive Informationen preiszugeben

### Wichtige Hinweise:

⚠️ **Diese API sollte NICHT direkt im Internet exponiert werden!**

Für den Produktiveinsatz solltest du:
- Authentifizierung hinzufügen (z.B. JWT, OAuth2)
- HTTPS/TLS verwenden
- Rate Limiting implementieren
- Einen Reverse Proxy verwenden (z.B. nginx)
- Firewall-Regeln konfigurieren

## 📝 Beispiel-Antwort

```json
{
  "success": true,
  "message": "Operation successful",
  "data": {
    "name": "example.txt",
    "path": "/Documents/example.txt",
    "type": "file",
    "size": 1024,
    "lastModified": 1699360800000,
    "readable": true,
    "writable": true,
    "executable": false
  }
}
```

## 🛠️ Entwicklung

### Projektstruktur
```
restapi/
├── src/
│   ├── main/
│   │   ├── java/com/homeserver/fileapi/
│   │   │   ├── controller/      # REST-Controller
│   │   │   ├── service/         # Business-Logik
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── exception/       # Exception-Handling
│   │   │   └── FileApiApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
└── pom.xml
```

### Tests ausführen
```bash
mvn test
```

### Paket erstellen
```bash
mvn clean package
```

## 🐛 Fehlerbehebung

**Port bereits belegt:**
```
Ändere server.port in application.properties
```

**Keine Berechtigung für Home-Verzeichnis:**
```
Stelle sicher, dass der Benutzer, der die Anwendung ausführt,
Lese-/Schreibrechte für das konfigurierte Verzeichnis hat.
```

**Out of Memory beim Upload:**
```
Erhöhe die JVM-Heap-Größe:
java -Xmx512m -jar target/file-rest-api-1.0.0.jar
```

## 📄 Lizenz

Dieses Projekt steht unter der MIT-Lizenz.

## 👥 Autor

Erstellt für die Verwaltung von Dateien auf Linux-Servern via REST API.
