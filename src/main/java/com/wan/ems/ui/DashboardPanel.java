package com.wan.ems.ui;

import com.wan.ems.db.Database;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JPanel cards = new JPanel(new GridLayout(1, 5, 12, 12));
    private final BarChartPanel chart = new BarChartPanel();
    private final JLabel status = new JLabel(" ");

    public DashboardPanel() {
        super(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        JPanel top = new JPanel(new BorderLayout());
        JLabel heading = new JLabel("数据概览");
        heading.setFont(new Font("Microsoft YaHei", Font.BOLD, 20));
        JButton refresh = new JButton("刷新统计");
        refresh.addActionListener(e -> loadData());
        top.add(heading, BorderLayout.WEST);
        top.add(refresh, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 18));
        center.add(cards, BorderLayout.NORTH);
        JPanel chartBox = new JPanel(new BorderLayout());
        chartBox.setBorder(BorderFactory.createTitledBorder("各课程平均成绩（图形分析报表）"));
        chartBox.add(chart, BorderLayout.CENTER);
        center.add(chartBox, BorderLayout.CENTER);
        center.add(status, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
        loadData();
    }

    private void loadData() {
        cards.removeAll();
        try {
            addCard("学院", count("colleges"), new Color(42, 121, 190));
            addCard("专业", count("majors"), new Color(77, 153, 83));
            addCard("教师", count("teachers"), new Color(136, 94, 170));
            addCard("学生", count("students"), new Color(225, 135, 45));
            addCard("课程", count("courses"), new Color(205, 75, 75));

            List<List<Object>> rows = Database.query(
                    "SELECT c.name, ROUND(AVG(e.score),1) avg_score " +
                            "FROM courses c JOIN enrollments e ON c.id=e.course_id " +
                            "WHERE e.score IS NOT NULL GROUP BY c.id,c.name ORDER BY avg_score DESC LIMIT 10",
                    new java.util.ArrayList<>());
            Map<String, Double> data = new LinkedHashMap<>();
            for (List<Object> row : rows) {
                data.put(String.valueOf(row.get(0)), ((Number) row.get(1)).doubleValue());
            }
            chart.setData(data);
            Object avg = Database.scalar("SELECT ROUND(AVG(score),1) FROM enrollments WHERE score IS NOT NULL");
            Object passRate = Database.scalar("SELECT ROUND(100*SUM(score>=60)/NULLIF(COUNT(score),0),1) " +
                    "FROM enrollments WHERE score IS NOT NULL");
            status.setText("成绩统计：总体平均分 " + (avg == null ? "--" : avg) +
                    "，及格率 " + (passRate == null ? "--" : passRate + "%"));
        } catch (SQLException e) {
            status.setText("统计加载失败：" + e.getMessage());
        }
        cards.revalidate();
        cards.repaint();
    }

    private int count(String table) throws SQLException {
        Object value = Database.scalar("SELECT COUNT(*) FROM " + table);
        return value == null ? 0 : ((Number) value).intValue();
    }

    private void addCard(String label, int value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel name = new JLabel(label);
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        JLabel number = new JLabel(String.valueOf(value));
        number.setForeground(Color.WHITE);
        number.setFont(new Font("Microsoft YaHei", Font.BOLD, 30));
        card.add(name, BorderLayout.NORTH);
        card.add(number, BorderLayout.CENTER);
        cards.add(card);
    }
}
