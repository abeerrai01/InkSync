package com.collab.client;


import java.io.BufferedReader;


/**
 * Reads server messages and forwards to ClientConnection
 */
public class ServerListener implements Runnable {
    private final BufferedReader in;
    private final ClientConnection connection;


    public ServerListener(BufferedReader in, ClientConnection connection) {
        this.in = in;
        this.connection = connection;
    }


    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                connection.handleServerMessage(line);
            }
        } catch (Exception e) {
// connection lost
            connection.handleServerMessage("NOTIF|Connection lost");
        }
    }
}