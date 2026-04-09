package com.salary.auth;

import com.salary.db.DBConnection;
import com.salary.utils.UITheme;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SignupFrame extends JFrame {
    private JTextField     txtName, txtEmail, txtUsername;
    private JPasswordField txtPass, txtConfirm;
    private JLabel         lblMsg;

    public SignupFrame() {
        buildUI();
        setTitle("Create Admin Account");
        setSize(900, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        setContentPane(root);

        // Left panel (same branding style as login)
        JPanel left = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(15, 23, 42)); g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(new Color(67,97,238,40)); g2.fillOval(-60,-60,320,320);
                g2.setColor(new Color(76,201,240,20)); g2.fillOval(getWidth()-180,getHeight()-180,340,340);
                g2.dispose();
            }
        };
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx=0; gbc.gridy=GridBagConstraints.RELATIVE; gbc.insets=new Insets(8,30,8,30);

        JLabel h = new JLabel("Join as Admin");
        h.setFont(new Font("Segoe UI", Font.BOLD, 24)); h.setForeground(Color.WHITE);
        JLabel s = new JLabel("Create your administrator account");
        s.setFont(UITheme.FONT_BODY); s.setForeground(new Color(148,163,184));

        left.add(h, gbc); gbc.insets=new Insets(4,30,8,30); left.add(s, gbc);
        root.add(left);

        // Right form
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(new Color(248,250,252));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                new UITheme.RoundedBorder(UITheme.BORDER,1,20),
                BorderFactory.createEmptyBorder(30,32,30,32)));
        form.setPreferredSize(new Dimension(380, 500));

        GridBagConstraints c = new GridBagConstraints();
        c.fill=GridBagConstraints.HORIZONTAL; c.weightx=1.0; c.gridx=0;

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Segoe UI",Font.BOLD,22)); title.setForeground(UITheme.TEXT_PRIMARY);
        c.gridy=0; c.insets=new Insets(0,0,20,0); form.add(title,c);

        String[] labels = {"Full Name","Email","Username","Password","Confirm Password"};
        c.insets=new Insets(0,0,6,0);
        int row = 1;
        for (String lbl : labels) {
            c.gridy=row++; form.add(UITheme.formLabel(lbl),c);
            c.insets=new Insets(0,0,12,0);
            c.gridy=row++;
            if (lbl.contains("Password")) { JPasswordField pf = UITheme.createPasswordField(20); form.add(pf,c); if(lbl.equals("Password")) txtPass=pf; else txtConfirm=pf; }
            else { JTextField tf = UITheme.createTextField(20); form.add(tf,c); if(lbl.equals("Full Name")) txtName=tf; else if(lbl.equals("Email")) txtEmail=tf; else txtUsername=tf; }
            c.insets=new Insets(0,0,6,0);
        }

        lblMsg = new JLabel(" "); lblMsg.setFont(UITheme.FONT_SMALL);
        c.gridy=row++; c.insets=new Insets(0,0,10,0); form.add(lblMsg,c);

        JPanel btnRow = new JPanel(new GridLayout(1,2,10,0)); btnRow.setOpaque(false);
        JButton back = UITheme.secondaryButton("\u2190 Back");
        JButton reg  = UITheme.primaryButton("Register");
        back.addActionListener(e -> { dispose(); new LoginFrame(); });
        reg.addActionListener(e -> register());
        btnRow.add(back); btnRow.add(reg);
        c.gridy=row; c.insets=new Insets(0,0,0,0); form.add(btnRow,c);

        right.add(form);
        root.add(right);
    }

    private void register() {
        String name=txtName.getText().trim(), email=txtEmail.getText().trim(),
               user=txtUsername.getText().trim(),
               pass=new String(txtPass.getPassword()).trim(),
               conf=new String(txtConfirm.getPassword()).trim();
        if(name.isEmpty()||email.isEmpty()||user.isEmpty()||pass.isEmpty()){
            lblMsg.setForeground(UITheme.DANGER); lblMsg.setText("\u26A0 All fields required."); return;
        }
        if(!pass.equals(conf)){ lblMsg.setForeground(UITheme.DANGER); lblMsg.setText("\u2717 Passwords do not match."); return; }
        if(pass.length()<6){ lblMsg.setForeground(UITheme.WARNING); lblMsg.setText("\u26A0 Password too short (min 6)."); return; }
        try {
            Connection conn=DBConnection.getConnection();
            PreparedStatement chk=conn.prepareStatement("SELECT id FROM admins WHERE username=?");
            chk.setString(1,user); ResultSet rs=chk.executeQuery();
            if(rs.next()){ lblMsg.setForeground(UITheme.DANGER); lblMsg.setText("\u2717 Username taken."); return; }
            PreparedStatement ps=conn.prepareStatement("INSERT INTO admins(full_name,username,password,email) VALUES(?,?,?,?)");
            ps.setString(1,name); ps.setString(2,user); ps.setString(3,pass); ps.setString(4,email);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"\u2705 Account created! Please login.","Success",JOptionPane.INFORMATION_MESSAGE);
            dispose(); new LoginFrame();
        } catch(SQLException ex){ lblMsg.setForeground(UITheme.DANGER); lblMsg.setText("DB Error: "+ex.getMessage()); }
    }
}
