package com.collab.client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class WhiteboardPanel extends JPanel {

    public enum Mode { PENCIL, LINE, ERASER, RECT, CIRCLE }

    private Mode mode = Mode.PENCIL;
    private Color currentColor = Color.BLACK;
    private int stroke = 3;

    private final ClientConnection connection;

    private final List<String> actions = new ArrayList<>();

    private BufferedImage buffer;
    private Graphics2D g2d;

    private int startX, startY;
    private int lastX, lastY;

    public WhiteboardPanel(ClientConnection connection) {
        this.connection = connection;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 500));

        initBuffer();

        // MOUSE PRESS
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                startX = lastX = e.getX();
                startY = lastY = e.getY();

                if (mode == Mode.PENCIL || mode == Mode.ERASER) {
                    String msg = formatDrawFree(lastX, lastY);
                    addAndSend(msg);
                }
            }

            public void mouseReleased(MouseEvent e) {
                int x2 = e.getX(), y2 = e.getY();

                switch (mode) {
                    case LINE -> addAndSend(formatDrawLine(startX, startY, x2, y2));
                    case RECT -> addAndSend(formatDrawRect(startX, startY, x2, y2));
                    case CIRCLE -> addAndSend(formatDrawCircle(startX, startY, x2, y2));
                }
            }
        });

        // MOUSE DRAG
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                int x = e.getX(), y = e.getY();

                if (mode == Mode.PENCIL || mode == Mode.ERASER) {
                    addAndSend(formatDrawFree(x, y));
                }

                lastX = x;
                lastY = y;
            }
        });
    }

    private void initBuffer() {
        buffer = new BufferedImage(900, 500, BufferedImage.TYPE_INT_ARGB);
        g2d = buffer.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, 900, 500);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }

    // DRAWING FUNCTIONS
    private void drawFree(int x, int y, Color c, int s) {
        g2d.setColor(c);
        g2d.setStroke(new BasicStroke(s));
        g2d.drawLine(lastX, lastY, x, y);
        repaint();
        lastX = x;
        lastY = y;
    }

    private void drawLine(int x1, int y1, int x2, int y2, Color c, int s) {
        g2d.setColor(c);
        g2d.setStroke(new BasicStroke(s));
        g2d.drawLine(x1, y1, x2, y2);
        repaint();
    }

    private void drawRect(int x1, int y1, int x2, int y2, Color c, int s) {
        g2d.setColor(c);
        g2d.setStroke(new BasicStroke(s));
        g2d.drawRect(Math.min(x1, x2), Math.min(y1, y2),
                Math.abs(x2 - x1), Math.abs(y2 - y1));
        repaint();
    }

    private void drawCircle(int x1, int y1, int x2, int y2, Color c, int s) {
        int radius = (int) Math.hypot(x2 - x1, y2 - y1);
        g2d.setColor(c);
        g2d.setStroke(new BasicStroke(s));
        g2d.drawOval(x1 - radius, y1 - radius, radius * 2, radius * 2);
        repaint();
    }

    // MESSAGE FORMATTING
    private String formatDrawFree(int x, int y) {
        Color c = (mode == Mode.ERASER) ? Color.WHITE : currentColor;
        return "DRAW_FREE|" + x + "," + y + "," +
                c.getRed() + "," + c.getGreen() + "," + c.getBlue() + "," +
                stroke;
    }

    private String formatDrawLine(int x1, int y1, int x2, int y2) {
        return "DRAW_LINE|" + x1 + "," + y1 + "," + x2 + "," + y2 + "," +
                currentColor.getRed() + "," + currentColor.getGreen() + "," + currentColor.getBlue() +
                "," + stroke;
    }

    private String formatDrawRect(int x1, int y1, int x2, int y2) {
        return "DRAW_RECT|" + x1 + "," + y1 + "," + x2 + "," + y2 + "," +
                currentColor.getRed() + "," + currentColor.getGreen() + "," + currentColor.getBlue() +
                "," + stroke;
    }

    private String formatDrawCircle(int x1, int y1, int x2, int y2) {
        return "DRAW_CIRCLE|" + x1 + "," + y1 + "," + x2 + "," + y2 + "," +
                currentColor.getRed() + "," + currentColor.getGreen() + "," + currentColor.getBlue() +
                "," + stroke;
    }

    private void addAndSend(String msg) {
        actions.add(msg);
        connection.sendRaw(msg);
        applyRemoteAction(msg);
    }

    // PROCESS REMOTE ACTIONS
    public void applyRemoteAction(String msg) {

        if (msg.equals("CLEAR_CANVAS")) {
            initBuffer();
            actions.clear();
            repaint();
            return;
        }

        if (msg.equals("UNDO")) {
            if (!actions.isEmpty()) actions.remove(actions.size() - 1);
            rebuildCanvas();
            return;
        }

        try {
            String[] parts = msg.split("\\|");
            String type = parts[0];
            String[] arr = parts[1].split(",");

            switch (type) {
                case "DRAW_FREE" ->
                        drawFree(
                                Integer.parseInt(arr[0]),
                                Integer.parseInt(arr[1]),
                                new Color(Integer.parseInt(arr[2]), Integer.parseInt(arr[3]), Integer.parseInt(arr[4])),
                                Integer.parseInt(arr[5])
                        );

                case "DRAW_LINE" ->
                        drawLine(
                                Integer.parseInt(arr[0]), Integer.parseInt(arr[1]),
                                Integer.parseInt(arr[2]), Integer.parseInt(arr[3]),
                                new Color(Integer.parseInt(arr[4]), Integer.parseInt(arr[5]), Integer.parseInt(arr[6])),
                                Integer.parseInt(arr[7])
                        );

                case "DRAW_RECT" ->
                        drawRect(
                                Integer.parseInt(arr[0]), Integer.parseInt(arr[1]),
                                Integer.parseInt(arr[2]), Integer.parseInt(arr[3]),
                                new Color(Integer.parseInt(arr[4]), Integer.parseInt(arr[5]), Integer.parseInt(arr[6])),
                                Integer.parseInt(arr[7])
                        );

                case "DRAW_CIRCLE" ->
                        drawCircle(
                                Integer.parseInt(arr[0]), Integer.parseInt(arr[1]),
                                Integer.parseInt(arr[2]), Integer.parseInt(arr[3]),
                                new Color(Integer.parseInt(arr[4]), Integer.parseInt(arr[5]), Integer.parseInt(arr[6])),
                                Integer.parseInt(arr[7])
                        );
            }
        } catch (Exception ignored) {}
    }

    private void rebuildCanvas() {
        initBuffer();
        for (String a : actions) applyRemoteAction(a);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(buffer, 0, 0, null);
    }

    // setters
    public void setMode(Mode m) { this.mode = m; }
    public void setCurrentColor(Color c) { this.currentColor = c; }
    public Color getCurrentColor() { return currentColor; }
    public void setStrokeSize(int s) { this.stroke = s; }
}
