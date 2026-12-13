package com.college.placement.entity;

/**
 * Tracks lifecycle stages of a student's job application.
 */
public enum ApplicationStatus {
    APPLIED("Applied", "bg-primary"),
    SHORTLISTED("Shortlisted", "bg-info text-dark"),
    APTITUDE_TEST("Aptitude Test", "bg-warning text-dark"),
    TECHNICAL_INTERVIEW("Technical Interview", "bg-secondary"),
    HR_INTERVIEW("HR Interview", "bg-dark"),
    SELECTED("Selected", "bg-success"),
    REJECTED("Rejected", "bg-danger");

    private final String displayName;
    private final String badgeClass;

    ApplicationStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
