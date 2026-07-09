package com.wan.ems.ui;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class BarChartPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private Map<String, Double> data = Collections.emptyMap();

    public BarChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(600, 300));
    }

    public void setData(Map<String, Double> data) {
        this.data = new LinkedHashMap<>(data);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int left = 55, right = 25, top = 35, bottom = 55;
        int w = getWidth() - left - right;
        int h = getHeight() - top - bottom;
        g.setColor(new Color(70, 80, 90));
        g.drawLine(left, top, left, top + h);
        g.drawLine(left, top + h, left + w, top + h);
        if (data.isEmpty()) {
            g.drawString("暂无成绩数据", left + w / 2 - 35, top + h / 2);
            g.dispose();
            return;
        }
        double max = 100.0;
        int gap = 12;
        int barWidth = Math.max(24, (w - gap * (data.size() + 1)) / data.size());
        int x = left + gap;
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            int barHeight = (int) (h * Math.max(0, entry.getValue()) / max);
            g.setColor(new Color(54, 136, 210));
            g.fillRoundRect(x, top + h - barHeight, barWidth, barHeight, 8, 8);
            g.setColor(new Color(40, 50, 60));
            String value = String.format("%.1f", entry.getValue());
            g.drawString(value, x + Math.max(0, barWidth / 2 - 10), top + h - barHeight - 7);
            String label = entry.getKey();
            if (label.length() > 8) label = label.substring(0, 8) + "…";
            g.drawString(label, x, top + h + 22);
            x += barWidth + gap;
        }
        g.dispose();
    }
}
