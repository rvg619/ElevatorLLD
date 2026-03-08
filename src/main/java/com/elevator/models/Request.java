package com.elevator.models;

import com.elevator.enums.Direction;

public class Request {
    private final int sourceFloor;
    private final int destinationFloor;
    private final Direction direction;
    private final long timestamp;
    private final RequestType type;
    
    public enum RequestType {
        INTERNAL, // Request from inside elevator (button pressed)
        EXTERNAL  // Request from floor (call button pressed)
    }
    
    public Request(int sourceFloor, int destinationFloor, RequestType type) {
        this.sourceFloor = sourceFloor;
        this.destinationFloor = destinationFloor;
        this.type = type;
        this.timestamp = System.currentTimeMillis();
        this.direction = destinationFloor > sourceFloor ? Direction.UP : Direction.DOWN;
    }
    
    // Constructor for external requests (only source floor and direction)
    public Request(int sourceFloor, Direction direction) {
        this.sourceFloor = sourceFloor;
        this.destinationFloor = -1; // Will be set later when passenger enters
        this.direction = direction;
        this.type = RequestType.EXTERNAL;
        this.timestamp = System.currentTimeMillis();
    }
    
    public int getSourceFloor() { return sourceFloor; }
    public int getDestinationFloor() { return destinationFloor; }
    public Direction getDirection() { return direction; }
    public long getTimestamp() { return timestamp; }
    public RequestType getType() { return type; }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Request request = (Request) obj;
        return sourceFloor == request.sourceFloor && 
               destinationFloor == request.destinationFloor &&
               direction == request.direction;
    }
    
    @Override
    public int hashCode() {
        return sourceFloor * 31 + destinationFloor * 17 + direction.hashCode();
    }
    
    @Override
    public String toString() {
        return String.format("Request{from=%d, to=%d, dir=%s, type=%s}", 
                           sourceFloor, destinationFloor, direction, type);
    }
}