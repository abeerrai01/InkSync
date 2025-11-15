package com.collab.server;

import com.google.gson.Gson;
import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    private ServerSocket serverSocket;
    private final List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());
    private final List<String> canvasActions = Collections.synchronizedList(new ArrayList<>());
    private final Gson gson = new Gson();

    public static void main(String[] args) {
        new Server().startServer();
    }

    public void startServer() {
        try {
            serverSocket = new ServerSocket(5000);
            System.out.println("[Server] Server started on port 5000");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("[Server] Accepted connection: " + socket.getRemoteSocketAddress());

                ClientHandler handler = new ClientHandler(socket, this);
                clients.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.out.println("[Server] ERROR: " + e.getMessage());
        }
    }

    public synchronized void broadcast(String msg) {
        for (ClientHandler c : clients) {
            c.send(msg);
        }
    }

    public List<String> getCanvasActions() {
        return canvasActions;
    }

    public void addCanvasAction(String action) {
        canvasActions.add(action);
    }

    public void removeClient(ClientHandler handler) {
        clients.remove(handler);
    }
}
