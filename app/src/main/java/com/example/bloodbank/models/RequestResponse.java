package com.example.bloodbank.models;

import java.util.Date;

/**
 * Model to track donor responses to blood requests
 */
public class RequestResponse {
    private String responseId;
    private String requestId;
    private String donorId;
    private String donorName;
    private String donorPhone;
    private String donorBloodGroup;
    private String status; // ACCEPTED, PENDING, COMPLETED, CANCELLED
    private Date responseDate;
    private String message;

    // Empty constructor for Firebase
    public RequestResponse() {
    }

    public RequestResponse(String responseId, String requestId, String donorId) {
        this.responseId = responseId;
        this.requestId = requestId;
        this.donorId = donorId;
        this.responseDate = new Date();
        this.status = "ACCEPTED";
    }

    // Getters and Setters
    public String getResponseId() {
        return responseId;
    }

    public void setResponseId(String responseId) {
        this.responseId = responseId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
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

    public String getDonorPhone() {
        return donorPhone;
    }

    public void setDonorPhone(String donorPhone) {
        this.donorPhone = donorPhone;
    }

    public String getDonorBloodGroup() {
        return donorBloodGroup;
    }

    public void setDonorBloodGroup(String donorBloodGroup) {
        this.donorBloodGroup = donorBloodGroup;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getResponseDate() {
        return responseDate;
    }

    public void setResponseDate(Date responseDate) {
        this.responseDate = responseDate;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
