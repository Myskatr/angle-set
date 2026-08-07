package com.myskat;

public class AngleRecord {
    private String name;
    private float pitch;
    private float yaw;

    public AngleRecord() {
    }

    public AngleRecord(String name, float pitch, float yaw) {
        this.name = name;
        this.pitch = pitch;
        this.yaw = yaw;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }
}
