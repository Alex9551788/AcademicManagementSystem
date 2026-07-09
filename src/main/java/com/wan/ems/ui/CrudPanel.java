package com.wan.ems.ui;

import com.wan.ems.db.Database;
import com.wan.ems.model.ColumnSpec;
import com.wan.ems.model.TableSpec;
import com.wan.ems.util.HashUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public final class CrudPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final TableSpec spec;
    private final boolean editable;
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField keyword = new JTextField(18);

    public CrudPanel(TableSpec spec, boolean editable) {
        super(new BorderLayout(10, 10));
        this.spec = spec;
        this.editable = editable;
        setBorder(new EmptyBorder(14, 14, 14, 14));
        this.model = new DefaultTableModel(headers(), 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        this.table = new JTable(model);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        add(buildToolbar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private Object[] headers() {
        Object[] headers = new Object[spec.getColumns().size() + 1];
        headers[0] = "ID";
        for (int i = 0; i < spec.getColumns().size(); i++) {
            headers[i + 1] = spec.getColumns().get(i).getLabel();
        }
        return headers;
    }

    private JComponent buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout());
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel heading = new JLabel(spec.getTitle());
        heading.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        left.add(heading);
        left.add(Box.createHorizontalStrut(18));
        left.add(new JLabel("关键字"));
        left.add(keyword);
        JButton search = new JButton("查询");
        JButton reset = new JButton("重置");
        search.addActionListener(e -> refresh());
        reset.addActionListener(e -> { keyword.setText(""); refresh(); });
        keyword.addActionListener(e -> refresh());
        left.add(search);
        left.add(reset);
        bar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton add = new JButton("新增");
        JButton edit = new JButton("修改");
        JButton delete = new JButton("删除");
        JButton refresh = new JButton("刷新");
        add.setEnabled(editable);
        edit.setEnabled(editable);
        delete.setEnabled(editable);
        add.addActionListener(e -> openEditor(-1));
        edit.addActionListener(e -> {
            int row = selectedModelRow();
            if (row >= 0) openEditor(row);
        });
        delete.addActionListener(e -> deleteSelected());
        refresh.addActionListener(e -> refresh());
        right.add(add); right.add(edit); right.add(delete); right.add(refresh);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private void refresh() {
        StringJoiner fields = new StringJoiner(", ");
        fields.add(spec.getIdColumn());
        for (ColumnSpec column : spec.getColumns()) fields.add(column.getName());
        StringBuilder sql = new StringBuilder("SELECT ").append(fields)
                .append(" FROM ").append(spec.getTableName());
        List<Object> args = new ArrayList<>();
        String term = keyword.getText().trim();
        if (!term.isEmpty()) {
            StringJoiner conditions = new StringJoiner(" OR ");
            for (ColumnSpec column : spec.getColumns()) {
                conditions.add("CAST(" + column.getName() + " AS CHAR) LIKE ?");
                args.add("%" + term + "%");
            }
            sql.append(" WHERE ").append(conditions);
        }
        sql.append(" ORDER BY ").append(spec.getIdColumn()).append(" DESC");
        try {
            List<List<Object>> rows = Database.query(sql.toString(), args);
            model.setRowCount(0);
            for (List<Object> row : rows) model.addRow(row.toArray());
        } catch (SQLException e) {
            showSqlError(e);
        }
    }

    private void openEditor(int modelRow) {
        JPanel form = new JPanel(new GridBagLayout());
        List<JComponent> inputs = new ArrayList<>();
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < spec.getColumns().size(); i++) {
            ColumnSpec column = spec.getColumns().get(i);
            c.gridx = 0; c.gridy = i; c.weightx = 0;
            form.add(new JLabel(column.getLabel() + (column.isRequired() ? " *" : "")), c);
            JComponent input;
            if (column.getType() == ColumnSpec.Type.ROLE) {
                input = new JComboBox<>(new String[]{"ADMIN", "ACADEMIC", "TEACHER", "VIEWER"});
            } else if (column.getType() == ColumnSpec.Type.PASSWORD) {
                input = new JPasswordField(22);
            } else {
                input = new JTextField(22);
            }
            if (modelRow >= 0 && column.getType() != ColumnSpec.Type.PASSWORD) {
                Object value = model.getValueAt(modelRow, i + 1);
                setInputValue(input, value == null ? "" : value.toString());
            }
            inputs.add(input);
            c.gridx = 1; c.weightx = 1;
            form.add(input, c);
        }

        int result = JOptionPane.showConfirmDialog(this, form,
                modelRow < 0 ? "新增 - " + spec.getTitle() : "修改 - " + spec.getTitle(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        List<Object> values = new ArrayList<>();
        for (int i = 0; i < inputs.size(); i++) {
            ColumnSpec column = spec.getColumns().get(i);
            String value = getInputValue(inputs.get(i)).trim();
            if (column.getType() == ColumnSpec.Type.PASSWORD && modelRow >= 0 && value.isEmpty()) {
                value = String.valueOf(model.getValueAt(modelRow, i + 1));
            } else if (column.getType() == ColumnSpec.Type.PASSWORD) {
                value = HashUtil.sha256(value);
            }
            if (column.isRequired() && value.isEmpty()) {
                JOptionPane.showMessageDialog(this, column.getLabel() + "不能为空。", "校验失败",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            values.add(value.isEmpty() ? null : value);
        }

        try {
            if (modelRow < 0) insert(values); else update(modelRow, values);
            refresh();
        } catch (SQLException e) {
            showSqlError(e);
        }
    }

    private void insert(List<Object> values) throws SQLException {
        StringJoiner names = new StringJoiner(", ");
        StringJoiner marks = new StringJoiner(", ");
        for (ColumnSpec column : spec.getColumns()) {
            names.add(column.getName());
            marks.add("?");
        }
        Database.update("INSERT INTO " + spec.getTableName() + " (" + names + ") VALUES (" + marks + ")", values);
    }

    private void update(int row, List<Object> values) throws SQLException {
        StringJoiner assignments = new StringJoiner(", ");
        for (ColumnSpec column : spec.getColumns()) assignments.add(column.getName() + "=?");
        values.add(model.getValueAt(row, 0));
        Database.update("UPDATE " + spec.getTableName() + " SET " + assignments +
                " WHERE " + spec.getIdColumn() + "=?", values);
    }

    private void deleteSelected() {
        int row = selectedModelRow();
        if (row < 0) return;
        Object id = model.getValueAt(row, 0);
        int answer = JOptionPane.showConfirmDialog(this, "确定删除 ID=" + id + " 的记录吗？",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            List<Object> values = new ArrayList<>();
            values.add(id);
            Database.update("DELETE FROM " + spec.getTableName() + " WHERE " + spec.getIdColumn() + "=?", values);
            refresh();
        } catch (SQLException e) {
            showSqlError(e);
        }
    }

    private int selectedModelRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一条记录。", "提示", JOptionPane.INFORMATION_MESSAGE);
            return -1;
        }
        return table.convertRowIndexToModel(viewRow);
    }

    private static void setInputValue(JComponent input, String value) {
        if (input instanceof JComboBox) ((JComboBox<?>) input).setSelectedItem(value);
        else if (input instanceof JTextField) ((JTextField) input).setText(value);
    }

    private static String getInputValue(JComponent input) {
        if (input instanceof JComboBox) return String.valueOf(((JComboBox<?>) input).getSelectedItem());
        if (input instanceof JPasswordField) return new String(((JPasswordField) input).getPassword());
        return ((JTextField) input).getText();
    }

    private void showSqlError(SQLException e) {
        JOptionPane.showMessageDialog(this, "数据库操作失败：\n" + e.getMessage(),
                "错误", JOptionPane.ERROR_MESSAGE);
    }
}
