package org.example;

import com.sun.net.httpserver.*;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLParameters;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

public class Main {
  public static void main(String[] args) throws Exception {
    int httpsPort = 8443;
    int httpPort = 8080;

    // Load keystore
    char[] keystorePassword = "password".toCharArray();
    KeyStore ks = KeyStore.getInstance("JKS");
    InputStream keystoreStream = Main.class.getClassLoader().getResourceAsStream("keystore.jks");
    ks.load(keystoreStream, keystorePassword);

    // Set up key manager
    KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
    kmf.init(ks, keystorePassword);

    // Set up the HTTPS context and parameters
    SSLContext sslContext = SSLContext.getInstance("TLS");
    sslContext.init(kmf.getKeyManagers(), null, null);

    // HTTPS Server
    HttpsServer httpsServer = HttpsServer.create(new InetSocketAddress(httpsPort), 0);
    httpsServer.setHttpsConfigurator(new HttpsConfigurator(sslContext) {
      public void configure(HttpsParameters params) {
        try {
          SSLContext c = getSSLContext();
          SSLEngine engine = c.createSSLEngine();
          params.setNeedClientAuth(false);
          params.setCipherSuites(engine.getEnabledCipherSuites());
          params.setProtocols(engine.getEnabledProtocols());

          SSLParameters sslParameters = c.getDefaultSSLParameters();
          params.setSSLParameters(sslParameters);
        } catch (Exception ex) {
          ex.printStackTrace();
        }
      }
    });

    httpsServer.createContext("/json", new JsonHandler());
    httpsServer.setExecutor(null);
    httpsServer.start();
    System.out.printf("info: HTTPS server running on <https://localhost:%d>%n", httpsPort);

    // HTTP Server
    HttpServer httpServer = HttpServer.create(new InetSocketAddress(httpPort), 0);
    httpServer.createContext("/json", new JsonHandler());
    httpServer.setExecutor(null);
    httpServer.start();
    System.out.printf("info: HTTP server running on <http://localhost:%d>%n", httpPort);
  }

  static class JsonHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) {
      try {
        if ("POST".equals(exchange.getRequestMethod())) {
          InputStream is = exchange.getRequestBody();
          String json = new String(is.readAllBytes(), StandardCharsets.UTF_8);
          System.out.printf("info: received JSON '%s'%n", json);

          String response = "{\"status\": \"received\"}";
          exchange.getResponseHeaders().add("Content-Type", "application/json");
          exchange.sendResponseHeaders(200, response.length());
          OutputStream os = exchange.getResponseBody();
          os.write(response.getBytes());
          os.close();
        } else {
          String response = "Only POST method is supported";
          exchange.sendResponseHeaders(405, response.length());
          OutputStream os = exchange.getResponseBody();
          os.write(response.getBytes());
          os.close();
        }
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }
}