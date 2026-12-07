// AI Generated
package sampleapp;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Pure Java2D/Swing retro 1980s pocket scientific calculator desktop window.
 * Shares the exact same CalculatorEngine instance as the embedded HTTP server!
 */
public class CalculatorDesktopApp {

    private record KeySpec(String label, String secondLabel, String action, KeyStyle style) {}

    private enum KeyStyle {
        DARK_FUNC, NUM_KEY, OP_KEY, ACCENT_CLEAR, EQUALS_KEY, SHIFT_KEY
    }

    public static void launch(CalculatorEngine engine, int httpPort, boolean exitOnClose) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("SOLAR-CALC FX-85S — Vintage Scientific Calculator");
            frame.setDefaultCloseOperation(exitOnClose ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
            frame.setResizable(false);

            CalculatorPanel root = new CalculatorPanel(engine, httpPort);
            frame.setContentPane(root);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            root.requestFocusInWindow();
        });
    }

    private static final class CalculatorPanel extends JPanel {
        private final CalculatorEngine engine;
        private final LcdScreenPanel lcdPanel;
        private final SolarCellPanel solarPanel;
        private final JSlider solarSlider;

        CalculatorPanel(CalculatorEngine engine, int httpPort) {
            this.engine = engine;
            setLayout(new BorderLayout(0, 12));
            setBackground(new Color(42, 45, 50));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(22, 24, 28), 4),
                    BorderFactory.createEmptyBorder(16, 18, 18, 18)
            ));
            setPreferredSize(new Dimension(450, 690));
            setFocusable(true);

            // Top brushed aluminum header with brand badge + photovoltaic solar strip
            JPanel topDeck = new JPanel(new BorderLayout(12, 8)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    GradientPaint gp = new GradientPaint(0, 0, new Color(198, 203, 210), 0, getHeight(), new Color(152, 158, 166));
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    g2.setColor(new Color(88, 92, 98));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                    g2.dispose();
                }
            };
            topDeck.setOpaque(false);
            topDeck.setBorder(BorderFactory.createEmptyBorder(10, 14, 12, 14));

            JPanel headerRow = new JPanel(new BorderLayout(10, 0));
            headerRow.setOpaque(false);

            JPanel brandBox = new JPanel(new GridLayout(3, 1, 0, 0));
            brandBox.setOpaque(false);
            JLabel brand = new JLabel("CASI-SOLAR");
            brand.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
            brand.setForeground(new Color(28, 32, 38));
            JLabel model = new JLabel("fx-85S  SCIENTIFIC");
            model.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
            model.setForeground(new Color(145, 42, 26));
            String subText = httpPort > 0 ? "TWO WAY POWER • ::" + httpPort : "TWO WAY POWER • SOLAR";
            JLabel sub = new JLabel(subText);
            sub.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 9));
            sub.setForeground(new Color(62, 66, 72));
            brandBox.add(brand);
            brandBox.add(model);
            brandBox.add(sub);

            JPanel solarBox = new JPanel(new BorderLayout(0, 3));
            solarBox.setOpaque(false);
            this.solarPanel = new SolarCellPanel(engine);
            this.solarSlider = new JSlider(0, 100, engine.getSolarLevel());
            solarSlider.setOpaque(false);
            solarSlider.setPreferredSize(new Dimension(168, 16));
            solarSlider.setToolTipText("Slide left to cover the solar panel with your thumb!");
            solarSlider.addChangeListener(e -> {
                engine.setSolarLevel(solarSlider.getValue());
                refreshUi();
                requestFocusInWindow();
            });
            solarBox.add(solarPanel, BorderLayout.CENTER);
            solarBox.add(solarSlider, BorderLayout.SOUTH);

            headerRow.add(brandBox, BorderLayout.WEST);
            headerRow.add(solarBox, BorderLayout.EAST);

            this.lcdPanel = new LcdScreenPanel(engine);
            topDeck.add(headerRow, BorderLayout.NORTH);
            topDeck.add(lcdPanel, BorderLayout.CENTER);

            add(topDeck, BorderLayout.NORTH);
            add(buildKeyGrid(), BorderLayout.CENTER);

            installKeyboardShortcuts();

            // Sync every 200ms in case browser/Playwright drives the shared engine simultaneously!
            Timer syncTimer = new Timer(200, e -> refreshUi());
            syncTimer.start();
        }

        private JPanel buildKeyGrid() {
            JPanel container = new JPanel(new BorderLayout(0, 10));
            container.setOpaque(false);

            // Scientific & memory upper deck (4 rows x 6 cols)
            JPanel sciGrid = new JPanel(new GridLayout(4, 6, 6, 6));
            sciGrid.setOpaque(false);
            KeySpec[] sciKeys = {
                    new KeySpec("2nd", "SHIFT", "2ND", KeyStyle.SHIFT_KEY),
                    new KeySpec("DRG", "ANGLE", "DRG", KeyStyle.DARK_FUNC),
                    new KeySpec("F↔E", "SCI", "SCI", KeyStyle.DARK_FUNC),
                    new KeySpec("ERA", "70/80/90", "ERA", KeyStyle.DARK_FUNC),
                    new KeySpec("(", "", "(", KeyStyle.DARK_FUNC),
                    new KeySpec(")", "", ")", KeyStyle.DARK_FUNC),

                    new KeySpec("sin", "asin", "SIN", KeyStyle.DARK_FUNC),
                    new KeySpec("cos", "acos", "COS", KeyStyle.DARK_FUNC),
                    new KeySpec("tan", "atan", "TAN", KeyStyle.DARK_FUNC),
                    new KeySpec("ln", "eˣ", "LN", KeyStyle.DARK_FUNC),
                    new KeySpec("log", "10ˣ", "LOG", KeyStyle.DARK_FUNC),
                    new KeySpec("xʸ", "ʸ√x", "POW", KeyStyle.DARK_FUNC),

                    new KeySpec("√x", "∛x", "SQRT", KeyStyle.DARK_FUNC),
                    new KeySpec("x²", "x³", "SQ", KeyStyle.DARK_FUNC),
                    new KeySpec("1/x", "n!", "INV", KeyStyle.DARK_FUNC),
                    new KeySpec("π", "e", "PI", KeyStyle.DARK_FUNC),
                    new KeySpec("%", "", "%", KeyStyle.DARK_FUNC),
                    new KeySpec("±", "", "+/-", KeyStyle.DARK_FUNC),

                    new KeySpec("MC", "", "MC", KeyStyle.DARK_FUNC),
                    new KeySpec("MR", "", "MR", KeyStyle.DARK_FUNC),
                    new KeySpec("M+", "", "M+", KeyStyle.DARK_FUNC),
                    new KeySpec("M-", "", "M-", KeyStyle.DARK_FUNC),
                    new KeySpec("MS", "", "MS", KeyStyle.DARK_FUNC),
                    new KeySpec("ANS", "", "ANS", KeyStyle.DARK_FUNC)
            };
            for (KeySpec spec : sciKeys) {
                sciGrid.add(createRetroButton(spec, 11));
            }

            // Main lower numeric & operator keypad (4 rows x 5 cols)
            JPanel mainGrid = new JPanel(new GridLayout(4, 5, 7, 7));
            mainGrid.setOpaque(false);
            KeySpec[] mainKeys = {
                    new KeySpec("7", "", "7", KeyStyle.NUM_KEY),
                    new KeySpec("8", "", "8", KeyStyle.NUM_KEY),
                    new KeySpec("9", "", "9", KeyStyle.NUM_KEY),
                    new KeySpec("DEL", "", "DEL", KeyStyle.ACCENT_CLEAR),
                    new KeySpec("AC", "ON", "AC", KeyStyle.ACCENT_CLEAR),

                    new KeySpec("4", "", "4", KeyStyle.NUM_KEY),
                    new KeySpec("5", "", "5", KeyStyle.NUM_KEY),
                    new KeySpec("6", "", "6", KeyStyle.NUM_KEY),
                    new KeySpec("×", "", "*", KeyStyle.OP_KEY),
                    new KeySpec("÷", "", "/", KeyStyle.OP_KEY),

                    new KeySpec("1", "", "1", KeyStyle.NUM_KEY),
                    new KeySpec("2", "", "2", KeyStyle.NUM_KEY),
                    new KeySpec("3", "", "3", KeyStyle.NUM_KEY),
                    new KeySpec("+", "", "+", KeyStyle.OP_KEY),
                    new KeySpec("−", "", "-", KeyStyle.OP_KEY),

                    new KeySpec("0", "", "0", KeyStyle.NUM_KEY),
                    new KeySpec(".", "", ".", KeyStyle.NUM_KEY),
                    new KeySpec("EXP", "", "EXP", KeyStyle.OP_KEY),
                    new KeySpec("C", "", "C", KeyStyle.ACCENT_CLEAR),
                    new KeySpec("=", "", "=", KeyStyle.EQUALS_KEY)
            };
            for (KeySpec spec : mainKeys) {
                mainGrid.add(createRetroButton(spec, 15));
            }

            container.add(sciGrid, BorderLayout.NORTH);
            container.add(mainGrid, BorderLayout.CENTER);
            return container;
        }

        private JButton createRetroButton(KeySpec spec, int fontSize) {
            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    boolean pressed = getModel().isArmed() && getModel().isPressed();

                    Color topColor;
                    Color botColor;
                    Color textColor = new Color(242, 240, 232);
                    switch (spec.style()) {
                        case NUM_KEY -> {
                            topColor = new Color(76, 80, 87);
                            botColor = new Color(50, 53, 59);
                        }
                        case OP_KEY -> {
                            topColor = new Color(92, 98, 108);
                            botColor = new Color(62, 67, 75);
                        }
                        case ACCENT_CLEAR -> {
                            topColor = new Color(196, 78, 45);
                            botColor = new Color(148, 50, 25);
                        }
                        case EQUALS_KEY -> {
                            topColor = new Color(56, 118, 168);
                            botColor = new Color(36, 82, 122);
                        }
                        case SHIFT_KEY -> {
                            topColor = new Color(196, 146, 42);
                            botColor = new Color(150, 106, 22);
                            textColor = new Color(25, 22, 16);
                        }
                        default -> {
                            topColor = new Color(54, 57, 64);
                            botColor = new Color(34, 36, 41);
                        }
                    }

                    int yOffset = pressed ? 2 : 0;
                    // Key well shadow
                    g2.setColor(new Color(18, 20, 23));
                    g2.fillRoundRect(0, 2, getWidth(), getHeight() - 2, 10, 10);

                    // Beveled keycap
                    g2.setPaint(new GradientPaint(0, yOffset, topColor, 0, getHeight(), botColor));
                    g2.fillRoundRect(0, yOffset, getWidth(), getHeight() - 3, 10, 10);

                    g2.setColor(new Color(255, 255, 255, 40));
                    g2.drawRoundRect(1, yOffset + 1, getWidth() - 3, getHeight() - 5, 9, 9);

                    if (!spec.secondLabel().isEmpty()) {
                        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 9));
                        g2.setColor(spec.style() == KeyStyle.SHIFT_KEY ? new Color(45, 35, 10) : new Color(235, 186, 82));
                        g2.drawString(spec.secondLabel(), 6, yOffset + 11);
                    }

                    g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
                    g2.setColor(textColor);
                    int strW = g2.getFontMetrics().stringWidth(spec.label());
                    int strH = g2.getFontMetrics().getAscent();
                    int textY = yOffset + (getHeight() + strH) / 2 - (spec.secondLabel().isEmpty() ? 2 : -2);
                    g2.drawString(spec.label(), (getWidth() - strW) / 2, textY);
                    g2.dispose();
                }
            };
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setMargin(new Insets(2, 2, 2, 2));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(60, fontSize > 12 ? 48 : 38));
            btn.addActionListener(e -> {
                engine.pressKey(spec.action());
                refreshUi();
                requestFocusInWindow();
            });
            return btn;
        }

        private void installKeyboardShortcuts() {
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyTyped(KeyEvent e) {
                    char c = e.getKeyChar();
                    if (c >= '0' && c <= '9') {
                        engine.pressKey(String.valueOf(c));
                    } else if (c == '.' || c == '+' || c == '-' || c == '*' || c == '/' || c == '^' || c == '(' || c == ')' || c == '%') {
                        engine.pressKey(String.valueOf(c));
                    } else if (c == '=') {
                        engine.pressKey("=");
                    }
                    refreshUi();
                }

                @Override
                public void keyPressed(KeyEvent e) {
                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_ENTER -> engine.pressKey("=");
                        case KeyEvent.VK_BACK_SPACE -> engine.pressKey("DEL");
                        case KeyEvent.VK_ESCAPE -> engine.pressKey("AC");
                        default -> {
                            return;
                        }
                    }
                    refreshUi();
                }
            });
        }

        private void refreshUi() {
            int level = engine.getSolarLevel();
            if (solarSlider.getValue() != level) {
                solarSlider.setValue(level);
            }
            solarPanel.repaint();
            lcdPanel.repaint();
        }
    }

    private static final class SolarCellPanel extends JPanel {
        private final CalculatorEngine engine;

        SolarCellPanel(CalculatorEngine engine) {
            this.engine = engine;
            setPreferredSize(new Dimension(168, 42));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(28, 24, 22));
            g2.fillRoundRect(0, 0, w, h, 8, 8);

            // 4 amorphous-silicon copper-brown photovoltaic cells
            int pad = 5;
            int innerW = w - pad * 2;
            int innerH = h - pad * 2;
            int cellCount = 4;
            int cellW = innerW / cellCount;

            int lux = engine.getSolarLevel();
            float shadeFactor = 0.35f + 0.65f * (lux / 100.0f);
            Color cTop = new Color(
                    Math.min(255, Math.round(92 * shadeFactor)),
                    Math.min(255, Math.round(52 * shadeFactor)),
                    Math.min(255, Math.round(38 * shadeFactor))
            );
            Color cBot = new Color(
                    Math.min(255, Math.round(58 * shadeFactor)),
                    Math.min(255, Math.round(31 * shadeFactor)),
                    Math.min(255, Math.round(24 * shadeFactor))
            );

            for (int i = 0; i < cellCount; i++) {
                int cx = pad + i * cellW;
                g2.setPaint(new GradientPaint(cx, pad, cTop, cx, pad + innerH, cBot));
                g2.fillRect(cx + 1, pad, cellW - 2, innerH);
                // Silver busbar trace
                g2.setColor(new Color(195, 180, 155, 95));
                g2.drawLine(cx + cellW / 2, pad + 2, cx + cellW / 2, pad + innerH - 2);
            }

            // Glass highlight
            g2.setColor(new Color(255, 255, 255, 35));
            g2.fillRoundRect(2, 2, w - 4, h / 3, 6, 6);
            g2.setColor(new Color(70, 65, 60));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.dispose();
        }
    }

    private static final class LcdScreenPanel extends JPanel {
        private final CalculatorEngine engine;

        LcdScreenPanel(CalculatorEngine engine) {
            this.engine = engine;
            setPreferredSize(new Dimension(390, 108));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            CalculatorEngine.Snapshot snap = engine.getSnapshot();
            int w = getWidth();
            int h = getHeight();

            // Outer recessed LCD bezel
            g2.setColor(new Color(32, 35, 38));
            g2.fillRoundRect(0, 0, w, h, 12, 12);

            Color lcdTop;
            Color lcdBot;
            Color inkBase;
            switch (snap.eraTheme()) {
                case ERA_70S -> {
                    lcdTop = new Color(36, 10, 12);
                    lcdBot = new Color(22, 5, 7);
                    inkBase = new Color(255, 58, 48);
                }
                case ERA_90S -> {
                    lcdTop = new Color(168, 192, 188);
                    lcdBot = new Color(142, 168, 164);
                    inkBase = new Color(20, 38, 48);
                }
                default -> {
                    lcdTop = new Color(166, 182, 142);
                    lcdBot = new Color(144, 162, 118);
                    inkBase = new Color(24, 32, 18);
                }
            }

            g2.setPaint(new GradientPaint(0, 8, lcdTop, 0, h - 8, lcdBot));
            g2.fillRoundRect(8, 8, w - 16, h - 16, 8, 8);

            // Inner glass shadow
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(new Color(0, 0, 0, 55));
            g2.drawRoundRect(9, 9, w - 18, h - 18, 7, 7);

            // Compute LCD contrast based on solar lux (fades below 35%)
            int alpha = snap.lowPower() ? 22 : (snap.solarLevel() < 35
                    ? Math.max(45, (int) (255 * (snap.solarLevel() / 35.0)))
                    : 245);
            Color ink = new Color(inkBase.getRed(), inkBase.getGreen(), inkBase.getBlue(), alpha);

            // Top status annunciators
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
            g2.setColor(ink);
            StringBuilder status = new StringBuilder();
            status.append(snap.angleMode().name());
            if (snap.secondActive()) status.append("   2nd");
            if (snap.memoryActive()) status.append("   M");
            if (snap.sciNotation()) status.append("   SCI");
            if (snap.error()) status.append("   ERR");
            g2.drawString(status.toString(), 18, 25);

            String luxLabel = "SOLAR " + snap.solarLevel() + "%";
            int luxW = g2.getFontMetrics().stringWidth(luxLabel);
            g2.drawString(luxLabel, w - 18 - luxW, 25);

            // Expression history line
            g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            String expr = snap.expression();
            if (expr.length() > 38) {
                expr = "..." + expr.substring(expr.length() - 35);
            }
            int exprW = g2.getFontMetrics().stringWidth(expr);
            g2.drawString(expr, w - 18 - exprW, 47);

            // Faint ghost segments in background
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 34));
            g2.setColor(new Color(inkBase.getRed(), inkBase.getGreen(), inkBase.getBlue(),
                    snap.eraTheme() == CalculatorEngine.EraTheme.ERA_70S ? 26 : 18));
            String ghost = "888888888888";
            int ghostW = g2.getFontMetrics().stringWidth(ghost);
            g2.drawString(ghost, w - 18 - ghostW, 87);

            // Main LCD digits
            g2.setColor(ink);
            String mainText = snap.display();
            if (mainText.length() > 16) {
                g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
            }
            int mainW = g2.getFontMetrics().stringWidth(mainText);
            g2.drawString(mainText, w - 18 - mainW, 87);

            g2.dispose();
        }
    }
}
