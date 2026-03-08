package com.elevator.strategies;

import com.elevator.models.Elevator;
import com.elevator.models.Request;
import java.util.List;

public interface ElevatorDispatchStrategy {
    Elevator selectElevator(List<Elevator> elevators, Request request);
}