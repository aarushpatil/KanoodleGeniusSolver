import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;

public class UI extends JPanel {

    private static final int S = 60; // hole spacing in pixels

    // name, color, then q,r pairs
    private static final Object[][] DATA = {
        { "Blue", new Color(0x1746C4), new int[] {0,0, 0,1, 0,2, 1,2, 2,2} },
        { "LightBlue", new Color(0x9BE4EC), new int[] {1,1, 0,2, 1,2, 1,3, 1,4} },
        { "Green", new Color(0x12A150), new int[] {0,1, -1,2, -1,3, 0,3, -1,4} },
        { "LightGreen", new Color(0xA8D62F), new int[] {0,4, -1,5, 0,5, 1,5, 1,6} },
        { "Yellow", new Color(0xFFD20A), new int[] {4,2, 3,3, 2,4, 3,4, 2,5} },
        { "Red", new Color(0xE0151F), new int[] {3,1, 4,1, 2,2, 3,2, 2,3} },
        { "Pink", new Color(0xEC3C97), new int[] {1,0, 2,0, 3,0, 4,0, 2,1} }
    };

    private final Board board = new Board();
    private final Map<String, Color> colors = new HashMap<>();
    private final Map<String, Piece> pieces = new LinkedHashMap<>();
    private final JComboBox<String> picker = new JComboBox<>();
    private final JButton rotate = new JButton("Rotate");
    private final JButton flip = new JButton("Flip");
    private final JButton solve = new JButton("Solve");
    private final JButton clear = new JButton("Clear");
    private final JLabel status = new JLabel("Pick a piece, then click a hole. Click a placed piece to remove it.");
    private Hex hover;
    private boolean busy;

    public UI() {
        for (Object[] d : DATA) {
            int[] n = (int[]) d[2];
            java.util.List<Hex> cells = new ArrayList<>();
            for (int i = 0; i < n.length; i += 2) {
                // shift so the first ball is (0,0): it follows the mouse
                cells.add(new Hex(n[i] - n[0], n[i + 1] - n[1]));
            }
            String name = (String) d[0];
            colors.put(name, (Color) d[1]);
            pieces.put(name, new Piece(name, cells));
            picker.addItem(name);
        }

        setPreferredSize(new Dimension(S * 7, S * 7));
        setBackground(new Color(0x222222));

        MouseAdapter mouse = new MouseAdapter() {
            public void mouseMoved(MouseEvent e) { hover = cellAt(e.getPoint()); repaint(); }
            public void mouseExited(MouseEvent e) { hover = null; repaint(); }
            public void mousePressed(MouseEvent e) { click(cellAt(e.getPoint())); }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);

        picker.addActionListener(e -> repaint());
        rotate.addActionListener(e -> turn(false));
        flip.addActionListener(e -> turn(true));
        solve.addActionListener(e -> solve());
        clear.addActionListener(e -> {
            board.occupied.clear();
            status.setText("Board cleared.");
            repaint();
        });
    }

    private Point center(Hex h) {
        return new Point((int) ((h.q + h.r / 2.0) * S) + S,
                         (int) (h.r * S * 0.866) + S);
    }

    private Hex cellAt(Point p) {
        for (Hex h : board.playable) {
            if (center(h).distance(p) < S / 2.0) return h;
        }
        return null;
    }

    private Piece selected() {
        return pieces.get((String) picker.getSelectedItem());
    }

    private void turn(boolean flipping) {
        Piece p = selected();
        if (p == null) return;
        pieces.put(p.color, flipping ? p.flip() : p.rotateLeft());
        repaint();
    }

    private void click(Hex h) {
        if (busy || h == null) return;
        String there = board.occupied.get(h);
        if (there != null) {
            board.occupied.values().removeIf(there::equals);
            status.setText("Removed " + there + ".");
        } else {
            Piece p = selected();
            if (p == null) return;
            if (isPlaced(p.color)) status.setText(p.color + " is already on the board.");
            else if (board.placePiece(p, h.q, h.r)) status.setText("Placed " + p.color + ".");
            else status.setText(p.color + " doesn't fit there.");
        }
        repaint();
    }

    private boolean isPlaced(String name) {
        return board.occupied.containsValue(name);
    }

    private void setBusy(boolean b) {
        busy = b;
        for (JComponent c : new JComponent[] {picker, rotate, flip, solve, clear}) {
            c.setEnabled(!b);
        }
    }

    private void solve() {
        // Solve a copy in the background so the window stays responsive
        Board copy = new Board();
        copy.occupied.putAll(board.occupied);
        Piece[] left = pieces.values().stream()
            .filter(p -> !isPlaced(p.color)).toArray(Piece[]::new);

        setBusy(true);
        status.setText("Solving...");
        new SwingWorker<Boolean, Void>() {
            protected Boolean doInBackground() {
                return new Solver(copy, left).solve();
            }
            protected void done() {
                setBusy(false);
                try {
                    if (get()) {
                        board.occupied.putAll(copy.occupied);
                        status.setText("Solved.");
                    } else {
                        status.setText("No solution. Move or remove a starting piece.");
                    }
                } catch (Exception ex) {
                    status.setText("Solver error: " + ex.getMessage());
                }
                repaint();
            }
        }.execute();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (Hex h : board.playable) {
            String name = board.occupied.get(h);
            ball(g2, h, name == null ? Color.BLACK : colors.get(name));
        }

        // Faded preview of the selected piece under the mouse
        Piece p = selected();
        if (!busy && hover != null && p != null && !isPlaced(p.color)
                && board.isValidPlacement(p, hover.q, hover.r)) {
            Color c = colors.get(p.color);
            Color faded = new Color(c.getRed(), c.getGreen(), c.getBlue(), 120);
            for (Hex cell : p.cells) {
                ball(g2, new Hex(cell.q + hover.q, cell.r + hover.r), faded);
            }
        }
    }

    private void ball(Graphics2D g, Hex h, Color color) {
        Point c = center(h);
        g.setColor(color);
        g.fillOval(c.x - S / 2 + 3, c.y - S / 2 + 3, S - 6, S - 6);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UI ui = new UI();
            JPanel bar = new JPanel();
            for (JComponent c : new JComponent[] {ui.picker, ui.rotate, ui.flip, ui.solve, ui.clear}) {
                bar.add(c);
            }
            JFrame frame = new JFrame("Hex puzzle solver");
            frame.add(bar, BorderLayout.NORTH);
            frame.add(ui);
            frame.add(ui.status, BorderLayout.SOUTH);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}