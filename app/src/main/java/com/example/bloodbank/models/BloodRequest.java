package com.example.bloodbank.models;

import java.util.Date;

/**
 * BloodRequest model representing a blood requirement request
 */
public class BloodRequest {
    private String requestId;
    private String requestorId;
    private String requestorName;
    private String requestorPhone;
    private String patientName;
    private String bloodGroup;
    private String hospitalName;
    private String hospitalAddress;
    private String city;
    private String state;
    private String urgencyLevel; // CRITICAL, URGENT, NORMAL
    private String additionalNotes;
    private Date requestDate;
    private Date requiredByDate;
    private String status; // ACTIVE, FULFILLED, CANCELLED
    private int unitsRequired;
    private double latitude;
    private double longitude;

    // Empty constructor for Firebase
    public BloodRequest() {
    }

    public BloodRequest(String requestId, String requestorId, String patientName, String bloodGroup) {
        this.requestId = requestId;
        this.requestorId = requestorId;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.requestDate = new Date();
        this.status = "ACTIVE";
    }

    // Getters and Setters
    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getRequestorId() {
        return requestorId;
    }

    public void setRequestorId(String requestorId) {
        this.requestorId = requestorId;
    }

    public String getRequestorName() {
        return requestorName;
    }

    public void setRequestorName(String requestorName) {
        this.requestorName = requestorName;
    }

    public String getRequestorPhone() {
        return requestorPhone;
    }

    public void setRequestorPhone(String requestorPhone) {
        this.requestorPhone = requestorPhone;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getHospitalAddress() {
        return hospitalAddress;
    }

    public void setHospitalAddress(String hospitalAddress) {
        this.hospitalAddress = hospitalAddress;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getUrgencyLevel() {
        return urgencyLevel;
    }

    public void setUrgencyLevel(String urgencyLevel) {
        this.urgencyLevel = urgencyLevel;
    }

    public String getAdditionalNotes() {
        return additionalNotes;
    }

    public void setAdditionalNotes(String additionalNotes) {
        this.additionalNotes = additionalNotes;
    }

    public Date getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Date requestDate) {
        this.requestDate = requestDate;
    }

    public Date getRequiredByDate() {
        return requiredByDate;
    }

    public void setRequiredByDate(Date requiredByDate) {
        this.requiredByDate = requiredByDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getUnitsRequired() {
        return unitsRequired;
    }

    public void setUnitsRequired(int unitsRequired) {
        this.unitsRequired = unitsRequired;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    
    public String getContactNumber() {
        return requestorPhone;
    }
    
    public void setContactNumber(String contactNumber) {
        this.requestorPhone = contactNumber;
    }
    
    public void setRequesterId(String requesterId) {
        this.requestorId = requesterId;
    }
}
