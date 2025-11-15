package com.collab.client;


import javax.swing.*;
import java.net.Socket;


/**
 * Entry point. Launches GUI and socket connection.
 */
public class ClientApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String username = JOptionPane.showInputDialog(null, "Enter your name:", "Join", JOptionPane.PLAIN_MESSAGE);
            if (username == null || username.trim().isEmpty()) username = "Guest" + (int)(Math.random()*1000);


            String host = "localhost"; // change if server is remote
            int port = 5000;


            try {
                ClientConnection connection = new ClientConnection(host, port, username);
                ClientGUI gui = new ClientGUI(connection, username);
                connection.setGui(gui);
                gui.setVisible(true);


// send JOIN
                connection.sendRaw("JOIN|" + username);
// connection will receive SYNC via ServerListener and update canvas
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Unable to connect: " + e.getMessage());
                System.exit(1);
            }
        });
    }
}