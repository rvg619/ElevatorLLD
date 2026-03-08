package com.elevator.strategies;

import com.elevator.models.Elevator;
import com.elevator.models.Request;
import com.elevator.enums.ElevatorState;
import java.util.List;

public class OptimalDispatchStrategy implements ElevatorDispatchStrategy {
    
    @Override
    public Elevator selectElevator(List<Elevator> elevators, Request request) {
        Elevator bestElevator = null;
        double bestScore = Double.MAX_VALUE;
        
        for (Elevator elevator : elevators) {
            if (elevator.getState() == ElevatorState.OUT_OF_SERVICE) {
                continue;
            }
            
            double score = calculateScore(elevator, request);
            if (score < bestScore) {
                bestScore = score;
                bestElevator = elevator;
            }
        }
        
        return bestElevator;
    }
    
    private double calculateScore(Elevator elevator, Request request) {
        double score = 0.0;
        
        // Distance factor (closer is better)
        int distance = elevator.getDistanceToFloor(request.getSourceFloor());
        score += distance * 10.0;
        
        // Load factor (less loaded is better)
        double loadRatio = (double) elevator.getCurrentLoad() / elevator.getCapacity();
        score += loadRatio * 50.0;
        
        // Direction alignment bonus
        if (elevator.canTakeRequest(request)) {
            score -= 20.0; // Bonus for being able to serve request efficiently
        }
        
        // Idle elevator bonus
        if (elevator.getState() == ElevatorState.IDLE) {
            score -= 15.0;
        }
        
        // Penalty for busy elevators
        if (elevator.hasRequests()) {
            score += 25.0;
        }
        
        return score;
    }
}