package com.traffic.light.entity;

import com.traffic.light.enums.Direction;
import com.traffic.light.enums.LightState;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "traffic_lights")
public class TrafficLight {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    private Direction direction;
    
    @Enumerated(EnumType.STRING)
    private LightState currentState;
    
    private LocalDateTime stateChangedAt;
    private LocalDateTime createdAt;
    private boolean isPaused;
    
    // Constructors
    public TrafficLight() {}
    
    public TrafficLight(Direction direction) {
        this.direction = direction;
        this.currentState = LightState.RED;
        this.stateChangedAt = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
        this.isPaused = false;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Direction getDirection() {
        return direction;
    }
    
    public void setDirection(Direction direction) {
        this.direction = direction;
    }
    
    public LightState getCurrentState() {
        return currentState;
    }
    
    public void setCurrentState(LightState currentState) {
        this.currentState = currentState;
        this.stateChangedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getStateChangedAt() {
        return stateChangedAt;
    }
    
    public void setStateChangedAt(LocalDateTime stateChangedAt) {
        this.stateChangedAt = stateChangedAt;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public boolean isPaused() {
        return isPaused;
    }
    
    public void setPaused(boolean paused) {
        isPaused = paused;
    }
}
