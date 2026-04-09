package com.salary.prediction;

import com.salary.dashboard.DashboardFrame;
import com.salary.db.DBConnection;
import com.salary.utils.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * SalaryPredictionFrame v2 — Modern prediction UI with live breakdown.
 */
public class SalaryPredictionFrame extends JFrame {

    private final String adminName;
    private JComboBox<String> cbRole, cbDept;
    private JSlider           sliderExp;
    private JLabel            lblExp, lblPredicted, lblBase, lblExpMul, lblDeptMul;
    private JTable            histTable;
    private DefaultTableModel histModel;

    private static final NumberFormat INR = NumberFormat.getCurrencyInstance(new Locale("en","IN"));

    private static final Object[][] ROLES = {
        {"Junior Software Engineer",35000},{"Software Engineer",55000},{"Senior Software Engineer",80000},
        {"Tech Lead",110000},{"Engineering Manager",145000},{"Principal Engineer",175000},
        {"HR Executive",30000},{"HR Manager",60000},{"Finance Analyst",45000},
        {"Senior Finance Analyst",70000},{"Finance Manager",95000},{"Marketing Executive",35000},
        {"Marketing Manager",65000},{"Sales Executive",32000},{"Sales Manager",70000},
        {"Operations Manager",65000},{"Data Scientist",100000},{"Product Manager",120000},
        {"UI/UX Designer",50000},{"Research Scientist",90000},
    };

    private static final Object[][] DEPTS = {
        {"Information Technology",1.15},{"Research & Development",1.12},{"Finance & Accounts",1.08},
        {"Operations",1.05},{"Sales",1.06},{"Marketing",1.04},{"Human Resources",1.00},
    };

