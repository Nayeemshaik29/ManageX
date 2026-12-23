package com.managex.domain;

/** Roles as stored in the database (lowercase values) with their Spring Security authority names. */
public final class Role {
    public static final String ADMIN = "admin";
    public static final String LEADER = "team_leader";
    public static final String MEMBER = "team_member";
    public static final String JUDGE = "judge";

    private Role() {}

    public static String authority(String role) {
        return "ROLE_" + role.toUpperCase();
    }
}
