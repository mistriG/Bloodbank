package com.example.bloodbank.models;

import java.util.Date;

/**
 * DonationHistory model to track donor's donation records
 */
public class DonationHistory {
    private String historyId;
    private String donorId;
    private String donorName;
    private String bloodGroup;
    private Date donationDate;
    private String bloodBankName;
    private String location;
    private int unitsdonated;
    private String certificateUrl;

    // Empty constructor for Firebase
    public DonationHistory() {
    }

    public DonationHistory(String historyId, String donorId, String donorName, String bloodGroup, Date donationDate) {
        this.historyId = historyId;
        this.donorId = donorId;
        this.donorName = donorName;
        this.bloodGroup = bloodGroup;
        this.donationDate = donationDate;
    }

    // Getters and Setters
    public String getHistoryId() {
        return historyId;
    }

    public void setHistoryId(String historyId) {
        this.historyId = historyId;
    }

    public String getDonorId() {
        return donorId;
    }

    public void setDonorId(String donorId) {
        this.donorId = donorId;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public Date getDonationDate() {
        return donationDate;
    }

    public void setDonationDate(Date donationDate) {
        this.donationDate = donationDate;
    }

    public String getBloodBankName() {
        return bloodBankName;
    }

    public void setBloodBankName(String bloodBankName) {
        this.bloodBankName = bloodBankName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getUnitsdonated() {
        return unitsdonated;
    }

    public void setUnitsdonated(int unitsdonated) {
        this.unitsdonated = unitsdonated;
    }

    public String getCertificateUrl() {
        return certificateUrl;
    }

    public void setCertificateUrl(String certificateUrl) {
        this.certificateUrl = certificateUrl;
    }
}
