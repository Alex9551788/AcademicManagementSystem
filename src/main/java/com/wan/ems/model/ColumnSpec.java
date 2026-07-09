package com.wan.ems.model;

public final class ColumnSpec {
    public enum Type { TEXT, INTEGER, DECIMAL, DATE, DATETIME, PASSWORD, ROLE }

    private final String name;
    private final String label;
    private final Type type;
    private final boolean required;

    public ColumnSpec(String name, String label, Type type, boolean required) {
        this.name = name;
        this.label = label;
        this.type = type;
        this.required = required;
    }

    public String getName() { return name; }
    public String getLabel() { return label; }
    public Type getType() { return type; }
    public boolean isRequired() { return required; }
}
