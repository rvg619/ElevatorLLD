# Elevator Low Level Design System

A comprehensive FAANG-level Elevator Management System implemented in Java, demonstrating solid OOP principles, design patterns, and scalable architecture.

## 🏗️ System Architecture

### Key Design Patterns
- **Strategy Pattern**: Pluggable elevator dispatch algorithms
- **Observer Pattern**: Real-time notifications for elevator events
- **Singleton Pattern**: Centralized building controller
- **State Pattern**: Elevator state management

### Core Components

#### Models
- `Elevator`: Individual elevator with LOOK algorithm implementation
- `Request`: Represents internal/external elevator requests

#### Controllers
- `BuildingController`: Central system controller (Singleton)

#### Strategies
- `OptimalDispatchStrategy`: Multi-factor elevator selection
- `NearestElevatorStrategy`: Distance-based elevator selection

#### Enums
- `Direction`: UP, DOWN, IDLE
- `ElevatorState`: IDLE, MOVING_UP, MOVING_DOWN, DOOR_OPENING, etc.

## 🚀 Key Features

### Thread Safety
- Concurrent request handling using thread pools
- Thread-safe collections (ConcurrentHashMap)
- Synchronized elevator operations

### Algorithms
- **LOOK Algorithm**: Efficient elevator scheduling
- **Multi-factor Dispatch**: Distance, load, direction alignment
- **Request Optimization**: Internal vs external request handling

### Scalability
- Configurable number of elevators
- Pluggable dispatch strategies
- Observer pattern for extensibility

## 🎯 FAANG Interview Highlights

### Technical Depth (7/10 Level)
1. **Proper OOP Design**: Encapsulation, inheritance, polymorphism
2. **Design Patterns**: Strategic use of 4+ patterns
3. **Thread Safety**: Producer-consumer pattern, concurrent collections
4. **Algorithm Implementation**: LOOK scheduling algorithm
5. **Extensibility**: Strategy pattern for different algorithms

### System Design Considerations
- **Scalability**: Supports multiple elevators and floors
- **Performance**: Efficient request processing and elevator dispatch
- **Maintainability**: Clean separation of concerns
- **Real-world Simulation**: Door operations, movement time, capacity limits

## 🔧 Usage

### Basic Operations
```java
// Initialize building (3 elevators, floors 0-10, capacity 8)
BuildingController controller = BuildingController.getInstance(3, 0, 10, 8);

// External request (call elevator to floor 5, going up)
controller.requestElevator(5, Direction.UP);

// Internal request (from floor 3 to floor 8)
controller.requestElevator(3, 8);

// Switch dispatch strategy
controller.setDispatchStrategy(new NearestElevatorStrategy());

// Display system status
controller.displayStatus();
```

### Running the Demo
```bash
javac -d . src/main/java/com/elevator/*.java src/main/java/com/elevator/*/*.java
java com.elevator.ElevatorSystemDemo
```

## 📊 System Specifications

- **Floors**: Configurable (default: 0-10)
- **Elevators**: Configurable (default: 3)
- **Capacity**: Configurable per elevator (default: 8)
- **Movement Speed**: 1 second per floor
- **Door Operations**: 0.5s open + 2s hold + 0.5s close

## 🧪 Test Scenarios

The demo includes:
1. **External Requests**: Multiple floor calls
2. **Internal Requests**: Passenger destinations
3. **Strategy Switching**: Runtime algorithm changes
4. **Load Testing**: Concurrent request handling
5. **System Monitoring**: Real-time status display

## 🎯 Interview Performance Metrics

This implementation demonstrates:
- ✅ **Requirements Gathering**: Clarified ambiguities
- ✅ **System Design**: Scalable architecture
- ✅ **OOP Principles**: SOLID compliance
- ✅ **Design Patterns**: Strategic implementation
- ✅ **Thread Safety**: Concurrent operations
- ✅ **Algorithm Design**: LOOK scheduling
- ✅ **Code Quality**: Clean, readable, maintainable
- ✅ **Testing**: Comprehensive demo scenarios

**Estimated Interview Score: 7/10** - Solid implementation with room for advanced features like predictive algorithms or load balancing optimizations.