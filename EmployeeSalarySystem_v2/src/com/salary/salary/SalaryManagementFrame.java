package com.salary.salary;

import com.salary.dashboard.DashboardFrame;
import com.salary.db.DBConnection;
import com.salary.utils.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * SalaryManagementFrame v2 — Modern salary CRUD with live calculation.
 */
public class SalaryManagementFrame extends JFrame {

    private final String adminName;
    private JTable            salTable;
    private DefaultTableModel tableModel;
    private JPanel            contentArea, listPanel, formPanel;

    private JComboBox<String> cbEmployee, cbPayMonth, cbPayYear, cbStatus;
    private JTextField fBasic, fHRA, fDA, fTA, fMedical, fBonus;
    private JTextField fPF, fTax, fOther, fPayDate, fRemarks;
    private JLabel     lblGross, lblNet;

    private boolean editMode  = false;
    private int     editingId = -1;

    private static final NumberFormat INR = NumberFormat.getCurrencyInstance(new Locale("en","IN"));

    public SalaryManagementFrame(String adminName) {
        this.adminName = adminName;
        buildUI();
        setTitle("Salary Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1200, 720));
        setVisible(true);
        loadSalaries();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.SURFACE);
        setContentPane(root);
        root.add(buildTopBar(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.add(buildSidebar(), BorderLayout.WEST);

        contentArea = new JPanel(new CardLayout());
        contentArea.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        contentArea.setBackground(UITheme.SURFACE);

        listPanel = buildListPanel();
        formPanel = buildFormPanel();
        contentArea.add(listPanel, "list");
        contentArea.add(formPanel, "form");

        body.add(contentArea, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0,0,1,0,UITheme.BORDER),
                BorderFactory.createEmptyBorder(0,24,0,24)));
        bar.setPreferredSize(new Dimension(0, 60));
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
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setPreferredSize(new Dimension(230,0));
        sb.setBorder(BorderFactory.createEmptyBorder(20,0,20,0));
        JLabel logo = new JLabel("  \uD83D\uDCBC  Salary Manager");
        logo.setFont(new Font("Segoe UI",Font.BOLD,15)); logo.setForeground(Color.WHITE);
        logo.setMaximumSize(new Dimension(230,40)); logo.setBorder(BorderFactory.createEmptyBorder(0,16,16,16));
        sb.add(logo);
        String[][] navs = {{"\uD83C\uDFE0","Dashboard","dash"},{"\uD83D\uDC64","Employees","emp"},{"\uD83D\uDCB0","Salary","sal"},{"\uD83E\uDD16","Prediction","pred"}};
        for (String[] n : navs) {
            boolean active = n[2].equals("sal");
            JButton b = sideNavBtn(n[0],n[1],active);
            b.addActionListener(e -> {
                if(n[2].equals("dash")){ dispose(); new DashboardFrame(adminName); }
                else if(n[2].equals("emp")){ dispose(); new com.salary.employee.EmployeeManagementFrame(adminName); }
                else if(n[2].equals("pred")){ dispose(); new com.salary.prediction.SalaryPredictionFrame(adminName); }
            });
            sb.add(b); sb.add(Box.createVerticalStrut(2));
        }
        return sb;
    }

    private JButton sideNavBtn(String icon, String label, boolean active) {
        JButton btn = new JButton(icon+"  "+label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(active){ g2.setColor(new Color(67,97,238,160)); g2.fillRoundRect(12,2,getWidth()-24,getHeight()-4,10,10); }
                else if(getModel().isRollover()){ g2.setColor(new Color(255,255,255,12)); g2.fillRoundRect(12,2,getWidth()-24,getHeight()-4,10,10); }
                g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_NAV); btn.setForeground(active?Color.WHITE:UITheme.SIDEBAR_TEXT);
        btn.setHorizontalAlignment(SwingConstants.LEFT); btn.setBorderPainted(false);
        btn.setContentAreaFilled(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(230,44)); btn.setBorder(BorderFactory.createEmptyBorder(0,24,0,16));
        return btn;
    }

