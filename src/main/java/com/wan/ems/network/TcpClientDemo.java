package com.wan.ems.network;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class TcpClientDemo {
    private TcpClientDemo() {
    }

    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", 9090);
             BufferedReader server = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedReader console = new BufferedReader(new InputStreamReader(
                     System.in, StandardCharsets.UTF_8));
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                     socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            System.out.println(server.readLine());
            String command;
            while ((command = console.readLine()) != null) {
                writer.println(command);
                System.out.println(server.readLine());
                if ("QUIT".equalsIgnoreCase(command.trim())) {
                    break;
                }
            }
        }
    }
}
