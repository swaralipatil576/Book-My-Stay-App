/**
 * HotelBookingApp
 * <p>
 * Demonstrates abstraction, inheritance, polymorphism,
 * and simple availability representation in a Hotel Booking system.
 *
 * @author Swarali
 * @version 1.0
 */

// Abstract Class
abstract class Room {
    protected int beds;
    protected double price;
    protected String type;

    // Constructor
    public Room(String type, int beds, double price) {
        this.type = type;
        this.beds = beds;
        this.price = price;
    }

    // Abstract method (must be implemented by subclasses)
    public abstract void displayRoomDetails();
}

// Single Room Class
class SingleRoom extends Room {

    public SingleRoom() {
        super("Single Room", 1, 2000);
    }

    @Override
    public void displayRoomDetails() {
        System.out.println("Room Type: " + type);
        System.out.println("Beds: " + beds);
        System.out.println("Price: ₹" + price);
    }
}

// Double Room Class
class DoubleRoom extends Room {

    public DoubleRoom() {
        super("Double Room", 2, 3500);
    }

    @Override
    public void displayRoomDetails() {
        System.out.println("Room Type: " + type);
        System.out.println("Beds: " + beds);
        System.out.println("Price: ₹" + price);
    }
}

// Suite Room Class
class SuiteRoom extends Room {

    public SuiteRoom() {
        super("Suite Room", 3, 6000);
    }

    @Override
    public void displayRoomDetails() {
        System.out.println("Room Type: " + type);
        System.out.println("Beds: " + beds);
        System.out.println("Price: ₹" + price);
    }
}

// Main Class
public class HotelBookingApp {

    public static void main(String[] args) {

        // Availability (Simple variables)
        int singleAvailable = 5;
        int doubleAvailable = 3;
        int suiteAvailable = 2;

        // Polymorphism (using Room reference)
        Room r1 = new SingleRoom();
        Room r2 = new DoubleRoom();
        Room r3 = new SuiteRoom();

        System.out.println("===== HOTEL ROOM DETAILS =====\n");

        r1.displayRoomDetails();
        System.out.println("Available: " + singleAvailable + "\n");

        r2.displayRoomDetails();
        System.out.println("Available: " + doubleAvailable + "\n");

        r3.displayRoomDetails();
        System.out.println("Available: " + suiteAvailable + "\n");

        System.out.println("================================");
    }
}