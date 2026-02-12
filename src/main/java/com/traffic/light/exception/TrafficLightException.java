package com.traffic.light.exception;

public class TrafficLightException extends RuntimeException {
    public TrafficLightException(String message) {
        super(message);
    }
    
    public TrafficLightException(String message, Throwable cause) {
        super(message, cause);
    }
}
