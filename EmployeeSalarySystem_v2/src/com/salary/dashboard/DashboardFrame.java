package com.salary.dashboard;

import com.salary.auth.LoginFrame;
import com.salary.db.DBConnection;
import com.salary.employee.EmployeeManagementFrame;
import com.salary.prediction.SalaryPredictionFrame;
import com.salary.salary.SalaryManagementFrame;
import com.salary.utils.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * DashboardFrame v2 — modern sidebar dashboard with gradient stat cards.
 */
public class DashboardFrame extends JFrame {

    private final String adminName;
    private JPanel contentArea;

    public DashboardFrame(String adminName) {
        this.adminName = adminName;
        buildUI();
        setTitle("Salary Manager Pro — Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1200, 720));
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.SURFACE);
        setContentPane(root);

        root.add(buildTopBar(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.add(buildSidebar(), BorderLayout.WEST);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UITheme.SURFACE);
        contentArea.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        body.add(contentArea, BorderLayout.CENTER);

        root.add(body, BorderLayout.CENTER);
        showHome();
    }

    // ── Top bar ───────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(0, 24, 0, 24)));
        bar.setPreferredSize(new Dimension(0, 60));

        JLabel brand = new JLabel("  Salary Manager Pro");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brand.setForeground(UITheme.PRIMARY);
        brand.setIcon(new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.PRIMARY);
                g2.fillRoundRect(x, y, 32, 32, 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                g2.drawString("\uD83D\uDCBC", x + 8, y + 22);
                g2.dispose();
            }
            public int getIconWidth() { return 32; }
            public int getIconHeight() { return 32; }
        });
        bar.add(brand, BorderLayout.WEST);

        // Right: date + user pill
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);

        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));
        JLabel dateLbl = new JLabel(date);
        dateLbl.setFont(UITheme.FONT_SMALL);
        dateLbl.setForeground(UITheme.TEXT_SECONDARY);

        // Admin pill
        JPanel pill = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.PRIMARY_LIGHT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.dispose();
            }
        };
        pill.setOpaque(false);

        JPanel avatar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.PRIMARY);
                g2.fillOval(0, 0, 28, 28);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String initials = adminName.length() >= 2 ? adminName.substring(0, 2).toUpperCase() : "AD";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, 14 - fm.stringWidth(initials)/2, 19);
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(28, 28));

        JLabel nameLabel = new JLabel(adminName + "  \u25BE");
        nameLabel.setFont(UITheme.FONT_BODY_MED);
        nameLabel.setForeground(UITheme.PRIMARY);

        pill.add(avatar); pill.add(nameLabel);

        right.add(dateLbl); right.add(pill);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.SIDEBAR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // subtle accent at bottom
                g2.setColor(new Color(67, 97, 238, 30));
                g2.fillRect(0, getHeight()-200, getWidth(), 200);
                g2.dispose();
            }
        };
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Admin info
        JPanel adminBox = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255, 255, 255, 8));
                g2.fillRoundRect(12, 0, getWidth()-24, getHeight(), 12, 12);
                g2.dispose();
            }
        };
        adminBox.setOpaque(false);
        adminBox.setMaximumSize(new Dimension(230, 76));
        adminBox.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel av2 = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.PRIMARY);
                g2.fillOval(0, 0, 40, 40);
                g2.setColor(UITheme.SECONDARY);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(1, 1, 38, 38);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                String ini = adminName.length() >= 2 ? adminName.substring(0,2).toUpperCase() : "AD";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(ini, 20 - fm.stringWidth(ini)/2, 27);
                g2.dispose();
            }
        };
        av2.setOpaque(false);
        av2.setPreferredSize(new Dimension(40, 40));

        JPanel namePan = new JPanel(new GridLayout(2,1,0,2));
        namePan.setOpaque(false);
        JLabel nm = new JLabel(adminName);
        nm.setFont(UITheme.FONT_BODY_MED);
        nm.setForeground(Color.WHITE);
        JLabel rl = new JLabel("Administrator");
        rl.setFont(UITheme.FONT_SMALL);
        rl.setForeground(UITheme.SIDEBAR_TEXT);
        namePan.add(nm); namePan.add(rl);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx=0; g.gridy=0; g.insets=new Insets(0,0,0,12);
        adminBox.add(av2, g);
        g.gridx=1; g.weightx=1; g.fill=GridBagConstraints.HORIZONTAL;
        adminBox.add(namePan, g);

        sidebar.add(adminBox);
        sidebar.add(Box.createVerticalStrut(20));

        // Nav section label
        sidebar.add(navSectionLabel("MAIN MENU"));

        // Nav items
        String[][] navs = {
            {"\uD83C\uDFE0", "Dashboard",          "home"},
            {"\uD83D\uDC64", "Employees",           "employees"},
            {"\uD83D\uDCB0", "Salary",              "salary"},
            {"\uD83E\uDD16", "Salary Prediction",   "prediction"},
        };
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < navs.length; i++) {
            JToggleButton btn = buildNavBtn(navs[i][0], navs[i][1], navs[i][2]);
            if (i == 0) btn.setSelected(true);
            group.add(btn);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(2));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(navSectionLabel("ACCOUNT"));

        JButton logout = new JButton() {
            @Override protected void paintComponent(Graphics g2d) {
                Graphics2D g2 = (Graphics2D) g2d.create();
                g2.setColor(getModel().isRollover() ? new Color(239,68,68,20) : new Color(0,0,0,0));
                g2.fillRoundRect(12, 0, getWidth()-24, getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g2d);
            }
        };
        logout.setText("\uD83D\uDEAA  Logout");
        logout.setFont(UITheme.FONT_NAV);
        logout.setForeground(new Color(248, 113, 113));
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setBorderPainted(false);
        logout.setContentAreaFilled(false);
        logout.setFocusPainted(false);
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.setMaximumSize(new Dimension(230, 44));
        logout.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 16));
        logout.addActionListener(e -> doLogout());
        sidebar.add(logout);

        return sidebar;
    }

    private JLabel navSectionLabel(String text) {
        JLabel lbl = new JLabel("  " + text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lbl.setForeground(new Color(71, 85, 105));
        lbl.setMaximumSize(new Dimension(230, 28));
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 20, 4, 16));
        return lbl;
    }

    private JToggleButton buildNavBtn(String icon, String label, String key) {
        JToggleButton btn = new JToggleButton(icon + "  " + label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(new Color(67, 97, 238, 180));
                    g2.fillRoundRect(12, 2, getWidth()-24, getHeight()-4, 10, 10);
                    // Active indicator bar
                    g2.setColor(UITheme.SECONDARY);
                    g2.fillRoundRect(getWidth()-14, (getHeight()-24)/2, 4, 24, 4, 4);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 12));
                    g2.fillRoundRect(12, 2, getWidth()-24, getHeight()-4, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_NAV);
        btn.setForeground(UITheme.SIDEBAR_TEXT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(230, 44));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 16));

        btn.addItemListener(e -> {
            if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
                btn.setForeground(Color.WHITE);
                navigate(key);
            } else {
                btn.setForeground(UITheme.SIDEBAR_TEXT);
            }
        });
        return btn;
    }

    // ── Navigation ────────────────────────────────────────────────────────────
    private void navigate(String key) {
        switch (key) {
            case "home":       showHome();                           break;
            case "employees":  { dispose(); new EmployeeManagementFrame(adminName); } break;
            case "salary":     { dispose(); new SalaryManagementFrame(adminName); }  break;
            case "prediction": { dispose(); new SalaryPredictionFrame(adminName); }  break;
        }
    }

    private void doLogout() {
        int c = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) { dispose(); new LoginFrame(); }
    }

    // ── Home content ──────────────────────────────────────────────────────────
    private void showHome() {
        contentArea.removeAll();
        JPanel page = new JPanel(new BorderLayout(0, 24));
        page.setOpaque(false);

        // Header row
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        page.add(hdr, BorderLayout.NORTH);

        JPanel titleBlock = new JPanel(new GridLayout(2,1,0,3));
        titleBlock.setOpaque(false);
        JLabel title = new JLabel("Good morning, " + adminName.split(" ")[0] + "! \uD83D\uDC4B");
        title.setFont(UITheme.FONT_H1);
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Here is your payroll overview for today.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        titleBlock.add(title); titleBlock.add(sub);
        hdr.add(titleBlock, BorderLayout.WEST);

        // Stats
        int[] counts = fetchStats();
        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(UITheme.createStatCard(String.valueOf(counts[0]), "Total Employees",  "\uD83D\uDC65", UITheme.PRIMARY));
        stats.add(UITheme.createStatCard(String.valueOf(counts[1]), "Active Employees",  "\u2714",       UITheme.SUCCESS));
        stats.add(UITheme.createStatCard(String.valueOf(counts[2]), "Salary Records",    "\uD83D\uDCCB", UITheme.WARNING));
        stats.add(UITheme.createStatCard("\u20B9" + counts[3]+"K", "Avg Net Salary",    "\uD83D\uDCB8", UITheme.ACCENT_PINK));

        // Bottom grid
        JPanel bottom = new JPanel(new GridLayout(1, 2, 20, 0));
        bottom.setOpaque(false);
        bottom.add(buildRecentTable());
        bottom.add(buildActionsCard());

        JPanel mid = new JPanel(new BorderLayout(0, 20));
        mid.setOpaque(false);
        mid.add(stats, BorderLayout.NORTH);
        mid.add(bottom, BorderLayout.CENTER);

        page.add(mid, BorderLayout.CENTER);
        contentArea.add(page, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private JPanel buildRecentTable() {
        JPanel card = UITheme.createCard();
        card.setLayout(new BorderLayout(0, 12));

        JPanel cardHdr = new JPanel(new BorderLayout());
        cardHdr.setOpaque(false);
        JLabel t = new JLabel("\uD83D\uDC65  Recent Employees");
        t.setFont(UITheme.FONT_H3);
        t.setForeground(UITheme.TEXT_PRIMARY);
        cardHdr.add(t, BorderLayout.WEST);

        JLabel viewAll = new JLabel("View all \u2192");
        viewAll.setFont(UITheme.FONT_SMALL);
        viewAll.setForeground(UITheme.PRIMARY);
        viewAll.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cardHdr.add(viewAll, BorderLayout.EAST);
        card.add(cardHdr, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Department", "Role", "Status"};
        Object[][] data = fetchRecentEmployees();
        JTable table = new JTable(data, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (col == 4) {
                    if (c instanceof JLabel) {
                        JLabel lbl = (JLabel) c;
                        lbl.setOpaque(true);
                        lbl.setBackground(new Color(6,214,160,30));
                        lbl.setForeground(UITheme.SUCCESS);
                        lbl.setFont(UITheme.FONT_SMALL_MED);
                        lbl.setHorizontalAlignment(SwingConstants.CENTER);
                    }
                }
                if (!isRowSelected(row)) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248,250,252));
                return c;
            }
        };
        UITheme.styleTable(table);
        card.add(UITheme.createScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildActionsCard() {
        JPanel card = UITheme.createCard();
        card.setLayout(new BorderLayout(0, 16));

        JLabel t = new JLabel("\u26A1  Quick Actions");
        t.setFont(UITheme.FONT_H3);
        t.setForeground(UITheme.TEXT_PRIMARY);
        card.add(t, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 1, 0, 12));
        grid.setOpaque(false);

        JButton b1 = buildActionBtn("\uD83D\uDC64  Manage Employees", "Add, edit or remove employee records", UITheme.PRIMARY);
        JButton b2 = buildActionBtn("\uD83D\uDCB0  Manage Salaries", "Process and update salary records",       UITheme.SUCCESS);
        JButton b3 = buildActionBtn("\uD83E\uDD16  Predict Salary", "AI-powered salary prediction engine",    UITheme.ACCENT_ORANGE);

        b1.addActionListener(e -> { dispose(); new EmployeeManagementFrame(adminName); });
        b2.addActionListener(e -> { dispose(); new SalaryManagementFrame(adminName); });
        b3.addActionListener(e -> { dispose(); new SalaryPredictionFrame(adminName); });

        grid.add(b1); grid.add(b2); grid.add(b3);
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JButton buildActionBtn(String title, String desc, Color accent) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover()
                        ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 18)
                        : new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 10);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 60));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setLayout(new BorderLayout(12, 0));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        JLabel tl = new JLabel(title);
        tl.setFont(UITheme.FONT_BODY_MED);
        tl.setForeground(UITheme.TEXT_PRIMARY);
        JLabel dl = new JLabel(desc);
        dl.setFont(UITheme.FONT_SMALL);
        dl.setForeground(UITheme.TEXT_SECONDARY);
        text.add(tl); text.add(dl);

        JLabel arrow = new JLabel("\u2192");
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 16));
        arrow.setForeground(accent);

        btn.add(text, BorderLayout.CENTER);
        btn.add(arrow, BorderLayout.EAST);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        return btn;
    }

    // ── DB ────────────────────────────────────────────────────────────────────
    private int[] fetchStats() {
        int[] c = {0, 0, 0, 0};
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs;
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM employees"); if(rs.next()) c[0]=rs.getInt(1);
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM employees WHERE status='Active'"); if(rs.next()) c[1]=rs.getInt(1);
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM salaries"); if(rs.next()) c[2]=rs.getInt(1);
            rs = conn.createStatement().executeQuery("SELECT COALESCE(ROUND(AVG(net_salary)/1000),0) FROM salaries"); if(rs.next()) c[3]=rs.getInt(1);
            rs.close();
        } catch (Exception e) { e.printStackTrace(); }
        return c;
    }

    private Object[][] fetchRecentEmployees() {
        Object[][] data = new Object[5][5];
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT e.emp_id, CONCAT(e.first_name,' ',e.last_name), d.dept_name, e.job_role, e.status " +
                "FROM employees e LEFT JOIN departments d ON e.dept_id=d.id ORDER BY e.created_at DESC LIMIT 5");
            int i = 0;
            while (rs.next() && i < 5) {
                for (int j = 1; j <= 5; j++) data[i][j-1] = rs.getString(j);
                i++;
            }
            rs.close();
        } catch (Exception e) { e.printStackTrace(); }
        return data;
    }
}
