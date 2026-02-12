package com.traffic.light.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.traffic.light.dto.TrafficLightDTO;
import com.traffic.light.entity.TrafficLight;
import com.traffic.light.enums.Direction;
import com.traffic.light.enums.LightState;
import com.traffic.light.exception.TrafficLightException;
import com.traffic.light.repository.StateChangeHistoryRepository;
import com.traffic.light.repository.TrafficLightRepository;

public class TrafficLightServiceTest {
    
    @Mock
    private TrafficLightRepository trafficLightRepository;
    
    @Mock
    private StateChangeHistoryRepository stateChangeHistoryRepository;
    
    @InjectMocks
    private TrafficLightService trafficLightService;
    
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    public void testInitializeIntersection() {
        when(trafficLightRepository.findByDirection(Direction.NORTH)).thenReturn(Optional.empty());
        when(trafficLightRepository.findByDirection(Direction.SOUTH)).thenReturn(Optional.empty());
        when(trafficLightRepository.findByDirection(Direction.EAST)).thenReturn(Optional.empty());
        when(trafficLightRepository.findByDirection(Direction.WEST)).thenReturn(Optional.empty());
        
        trafficLightService.initializeIntersection();
        
        verify(trafficLightRepository, times(4)).save(any(TrafficLight.class));
    }
    
    @Test
    public void testChangeLight_Success() {
        TrafficLight light = new TrafficLight(Direction.NORTH);
        light.setId(1L);
        light.setCurrentState(LightState.RED);
        
        TrafficLight opposite = new TrafficLight(Direction.SOUTH);
        opposite.setCurrentState(LightState.RED);
        
        when(trafficLightRepository.findByDirection(Direction.NORTH)).thenReturn(Optional.of(light));
        when(trafficLightRepository.findByDirection(Direction.SOUTH)).thenReturn(Optional.of(opposite));
        when(trafficLightRepository.save(any(TrafficLight.class))).thenReturn(light);
        
        TrafficLightDTO result = trafficLightService.changeLight(Direction.NORTH, LightState.GREEN);
        
        assertNotNull(result);
        assertEquals(Direction.NORTH, result.getDirection());
        assertEquals(LightState.GREEN, result.getCurrentState());
    }
    
    @Test
    public void testChangeLight_ConflictValidation() {
        TrafficLight light = new TrafficLight(Direction.NORTH);
        light.setCurrentState(LightState.RED);
        
        TrafficLight opposite = new TrafficLight(Direction.SOUTH);
        opposite.setCurrentState(LightState.GREEN);
        
        when(trafficLightRepository.findByDirection(Direction.NORTH)).thenReturn(Optional.of(light));
        when(trafficLightRepository.findByDirection(Direction.SOUTH)).thenReturn(Optional.of(opposite));
        
        assertThrows(TrafficLightException.class, () -> 
            trafficLightService.changeLight(Direction.NORTH, LightState.GREEN)
        );
    }
    
    @Test
    public void testPauseSystem() {
        trafficLightService.pauseSystem();
        assertFalse(trafficLightService.isSystemRunning());
    }
    
    @Test
    public void testResumeSystem() {
        trafficLightService.pauseSystem();
        trafficLightService.resumeSystem();
        assertTrue(trafficLightService.isSystemRunning());
    }
    
    @Test
    public void testChangeLight_WhenPaused() {
        TrafficLight light = new TrafficLight(Direction.NORTH);
        light.setCurrentState(LightState.RED);
        light.setPaused(true);
        
        when(trafficLightRepository.findByDirection(Direction.NORTH)).thenReturn(Optional.of(light));
        
        assertThrows(TrafficLightException.class, () -> 
            trafficLightService.changeLight(Direction.NORTH, LightState.GREEN)
        );
    }
}
