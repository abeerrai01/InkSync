package com.collab.client;

import com.google.gson.Gson;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Fully updated Client GUI with:
 * Pencil, Line, Eraser, Rect, Circle
 * Stroke slider, Color picker
 * Undo, Clear, Chat, Sync
 */
public class ClientGUI extends JFrame {

    private final ClientConnection connection;
    private final String username;
    private final WhiteboardPanel whiteboard;
    private final JTextArea chatArea;
    private final JTextField chatInput;
    private final JLabel strokeLabel;

    private final Gson gson = new Gson();

    public ClientGUI(ClientConnection connection, String username) {
        super("InkSync - " + username);
        this.connection = connection;
        this.username = username;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 720);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(8, 8, 8, 8));

        // TOP: Toolbar + Canvas
        JPanel top = new JPanel(new BorderLayout());

        JToolBar toolbar = new JToolBar();
        JButton pencilBtn = new JButton("Pencil");
        JButton lineBtn = new JButton("Line");
        JButton eraserBtn = new JButton("Eraser");
        JButton rectBtn = new JButton("Rect");
        JButton circleBtn = new JButton("Circle");
        JButton undoBtn = new JButton("Undo");
        JButton clearBtn = new JButton("Clear");
        JButton colorBtn = new JButton("Color");

        toolbar.add(pencilBtn);
        toolbar.add(lineBtn);
        toolbar.add(eraserBtn);
        toolbar.add(rectBtn);
        toolbar.add(circleBtn);
        toolbar.addSeparator();
        toolbar.add(undoBtn);
        toolbar.add(clearBtn);
        toolbar.addSeparator();
        toolbar.add(colorBtn);

        // stroke slider
        toolbar.addSeparator();
        JLabel sLabel = new JLabel("Stroke:");
        toolbar.add(sLabel);

        JSlider strokeSlider = new JSlider(JSlider.HORIZONTAL, 1, 20, 3);
        strokeSlider.setPreferredSize(new Dimension(120, 30));
        strokeSlider.setMajorTickSpacing(5);
        strokeSlider.setPaintTicks(false);
        strokeSlider.setPaintLabels(false);
        toolbar.add(strokeSlider);

        strokeLabel = new JLabel(" 3 ");
        toolbar.add(strokeLabel);

        whiteboard = new WhiteboardPanel(connection);

        top.add(toolbar, BorderLayout.NORTH);
        top.add(whiteboard, BorderLayout.CENTER);

        // CHAT BOTTOM
        JPanel bottom = new JPanel(new BorderLayout(6, 6));

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        JScrollPane chatScroll = new JScrollPane(chatArea);
        chatScroll.setPreferredSize(new Dimension(400, 180));

        chatInput = new JTextField();
        JButton sendBtn = new JButton("Send");

        JPanel chatInputPanel = new JPanel(new BorderLayout(4, 4));
        chatInputPanel.add(chatInput, BorderLayout.CENTER);
        chatInputPanel.add(sendBtn, BorderLayout.EAST);

        bottom.add(chatScroll, BorderLayout.CENTER);
        bottom.add(chatInputPanel, BorderLayout.SOUTH);

        root.add(top, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);

        // Default mode & stroke
        whiteboard.setMode(WhiteboardPanel.Mode.PENCIL);
        whiteboard.setStrokeSize(strokeSlider.getValue());

        // TOOL ACTIONS
        pencilBtn.addActionListener(e -> whiteboard.setMode(WhiteboardPanel.Mode.PENCIL));
        lineBtn.addActionListener(e -> whiteboard.setMode(WhiteboardPanel.Mode.LINE));
        eraserBtn.addActionListener(e -> whiteboard.setMode(WhiteboardPanel.Mode.ERASER));
        rectBtn.addActionListener(e -> whiteboard.setMode(WhiteboardPanel.Mode.RECT));
        circleBtn.addActionListener(e -> whiteboard.setMode(WhiteboardPanel.Mode.CIRCLE));

        clearBtn.addActionListener(e -> connection.sendRaw("CLEAR_CANVAS"));
        undoBtn.addActionListener(e -> connection.sendRaw("UNDO"));

        colorBtn.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Pick Color", whiteboard.getCurrentColor());
            if (c != null) whiteboard.setCurrentColor(c);
        });

        // stroke slider action
        strokeSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int v = strokeSlider.getValue();
                strokeLabel.setText(" " + v + " ");
                whiteboard.setStrokeSize(v);
            }
        });

        // Chat send action
        ActionListener sendAction = e -> {
            String txt = chatInput.getText().trim();
            if (!txt.isEmpty()) {
                connection.sendChat(txt);
                chatInput.setText("");
            }
        };

        sendBtn.addActionListener(sendAction);
        chatInput.addActionListener(sendAction);
    }

    // -------- PROCESS SERVER MESSAGES --------
    public void processServerMessage(String line) {
        SwingUtilities.invokeLater(() -> {
            try {
                if (line.startsWith("CHAT|")) {
                    String[] p = line.split("\\|", 3);
                    if (p.length >= 3) chatArea.append(p[1] + ": " + p[2] + "\n");

                } else if (line.startsWith("NOTIF|")) {
                    chatArea.append("* " + line.substring(6) + "\n");

                } else if (line.startsWith("DRAW_")) {
                    whiteboard.applyRemoteAction(line);

                } else if (line.startsWith("CLEAR_CANVAS")) {
                    whiteboard.applyRemoteAction("CLEAR_CANVAS");

                } else if (line.startsWith("UNDO")) {
                    whiteboard.applyRemoteAction("UNDO");

                } else if (line.startsWith("SYNC|")) {
                    String json = line.substring(5);
                    List<String> actions = gson.fromJson(json, List.class);

                    if (actions != null) {
                        for (String a : actions) whiteboard.applyRemoteAction(a);
                    }
                } else {
                    chatArea.append("[SERVER] " + line + "\n");
                }

            } catch (Exception ex) {
                chatArea.append("[ERR] " + ex.getMessage() + "\n");
            }
        });
    }
}
