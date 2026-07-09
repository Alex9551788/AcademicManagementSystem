package com.wan.ems.security;

public enum Role {
    ADMIN("系统管理员"),
    ACADEMIC("教务人员"),
    TEACHER("教师"),
    VIEWER("只读用户");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canEditBasicData() {
        return this == ADMIN || this == ACADEMIC;
    }

    public boolean canEditTeachingData() {
        return this == ADMIN || this == ACADEMIC || this == TEACHER;
    }
}
