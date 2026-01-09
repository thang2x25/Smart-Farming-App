package com.example.smartfarming.Model.s;

public class Gmail {
    private String email;
    private String sensor;
    private String type;
    private float currentValues;
    private float thresholdValues;

    public Gmail(){}

    public Gmail(String email, String sensor, String type, float currentValues, float thresholdValues) {
        this.email = email;
        this.sensor = sensor;
        this.type = type;
        this.currentValues = currentValues;
        this.thresholdValues = thresholdValues;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSensor() {
        return sensor;
    }

    public void setSensor(String sensor) {
        this.sensor = sensor;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public float getCurrentValues() {
        return currentValues;
    }

    public void setCurrentValues(float currentValues) {
        this.currentValues = currentValues;
    }

    public float getThresholdValues() {
        return thresholdValues;
    }

    public void setThresholdValues(float thresholdValues) {
        this.thresholdValues = thresholdValues;
    }
}
