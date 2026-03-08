package com.elevator.interfaces;

import com.elevator.models.Request;

public interface ElevatorObserver {
    void onRequestCompleted(Request request);
    void onElevatorStateChanged(int elevatorId, String state);
    void onFloorReached(int elevatorId, int floor);
}