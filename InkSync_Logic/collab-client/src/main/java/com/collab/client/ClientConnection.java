package com.collab.client;


import com.google.gson.Gson;


import java.io.*;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


/**
 * Handles socket, sending messages, and listener thread.
 */
public class ClientConnection {
    private final Socket socket;
    private final PrintWriter out;
    private final BufferedReader in;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Gson gson = new Gson();
    private ClientGUI gui;
    private final String username;


    public ClientConnection(String host, int port, String username) throws IOException {
        this.socket = new Socket(host, port);
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
        this.username = username;


// start listener
        executor.submit(new ServerListener(in, this));
    }


    public void setGui(ClientGUI gui) {
        this.gui = gui;
    }


    public void sendRaw(String raw) {
        out.println(raw);
    }


    public void sendChat(String text) {
        sendRaw("CHAT|" + username + "|" + text);
    }


    public void sendDraw(String drawMsg) {
// drawMsg should be the protocol string like: DRAW_LINE|x1,y1,x2,y2,color,thickness
        sendRaw(drawMsg);
    }


    public void close() {
        try { socket.close(); } catch (IOException ignored) {}
        executor.shutdownNow();
    }


    // called by listener
    public void handleServerMessage(String line) {
        if (gui != null) gui.processServerMessage(line);
    }
}