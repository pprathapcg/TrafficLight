package com.traffic.light.enums;

public enum LightState {
    RED(30),
    YELLOW(5),
    GREEN(25);
    
    private final int durationSeconds;
    
    LightState(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
    
    public int getDurationSeconds() {
        return durationSeconds;
    }
}