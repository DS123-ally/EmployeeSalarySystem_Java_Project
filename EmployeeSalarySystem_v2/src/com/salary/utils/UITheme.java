package com.salary.utils;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * UITheme v2 — Premium modern design system for the Salary Manager Pro app.
 */
public class UITheme {

    // ── Palette ───────────────────────────────────────────────────────────────
    public static final Color PRIMARY        = new Color(67, 97, 238);
    public static final Color PRIMARY_DARK   = new Color(58, 12, 163);
    public static final Color PRIMARY_LIGHT  = new Color(235, 238, 255);
    public static final Color PRIMARY_HOVER  = new Color(55, 80, 220);
    public static final Color SECONDARY      = new Color(76, 201, 240);
    public static final Color ACCENT_GREEN   = new Color(6, 214, 160);
    public static final Color ACCENT_ORANGE  = new Color(255, 159, 28);
    public static final Color ACCENT_PINK    = new Color(247, 37, 133);
    public static final Color DANGER         = new Color(239, 68, 68);
    public static final Color SUCCESS        = new Color(16, 185, 129);
    public static final Color WARNING        = new Color(245, 158, 11);
    public static final Color INFO           = new Color(59, 130, 246);

    // Neutrals
    public static final Color DARK           = new Color(15, 23, 42);
    public static final Color DARK_2         = new Color(30, 41, 59);
    public static final Color DARK_3         = new Color(51, 65, 85);
    public static final Color SURFACE        = new Color(248, 250, 252);
    public static final Color SURFACE_2      = new Color(241, 245, 249);
    public static final Color CARD           = Color.WHITE;
    public static final Color BORDER         = new Color(226, 232, 240);
    public static final Color BORDER_FOCUS   = PRIMARY;
    public static final Color TEXT_PRIMARY   = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    public static final Color TEXT_MUTED     = new Color(148, 163, 184);
    public static final Color TEXT_WHITE     = Color.WHITE;

    // Sidebar
    public static final Color SIDEBAR_BG     = new Color(15, 23, 42);
    public static final Color SIDEBAR_HOVER  = new Color(30, 41, 59);
    public static final Color SIDEBAR_ACTIVE_BG = new Color(67, 97, 238);
    public static final Color SIDEBAR_TEXT   = new Color(148, 163, 184);
    public static final Color SIDEBAR_TEXT_ACTIVE = Color.WHITE;

    // ── Typography ────────────────────────────────────────────────────────────
    public static final Font FONT_DISPLAY    = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_H1         = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_H2         = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_H3         = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_MED   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_MED  = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_LABEL      = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_MONO       = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_BUTTON     = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_NAV        = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_STAT       = new Font("Segoe UI", Font.BOLD, 30);

