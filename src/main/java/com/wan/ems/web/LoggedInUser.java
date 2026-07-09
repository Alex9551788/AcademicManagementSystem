package com.wan.ems.web;

import com.wan.ems.security.Role;

public record LoggedInUser(long id, String username, String displayName, Role role) {
}
