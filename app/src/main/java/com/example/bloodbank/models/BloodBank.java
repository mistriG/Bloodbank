package com.example.bloodbank.models;

import java.util.Map;

/**
 * BloodBank model representing a registered blood bank
 */
public class BloodBank {
    private String bankId;
    private String name;
    private String phoneNumber;
    private String email;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String workingHours;
    private Map<String, Integer> bloodInventory; // Blood group to units available
    private double latitude;
    private double longitude;
    private boolean isVerified;
    private double rating;

    // Empty constructor for Firebase
    public BloodBank() {
    }

    private String id;
    private String[] availableBloodGroups;
    private String status;
    private double distance;

    public BloodBank(String bankId, String name, String phoneNumber, String address) {
        this.bankId = bankId;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.address = address;
    }
    
    // Constructor for sample data
    public BloodBank(String name, String address, String phoneNumber, 
                     String[] availableBloodGroups, String status, double distance) {
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.availableBloodGroups = availableBloodGroups;
        this.status = status;
        this.distance = distance;
    }

    // Getters and Setters
    public String getBankId() {
        return bankId;
    }

    public void setBankId(String bankId) {
        this.bankId = bankId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getWorkingHours() {
        return workingHours;
    }

    public void setWorkingHours(String workingHours) {
        this.workingHours = workingHours;
    }

    public Map<String, Integer> getBloodInventory() {
        return bloodInventory;
    }

    public void setBloodInventory(Map<String, Integer> bloodInventory) {
        this.bloodInventory = bloodInventory;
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

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }
    
    public String getId() {
        return id != null ? id : bankId;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String[] getAvailableBloodGroups() {
        return availableBloodGroups;
    }
    
    public void setAvailableBloodGroups(String[] availableBloodGroups) {
        this.availableBloodGroups = availableBloodGroups;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public double getDistance() {
        return distance;
    }
    
    public void setDistance(double distance) {
        this.distance = distance;
    }
    
    // Helper method to check if blood group is available
    public boolean hasBloodGroup(String bloodGroup) {
        if (availableBloodGroups == null) return false;
        for (String bg : availableBloodGroups) {
            if (bg.equals(bloodGroup)) return true;
        }
        return false;
    }
}
