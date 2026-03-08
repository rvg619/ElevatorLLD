package com.elevator.strategies;

import com.elevator.models.Elevator;
import com.elevator.models.Request;
import com.elevator.enums.ElevatorState;
import java.util.List;

public class NearestElevatorStrategy implements ElevatorDispatchStrategy {
    
    @Override
    public Elevator selectElevator(List<Elevator> elevators, Request request) {
        Elevator bestElevator = null;
        int minDistance = Integer.MAX_VALUE;
        
        for (Elevator elevator : elevators) {
            // Skip out of service elevators
            if (elevator.getState() == ElevatorState.OUT_OF_SERVICE) {
                continue;
            }
            
            // Prioritize elevators that can take the request efficiently
            if (elevator.canTakeRequest(request)) {
                int distance = elevator.getDistanceToFloor(request.getSourceFloor());
                if (distance < minDistance) {
                    minDistance = distance;
                    bestElevator = elevator;
                }
            }
        }
        
        // If no elevator can take request efficiently, find nearest idle elevator
        if (bestElevator == null) {
            for (Elevator elevator : elevators) {
                if (elevator.getState() == ElevatorState.IDLE) {
                    int distance = elevator.getDistanceToFloor(request.getSourceFloor());
                    if (distance < minDistance) {
                        minDistance = distance;
                        bestElevator = elevator;
                    }
                }
            }
        }
        
        return bestElevator;
    }
}