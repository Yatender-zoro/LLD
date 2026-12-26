import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Main {
     public static void main(String[] args) {

        ParkingSpot s1 = new ParkingSpot();
        s1.spotType = SpotType.COMPACT;

        ParkingSpot s2 = new ParkingSpot();
        s2.spotType = SpotType.LARGE;

        ArrayList<ParkingSpot> spots = new ArrayList<>();
        spots.add(s1);
        spots.add(s2);

        ParkingFloor floor = new ParkingFloor("F1", spots);

        ArrayList<ParkingFloor> floors = new ArrayList<>();
        floors.add(floor);

        ParkingStrategy strategy = new FirstAvailableStrategy();
        ParkingLot lot = new ParkingLot(floors,strategy);

        PricingStrategy pricing = new HourlyPricingStrategy();
        ParkingService service = new ParkingService(lot, pricing);

        Vehicle car = new Car("HR1201");

        ParkingTicket ticket = service.parkVehicle(car);

        if (ticket != null) {
            System.out.println("Car parked!");
        }
        
        double fare = service.unParkVehicle(ticket);
        System.out.println(fare);
        try {
            System.out.println(service.unParkVehicle(ticket));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

    }
}

interface Vehicle{
    String getVehicleNo();
    VehicleType getvehicleType();
}
enum VehicleType{
    Car,
    Bike,
    Truck
}
enum SpotType {
    MOTORCYCLE,
    COMPACT,
    LARGE
}

abstract class MakeVehicle implements  Vehicle{
    private final String vehicleNo;
    private final VehicleType type;
    public MakeVehicle(String vehicleNo,VehicleType vehicleType){
        type = vehicleType;
        this.vehicleNo = vehicleNo;
    }
    public String getVehicleNo(){
        return vehicleNo;
    }
    public VehicleType getvehicleType(){
        return type;
    }
}

class Car extends MakeVehicle {
    public Car(String vehicleNo){
        super(vehicleNo,VehicleType.Car);
    }
}
class Bike extends MakeVehicle {
    public Bike(String vehicleNo){
        super(vehicleNo,VehicleType.Bike);
    }
}
class Truck extends MakeVehicle {
    public Truck(String vehicleNo){
        super(vehicleNo,VehicleType.Truck);
    }
}

class ParkingSpot{
    boolean isEmpty=true;
    SpotType spotType;
    Vehicle currentVehicle;

    public boolean canFit(Vehicle vehicle){
        VehicleType type = vehicle.getvehicleType();
        if(spotType == SpotType.MOTORCYCLE){
            if(type == VehicleType.Bike) return true;
        }
        
        else if(spotType == SpotType.COMPACT){
            if(type == VehicleType.Bike || type==VehicleType.Car) return true;
        }
        else return true;
        return false;
    }

    public synchronized  boolean parkVehicle(Vehicle vehicle) {
        if (!isEmpty || !canFit(vehicle)) return false;

        currentVehicle = vehicle;
        isEmpty = false;
        return true;
    }
    public void removeVehicle(){
        if(isEmpty) return;
        isEmpty = true;
        currentVehicle = null;
        System.out.println("Vehicle removed successfully");
    }
}

class ParkingFloor{
    String floorNo;
    ArrayList<ParkingSpot> parkingSpots;
    public ParkingFloor(String floorNo, ArrayList<ParkingSpot> parkingSpots) {
        this.floorNo = floorNo;
        this.parkingSpots = parkingSpots;
    }
    public ParkingSpot findAvailableSpot(Vehicle vehicle) {
        for (ParkingSpot spot : parkingSpots) {
            if (spot.isEmpty && spot.canFit(vehicle)) {
                return spot;
            }
        }
        return null;
    }
}

class ParkingLot{
    ArrayList<ParkingFloor> parkingFloors;
    ParkingStrategy parkingStrategy;
    
    public ParkingLot(ArrayList<ParkingFloor> floors,ParkingStrategy parkingStrategy){
        parkingFloors = floors;
        this.parkingStrategy = parkingStrategy;
    }
    public ParkingSpot findSpot(Vehicle vehicle) {
       return parkingStrategy.findSpot(vehicle,parkingFloors);
    }
}
interface PricingStrategy {
    double calculateFare(ParkingTicket ticket);
}
class HourlyPricingStrategy implements PricingStrategy {
    public double calculateFare(ParkingTicket ticket) {
        Duration duration = Duration.between(ticket.entryTime, LocalDateTime.now());
        long hours = (long) Math.ceil(duration.toMinutes() / 60.0);
        return hours*30+5;
    }
}
class ParkingTicket{
    LocalDateTime entryTime;
    Vehicle vehicle;
    ParkingSpot spot;
    boolean active = true;

    public ParkingTicket(Vehicle vehicle,ParkingSpot spot){
        this.entryTime = LocalDateTime.now();
        this.spot = spot;
        this.vehicle = vehicle;
    }
}

class ParkingService{
    ParkingLot parkingLot;
    PricingStrategy pricingStrategy;


    public ParkingService(ParkingLot parkingLot,PricingStrategy pricingStrategy){
        this.parkingLot = parkingLot;
        this.pricingStrategy = pricingStrategy;

    }
    public ParkingTicket parkVehicle(Vehicle vehicle) {
        ParkingSpot spot = parkingLot.findSpot(vehicle);
        if (spot == null) {
            System.out.println("No parking available");
            return null;
        }
        if (!spot.parkVehicle(vehicle)) {
            System.out.println("Spot is already occupied");
            return null;
        }
        return new ParkingTicket(vehicle, spot);
    }
    public double unParkVehicle(ParkingTicket ticket) {
        if(!ticket.active){
            throw new IllegalArgumentException("Ticket is already expired");
        }
        double fare = pricingStrategy.calculateFare(ticket);
        ticket.spot.removeVehicle();
        ticket.active = false;
        return fare;
    }
}

interface ParkingStrategy {
    ParkingSpot findSpot(Vehicle vehicle, ArrayList<ParkingFloor> floors);
}
class FirstAvailableStrategy implements ParkingStrategy {
    public ParkingSpot findSpot(Vehicle vehicle, ArrayList<ParkingFloor> floors) {
        for (ParkingFloor floor : floors) {
            ParkingSpot spot = floor.findAvailableSpot(vehicle);
            if (spot != null) return spot;
        }
        return null;
    }
}