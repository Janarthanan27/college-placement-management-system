package com.college.placement.entity;

/**
 * Defines system user roles for role-based access control.
 */
public enum Role {
    ADMIN("Administrator"),
    PLACEMENT_OFFICER("Placement Officer"),
    STUDENT("Student");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