    private JPanel buildListPanel() {
        JPanel panel = new JPanel(new BorderLayout(0,16)); panel.setOpaque(false);

        JPanel hdr = new JPanel(new BorderLayout()); hdr.setOpaque(false);
        JPanel titles = new JPanel(new GridLayout(2,1,0,3)); titles.setOpaque(false);
        JLabel t = new JLabel("\uD83D\uDCB0  Salary Management");
        t.setFont(UITheme.FONT_H1); t.setForeground(UITheme.TEXT_PRIMARY);
        JLabel s = new JLabel("Manage and process employee payroll records");
        s.setFont(UITheme.FONT_BODY); s.setForeground(UITheme.TEXT_SECONDARY);
        titles.add(t); titles.add(s); hdr.add(titles, BorderLayout.WEST);
        panel.add(hdr, BorderLayout.NORTH);

        // Summary bar
        JPanel summaryRow = new JPanel(new GridLayout(1,3,16,0)); summaryRow.setOpaque(false);
        int[] totals = fetchTotals();
        summaryRow.add(UITheme.createStatCard(String.valueOf(totals[0]), "Total Records",  "\uD83D\uDCCB", UITheme.PRIMARY));
        summaryRow.add(UITheme.createStatCard(INR.format(totals[1]),     "Total Gross",    "\uD83D\uDCB9", UITheme.SUCCESS));
        summaryRow.add(UITheme.createStatCard(INR.format(totals[2]),     "Total Net Pay",  "\uD83D\uDCB8", UITheme.WARNING));

        JPanel toolCard = UITheme.createCard(); toolCard.setLayout(new BorderLayout(8,0));
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); btnRow.setOpaque(false);
        JButton bAdd = UITheme.primaryButton("+ Add Record");
        JButton bEd  = UITheme.outlineButton("\u270F Edit");
        JButton bDel = UITheme.dangerButton("\uD83D\uDDD1 Delete");
        JButton bRef = UITheme.secondaryButton("\u21BB Refresh");
        btnRow.add(bAdd); btnRow.add(bEd); btnRow.add(bDel); btnRow.add(bRef);
        toolCard.add(btnRow, BorderLayout.EAST);

