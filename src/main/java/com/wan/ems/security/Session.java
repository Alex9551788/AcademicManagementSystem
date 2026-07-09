package com.wan.ems.security;

public final class Session {
    private final long userId;
    private final String username;
    private final String displayName;
    private final Role role;

    public Session(long userId, String username, String displayName, Role role) {
        this.userId = userId;
        this.username = username;
        this.displayName = displayName;
        this.role = role;
    }

    public long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getDisplayName() { return displayName; }
    public Role getRole() { return role; }
}
