## Java HTTP & HTTPS Web Server
This is a minimal Java web server that listens for `POST` requests with JSON payloads over both **HTTP** and **HTTPS**. It uses only built-in Java libraries (`com.sun.net.httpserver.HttpServer` and `com.sun.net.httpserver.HttpsServer`) and is built with Gradle.

### Getting Started
1. Generate the keystore file (required for HTTPS):
   ```bash
   ./scripts/certgen.sh
   ```
   > This creates `src/main/resources/testkeystore.jks`.
2. Start the server:
   ```bash
   ./gradlew run
   ```

### Test the Server
#### HTTP
```bash
curl -X POST http://localhost:8080/json \
     -H "Content-Type: application/json" \
     -d '{"name": "ninthcircle"}'
```

#### HTTPS
```bash
curl -k -X POST https://localhost:8443/json \
     -H "Content-Type: application/json" \
     -d '{"name": "ninthcircle"}'
```
> **Note** The `-k` flag is required to skip certificate verification for self-signed certs.

#### Expected terminal output
```console
info: received JSON '{"name": "ninthcircle"}'
```

### Requirements
- Java 11+
- Gradle 7+