    // ── Rounded button ────────────────────────────────────────────────────────
    public static JButton createButton(String text, Color bg, Color fg, Color hover) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed() ? bg.darker() : hovered ? hover : bg;
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        return btn;
    }

    public static JButton primaryButton(String text) {
        return createButton(text, PRIMARY, Color.WHITE, PRIMARY_HOVER);
    }

    public static JButton dangerButton(String text) {
        return createButton(text, DANGER, Color.WHITE, DANGER.darker());
    }

    public static JButton successButton(String text) {
        return createButton(text, SUCCESS, Color.WHITE, SUCCESS.darker());
    }

    public static JButton secondaryButton(String text) {
        return createButton(text, SURFACE_2, TEXT_PRIMARY, new Color(203,213,225));
    }

    public static JButton outlineButton(String text) {
        JButton btn = createButton(text, Color.WHITE, PRIMARY, PRIMARY_LIGHT);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY, 1, true),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        return btn;
    }

    public static JButton warningButton(String text) {
        return createButton(text, WARNING, Color.WHITE, WARNING.darker());
    }

    // ── Text fields ───────────────────────────────────────────────────────────
    public static JTextField createTextField(int cols) {
        JTextField tf = new JTextField(cols) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setFont(FONT_BODY);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBackground(Color.WHITE);
        tf.setOpaque(false);
        tf.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 1, 8),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        tf.setPreferredSize(new Dimension(200, 38));

        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(PRIMARY, 2, 8),
                        BorderFactory.createEmptyBorder(7, 11, 7, 11)));
            }
            public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(BORDER, 1, 8),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            }
        });
        return tf;
    }

    public static JPasswordField createPasswordField(int cols) {
        JPasswordField pf = new JPasswordField(cols) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pf.setFont(FONT_BODY);
        pf.setForeground(TEXT_PRIMARY);
        pf.setBackground(Color.WHITE);
        pf.setOpaque(false);
        pf.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 1, 8),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        pf.setPreferredSize(new Dimension(200, 38));

        pf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                pf.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(PRIMARY, 2, 8),
                        BorderFactory.createEmptyBorder(7, 11, 7, 11)));
            }
            public void focusLost(FocusEvent e) {
                pf.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(BORDER, 1, 8),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            }
        });
        return pf;
    }

    public static JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(FONT_BODY);
        cb.setBackground(Color.WHITE);
        cb.setForeground(TEXT_PRIMARY);
        cb.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 1, 8),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        cb.setPreferredSize(new Dimension(200, 38));
        return cb;
    }

    // ── Table ─────────────────────────────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(PRIMARY);
        table.setRowHeight(40);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        // Header styling
        table.getTableHeader().setFont(FONT_SMALL_MED);
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(TEXT_SECONDARY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
        table.getTableHeader().setReorderingAllowed(false);
    }

    // ── Stat card ─────────────────────────────────────────────────────────────
    public static JPanel createStatCard(String value, String label, String icon, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                // Accent bar top
                g2.setColor(accent);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), 4, 4, 4));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 1, 16),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        // Icon circle
        JPanel iconCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25);
                g2.setColor(bg);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(48, 48));
        iconCircle.setLayout(new GridBagLayout());
        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        iconCircle.add(iconLbl);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setOpaque(false);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(FONT_STAT);
        valLbl.setForeground(accent);

        JLabel lblLbl = new JLabel(label);
        lblLbl.setFont(FONT_SMALL);
        lblLbl.setForeground(TEXT_SECONDARY);

        textPanel.add(valLbl);
        textPanel.add(lblLbl);

        card.add(iconCircle, BorderLayout.EAST);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    // ── Section header ────────────────────────────────────────────────────────
    public static JPanel sectionHeader(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        JLabel t = new JLabel(title);
        t.setFont(FONT_H2);
        t.setForeground(TEXT_PRIMARY);
        p.add(t, BorderLayout.NORTH);
        if (subtitle != null) {
            JLabel s = new JLabel(subtitle);
            s.setFont(FONT_SMALL);
            s.setForeground(TEXT_SECONDARY);
            p.add(s, BorderLayout.CENTER);
        }
        return p;
    }

    public static JLabel formLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    // ── Card panel ────────────────────────────────────────────────────────────
    public static JPanel createCard() {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 1, 16),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)));
        return card;
    }

    // ── Rounded border helper ─────────────────────────────────────────────────
    public static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int thickness;
        private final int radius;

        public RoundedBorder(Color color, int thickness, int radius) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
        }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, radius, radius));
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(thickness, thickness, thickness, thickness); }
    }

    // ── Badge label ───────────────────────────────────────────────────────────
    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(FONT_SMALL_MED);
        lbl.setForeground(fg);
        lbl.setOpaque(false);
        lbl.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return lbl;
    }

    // ── Scrollpane ────────────────────────────────────────────────────────────
    public static JScrollPane createScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setBackground(Color.WHITE);
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        return sp;
    }

    static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = new Color(203, 213, 225);
            trackColor = Color.WHITE;
        }
        @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
        @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
        private JButton zeroButton() {
            JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
        }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
            g2.dispose();
        }
    }

    // ── Look and feel ─────────────────────────────────────────────────────────
    public static void applyLookAndFeel() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont",  FONT_BUTTON);
        UIManager.put("Panel.background", SURFACE);
        UIManager.put("Table.alternateRowColor", new Color(248, 250, 252));
    }
}
