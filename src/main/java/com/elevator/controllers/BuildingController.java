package com.elevator.controllers;

import com.elevator.models.Elevator;
import com.elevator.models.Request;
import com.elevator.strategies.ElevatorDispatchStrategy;
import com.elevator.strategies.OptimalDispatchStrategy;
import com.elevator.interfaces.ElevatorObserver;
import java.util.*;
import java.util.concurrent.*;

public class BuildingController implements ElevatorObserver {
    private static BuildingController instance;
    
    private final List<Elevator> elevators;
    private final int minFloor;
    private final int maxFloor;
    private ElevatorDispatchStrategy dispatchStrategy;
    
    // Thread pool for handling elevator operations
    private final ExecutorService elevatorThreadPool;
    
    // Request queue for external requests
    private final BlockingQueue<Request> pendingRequests;
    
    private BuildingController(int numElevators, int minFloor, int maxFloor, int elevatorCapacity) {
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        this.elevators = new ArrayList<>();
        this.dispatchStrategy = new OptimalDispatchStrategy();
        this.elevatorThreadPool = Executors.newFixedThreadPool(numElevators);
        this.pendingRequests = new LinkedBlockingQueue<>();
        
        // Initialize elevators
        for (int i = 0; i < numElevators; i++) {
            Elevator elevator = new Elevator(i + 1, minFloor, maxFloor, elevatorCapacity);
            elevator.addObserver(this);
            elevators.add(elevator);
        }
        
        // Start request processor thread
        startRequestProcessor();
    }
    
    public static synchronized BuildingController getInstance(int numElevators, int minFloor, int maxFloor, int elevatorCapacity) {
        if (instance == null) {
            instance = new BuildingController(numElevators, minFloor, maxFloor, elevatorCapacity);
        }
        return instance;
    }
    
    public static BuildingController getInstance() {
        if (instance == null) {
            throw new IllegalStateException("BuildingController not initialized. Call getInstance with parameters first.");
        }
        return instance;
    }
    
    public void requestElevator(int floor, com.elevator.enums.Direction direction) {
        if (!isValidFloor(floor)) {
            throw new IllegalArgumentException("Invalid floor: " + floor);
        }
        
        Request request = new Request(floor, direction);
        try {
            pendingRequests.put(request);
            System.out.println("External request added: " + request);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public void requestElevator(int sourceFloor, int destinationFloor) {
        if (!isValidFloor(sourceFloor) || !isValidFloor(destinationFloor)) {
            throw new IllegalArgumentException("Invalid floors: " + sourceFloor + " to " + destinationFloor);
        }
        
        if (sourceFloor == destinationFloor) {
            return; // No need to move
        }
        
        Request request = new Request(sourceFloor, destinationFloor, Request.RequestType.INTERNAL);
        
        // Find elevator at source floor or dispatch one
        Elevator elevator = findElevatorAtFloor(sourceFloor);
        if (elevator != null) {
            elevator.addRequest(request);
        } else {
            try {
                pendingRequests.put(request);
                System.out.println("Internal request added to queue: " + request);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    private void startRequestProcessor() {
        Thread requestProcessor = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Request request = pendingRequests.take();
                    processRequest(request);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        requestProcessor.setDaemon(true);
        requestProcessor.start();
    }
    
    private void processRequest(Request request) {
        Elevator selectedElevator = dispatchStrategy.selectElevator(elevators, request);
        
        if (selectedElevator != null) {
            // Submit elevator operation to thread pool
            elevatorThreadPool.submit(() -> {
                selectedElevator.addRequest(request);
            });
            System.out.println("Request assigned to Elevator " + selectedElevator.getId() + ": " + request);
        } else {
            System.out.println("No available elevator for request: " + request);
            // Could implement retry logic here
        }
    }
    
    private Elevator findElevatorAtFloor(int floor) {
        return elevators.stream()
                .filter(elevator -> elevator.getCurrentFloor() == floor && 
                                  elevator.getState() == com.elevator.enums.ElevatorState.IDLE)
                .findFirst()
                .orElse(null);
    }
    
    public void setDispatchStrategy(ElevatorDispatchStrategy strategy) {
        this.dispatchStrategy = strategy;
    }
    
    public List<Elevator> getElevators() {
        return new ArrayList<>(elevators);
    }
    
    public void displayStatus() {
        System.out.println("\n=== Building Elevator Status ===");
        for (Elevator elevator : elevators) {
            System.out.println(elevator);
        }
        System.out.println("Pending requests: " + pendingRequests.size());
        System.out.println("===============================\n");
    }
    
    private boolean isValidFloor(int floor) {
        return floor >= minFloor && floor <= maxFloor;
    }
    
    // ElevatorObserver implementation
    @Override
    public void onRequestCompleted(Request request) {
        System.out.println("Request completed: " + request);
    }
    
    @Override
    public void onElevatorStateChanged(int elevatorId, String state) {
        System.out.println("Elevator " + elevatorId + " state changed to: " + state);
    }
    
    @Override
    public void onFloorReached(int elevatorId, int floor) {
        System.out.println("Elevator " + elevatorId + " reached floor: " + floor);
    }
    
    public void shutdown() {
        elevatorThreadPool.shutdown();
        try {
            if (!elevatorThreadPool.awaitTermination(5, TimeUnit.SECONDS)) {
                elevatorThreadPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            elevatorThreadPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}