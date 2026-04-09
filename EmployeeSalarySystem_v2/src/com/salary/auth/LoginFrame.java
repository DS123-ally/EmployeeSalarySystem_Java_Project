package com.salary.auth;

import com.salary.dashboard.DashboardFrame;
import com.salary.db.DBConnection;
import com.salary.utils.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;

/**
 * LoginFrame v2 — Premium split-panel login screen.
 * Left: animated branding panel. Right: clean login form.
 */
public class LoginFrame extends JFrame {

    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private JLabel         lblError;
    private JButton        btnLogin;

    public LoginFrame() {
        UITheme.applyLookAndFeel();
        buildUI();
        setTitle("Salary Manager Pro — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 580);
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        setContentPane(root);

        root.add(buildLeftPanel());
        root.add(buildRightPanel());
    }

    // ── Left branding panel ───────────────────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Deep blue background
                g2.setColor(new Color(15, 23, 42));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Decorative circles
                g2.setColor(new Color(67, 97, 238, 40));
                g2.fillOval(-60, -60, 320, 320);
                g2.setColor(new Color(67, 97, 238, 25));
                g2.fillOval(getWidth() - 200, getHeight() - 200, 380, 380);
                g2.setColor(new Color(76, 201, 240, 20));
                g2.fillOval(80, getHeight() - 120, 200, 200);
                g2.dispose();
            }
        };

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(8, 30, 8, 30);

        // Logo circle
        JPanel logoCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(67, 97, 238));
                g2.fillOval(0, 0, 80, 80);
                g2.setColor(new Color(76, 201, 240));
                g2.fillOval(10, 10, 60, 60);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
                FontMetrics fm = g2.getFontMetrics();
                String ico = "\uD83D\uDCBC";
                g2.drawString(ico, 40 - fm.stringWidth(ico)/2, 50);
                g2.dispose();
            }
        };
        logoCircle.setOpaque(false);
        logoCircle.setPreferredSize(new Dimension(80, 80));

        JLabel appName = new JLabel("Salary Manager Pro");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 24));
        appName.setForeground(Color.WHITE);

        JLabel tagline = new JLabel("Employee Salary Management System");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagline.setForeground(new Color(148, 163, 184));

        // Feature pills
        JPanel features = new JPanel();
        features.setOpaque(false);
        features.setLayout(new BoxLayout(features, BoxLayout.Y_AXIS));
        features.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        String[][] feats = {
            {"\u2714", "Secure admin authentication"},
            {"\u2714", "Real-time salary calculations"},
            {"\u2714", "AI-powered salary prediction"},
            {"\u2714", "Complete employee management"},
        };

        for (String[] f : feats) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            row.setOpaque(false);
            JLabel check = new JLabel(f[0]);
            check.setFont(new Font("Segoe UI", Font.BOLD, 13));
            check.setForeground(new Color(6, 214, 160));
            JLabel text = new JLabel(f[1]);
            text.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            text.setForeground(new Color(203, 213, 225));
            row.add(check); row.add(text);
            features.add(row);
        }

        // Version badge
        JLabel version = new JLabel("v2.0  \u2022  JavaSE 21  \u2022  MySQL 8");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        version.setForeground(new Color(71, 85, 105));

        panel.add(logoCircle, gbc);
        panel.add(appName, gbc);
        gbc.insets = new Insets(2, 30, 8, 30);
        panel.add(tagline, gbc);
        gbc.insets = new Insets(16, 30, 8, 30);
        panel.add(features, gbc);
        gbc.insets = new Insets(30, 30, 0, 30);
        panel.add(version, gbc);

        return panel;
    }

    // ── Right form panel ──────────────────────────────────────────────────────
    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(248, 250, 252));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                new UITheme.RoundedBorder(new Color(226, 232, 240), 1, 20),
                BorderFactory.createEmptyBorder(36, 36, 36, 36)));
        form.setPreferredSize(new Dimension(360, 440));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.gridx = 0;

        // Welcome text
        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcome.setForeground(UITheme.TEXT_PRIMARY);
        c.gridy = 0; c.insets = new Insets(0, 0, 4, 0);
        form.add(welcome, c);

        JLabel sub = new JLabel("Sign in to your admin account");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        c.gridy = 1; c.insets = new Insets(0, 0, 28, 0);
        form.add(sub, c);

        // Divider
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(241, 245, 249));
        c.gridy = 2; c.insets = new Insets(0, 0, 24, 0);
        form.add(sep, c);

        // Username
        c.gridy = 3; c.insets = new Insets(0, 0, 6, 0);
        form.add(UITheme.formLabel("Username"), c);
        txtUsername = UITheme.createTextField(20);
        txtUsername.setText("admin");
        c.gridy = 4; c.insets = new Insets(0, 0, 16, 0);
        form.add(txtUsername, c);

        // Password
        c.gridy = 5; c.insets = new Insets(0, 0, 6, 0);
        form.add(UITheme.formLabel("Password"), c);
        txtPassword = UITheme.createPasswordField(20);
        txtPassword.setText("admin123");
        c.gridy = 6; c.insets = new Insets(0, 0, 8, 0);
        form.add(txtPassword, c);

        // Error label
        lblError = new JLabel(" ");
        lblError.setFont(UITheme.FONT_SMALL);
        lblError.setForeground(UITheme.DANGER);
        c.gridy = 7; c.insets = new Insets(0, 0, 12, 0);
        form.add(lblError, c);

        // Login button
        btnLogin = UITheme.primaryButton("Sign In  \u2192");
        btnLogin.setPreferredSize(new Dimension(300, 44));
        c.gridy = 8; c.insets = new Insets(0, 0, 20, 0);
        form.add(btnLogin, c);

        // Signup link
        JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linkRow.setOpaque(false);
        JLabel txt = new JLabel("New admin?");
        txt.setFont(UITheme.FONT_SMALL);
        txt.setForeground(UITheme.TEXT_SECONDARY);
        JButton signupLink = new JButton("Create account");
        signupLink.setFont(UITheme.FONT_SMALL_MED);
        signupLink.setForeground(UITheme.PRIMARY);
        signupLink.setBorderPainted(false);
        signupLink.setContentAreaFilled(false);
        signupLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        signupLink.addActionListener(e -> { dispose(); new SignupFrame(); });
        linkRow.add(txt); linkRow.add(signupLink);
        c.gridy = 9; c.insets = new Insets(0, 0, 0, 0);
        form.add(linkRow, c);

        panel.add(form);

        // Events
        btnLogin.addActionListener(e -> performLogin());
        KeyAdapter enter = new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) performLogin(); }
        };
        txtUsername.addKeyListener(enter);
        txtPassword.addKeyListener(enter);

        return panel;
    }

    private void performLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("\u26A0  Username and password are required.");
            return;
        }
        btnLogin.setText("Signing in...");
        btnLogin.setEnabled(false);

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            protected String doInBackground() {
                try {
                    Connection conn = DBConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement(
                        "SELECT full_name FROM admins WHERE username=? AND password=?");
                    ps.setString(1, user); ps.setString(2, pass);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) return rs.getString("full_name");
                } catch (SQLException ex) { return "ERROR:" + ex.getMessage(); }
                return null;
            }
            protected void done() {
                try {
                    String name = get();
                    if (name != null && !name.startsWith("ERROR:")) {
                        dispose(); new DashboardFrame(name);
                    } else if (name != null && name.startsWith("ERROR:")) {
                        lblError.setText("\u2717  DB Error: " + name.substring(6));
                    } else {
                        lblError.setText("\u2717  Invalid username or password.");
                        txtPassword.setText("");
                    }
                } catch (Exception ex) { lblError.setText("\u2717  Error occurred."); }
                btnLogin.setText("Sign In  \u2192");
                btnLogin.setEnabled(true);
            }
        };
        worker.execute();
    }
}
