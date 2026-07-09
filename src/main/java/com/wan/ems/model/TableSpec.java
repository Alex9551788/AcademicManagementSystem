package com.wan.ems.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class TableSpec {
    private final String tableName;
    private final String title;
    private final String idColumn;
    private final List<ColumnSpec> columns;

    public TableSpec(String tableName, String title, String idColumn, ColumnSpec... columns) {
        this.tableName = tableName;
        this.title = title;
        this.idColumn = idColumn;
        this.columns = Collections.unmodifiableList(Arrays.asList(columns));
    }

    public String getTableName() { return tableName; }
    public String getTitle() { return title; }
    public String getIdColumn() { return idColumn; }
    public List<ColumnSpec> getColumns() { return columns; }
}