        JPanel tableCard = UITheme.createCard(); tableCard.setLayout(new BorderLayout());
        String[] cols = {"ID","Emp ID","Name","Dept","Job Role","Basic","Gross","Net","Month","Yr","Status"};
        tableModel = new DefaultTableModel(cols,0){ public boolean isCellEditable(int r,int c){return false;} };
        salTable = new JTable(tableModel){
            @Override public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col);
                if(col==10 && c instanceof JLabel){
                    JLabel lbl=(JLabel)c; String v=(String)getValueAt(row,col);
                    lbl.setOpaque(true); lbl.setHorizontalAlignment(SwingConstants.CENTER);
                    if("Paid".equals(v)){lbl.setBackground(new Color(6,214,160,20));lbl.setForeground(UITheme.SUCCESS);}
                    else if("Pending".equals(v)){lbl.setBackground(new Color(245,158,11,20));lbl.setForeground(UITheme.WARNING);}
                    else{lbl.setBackground(new Color(239,68,68,20));lbl.setForeground(UITheme.DANGER);}
                }
                // hide ID col
                salTable.getColumnModel().getColumn(0).setMinWidth(0); salTable.getColumnModel().getColumn(0).setMaxWidth(0);
                if(!isRowSelected(row)) c.setBackground(row%2==0?Color.WHITE:new Color(248,250,252));
                return c;
            }
        };
        UITheme.styleTable(salTable);
        salTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableCard.add(UITheme.createScrollPane(salTable), BorderLayout.CENTER);

        JPanel mid = new JPanel(new BorderLayout(0,14)); mid.setOpaque(false);
        mid.add(summaryRow, BorderLayout.NORTH);
        JPanel below = new JPanel(new BorderLayout(0,12)); below.setOpaque(false);
        below.add(toolCard, BorderLayout.NORTH); below.add(tableCard, BorderLayout.CENTER);
        mid.add(below, BorderLayout.CENTER);
        panel.add(mid, BorderLayout.CENTER);

        bAdd.addActionListener(e -> { editMode=false; editingId=-1; clearForm(); showPanel("form"); });
        bEd.addActionListener(e -> {
            int row=salTable.getSelectedRow(); if(row<0){toast("Select a record first.");return;}
            int id=(int)tableModel.getValueAt(row,0); loadSalaryIntoForm(id); editMode=true; editingId=id; showPanel("form");
        });
        bDel.addActionListener(e -> deleteSalary());
        bRef.addActionListener(e -> loadSalaries());
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(0,16)); panel.setOpaque(false);

        JPanel hdr = new JPanel(new BorderLayout()); hdr.setOpaque(false);
        JLabel t = new JLabel("Salary Record"); t.setFont(UITheme.FONT_H1); t.setForeground(UITheme.TEXT_PRIMARY);
        hdr.add(t, BorderLayout.WEST);
        JButton back = UITheme.secondaryButton("\u2190 Back");
        back.addActionListener(e -> showPanel("list"));
        hdr.add(back, BorderLayout.EAST);
        panel.add(hdr, BorderLayout.NORTH);

        JPanel card = UITheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Employee & period
        addSectionTitle(card, "Employee & Pay Period");
        JPanel ep = new JPanel(new GridLayout(1,4,12,0)); ep.setOpaque(false);
        JPanel ew = new JPanel(new BorderLayout(0,4)); ew.setOpaque(false);
        ew.add(UITheme.formLabel("Employee *"), BorderLayout.NORTH);
        cbEmployee = new JComboBox<>(); cbEmployee.setFont(UITheme.FONT_BODY); loadEmpCombo();
        ew.add(cbEmployee, BorderLayout.CENTER); ep.add(ew);
        String[] months = {"January","February","March","April","May","June","July","August","September","October","November","December"};
        JPanel mw = new JPanel(new BorderLayout(0,4)); mw.setOpaque(false);
        mw.add(UITheme.formLabel("Pay Month"), BorderLayout.NORTH);
        cbPayMonth = UITheme.createComboBox(months); cbPayMonth.setSelectedItem("March");
        mw.add(cbPayMonth, BorderLayout.CENTER); ep.add(mw);
        JPanel yw = new JPanel(new BorderLayout(0,4)); yw.setOpaque(false);
        yw.add(UITheme.formLabel("Pay Year"), BorderLayout.NORTH);
        cbPayYear = UITheme.createComboBox(new String[]{"2024","2025","2026","2027"}); cbPayYear.setSelectedItem("2026");
        yw.add(cbPayYear, BorderLayout.CENTER); ep.add(yw);
        JPanel dw = new JPanel(new BorderLayout(0,4)); dw.setOpaque(false);
        dw.add(UITheme.formLabel("Payment Date"), BorderLayout.NORTH);
        fPayDate = UITheme.createTextField(12); dw.add(fPayDate, BorderLayout.CENTER); ep.add(dw);
        card.add(wrapSection(ep));

        // Earnings
        addSectionTitle(card, "Earnings");
        JPanel earn = new JPanel(new GridLayout(2,3,12,12)); earn.setOpaque(false);
        fBasic   = addSalField(earn, "Basic Salary *");
        fHRA     = addSalField(earn, "HRA");
        fDA      = addSalField(earn, "Dearness Allowance");
        fTA      = addSalField(earn, "Travel Allowance");
        fMedical = addSalField(earn, "Medical Allowance");
        fBonus   = addSalField(earn, "Bonus");
        card.add(wrapSection(earn));

        // Deductions
        addSectionTitle(card, "Deductions");
        JPanel ded = new JPanel(new GridLayout(1,4,12,12)); ded.setOpaque(false);
        fPF    = addSalField(ded, "PF Deduction");
        fTax   = addSalField(ded, "Tax Deduction");
        fOther = addSalField(ded, "Other Deductions");
        JPanel sw = new JPanel(new BorderLayout(0,4)); sw.setOpaque(false);
        sw.add(UITheme.formLabel("Payment Status"), BorderLayout.NORTH);
        cbStatus = UITheme.createComboBox(new String[]{"Pending","Paid","Hold"});
        sw.add(cbStatus, BorderLayout.CENTER); ded.add(sw);
        card.add(wrapSection(ded));

        // Computed display
        JPanel computed = new JPanel(new GridLayout(1,2,16,0)); computed.setOpaque(false);
        computed.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        computed.add(buildComputedBox("Gross Salary", "grossBox", UITheme.SUCCESS, "\u20B90"));
        computed.add(buildComputedBox("Net Salary",   "netBox",   UITheme.PRIMARY, "\u20B90"));
        card.add(computed);

        // Remarks
        card.add(Box.createVerticalStrut(12));
        JPanel rw = new JPanel(new BorderLayout(0,4)); rw.setOpaque(false); rw.setAlignmentX(Component.LEFT_ALIGNMENT);
        rw.add(UITheme.formLabel("Remarks"), BorderLayout.NORTH);
        fRemarks = UITheme.createTextField(50); rw.add(fRemarks, BorderLayout.CENTER);
        card.add(rw);
        card.add(Box.createVerticalStrut(16));

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,12,0)); btnRow.setOpaque(false);
        JButton calc  = UITheme.successButton("\uD83D\uDD22 Calculate");
        JButton save  = UITheme.primaryButton("\uD83D\uDCBE Save Record");
        JButton clear = UITheme.secondaryButton("\u2715 Clear");
        btnRow.add(calc); btnRow.add(save); btnRow.add(clear);
        card.add(btnRow);

        panel.add(UITheme.createScrollPane(card), BorderLayout.CENTER);

        // Events
        KeyAdapter ka = new KeyAdapter(){ public void keyReleased(KeyEvent e){ calcSalary(); } };
        for(JTextField f:new JTextField[]{fBasic,fHRA,fDA,fTA,fMedical,fBonus,fPF,fTax,fOther}) f.addKeyListener(ka);
        calc.addActionListener(e->calcSalary());
        save.addActionListener(e->saveSalary());
        clear.addActionListener(e->clearForm());

        // Default values
        for(JTextField f:new JTextField[]{fBasic,fHRA,fDA,fTA,fMedical,fBonus,fPF,fTax,fOther}) f.setText("0");
        calcSalary();

        return panel;
    }

    private JPanel buildComputedBox(String label, String id, Color accent, String init) {
        JPanel box = new JPanel(new BorderLayout(0,6)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),15));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),60));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                g2.dispose();
            }
        };
        box.setOpaque(false);
        box.setBorder(BorderFactory.createEmptyBorder(14,16,14,16));
        JLabel lbl = new JLabel(label); lbl.setFont(UITheme.FONT_SMALL); lbl.setForeground(UITheme.TEXT_SECONDARY);
        JLabel val = new JLabel(init); val.setFont(new Font("Segoe UI",Font.BOLD,22)); val.setForeground(accent);
        val.setName(id);
        if("grossBox".equals(id)) lblGross=val; else lblNet=val;
        box.add(lbl, BorderLayout.NORTH); box.add(val, BorderLayout.CENTER);
        return box;
    }

    private JTextField addSalField(JPanel container, String label) {
        JPanel wrap = new JPanel(new BorderLayout(0,4)); wrap.setOpaque(false);
        wrap.add(UITheme.formLabel(label), BorderLayout.NORTH);
        JTextField tf = UITheme.createTextField(14); tf.setText("0");
        wrap.add(tf, BorderLayout.CENTER); container.add(wrap);
        return tf;
    }

    private void addSectionTitle(JPanel card, String text) {
        card.add(Box.createVerticalStrut(14));
        JLabel lbl = new JLabel(text); lbl.setFont(UITheme.FONT_BODY_MED); lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0,0,1,0,UITheme.BORDER),
                BorderFactory.createEmptyBorder(0,0,8,0)));
        card.add(lbl);
    }

    private JPanel wrapSection(JPanel grid) {
        JPanel w=new JPanel(new BorderLayout()); w.setOpaque(false);
        w.add(grid); w.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        w.setAlignmentX(Component.LEFT_ALIGNMENT);
        return w;
    }

    private void calcSalary() {
        BigDecimal gross = bd(fBasic).add(bd(fHRA)).add(bd(fDA)).add(bd(fTA)).add(bd(fMedical)).add(bd(fBonus));
        BigDecimal net   = gross.subtract(bd(fPF)).subtract(bd(fTax)).subtract(bd(fOther));
        if(lblGross!=null) lblGross.setText(INR.format(gross));
        if(lblNet!=null)   lblNet.setText(INR.format(net));
    }

    private BigDecimal bd(JTextField tf) {
        try{ return new BigDecimal(tf.getText().trim()); }catch(Exception e){ return BigDecimal.ZERO; }
    }

    private void loadEmpCombo() {
        cbEmployee.removeAllItems();
        try {
            ResultSet rs=DBConnection.getConnection().createStatement().executeQuery(
                "SELECT emp_id,CONCAT(first_name,' ',last_name) FROM employees WHERE status='Active' ORDER BY first_name");
            while(rs.next()) cbEmployee.addItem(rs.getString(1)+" - "+rs.getString(2));
            rs.close();
        } catch(SQLException ex){ ex.printStackTrace(); }
    }

    private void loadSalaries() {
        tableModel.setRowCount(0);
        try {
            ResultSet rs=DBConnection.getConnection().createStatement().executeQuery(
                "SELECT s.id,e.emp_id,CONCAT(e.first_name,' ',e.last_name),d.dept_name,e.job_role," +
                "s.basic_salary,s.gross_salary,s.net_salary,s.pay_month,s.pay_year,s.payment_status " +
                "FROM salaries s JOIN employees e ON s.emp_id=e.emp_id LEFT JOIN departments d ON e.dept_id=d.id " +
                "ORDER BY s.created_at DESC");
            while(rs.next()) tableModel.addRow(new Object[]{
                rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5),
                INR.format(rs.getBigDecimal(6)),INR.format(rs.getBigDecimal(7)),INR.format(rs.getBigDecimal(8)),
                rs.getString(9),rs.getInt(10),rs.getString(11)
            });
            rs.close();
        } catch(SQLException ex){ ex.printStackTrace(); }
    }

    private int[] fetchTotals() {
        int[] t={0,0,0};
        try {
            ResultSet rs=DBConnection.getConnection().createStatement().executeQuery(
                "SELECT COUNT(*),COALESCE(SUM(gross_salary),0),COALESCE(SUM(net_salary),0) FROM salaries");
            if(rs.next()){t[0]=rs.getInt(1);t[1]=rs.getInt(2);t[2]=rs.getInt(3);}
            rs.close();
        } catch(Exception e){ e.printStackTrace(); }
        return t;
    }

    private void loadSalaryIntoForm(int id) {
        try {
            PreparedStatement ps=DBConnection.getConnection().prepareStatement("SELECT * FROM salaries WHERE id=?");
            ps.setInt(1,id); ResultSet rs=ps.executeQuery();
            if(rs.next()){
                String eid=rs.getString("emp_id");
                for(int i=0;i<cbEmployee.getItemCount();i++) if(cbEmployee.getItemAt(i).startsWith(eid)){ cbEmployee.setSelectedIndex(i);break; }
                cbPayMonth.setSelectedItem(rs.getString("pay_month"));
                cbPayYear.setSelectedItem(String.valueOf(rs.getInt("pay_year")));
                cbStatus.setSelectedItem(rs.getString("payment_status"));
                fPayDate.setText(rs.getString("payment_date"));
                fBasic.setText(rs.getString("basic_salary")); fHRA.setText(rs.getString("hra"));
                fDA.setText(rs.getString("da")); fTA.setText(rs.getString("ta"));
                fMedical.setText(rs.getString("medical")); fBonus.setText(rs.getString("bonus"));
                fPF.setText(rs.getString("pf_deduction")); fTax.setText(rs.getString("tax_deduction"));
                fOther.setText(rs.getString("other_deduction")); fRemarks.setText(rs.getString("remarks"));
                calcSalary();
            }
            rs.close(); ps.close();
        } catch(SQLException ex){ ex.printStackTrace(); }
    }

    private void saveSalary() {
        if(cbEmployee.getSelectedItem()==null){toast("Select an employee.");return;}
        calcSalary();
        String empId=((String)cbEmployee.getSelectedItem()).split(" - ")[0].trim();
        try {
            Connection conn=DBConnection.getConnection();
            if(editMode){
                PreparedStatement ps=conn.prepareStatement(
                    "UPDATE salaries SET emp_id=?,basic_salary=?,hra=?,da=?,ta=?,medical=?,bonus=?,pf_deduction=?,tax_deduction=?,other_deduction=?,pay_month=?,pay_year=?,payment_date=?,payment_status=?,remarks=? WHERE id=?");
                setParams(ps,empId); ps.setInt(16,editingId); ps.executeUpdate(); ps.close();
            } else {
                PreparedStatement ps=conn.prepareStatement(
                    "INSERT INTO salaries(emp_id,basic_salary,hra,da,ta,medical,bonus,pf_deduction,tax_deduction,other_deduction,pay_month,pay_year,payment_date,payment_status,remarks) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
                setParams(ps,empId); ps.executeUpdate(); ps.close();
            }
            JOptionPane.showMessageDialog(this,"\u2705  Salary record saved!");
            clearForm(); loadSalaries(); showPanel("list");
        } catch(SQLException ex){ toast("DB Error: "+ex.getMessage()); ex.printStackTrace(); }
    }

    private void setParams(PreparedStatement ps,String empId) throws SQLException {
        ps.setString(1,empId); ps.setBigDecimal(2,bd(fBasic)); ps.setBigDecimal(3,bd(fHRA));
        ps.setBigDecimal(4,bd(fDA)); ps.setBigDecimal(5,bd(fTA)); ps.setBigDecimal(6,bd(fMedical));
        ps.setBigDecimal(7,bd(fBonus)); ps.setBigDecimal(8,bd(fPF)); ps.setBigDecimal(9,bd(fTax));
        ps.setBigDecimal(10,bd(fOther)); ps.setString(11,(String)cbPayMonth.getSelectedItem());
        ps.setInt(12,Integer.parseInt((String)cbPayYear.getSelectedItem()));
        String dt=fPayDate.getText().trim(); ps.setString(13,dt.isEmpty()?null:dt);
        ps.setString(14,(String)cbStatus.getSelectedItem()); ps.setString(15,fRemarks.getText().trim());
    }

    private void deleteSalary() {
        int row=salTable.getSelectedRow(); if(row<0){toast("Select a record first.");return;}
        int id=(int)tableModel.getValueAt(row,0);
        if(JOptionPane.showConfirmDialog(this,"Delete this salary record?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            try{ PreparedStatement ps=DBConnection.getConnection().prepareStatement("DELETE FROM salaries WHERE id=?");
                ps.setInt(1,id); ps.executeUpdate(); ps.close(); loadSalaries();
            } catch(SQLException ex){ ex.printStackTrace(); }
        }
    }

    private void clearForm() {
        for(JTextField f:new JTextField[]{fBasic,fHRA,fDA,fTA,fMedical,fBonus,fPF,fTax,fOther}) f.setText("0");
        fPayDate.setText(""); fRemarks.setText(""); cbStatus.setSelectedIndex(0);
        if(cbEmployee.getItemCount()>0) cbEmployee.setSelectedIndex(0);
        calcSalary();
    }

    private void showPanel(String name) { ((CardLayout)contentArea.getLayout()).show(contentArea,name); }
    private void toast(String msg){ JOptionPane.showMessageDialog(this,msg,"Notice",JOptionPane.INFORMATION_MESSAGE); }
}