    public SalaryPredictionFrame(String adminName) {
        this.adminName = adminName;
        buildUI();
        setTitle("Salary Prediction");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1200, 720));
        setVisible(true);
        loadHistory();
        predict();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.SURFACE);
        setContentPane(root);
        root.add(buildTopBar(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.add(buildSidebar(), BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(0,24));
        content.setBackground(UITheme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        // Page header
        JPanel hdr = new JPanel(new GridLayout(2,1,0,3)); hdr.setOpaque(false);
        JLabel t = new JLabel("\uD83E\uDD16  Salary Prediction Engine");
        t.setFont(UITheme.FONT_H1); t.setForeground(UITheme.TEXT_PRIMARY);
        JLabel s = new JLabel("Predict salary using role, department and experience data");
        s.setFont(UITheme.FONT_BODY); s.setForeground(UITheme.TEXT_SECONDARY);
        hdr.add(t); hdr.add(s);
        content.add(hdr, BorderLayout.NORTH);

        // Main area
        JPanel main = new JPanel(new GridLayout(1,2,24,0)); main.setOpaque(false);
        main.add(buildPredictorCard());
        main.add(buildResultsCard());
        content.add(main, BorderLayout.CENTER);

        body.add(content, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0,0,1,0,UITheme.BORDER),
                BorderFactory.createEmptyBorder(0,24,0,24)));
        bar.setPreferredSize(new Dimension(0,60));
        JLabel brand = new JLabel("\uD83D\uDCBC  Salary Manager Pro");
        brand.setFont(new Font("Segoe UI",Font.BOLD,18)); brand.setForeground(UITheme.PRIMARY);
        bar.add(brand, BorderLayout.WEST);
        JButton back = UITheme.secondaryButton("\u2190 Dashboard");
        back.addActionListener(e -> { dispose(); new DashboardFrame(adminName); });
        bar.add(back, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildSidebar() {
        JPanel sb = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
                g2.setColor(UITheme.SIDEBAR_BG); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
            }
        };
        sb.setLayout(new BoxLayout(sb,BoxLayout.Y_AXIS));
        sb.setPreferredSize(new Dimension(230,0));
        sb.setBorder(BorderFactory.createEmptyBorder(20,0,20,0));
        JLabel logo = new JLabel("  \uD83D\uDCBC  Salary Manager");
        logo.setFont(new Font("Segoe UI",Font.BOLD,15)); logo.setForeground(Color.WHITE);
        logo.setMaximumSize(new Dimension(230,40)); logo.setBorder(BorderFactory.createEmptyBorder(0,16,16,16));
        sb.add(logo);
        String[][] navs = {{"\uD83C\uDFE0","Dashboard","dash"},{"\uD83D\uDC64","Employees","emp"},{"\uD83D\uDCB0","Salary","sal"},{"\uD83E\uDD16","Prediction","pred"}};
        for (String[] n : navs) {
            boolean active=n[2].equals("pred");
            JButton b=sideNavBtn(n[0],n[1],active);
            b.addActionListener(e -> {
                if(n[2].equals("dash")){ dispose(); new DashboardFrame(adminName); }
                else if(n[2].equals("emp")){ dispose(); new com.salary.employee.EmployeeManagementFrame(adminName); }
                else if(n[2].equals("sal")){ dispose(); new com.salary.salary.SalaryManagementFrame(adminName); }
            });
            sb.add(b); sb.add(Box.createVerticalStrut(2));
        }
        return sb;
    }

    private JButton sideNavBtn(String icon,String label,boolean active){
        JButton btn=new JButton(icon+"  "+label){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(active){g2.setColor(new Color(67,97,238,160));g2.fillRoundRect(12,2,getWidth()-24,getHeight()-4,10,10);}
                else if(getModel().isRollover()){g2.setColor(new Color(255,255,255,12));g2.fillRoundRect(12,2,getWidth()-24,getHeight()-4,10,10);}
                g2.dispose();super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_NAV);btn.setForeground(active?Color.WHITE:UITheme.SIDEBAR_TEXT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(230,44));btn.setBorder(BorderFactory.createEmptyBorder(0,24,0,16));
        return btn;
    }

    private JPanel buildPredictorCard() {
        JPanel card = UITheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel t = new JLabel("Prediction Inputs"); t.setFont(UITheme.FONT_H3); t.setForeground(UITheme.TEXT_PRIMARY);
        t.setAlignmentX(Component.LEFT_ALIGNMENT); card.add(t);
        card.add(Box.createVerticalStrut(16));

        // Info box
        JPanel info = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setColor(new Color(67,97,238,12)); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(new Color(67,97,238,50)); g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.dispose();
            }
        };
        info.setOpaque(false); info.setBorder(BorderFactory.createEmptyBorder(10,14,10,14));
        info.setAlignmentX(Component.LEFT_ALIGNMENT); info.setMaximumSize(new Dimension(Integer.MAX_VALUE,80));
        JLabel infoText = new JLabel("<html><b>Formula:</b> BaseSalary &times; (1 + Experience &times; 5%) &times; DeptMultiplier<br>Experience adds 5% per year &bull; IT dept pays 15% more than base</html>");
        infoText.setFont(UITheme.FONT_SMALL); infoText.setForeground(UITheme.PRIMARY);
        info.add(infoText); card.add(info);
        card.add(Box.createVerticalStrut(20));

        // Job role
        addInputRow(card, "Job Role");
        String[] roleNames = new String[ROLES.length];
        for(int i=0;i<ROLES.length;i++) roleNames[i]=(String)ROLES[i][0];
        cbRole = UITheme.createComboBox(roleNames);
        cbRole.setAlignmentX(Component.LEFT_ALIGNMENT); cbRole.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        cbRole.addActionListener(e->predict()); card.add(cbRole);
        card.add(Box.createVerticalStrut(14));

        // Department
        addInputRow(card, "Department");
        String[] deptNames = new String[DEPTS.length];
        for(int i=0;i<DEPTS.length;i++) deptNames[i]=(String)DEPTS[i][0];
        cbDept = UITheme.createComboBox(deptNames);
        cbDept.setAlignmentX(Component.LEFT_ALIGNMENT); cbDept.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        cbDept.addActionListener(e->predict()); card.add(cbDept);
        card.add(Box.createVerticalStrut(14));

        // Experience slider
        JPanel expRow = new JPanel(new BorderLayout()); expRow.setOpaque(false); expRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        expRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,20));
        JLabel expLbl = new JLabel("Years of Experience");
        expLbl.setFont(UITheme.FONT_LABEL); expLbl.setForeground(UITheme.TEXT_SECONDARY);
        lblExp = new JLabel("3 years");
        lblExp.setFont(UITheme.FONT_BODY_MED); lblExp.setForeground(UITheme.PRIMARY);
        expRow.add(expLbl,BorderLayout.WEST); expRow.add(lblExp,BorderLayout.EAST);
        card.add(expRow); card.add(Box.createVerticalStrut(8));

        sliderExp = new JSlider(0,30,3);
        sliderExp.setOpaque(false); sliderExp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sliderExp.setMaximumSize(new Dimension(Integer.MAX_VALUE,30));
        sliderExp.setMajorTickSpacing(10); sliderExp.setMinorTickSpacing(1);
        sliderExp.setPaintTicks(true);
        sliderExp.addChangeListener(e -> { lblExp.setText(sliderExp.getValue()+" years"); predict(); });
        card.add(sliderExp);
        card.add(Box.createVerticalStrut(24));

        JButton btnPredict = UITheme.primaryButton("\uD83D\uDD2E  Predict Salary");
        btnPredict.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnPredict.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        btnPredict.addActionListener(e->predict());
        card.add(btnPredict);

        return card;
    }

    private void addInputRow(JPanel card, String label) {
        JLabel lbl = new JLabel(label); lbl.setFont(UITheme.FONT_LABEL); lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT); card.add(lbl); card.add(Box.createVerticalStrut(4));
    }

    private JPanel buildResultsCard() {
        JPanel outer = new JPanel(new BorderLayout(0,16)); outer.setOpaque(false);

        // Result display
        JPanel result = new JPanel(new BorderLayout(0,8)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(6,214,160,15)); g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.setColor(new Color(6,214,160,60)); g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);
                g2.dispose();
            }
        };
        result.setOpaque(false); result.setBorder(BorderFactory.createEmptyBorder(20,22,20,22));

        JLabel resultTitle = new JLabel("Predicted Monthly Salary");
        resultTitle.setFont(UITheme.FONT_SMALL_MED); resultTitle.setForeground(UITheme.TEXT_SECONDARY);

        lblPredicted = new JLabel("\u20B90");
        lblPredicted.setFont(new Font("Segoe UI",Font.BOLD,36)); lblPredicted.setForeground(UITheme.SUCCESS);

        // Breakdown
        JPanel breakdown = new JPanel(new GridLayout(3,1,0,8)); breakdown.setOpaque(false);
        breakdown.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1,0,0,0,new Color(6,214,160,40)),
                BorderFactory.createEmptyBorder(12,0,0,0)));

        lblBase    = buildBreakdownRow(breakdown, "Base salary",            UITheme.TEXT_SECONDARY);
        lblExpMul  = buildBreakdownRow(breakdown, "Experience multiplier",  UITheme.SUCCESS);
        lblDeptMul = buildBreakdownRow(breakdown, "Department multiplier",  UITheme.INFO);

        result.add(resultTitle, BorderLayout.NORTH);
        result.add(lblPredicted, BorderLayout.CENTER);
        result.add(breakdown, BorderLayout.SOUTH);
        outer.add(result, BorderLayout.NORTH);

        // History table
        JPanel histCard = UITheme.createCard(); histCard.setLayout(new BorderLayout(0,10));
        JLabel histTitle = new JLabel("Prediction History"); histTitle.setFont(UITheme.FONT_H3); histTitle.setForeground(UITheme.TEXT_PRIMARY);
        histCard.add(histTitle, BorderLayout.NORTH);

        String[] cols = {"Role","Exp","Department","Predicted","When"};
        histModel = new DefaultTableModel(cols,0){ public boolean isCellEditable(int r,int c){return false;} };
        histTable = new JTable(histModel);
        UITheme.styleTable(histTable);
        histCard.add(UITheme.createScrollPane(histTable), BorderLayout.CENTER);
        outer.add(histCard, BorderLayout.CENTER);

        return outer;
    }

    private JLabel buildBreakdownRow(JPanel panel, String label, Color valueColor) {
        JPanel row = new JPanel(new BorderLayout()); row.setOpaque(false);
        JLabel lbl = new JLabel(label); lbl.setFont(UITheme.FONT_SMALL); lbl.setForeground(UITheme.TEXT_SECONDARY);
        JLabel val = new JLabel("—"); val.setFont(UITheme.FONT_SMALL_MED); val.setForeground(valueColor);
        row.add(lbl,BorderLayout.WEST); row.add(val,BorderLayout.EAST);
        panel.add(row);
        return val;
    }

    private void predict() {
        int roleIdx = cbRole.getSelectedIndex(); if(roleIdx<0) return;
        int deptIdx = cbDept.getSelectedIndex(); if(deptIdx<0) return;
        int exp = sliderExp.getValue();

        int base = (int)ROLES[roleIdx][1];
        double deptMul = (double)DEPTS[deptIdx][1];
        double expMul  = 1.0 + (exp * 0.05);
        BigDecimal predicted = new BigDecimal(base * expMul * deptMul).setScale(0, RoundingMode.HALF_UP);

        lblPredicted.setText(INR.format(predicted));
        lblBase.setText(INR.format(base));
        lblExpMul.setText(String.format("%.2fx  (%d yrs \u00D7 5%%)", expMul, exp));
        lblDeptMul.setText(String.format("%.2fx  (%s)", deptMul, cbDept.getSelectedItem()));

        savePrediction((String)cbRole.getSelectedItem(), exp, (String)cbDept.getSelectedItem(), predicted);
        loadHistory();
    }

    private void savePrediction(String role,int exp,String dept,BigDecimal pred) {
        try {
            PreparedStatement ps=DBConnection.getConnection().prepareStatement(
                "INSERT INTO salary_predictions(job_role,experience_yrs,dept_name,predicted_salary) VALUES(?,?,?,?)");
            ps.setString(1,role); ps.setInt(2,exp); ps.setString(3,dept); ps.setBigDecimal(4,pred);
            ps.executeUpdate(); ps.close();
        } catch(SQLException ex){ ex.printStackTrace(); }
    }

    private void loadHistory() {
        histModel.setRowCount(0);
        try {
            ResultSet rs=DBConnection.getConnection().createStatement().executeQuery(
                "SELECT job_role,experience_yrs,dept_name,predicted_salary,DATE_FORMAT(predicted_at,'%d %b %H:%i') " +
                "FROM salary_predictions ORDER BY predicted_at DESC LIMIT 15");
            while(rs.next()) histModel.addRow(new Object[]{
                rs.getString(1),rs.getInt(2)+"y",rs.getString(3),
                INR.format(rs.getBigDecimal(4)),rs.getString(5)
            });
            rs.close();
        } catch(SQLException ex){ ex.printStackTrace(); }
    }
}
