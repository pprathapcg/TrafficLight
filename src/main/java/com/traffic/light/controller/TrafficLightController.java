package com.traffic.light.controller;

import com.traffic.light.dto.TrafficLightDTO;
import com.traffic.light.entity.StateChangeHistory;
import com.traffic.light.enums.Direction;
import com.traffic.light.enums.LightState;
import com.traffic.light.service.TrafficLightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/traffic-lights")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TrafficLightController {
    
    @Autowired
    private TrafficLightService trafficLightService;
    
    @PostMapping("/initialize")
    public ResponseEntity<Map<String, String>> initializeIntersection() {
        trafficLightService.initializeIntersection();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Traffic light system initialized successfully");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/current-state")
    public ResponseEntity<List<TrafficLightDTO>> getCurrentState() {
        List<TrafficLightDTO> lights = trafficLightService.getCurrentState();
        return ResponseEntity.ok(lights);
    }
    
    @GetMapping("/state/{direction}")
    public ResponseEntity<TrafficLightDTO> getStateByDirection(@PathVariable String direction) {
        try {
            Direction dir = Direction.valueOf(direction.toUpperCase());
            TrafficLightDTO light = trafficLightService.getStateByDirection(dir);
            return ResponseEntity.ok(light);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
   /* @PostMapping("/change")
    public ResponseEntity<?> changeLight(@RequestParam String direction, 
                                         @RequestParam String state) {
        try {
            Direction dir = Direction.valueOf(direction.toUpperCase());
            LightState lightState = LightState.valueOf(state.toUpperCase());
            TrafficLightDTO updatedLight = trafficLightService.changeLight(dir, lightState);
            return ResponseEntity.ok(updatedLight);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid direction or state");
            return ResponseEntity.badRequest().body(error);
        }
    }
    */
    
    @PostMapping("/change")
    public ResponseEntity<?> changeLight(@RequestParam String direction, 
                                         @RequestParam String state) {
        try {
            // Validate direction parameter exists
            if (direction == null || direction.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Direction parameter is required");
                return ResponseEntity.badRequest().body(error);
            }
            
            // Validate state parameter exists
            if (state == null || state.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "State parameter is required");
                return ResponseEntity.badRequest().body(error);
            }
            
            Direction dir = Direction.valueOf(direction.toUpperCase());
            LightState lightState = LightState.valueOf(state.toUpperCase());
            TrafficLightDTO updatedLight = trafficLightService.changeLight(dir, lightState);
            return ResponseEntity.ok(updatedLight);
            
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid direction or state. Valid directions: NORTH, SOUTH, EAST, WEST. Valid states: RED, YELLOW, GREEN");
            error.put("receivedDirection", direction);
            error.put("receivedState", state);
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/pause")
    public ResponseEntity<Map<String, String>> pauseSystem() {
        trafficLightService.pauseSystem();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Traffic light system paused");
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/resume")
    public ResponseEntity<Map<String, String>> resumeSystem() {
        trafficLightService.resumeSystem();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Traffic light system resumed");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/history")
    public ResponseEntity<List<StateChangeHistory>> getCompleteHistory() {
        List<StateChangeHistory> history = trafficLightService.getCompleteHistory();
        return ResponseEntity.ok(history);
    }
    
    @GetMapping("/history/{direction}")
    public ResponseEntity<List<StateChangeHistory>> getHistoryByDirection(@PathVariable String direction) {
        try {
            Direction dir = Direction.valueOf(direction.toUpperCase());
            List<StateChangeHistory> history = trafficLightService.getHistoryByDirection(dir);
            return ResponseEntity.ok(history);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getSystemStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("isRunning", trafficLightService.isSystemRunning());
        status.put("lights", trafficLightService.getCurrentState());
        return ResponseEntity.ok(status);
    }
}
