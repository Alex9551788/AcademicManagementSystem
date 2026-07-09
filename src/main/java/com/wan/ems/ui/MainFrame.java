package com.wan.ems.ui;

import com.wan.ems.model.Specs;
import com.wan.ems.security.Role;
import com.wan.ems.security.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final Session session;
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame(Session session) {
        super("教务管理系统");
        this.session = session;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 700));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        buildTabs();
        add(tabs, BorderLayout.CENTER);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 92, 160));
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("教务管理系统");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Microsoft YaHei", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JLabel account = new JLabel(session.getDisplayName() + "  |  " + session.getRole().getDisplayName());
        account.setForeground(Color.WHITE);
        JButton logout = new JButton("退出登录");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        right.add(account);
        right.add(logout);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void buildTabs() {
        Role role = session.getRole();
        boolean basicEdit = role.canEditBasicData();
        boolean teachingEdit = role.canEditTeachingData();

        tabs.addTab("首页统计", new DashboardPanel());
        tabs.addTab("学院", new CrudPanel(Specs.COLLEGES, basicEdit));
        tabs.addTab("专业", new CrudPanel(Specs.MAJORS, basicEdit));
        tabs.addTab("教研室", new CrudPanel(Specs.DEPARTMENTS, basicEdit));
        tabs.addTab("班级", new CrudPanel(Specs.CLASSES, basicEdit));
        tabs.addTab("教师", new CrudPanel(Specs.TEACHERS, basicEdit));
        tabs.addTab("学生", new CrudPanel(Specs.STUDENTS, basicEdit));
        tabs.addTab("课程", new CrudPanel(Specs.COURSES, basicEdit));
        tabs.addTab("任课", new CrudPanel(Specs.TEACHING, teachingEdit));
        tabs.addTab("选课成绩", new CrudPanel(Specs.ENROLLMENTS, teachingEdit));
        if (role == Role.ADMIN) {
            tabs.addTab("用户权限", new CrudPanel(Specs.USERS, true));
        }
    }
}
