package com.collab.server;

import com.google.gson.Gson;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Server server;
    private BufferedReader in;
    private PrintWriter out;
    private String username = "Unknown";

    private final Gson gson = new Gson();

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;

        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
        } catch (Exception e) {
            System.out.println("[ClientHandler] Error initializing streams.");
        }
    }

    @Override
    public void run() {
        try {
            String line;

            while ((line = in.readLine()) != null) {

                // JOIN|username
                if (line.startsWith("JOIN|")) {
                    username = line.substring(5);
                    server.broadcast("NOTIF|" + username + " connected");

                    // Send canvas sync
                    String canvasJson = gson.toJson(server.getCanvasActions());
                    send("SYNC|" + canvasJson);
                    continue;
                }

                // CHAT
                if (line.startsWith("CHAT|")) {
                    server.broadcast(line);
                    continue;
                }

                // DRAW ACTIONS
                if (line.startsWith("DRAW") || line.equals("CLEAR_CANVAS") || line.equals("UNDO")) {

                    // Save canvas state
                    if (line.equals("CLEAR_CANVAS")) {
                        server.getCanvasActions().clear();
                    } else if (line.equals("UNDO")) {
                        var list = server.getCanvasActions();
                        if (!list.isEmpty()) list.remove(list.size() - 1);
                    } else {
                        server.addCanvasAction(line);
                    }

                    server.broadcast(line);
                    continue;
                }

                System.out.println("[ClientHandler] Unknown: " + line);
            }

        } catch (Exception e) {
            System.out.println("[ClientHandler] Disconnected: " + username);
        }

        server.removeClient(this);
    }

    public void send(String msg) {
        out.println(msg);
    }
}
