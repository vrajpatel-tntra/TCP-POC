package com.example.tcpserver;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class TcpServerService {

    private static final int PORT = 9090;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ExecutorService executor = Executors.newFixedThreadPool(10);

    @PostConstruct
    public void startServer() {
        System.out.println("Attempting to start TCP server on port " + PORT + "...");
        CompletableFuture.runAsync(() -> {
            try (ServerSocket serverSocket = new ServerSocket(PORT)) {
                System.out.println("TCP Server started on port " + PORT);
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("New connection from " + clientSocket.getRemoteSocketAddress());
                    CompletableFuture.supplyAsync(() -> handleRequest(clientSocket), executor)
                            .thenAccept(result -> System.out.println("Processed: " + result))
                            .exceptionally(ex -> {
                                System.err.println("Error processing request: " + ex.getMessage());
                                return null;
                            });
                }
            } catch (IOException e) {
                System.err.println("Failed to start server: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    private String handleRequest(Socket socket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Reading input from " + socket.getRemoteSocketAddress());
            String input = in.readLine();
            System.out.println("Received: " + input);
            JsonNode jsonNode = objectMapper.readTree(input);
            String message = jsonNode.get("message").asText();

            String responseMessage = message.toUpperCase();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            String response = "{\"response\":\"" + responseMessage + "\",\"timestamp\":\"" + timestamp + "\"}";
            out.println(response);
            System.out.println("Sent: " + response);

            return response;
        } catch (IOException e) {
            System.err.println("Error handling request: " + e.getMessage());
            return "Error processing request";
        } finally {
            try {
                socket.close();
                System.out.println("Closed connection to " + socket.getRemoteSocketAddress());
            } catch (IOException e) {
                System.err.println("Error closing socket: " + e.getMessage());
            }
        }
    }
}