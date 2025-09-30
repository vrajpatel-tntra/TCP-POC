package com.example.tcpclient;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

@Component
public class TcpClientService {

    private static final String HOST = "localhost";
    private static final int PORT = 9090;

    @PostConstruct
    public void sendMessage() {
        System.out.println("Attempting to connect to server at " + HOST + ":" + PORT);
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // Send JSON message
            String input = "{\"message\":\"hello spring tcp\"}";
            System.out.println("Sending: " + input);
            out.println(input);

            // Read response
            String response = in.readLine();
            System.out.println("Server response: " + response);

        } catch (IOException e) {
            System.err.println("Failed to connect or communicate: " + e.getMessage());
            e.printStackTrace();
        }
    }
}