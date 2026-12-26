# Parking Lot Management System (LLD)

A Java-based Low-Level Design implementation of a multi-floor parking lot. The project demonstrates object-oriented design principles and the Strategy Pattern through vehicle allocation and parking fee calculation.

## Features

- Supports multiple parking floors.
- Supports three vehicle types: Bike, Car, and Truck.
- Supports three parking spot types: Motorcycle, Compact, and Large.
- Automatically finds a suitable available parking spot.
- Issues a parking ticket when a vehicle enters.
- Calculates parking fees based on parking duration.
- Releases the parking spot when a vehicle exits.
- Prevents double parking on the same spot using synchronization.
- Prevents reuse of an expired parking ticket.

## Parking Rules

| Vehicle | Motorcycle Spot | Compact Spot | Large Spot |
|---|---|---|---|
| Bike | Yes | Yes | Yes |
| Car | No | Yes | Yes |
| Truck | No | No | Yes |

## Design Overview

The system is organized around the following components:

- **Vehicle:** Interface implemented by Bike, Car, and Truck.
- **ParkingSpot:** Maintains occupancy and checks vehicle compatibility.
- **ParkingFloor:** Manages parking spots on an individual floor.
- **ParkingLot:** Coordinates multiple floors and delegates spot allocation.
- **ParkingStrategy:** Defines the parking spot allocation strategy.
- **FirstAvailableStrategy:** Selects the first suitable available spot.
- **ParkingTicket:** Stores vehicle, allocated spot, and entry time.
- **PricingStrategy:** Defines the parking fee calculation contract.
- **HourlyPricingStrategy:** Calculates fees based on the parking duration.
- **ParkingService:** Coordinates parking and unparking operations.

## Design Patterns

### Strategy Pattern

Used in two places:

1. **Parking Strategy:** Allows the spot allocation algorithm to be changed independently of the parking lot.
2. **Pricing Strategy:** Allows parking fee calculation to be changed independently of the parking service.

## Technologies

- Java
- Object-Oriented Programming
- Java Collections
- Java Time API
- Synchronization

## Project Structure

```text
ParkingLot/
├── Vehicle.java
├── VehicleType.java
├── SpotType.java
├── ParkingSpot.java
├── ParkingFloor.java
├── ParkingLot.java
├── ParkingStrategy.java
├── FirstAvailableStrategy.java
├── ParkingTicket.java
├── PricingStrategy.java
├── HourlyPricingStrategy.java
├── ParkingService.java
└── Main.java
```

*Adjust the file structure above to match your actual repository.*

## Learning Outcomes

- Applied OOP principles to model a real-world system.
- Practiced separation of responsibilities.
- Used the Strategy Pattern to keep allocation and pricing algorithms interchangeable.
- Handled basic concurrent access to parking spots.
- Implemented ticket-based parking and fee calculation.

## Future Scope

- More advanced parking allocation algorithms.
- Automated testing for edge cases and concurrent operations.
