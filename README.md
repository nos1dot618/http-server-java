## Java HTTP Web Server
This is a minimal Java web server that listens for HTTP `POST` requests containing JSON payloads. It uses only built-in Java libraries (`com.sun.net.httpserver.HttpServer`) and is built with Gradle.

### Getting Started
1. Start the server:
   ```bash
   ./gradlew run
   ```

### Test the Server
After starting the server, test it with:

```bash
curl -X POST http://localhost:8080/json \
     -H "Content-Type: application/json" \
     -d '{"name": "ninthcircle"}'
```

Expected output in the terminal:
```console
info: received JSON '{"name": "ninthcircle"}'
```

### Requirements
- Java 11+
- Gradle 7+
