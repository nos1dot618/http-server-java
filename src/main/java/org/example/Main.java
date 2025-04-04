package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class Main {
  public static void main(String[] args) throws Exception {
    int port = 8080;
    HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
    System.out.printf("info: server listening on port '%d'%n", port);

    // Create an endpoint and attach a handler to it
    server.createContext("/json", new JsonHandler());
    server.setExecutor(null);
    server.start();
  }

  static class JsonHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) {
      try {
        if ("POST".equals(exchange.getRequestMethod())) {
          InputStream is = exchange.getRequestBody();
          String json = new String(is.readAllBytes(), StandardCharsets.UTF_8);
          System.out.printf("info: received JSON '%s'%n", json);

          String response = "{\"status\":\"received\"}";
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