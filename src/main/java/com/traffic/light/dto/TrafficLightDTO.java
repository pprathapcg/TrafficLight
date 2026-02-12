package com.traffic.light.dto;

import java.time.LocalDateTime;

import com.traffic.light.enums.Direction;
import com.traffic.light.enums.LightState;

public class TrafficLightDTO {
    private Long id;
    private Direction direction;
    private LightState currentState;
    private LocalDateTime stateChangedAt;
    private boolean isPaused;
    private int remainingSeconds;
    
    // Constructors
    public TrafficLightDTO() {}
    
    public TrafficLightDTO(Long id, Direction direction, LightState currentState,
                          LocalDateTime stateChangedAt, boolean isPaused, int remainingSeconds) {
        this.id = id;
        this.direction = direction;
        this.currentState = currentState;
        this.stateChangedAt = stateChangedAt;
        this.isPaused = isPaused;
        this.remainingSeconds = remainingSeconds;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }
    
    public LightState getCurrentState() { return currentState; }
    public void setCurrentState(LightState currentState) { this.currentState = currentState; }
    
    public LocalDateTime getStateChangedAt() { return stateChangedAt; }
    public void setStateChangedAt(LocalDateTime stateChangedAt) { this.stateChangedAt = stateChangedAt; }
    
    public boolean isPaused() { return isPaused; }
    public void setPaused(boolean paused) { isPaused = paused; }
    
    public int getRemainingSeconds() { return remainingSeconds; }
    public void setRemainingSeconds(int remainingSeconds) { this.remainingSeconds = remainingSeconds; }
}

