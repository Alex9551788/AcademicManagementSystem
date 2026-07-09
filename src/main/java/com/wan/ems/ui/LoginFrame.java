package com.wan.ems.ui;

import com.wan.ems.db.Database;
import com.wan.ems.security.Role;
import com.wan.ems.security.Session;
import com.wan.ems.util.HashUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public final class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final JTextField username = new JTextField("admin", 18);
    private final JPasswordField password = new JPasswordField("admin123", 18);
    private final JButton loginButton = new JButton("登 录");

    public LoginFrame() {
        super("教务管理系统 - 登录");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(480, 350);
        setResizable(false);
        setLocationRelativeTo(null);
        setContentPane(buildContent());
        getRootPane().setDefaultButton(loginButton);
        loginButton.addActionListener(e -> login());
    }

    private JComponent buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(245, 248, 252));

        JPanel title = new JPanel();
        title.setBackground(new Color(30, 92, 160));
        title.setBorder(new EmptyBorder(24, 10, 24, 10));
        JLabel label = new JLabel("教 务 管 理 系 统");
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Microsoft YaHei", Font.BOLD, 25));
        title.add(label);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(24, 55, 28, 55));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; form.add(new JLabel("用户名"), c);
        c.gridx = 1; c.weightx = 1; form.add(username, c);
        c.gridx = 0; c.gridy = 1; c.weightx = 0; form.add(new JLabel("密  码"), c);
        c.gridx = 1; c.weightx = 1; form.add(password, c);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        loginButton.setPreferredSize(new Dimension(120, 38));
        form.add(loginButton, c);
        c.gridy = 3;
        JLabel hint = new JLabel("初始管理员：admin / admin123", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        form.add(hint, c);
        root.add(form, BorderLayout.CENTER);
        return root;
    }

    private void login() {
        String user = username.getText().trim();
        String pass = new String(password.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名和密码。", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        loginButton.setEnabled(false);
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, username, display_name, role FROM users " +
                             "WHERE username=? AND password_hash=? AND enabled=1")) {
            statement.setString(1, user);
            statement.setString(2, HashUtil.sha256(pass));
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    Session session = new Session(rs.getLong("id"), rs.getString("username"),
                            rs.getString("display_name"), Role.valueOf(rs.getString("role")));
                    dispose();
                    new MainFrame(session).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "用户名、密码错误或账号已停用。", "登录失败",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "无法连接数据库。\n请先执行 database/schema.sql，并检查 application.properties。\n\n" + e.getMessage(),
                    "数据库连接失败", JOptionPane.ERROR_MESSAGE);
        } finally {
            loginButton.setEnabled(true);
        }
    }
}
