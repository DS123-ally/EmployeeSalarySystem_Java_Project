package com.salary.employee;

import com.salary.dashboard.DashboardFrame;
import com.salary.db.DBConnection;
import com.salary.utils.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * EmployeeManagementFrame v2 — Modern employee CRUD with improved UI.
 */
public class EmployeeManagementFrame extends JFrame {

    private final String adminName;
    private JTable empTable;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;

    // Form fields
    private JTextField fEmpId, fFirstName, fLastName, fEmail, fPhone, fDOB, fDateJoined, fJobRole, fExperience, fAddress;
    private JComboBox<String> cbGender, cbDept, cbStatus;

    private boolean editMode = false;
    private String  editingId = null;
    private JPanel  listPanel, formPanel;
    private JPanel  contentArea;

    public EmployeeManagementFrame(String adminName) {
        this.adminName = adminName;
        buildUI();
        setTitle("Employee Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1200, 720));
        setVisible(true);
        loadEmployees();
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
                new MatteBorder(0,0,1,0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(0,24,0,24)));
        bar.setPreferredSize(new Dimension(0, 60));

        // Breadcrumb
        JPanel breadcrumb = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        breadcrumb.setOpaque(false);
        JLabel home = new JLabel("Dashboard");
        home.setFont(UITheme.FONT_BODY); home.setForeground(UITheme.TEXT_SECONDARY);
        home.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        home.addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e) { dispose(); new DashboardFrame(adminName); } });
        JLabel sep2 = new JLabel("/"); sep2.setForeground(UITheme.TEXT_MUTED);
        JLabel current = new JLabel("Employees"); current.setFont(UITheme.FONT_BODY_MED); current.setForeground(UITheme.TEXT_PRIMARY);
        breadcrumb.add(home); breadcrumb.add(sep2); breadcrumb.add(current);
        bar.add(breadcrumb, BorderLayout.WEST);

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
        sb.setPreferredSize(new Dimension(230, 0));
        sb.setBorder(BorderFactory.createEmptyBorder(20,0,20,0));

        JLabel logo = new JLabel("  \uD83D\uDCBC  Salary Manager");
        logo.setFont(new Font("Segoe UI",Font.BOLD,15)); logo.setForeground(Color.WHITE);
        logo.setMaximumSize(new Dimension(230,40));
        logo.setBorder(BorderFactory.createEmptyBorder(0,16,16,16));
        sb.add(logo);

        JSeparator sep = new JSeparator(); sep.setForeground(new Color(30,41,59));
        sep.setMaximumSize(new Dimension(230,1)); sb.add(sep);
        sb.add(Box.createVerticalStrut(12));

        String[][] navs = {{"\uD83C\uDFE0","Dashboard","dash"},{"\uD83D\uDC64","Employees","emp"},{"\uD83D\uDCB0","Salary","sal"},{"\uD83E\uDD16","Prediction","pred"}};
        for (String[] n : navs) {
            JButton b = sideNavBtn(n[0],n[1],n[2].equals("emp"));
            b.addActionListener(e -> {
                if(n[2].equals("dash")){ dispose(); new DashboardFrame(adminName); }
                else if(n[2].equals("sal")){ dispose(); new com.salary.salary.SalaryManagementFrame(adminName); }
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
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);

        // Header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        JPanel titles = new JPanel(new GridLayout(2,1,0,3)); titles.setOpaque(false);
        JLabel t = new JLabel("\uD83D\uDC65  Employee Management");
        t.setFont(UITheme.FONT_H1); t.setForeground(UITheme.TEXT_PRIMARY);
        JLabel s = new JLabel("Manage all employee records in the organization");
        s.setFont(UITheme.FONT_BODY); s.setForeground(UITheme.TEXT_SECONDARY);
        titles.add(t); titles.add(s);
        hdr.add(titles, BorderLayout.WEST);
        panel.add(hdr, BorderLayout.NORTH);

        // Toolbar card
        JPanel toolCard = UITheme.createCard();
        toolCard.setLayout(new BorderLayout(12, 0));

        JPanel searchBox = new JPanel(new BorderLayout(8, 0));
        searchBox.setOpaque(false);
        JLabel searchIco = new JLabel("\uD83D\uDD0D");
        searchIco.setFont(new Font("Segoe UI Emoji",Font.PLAIN,14));
        txtSearch = UITheme.createTextField(22);
        txtSearch.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { filterTable(); } });
        searchBox.add(searchIco, BorderLayout.WEST);
        searchBox.add(txtSearch, BorderLayout.CENTER);
        toolCard.add(searchBox, BorderLayout.WEST);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        JButton btnAdd    = UITheme.primaryButton("+ Add Employee");
        JButton btnEdit   = UITheme.outlineButton("\u270F Edit");
        JButton btnDelete = UITheme.dangerButton("\uD83D\uDDD1 Delete");
        JButton btnRef    = UITheme.secondaryButton("\u21BB");
        btnRow.add(btnAdd); btnRow.add(btnEdit); btnRow.add(btnDelete); btnRow.add(btnRef);
        toolCard.add(btnRow, BorderLayout.EAST);

        JPanel mid = new JPanel(new BorderLayout(0,12));
        mid.setOpaque(false);
        mid.add(toolCard, BorderLayout.NORTH);

        // Table card
        JPanel tableCard = UITheme.createCard();
        tableCard.setLayout(new BorderLayout());

        String[] cols = {"Emp ID","First Name","Last Name","Email","Phone","Department","Job Role","Experience","Status"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        empTable = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (col == 8 && c instanceof JLabel) {
                    JLabel lbl = (JLabel) c;
                    String v = (String) getValueAt(row, col);
                    lbl.setOpaque(true); lbl.setHorizontalAlignment(SwingConstants.CENTER);
                    if ("Active".equals(v)) { lbl.setBackground(new Color(6,214,160,20)); lbl.setForeground(UITheme.SUCCESS); }
                    else if ("Inactive".equals(v)) { lbl.setBackground(new Color(245,158,11,20)); lbl.setForeground(UITheme.WARNING); }
                    else { lbl.setBackground(new Color(239,68,68,20)); lbl.setForeground(UITheme.DANGER); }
                }
                if (!isRowSelected(row)) c.setBackground(row%2==0 ? Color.WHITE : new Color(248,250,252));
                return c;
            }
        };
        UITheme.styleTable(empTable);
        empTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JLabel countLbl = new JLabel("Loading...");
        countLbl.setFont(UITheme.FONT_SMALL); countLbl.setForeground(UITheme.TEXT_SECONDARY);
        countLbl.setBorder(BorderFactory.createEmptyBorder(8,4,0,0));
        tableModel.addTableModelListener(e -> countLbl.setText(tableModel.getRowCount()+" employee(s) found"));

        tableCard.add(UITheme.createScrollPane(empTable), BorderLayout.CENTER);
        tableCard.add(countLbl, BorderLayout.SOUTH);

        mid.add(tableCard, BorderLayout.CENTER);
        panel.add(mid, BorderLayout.CENTER);

        // Events
        btnAdd.addActionListener(e -> { editMode=false; editingId=null; clearForm(); showPanel("form"); });
        btnEdit.addActionListener(e -> {
            int row=empTable.getSelectedRow(); if(row<0){toast("Select an employee first.");return;}
            loadIntoForm((String)tableModel.getValueAt(row,0)); editMode=true; editingId=(String)tableModel.getValueAt(row,0); showPanel("form");
        });
        btnDelete.addActionListener(e -> deleteEmployee());
        btnRef.addActionListener(e -> loadEmployees());

        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(0,16));
        panel.setOpaque(false);

        JPanel hdr = new JPanel(new BorderLayout()); hdr.setOpaque(false);
        JLabel t = new JLabel("Add Employee"); t.setFont(UITheme.FONT_H1); t.setForeground(UITheme.TEXT_PRIMARY);
        hdr.add(t, BorderLayout.WEST);
        JButton back = UITheme.secondaryButton("\u2190 Back to List");
        back.addActionListener(e -> showPanel("list"));
        hdr.add(back, BorderLayout.EAST);
        panel.add(hdr, BorderLayout.NORTH);

        JPanel card = UITheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Personal section
        card.add(sectionTitle("Personal Information"));
        JPanel personal = new JPanel(new GridLayout(3,4,12,12)); personal.setOpaque(false);
        fEmpId    = addField(personal, "Emp ID *");
        fFirstName= addField(personal, "First Name *");
        fLastName = addField(personal, "Last Name *");
        fEmail    = addField(personal, "Email *");
        fPhone    = addField(personal, "Phone");
        fDOB      = addField(personal, "Date of Birth");

        JPanel genderWrap = new JPanel(new BorderLayout(0,4)); genderWrap.setOpaque(false);
        genderWrap.add(UITheme.formLabel("Gender"), BorderLayout.NORTH);
        cbGender = UITheme.createComboBox(new String[]{"Male","Female","Other"});
        genderWrap.add(cbGender, BorderLayout.CENTER);
        personal.add(genderWrap);

        JPanel addrWrap = new JPanel(new BorderLayout(0,4)); addrWrap.setOpaque(false);
        addrWrap.add(UITheme.formLabel("Address"), BorderLayout.NORTH);
        fAddress = UITheme.createTextField(20);
        addrWrap.add(fAddress, BorderLayout.CENTER);
        personal.add(addrWrap);
        card.add(wrapGrid(personal));
        card.add(Box.createVerticalStrut(16));

        // Employment section
        card.add(sectionTitle("Employment Information"));
        JPanel employ = new JPanel(new GridLayout(2,4,12,12)); employ.setOpaque(false);
        JPanel deptWrap = new JPanel(new BorderLayout(0,4)); deptWrap.setOpaque(false);
        deptWrap.add(UITheme.formLabel("Department *"), BorderLayout.NORTH);
        cbDept = new JComboBox<>(); cbDept.setFont(UITheme.FONT_BODY);
        loadDepartments();
        deptWrap.add(cbDept, BorderLayout.CENTER);
        employ.add(deptWrap);
        fJobRole    = addField(employ, "Job Role *");
        fExperience = addField(employ, "Experience (yrs)");
        fDateJoined = addField(employ, "Date Joined");
        JPanel statusWrap = new JPanel(new BorderLayout(0,4)); statusWrap.setOpaque(false);
        statusWrap.add(UITheme.formLabel("Status"), BorderLayout.NORTH);
        cbStatus = UITheme.createComboBox(new String[]{"Active","Inactive","Terminated"});
        statusWrap.add(cbStatus, BorderLayout.CENTER);
        employ.add(statusWrap);
        card.add(wrapGrid(employ));
        card.add(Box.createVerticalStrut(20));

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0)); btnRow.setOpaque(false);
        JButton save  = UITheme.primaryButton("\uD83D\uDCBE  Save Employee");
        JButton clear = UITheme.secondaryButton("\u2715  Clear Form");
        save.addActionListener(e -> saveEmployee());
        clear.addActionListener(e -> clearForm());
        btnRow.add(save); btnRow.add(clear);
        card.add(btnRow);

        JScrollPane scroll = UITheme.createScrollPane(card);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JLabel sectionTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BODY_MED); lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0,0,1,0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(0,0,8,0)));
        return lbl;
    }

    private JPanel wrapGrid(JPanel grid) {
        JPanel w = new JPanel(new BorderLayout()); w.setOpaque(false);
        w.add(grid); w.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));
        return w;
    }

    private JTextField addField(JPanel container, String label) {
        JPanel wrap = new JPanel(new BorderLayout(0,4)); wrap.setOpaque(false);
        wrap.add(UITheme.formLabel(label), BorderLayout.NORTH);
        JTextField tf = UITheme.createTextField(16);
        wrap.add(tf, BorderLayout.CENTER);
        container.add(wrap);
        return tf;
    }

    private void showPanel(String name) {
        ((CardLayout) contentArea.getLayout()).show(contentArea, name);
    }

    private void loadDepartments() {
        cbDept.removeAllItems();
        try {
            ResultSet rs = DBConnection.getConnection().createStatement()
                    .executeQuery("SELECT id, dept_name FROM departments ORDER BY dept_name");
            while (rs.next()) cbDept.addItem(rs.getInt(1)+" - "+rs.getString(2));
            rs.close();
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void loadEmployees() {
        tableModel.setRowCount(0);
        try {
            ResultSet rs = DBConnection.getConnection().createStatement().executeQuery(
                "SELECT e.emp_id,e.first_name,e.last_name,e.email,e.phone,d.dept_name,e.job_role,e.experience_years,e.status " +
                "FROM employees e LEFT JOIN departments d ON e.dept_id=d.id ORDER BY e.created_at DESC");
            while (rs.next()) tableModel.addRow(new Object[]{rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5),rs.getString(6),rs.getString(7),rs.getInt(8),rs.getString(9)});
            rs.close();
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void filterTable() {
        String q = txtSearch.getText().trim();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        empTable.setRowSorter(sorter);
        sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)"+q));
    }

    private void loadIntoForm(String empId) {
        try {
            PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "SELECT * FROM employees WHERE emp_id=?");
            ps.setString(1, empId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                fEmpId.setText(rs.getString("emp_id")); fEmpId.setEditable(false);
                fFirstName.setText(rs.getString("first_name")); fLastName.setText(rs.getString("last_name"));
                fEmail.setText(rs.getString("email")); fPhone.setText(rs.getString("phone"));
                cbGender.setSelectedItem(rs.getString("gender")); fDOB.setText(rs.getString("date_of_birth"));
                fAddress.setText(rs.getString("address")); fJobRole.setText(rs.getString("job_role"));
                fExperience.setText(String.valueOf(rs.getInt("experience_years")));
                fDateJoined.setText(rs.getString("date_joined")); cbStatus.setSelectedItem(rs.getString("status"));
                int did = rs.getInt("dept_id");
                for (int i=0;i<cbDept.getItemCount();i++) if (cbDept.getItemAt(i).startsWith(did+" - ")){ cbDept.setSelectedIndex(i); break; }
            }
            rs.close(); ps.close();
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void saveEmployee() {
        String empId=fEmpId.getText().trim(), fn=fFirstName.getText().trim(), ln=fLastName.getText().trim(), email=fEmail.getText().trim(), role=fJobRole.getText().trim();
        if(empId.isEmpty()||fn.isEmpty()||ln.isEmpty()||email.isEmpty()||role.isEmpty()){
            toast("Please fill all required (*) fields."); return;
        }
        try {
            Connection conn = DBConnection.getConnection();
            String deptSel=(String)cbDept.getSelectedItem();
            int deptId = deptSel!=null ? Integer.parseInt(deptSel.split(" - ")[0].trim()) : 1;
            int exp=0; try{exp=Integer.parseInt(fExperience.getText().trim());}catch(Exception ignored){}

            if (editMode) {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE employees SET first_name=?,last_name=?,email=?,phone=?,gender=?,date_of_birth=?,address=?,dept_id=?,job_role=?,experience_years=?,date_joined=?,status=? WHERE emp_id=?");
                setParams(ps, fn, ln, email, deptId, exp); ps.setString(13, editingId);
                ps.executeUpdate(); ps.close();
            } else {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO employees(emp_id,first_name,last_name,email,phone,gender,date_of_birth,address,dept_id,job_role,experience_years,date_joined,status) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)");
                ps.setString(1, empId); setParams(ps, fn, ln, email, deptId, exp);
                ps.executeUpdate(); ps.close();
            }
            JOptionPane.showMessageDialog(this, "\u2705  Employee saved successfully!");
            clearForm(); loadEmployees(); showPanel("list");
        } catch (SQLIntegrityConstraintViolationException ex) { toast("Emp ID or Email already exists."); }
        catch (SQLException ex) { toast("DB Error: "+ex.getMessage()); ex.printStackTrace(); }
    }

    private void setParams(PreparedStatement ps, String fn, String ln, String email, int deptId, int exp) throws SQLException {
        int b = editMode ? 1 : 2;
        ps.setString(b,fn); ps.setString(b+1,ln); ps.setString(b+2,email);
        ps.setString(b+3,fPhone.getText().trim()); ps.setString(b+4,(String)cbGender.getSelectedItem());
        String dob=fDOB.getText().trim(); ps.setString(b+5,dob.isEmpty()?null:dob);
        ps.setString(b+6,fAddress.getText().trim()); ps.setInt(b+7,deptId);
        ps.setString(b+8,fJobRole.getText().trim()); ps.setInt(b+9,exp);
        String dj=fDateJoined.getText().trim(); ps.setString(b+10,dj.isEmpty()?null:dj);
        ps.setString(b+11,(String)cbStatus.getSelectedItem());
    }

    private void deleteEmployee() {
        int row=empTable.getSelectedRow(); if(row<0){toast("Select an employee first.");return;}
        String id=(String)tableModel.getValueAt(row,0), name=tableModel.getValueAt(row,1)+" "+tableModel.getValueAt(row,2);
        int ok=JOptionPane.showConfirmDialog(this,"Delete "+name+" ("+id+")?\nThis also removes salary records.","Confirm Delete",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
        if(ok==JOptionPane.YES_OPTION){
            try{
                PreparedStatement ps=DBConnection.getConnection().prepareStatement("DELETE FROM employees WHERE emp_id=?");
                ps.setString(1,id); ps.executeUpdate(); ps.close();
                loadEmployees(); toast("Employee deleted.");
            } catch(SQLException ex){ toast("DB Error: "+ex.getMessage()); }
        }
    }

    private void clearForm() {
        for(JTextField tf:new JTextField[]{fEmpId,fFirstName,fLastName,fEmail,fPhone,fDOB,fAddress,fJobRole,fExperience,fDateJoined}) tf.setText("");
        fEmpId.setEditable(true); cbGender.setSelectedIndex(0); cbStatus.setSelectedIndex(0);
        if(cbDept.getItemCount()>0) cbDept.setSelectedIndex(0);
        editMode=false; editingId=null;
    }

    private void toast(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.INFORMATION_MESSAGE);
    }
}
