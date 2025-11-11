package com.example.mhike;

public class Hike {

    // 1. Khai báo biến
    private int id;
    private String name;
    private String location;
    private String hikeDate;
    private boolean parkingAvailable;
    private double length;
    private String difficulty;
    private String description;
    private String transport;
    private String estTime;


    private String coverImagePath;



    public Hike() {
    }
    public Hike(int id, String name, String location, String hikeDate,
                boolean parkingAvailable, double length, String difficulty,
                String description, String transport, String estTime,
                String coverImagePath) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.hikeDate = hikeDate;
        this.parkingAvailable = parkingAvailable;
        this.length = length;
        this.difficulty = difficulty;
        this.description = description;
        this.transport = transport;
        this.estTime = estTime;
        this.coverImagePath = coverImagePath;
    }



    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getHikeDate() {
        return hikeDate;
    }

    public void setHikeDate(String hikeDate) {
        this.hikeDate = hikeDate;
    }

    public boolean isParkingAvailable() {
        return parkingAvailable;
    }

    public void setParkingAvailable(boolean parkingAvailable) {
        this.parkingAvailable = parkingAvailable;
    }

    public double getLength() {
        return length;
    }

    public void setLength(double length) {
        this.length = length;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTransport() {
        return transport;
    }

    public void setTransport(String transport) {
        this.transport = transport;
    }

    public String getEstTime() {
        return estTime;
    }

    public void setEstTime(String estTime) {
        this.estTime = estTime;
    }

    public String getCoverImagePath() {
        return coverImagePath;
    }

    public void setCoverImagePath(String coverImagePath) {
        this.coverImagePath = coverImagePath;
    }

}