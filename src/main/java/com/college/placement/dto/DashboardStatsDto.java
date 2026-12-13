package com.college.placement.dto;

import java.math.BigDecimal;
import java.util.Map;

public class DashboardStatsDto {

    private long totalStudents;
    private long totalCompanies;
    private long activeDrivesCount;
    private long totalEligibleStudents;
    private long totalApplications;
    private long totalPlacedStudents;
    private long totalOffers;
    private double placementPercentage;
    private BigDecimal highestPackageCtc;
    private BigDecimal averagePackageCtc;
    private Map<String, Long> applicationsByStatus;

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalCompanies() {
        return totalCompanies;
    }

    public void setTotalCompanies(long totalCompanies) {
        this.totalCompanies = totalCompanies;
    }

    public long getActiveDrivesCount() {
        return activeDrivesCount;
    }

    public void setActiveDrivesCount(long activeDrivesCount) {
        this.activeDrivesCount = activeDrivesCount;
    }

    public long getTotalEligibleStudents() {
        return totalEligibleStudents;
    }

    public void setTotalEligibleStudents(long totalEligibleStudents) {
        this.totalEligibleStudents = totalEligibleStudents;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(long totalApplications) {
        this.totalApplications = totalApplications;
    }

    public long getTotalPlacedStudents() {
        return totalPlacedStudents;
    }

    public void setTotalPlacedStudents(long totalPlacedStudents) {
        this.totalPlacedStudents = totalPlacedStudents;
    }

    public long getTotalOffers() {
        return totalOffers;
    }

    public void setTotalOffers(long totalOffers) {
        this.totalOffers = totalOffers;
    }

    public double getPlacementPercentage() {
        return placementPercentage;
    }

    public void setPlacementPercentage(double placementPercentage) {
        this.placementPercentage = placementPercentage;
    }

    public BigDecimal getHighestPackageCtc() {
        return highestPackageCtc;
    }

    public void setHighestPackageCtc(BigDecimal highestPackageCtc) {
        this.highestPackageCtc = highestPackageCtc;
    }

    public BigDecimal getAveragePackageCtc() {
        return averagePackageCtc;
    }

    public void setAveragePackageCtc(BigDecimal averagePackageCtc) {
        this.averagePackageCtc = averagePackageCtc;
    }

    public Map<String, Long> getApplicationsByStatus() {
        return applicationsByStatus;
    }

    public void setApplicationsByStatus(Map<String, Long> applicationsByStatus) {
        this.applicationsByStatus = applicationsByStatus;
    }
}
