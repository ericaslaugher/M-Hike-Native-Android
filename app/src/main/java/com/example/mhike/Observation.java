package com.example.mhike;

public class Observation {

    private int id;
    private String observation;
    private String time_of_observation;
    private String comments;
    private int hike_id_fk;
    private String imagePath;
    public Observation() {
    }
    public Observation(int id, String observation, String time_of_observation, String comments, int hike_id_fk) {
        this.id = id;
        this.observation = observation;
        this.time_of_observation = time_of_observation;
        this.comments = comments;
        this.hike_id_fk = hike_id_fk;
        this.imagePath = null;
    }

    public Observation(int id, String observation, String time_of_observation, String comments, int hike_id_fk, String imagePath) {
        this.id = id;
        this.observation = observation;
        this.time_of_observation = time_of_observation;
        this.comments = comments;
        this.hike_id_fk = hike_id_fk;
        this.imagePath = imagePath;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getObservation() {
        return observation;
    }

    public void setObservation(String observation) {
        this.observation = observation;
    }

    public String getTime_of_observation() {
        return time_of_observation;
    }

    public void setTime_of_observation(String time_of_observation) {
        this.time_of_observation = time_of_observation;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public int getHike_id_fk() {
        return hike_id_fk;
    }

    public void setHike_id_fk(int hike_id_fk) {
        this.hike_id_fk = hike_id_fk;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
