package com.traffic.light.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.traffic.light.dto.TrafficLightDTO;
import com.traffic.light.entity.StateChangeHistory;
import com.traffic.light.entity.TrafficLight;
import com.traffic.light.enums.Direction;
import com.traffic.light.enums.LightState;
import com.traffic.light.exception.TrafficLightException;
import com.traffic.light.repository.StateChangeHistoryRepository;
import com.traffic.light.repository.TrafficLightRepository;

@Service
public class TrafficLightService {
    
    @Autowired
    private TrafficLightRepository trafficLightRepository;
    
    @Autowired
    private StateChangeHistoryRepository stateChangeHistoryRepository;
    
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private volatile boolean isSystemRunning = true;
    
    // Initialize traffic lights for all directions
    public void initializeIntersection() {
        lock.writeLock().lock();
        try {
            for (Direction direction : Direction.values()) {
                if (trafficLightRepository.findByDirection(direction).isEmpty()) {
                    TrafficLight light = new TrafficLight(direction);
                    trafficLightRepository.save(light);
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    // Get current state of all lights
    public List<TrafficLightDTO> getCurrentState() {
        lock.readLock().lock();
        try {
            List<TrafficLight> lights = trafficLightRepository.findAll();
            List<TrafficLightDTO> dtos = new ArrayList<>();
            for (TrafficLight light : lights) {
                dtos.add(convertToDTO(light));
            }
            return dtos;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    // Get state of specific direction
    public TrafficLightDTO getStateByDirection(Direction direction) {
        lock.readLock().lock();
        try {
            TrafficLight light = trafficLightRepository.findByDirection(direction)
                    .orElseThrow(() -> new TrafficLightException("Traffic light not found for direction: " + direction));
            return convertToDTO(light);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    // Change light state with conflict validation
    public TrafficLightDTO changeLight(Direction direction, LightState newState) {
        lock.writeLock().lock();
        try {
            // Validate no conflicting directions are green simultaneously
            if (newState == LightState.GREEN) {
                validateNoConflict(direction);
            }
            
            TrafficLight light = trafficLightRepository.findByDirection(direction)
                    .orElseThrow(() -> new TrafficLightException("Traffic light not found for direction: " + direction));
            
            if (light.isPaused()) {
                throw new TrafficLightException("Cannot change light state while system is paused");
            }
            
            LightState previousState = light.getCurrentState();
            light.setCurrentState(newState);
            trafficLightRepository.save(light);
            
            // Record state change in history
            stateChangeHistoryRepository.save(new StateChangeHistory(
                    direction, previousState, newState, LocalDateTime.now()
            ));
            
            return convertToDTO(light);
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    // Validate no conflicting directions (opposite directions cannot be green simultaneously)
    private void validateNoConflict(Direction direction) {
        Direction opposite = direction.getOpposite();
        TrafficLight oppositeLight = trafficLightRepository.findByDirection(opposite)
                .orElseThrow(() -> new TrafficLightException("Opposite light not found"));
        
        if (oppositeLight.getCurrentState() == LightState.GREEN) {
            throw new TrafficLightException("Cannot set " + direction + " to GREEN. " + 
                    opposite + " is already GREEN.");
        }
    }
    
    // Pause all lights
    public void pauseSystem() {
        lock.writeLock().lock();
        try {
            List<TrafficLight> lights = trafficLightRepository.findAll();
            for (TrafficLight light : lights) {
                light.setPaused(true);
                trafficLightRepository.save(light);
            }
            isSystemRunning = false;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    // Resume all lights
    public void resumeSystem() {
        lock.writeLock().lock();
        try {
            List<TrafficLight> lights = trafficLightRepository.findAll();
            for (TrafficLight light : lights) {
                light.setPaused(false);
                trafficLightRepository.save(light);
            }
            isSystemRunning = true;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    // Get timing history for specific direction
    public List<StateChangeHistory> getHistoryByDirection(Direction direction) {
        lock.readLock().lock();
        try {
            return stateChangeHistoryRepository.findByDirectionOrderByChangedAtDesc(direction);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    // Get complete timing history
    public List<StateChangeHistory> getCompleteHistory() {
        lock.readLock().lock();
        try {
            return stateChangeHistoryRepository.findAllByOrderByChangedAtDesc();
        } finally {
            lock.readLock().unlock();
        }
    }
    
    // Convert entity to DTO with remaining time calculation
    private TrafficLightDTO convertToDTO(TrafficLight light) {
        long secondsElapsed = java.time.temporal.ChronoUnit.SECONDS
                .between(light.getStateChangedAt(), LocalDateTime.now());
        int remainingSeconds = Math.max(0, (int)(light.getCurrentState().getDurationSeconds() - secondsElapsed));
        
        return new TrafficLightDTO(
                light.getId(),
                light.getDirection(),
                light.getCurrentState(),
                light.getStateChangedAt(),
                light.isPaused(),
                remainingSeconds
        );
    }
    
    public boolean isSystemRunning() {
        return isSystemRunning;
    }
}
