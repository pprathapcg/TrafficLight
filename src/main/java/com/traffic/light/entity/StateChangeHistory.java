package com.traffic.light.entity;

import java.time.LocalDateTime;

import com.traffic.light.enums.Direction;
import com.traffic.light.enums.LightState;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "state_change_history")
public class StateChangeHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    private Direction direction;
    
    @Enumerated(EnumType.STRING)
    private LightState previousState;
    
    @Enumerated(EnumType.STRING)
    private LightState newState;
    
    private LocalDateTime changedAt;
    
    // Constructors
    public StateChangeHistory() {}
    
    public StateChangeHistory(Direction direction, LightState previousState, 
                              LightState newState, LocalDateTime changedAt) {
        this.direction = direction;
        this.previousState = previousState;
        this.newState = newState;
        this.changedAt = changedAt;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public Direction getDirection() {
        return direction;
    }
    
    public LightState getPreviousState() {
        return previousState;
    }
    
    public LightState getNewState() {
        return newState;
    }
    
    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}