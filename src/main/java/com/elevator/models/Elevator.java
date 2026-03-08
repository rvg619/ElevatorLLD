package com.elevator.models;

import com.elevator.enums.Direction;
import com.elevator.enums.ElevatorState;
import com.elevator.interfaces.ElevatorObserver;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Elevator {
    private final int id;
    private final int maxFloor;
    private final int minFloor;
    private final int capacity;
    
    private volatile int currentFloor;
    private volatile ElevatorState state;
    private volatile Direction direction;
    private volatile int currentLoad;
    
    // Thread-safe collections for requests
    private final Set<Integer> upRequests = ConcurrentHashMap.newKeySet();
    private final Set<Integer> downRequests = ConcurrentHashMap.newKeySet();
    private final List<ElevatorObserver> observers = new ArrayList<>();
    
    public Elevator(int id, int minFloor, int maxFloor, int capacity) {
        this.id = id;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        this.capacity = capacity;
        this.currentFloor = minFloor; // Start at ground floor
        this.state = ElevatorState.IDLE;
        this.direction = Direction.IDLE;
        this.currentLoad = 0;
    }
    
    public synchronized void addRequest(Request request) {
        if (request.getType() == Request.RequestType.INTERNAL) {
            // Internal request - passenger already in elevator
            int destination = request.getDestinationFloor();
            if (destination > currentFloor) {
                upRequests.add(destination);
            } else if (destination < currentFloor) {
                downRequests.add(destination);
            }
        } else {
            // External request - someone calling elevator
            int floor = request.getSourceFloor();
            if (request.getDirection() == Direction.UP) {
                upRequests.add(floor);
            } else {
                downRequests.add(floor);
            }
        }
        
        // Wake up elevator if idle
        if (state == ElevatorState.IDLE) {
            processRequests();
        }
    }
    
    public synchronized void processRequests() {
        if (hasRequests()) {
            determineDirection();
            moveElevator();
        } else {
            setState(ElevatorState.IDLE);
            setDirection(Direction.IDLE);
        }
    }
    
    private void determineDirection() {
        if (direction == Direction.UP || direction == Direction.IDLE) {
            if (!upRequests.isEmpty() && hasUpwardRequests()) {
                setDirection(Direction.UP);
            } else if (!downRequests.isEmpty()) {
                setDirection(Direction.DOWN);
            } else {
                setDirection(Direction.IDLE);
            }
        } else if (direction == Direction.DOWN) {
            if (!downRequests.isEmpty() && hasDownwardRequests()) {
                setDirection(Direction.DOWN);
            } else if (!upRequests.isEmpty()) {
                setDirection(Direction.UP);
            } else {
                setDirection(Direction.IDLE);
            }
        }
    }
    
    private boolean hasUpwardRequests() {
        return upRequests.stream().anyMatch(floor -> floor > currentFloor);
    }
    
    private boolean hasDownwardRequests() {
        return downRequests.stream().anyMatch(floor -> floor < currentFloor);
    }
    
    private void moveElevator() {
        if (direction == Direction.UP) {
            setState(ElevatorState.MOVING_UP);
            moveUp();
        } else if (direction == Direction.DOWN) {
            setState(ElevatorState.MOVING_DOWN);
            moveDown();
        }
    }
    
    private void moveUp() {
        // Simulate movement time
        try {
            Thread.sleep(1000); // 1 second per floor
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        currentFloor++;
        notifyFloorReached();
        
        if (upRequests.contains(currentFloor)) {
            stopAtFloor();
            upRequests.remove(currentFloor);
        }
        
        if (currentFloor < maxFloor && hasUpwardRequests()) {
            moveUp();
        } else {
            processRequests();
        }
    }
    
    private void moveDown() {
        // Simulate movement time
        try {
            Thread.sleep(1000); // 1 second per floor
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        currentFloor--;
        notifyFloorReached();
        
        if (downRequests.contains(currentFloor)) {
            stopAtFloor();
            downRequests.remove(currentFloor);
        }
        
        if (currentFloor > minFloor && hasDownwardRequests()) {
            moveDown();
        } else {
            processRequests();
        }
    }
    
    private void stopAtFloor() {
        setState(ElevatorState.DOOR_OPENING);
        
        // Simulate door operations
        try {
            Thread.sleep(500); // Door opening time
            setState(ElevatorState.DOOR_OPEN);
            Thread.sleep(2000); // Door stays open
            setState(ElevatorState.DOOR_CLOSING);
            Thread.sleep(500); // Door closing time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public boolean hasRequests() {
        return !upRequests.isEmpty() || !downRequests.isEmpty();
    }
    
    public boolean canTakeRequest(Request request) {
        if (currentLoad >= capacity) return false;
        
        // LOOK algorithm - can take request if going in same direction
        if (request.getType() == Request.RequestType.EXTERNAL) {
            int floor = request.getSourceFloor();
            Direction reqDirection = request.getDirection();
            
            if (direction == Direction.IDLE) return true;
            
            if (direction == reqDirection) {
                if (direction == Direction.UP && floor >= currentFloor) return true;
                if (direction == Direction.DOWN && floor <= currentFloor) return true;
            }
        }
        
        return direction == Direction.IDLE;
    }
    
    public int getDistanceToFloor(int floor) {
        return Math.abs(currentFloor - floor);
    }
    
    public void addObserver(ElevatorObserver observer) {
        observers.add(observer);
    }
    
    private void setState(ElevatorState newState) {
        this.state = newState;
        observers.forEach(observer -> 
            observer.onElevatorStateChanged(id, state.toString()));
    }
    
    private void setDirection(Direction newDirection) {
        this.direction = newDirection;
    }
    
    private void notifyFloorReached() {
        observers.forEach(observer -> observer.onFloorReached(id, currentFloor));
    }
    
    // Getters
    public int getId() { return id; }
    public int getCurrentFloor() { return currentFloor; }
    public ElevatorState getState() { return state; }
    public Direction getDirection() { return direction; }
    public int getCurrentLoad() { return currentLoad; }
    public int getCapacity() { return capacity; }
    
    @Override
    public String toString() {
        return String.format("Elevator{id=%d, floor=%d, state=%s, direction=%s, load=%d/%d}", 
                           id, currentFloor, state, direction, currentLoad, capacity);
    }
}