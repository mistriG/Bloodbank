package com.example.bloodbank.models;

/**
 * Donor model representing a blood donor
 */
public class Donor {
    private String donorId;
    private String name;
    private String bloodGroup;
    private String location;
    private String phoneNumber;
    private String lastDonation;
    private String city;
    private String state;
    private String email;
    private int age;
    private String gender;
    private boolean isAvailable;
    private double latitude;
    private double longitude;
    
    // Empty constructor for Firebase
    public Donor() {
    }
    
    // Constructor for sample data
    public Donor(String name, String bloodGroup, String location, 
                 String phoneNumber, String lastDonation) {
        this.name = name;
        this.bloodGroup = bloodGroup;
        this.location = location;
        this.phoneNumber = phoneNumber;
        this.lastDonation = lastDonation;
        this.isAvailable = true;
    }
    
    // Getters and Setters
    public String getDonorId() {
        return donorId;
    }
    
    public void setDonorId(String donorId) {
        this.donorId = donorId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getBloodGroup() {
        return bloodGroup;
    }
    
    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getLastDonation() {
        return lastDonation;
    }
    
    public void setLastDonation(String lastDonation) {
        this.lastDonation = lastDonation;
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
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public int getAge() {
        return age;
    }
    
    public void setAge(int age) {
        this.age = age;
    }
    
    public String getGender() {
        return gender;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public boolean isAvailable() {
        return isAvailable;
    }
    
    public void setAvailable(boolean available) {
        isAvailable = available;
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
}
