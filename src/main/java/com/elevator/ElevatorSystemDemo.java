package com.elevator;

import com.elevator.controllers.BuildingController;
import com.elevator.enums.Direction;
import com.elevator.strategies.NearestElevatorStrategy;

public class ElevatorSystemDemo {
    
    public static void main(String[] args) {
        System.out.println("🏢 Starting Elevator System Demo...\n");
        
        // Initialize building with 3 elevators, floors 0-10, capacity 8
        BuildingController controller = BuildingController.getInstance(3, 0, 10, 8);
        
        // Demo 1: Basic external requests
        System.out.println("=== Demo 1: External Requests ===");
        controller.requestElevator(5, Direction.UP);
        controller.requestElevator(3, Direction.DOWN);
        controller.requestElevator(7, Direction.UP);
        
        // Wait and show status
        sleep(2000);
        controller.displayStatus();
        
        // Demo 2: Internal requests
        System.out.println("=== Demo 2: Internal Requests ===");
        controller.requestElevator(0, 8);  // Ground to 8th floor
        controller.requestElevator(5, 2);  // 5th to 2nd floor
        controller.requestElevator(3, 9);  // 3rd to 9th floor
        
        sleep(3000);
        controller.displayStatus();
        
        // Demo 3: Switch to nearest elevator strategy
        System.out.println("=== Demo 3: Switching Strategy ===");
        controller.setDispatchStrategy(new NearestElevatorStrategy());
        
        controller.requestElevator(1, Direction.UP);
        controller.requestElevator(9, Direction.DOWN);
        controller.requestElevator(4, 6);
        
        sleep(4000);
        controller.displayStatus();
        
        // Demo 4: Load testing with multiple requests
        System.out.println("=== Demo 4: Load Testing ===");
        for (int i = 0; i < 5; i++) {
            controller.requestElevator(i, Direction.UP);
            controller.requestElevator(10 - i, Direction.DOWN);
            sleep(500);
        }
        
        sleep(5000);
        controller.displayStatus();
        
        // Simulate some time for elevators to complete requests
        System.out.println("🔄 Allowing elevators to complete requests...");
        sleep(10000);
        
        controller.displayStatus();
        System.out.println("✅ Demo completed!");
        
        controller.shutdown();
    }
    
    private static void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}