import java.util.*;

/**
 * Custom Exception - Invalid Booking
 */
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

/**
 * Reservation
 */
record Reservation(String guestName, String roomType) {
}

/**
 * RoomInventory
 */
class RoomInventory {
    private final Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 1);
    }

    public int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, -1);
    }

    public void decrement(String roomType) throws InvalidBookingException {
        int current = getAvailability(roomType);

        if (current <= 0) {
            throw new InvalidBookingException("No available rooms for: " + roomType);
        }

        inventory.put(roomType, current - 1);
    }

    public boolean isValidRoomType(String roomType) {
        return inventory.containsKey(roomType);
    }
}

/**
 * Validator - Fail Fast Validation
 */
class BookingValidator {

    public static void validate(Reservation r, RoomInventory inventory)
            throws InvalidBookingException {

        // Validate guest name
        if (r.guestName() == null || r.guestName().isEmpty()) {
            throw new InvalidBookingException("Guest name cannot be empty.");
        }

        // Validate room type
        if (!inventory.isValidRoomType(r.roomType())) {
            throw new InvalidBookingException("Invalid room type: " + r.roomType());
        }

        // Validate availability
        if (inventory.getAvailability(r.roomType()) <= 0) {
            throw new InvalidBookingException("Room not available: " + r.roomType());
        }
    }
}

/**
 * BookingService with Validation
 */
record BookingService(RoomInventory inventory) {

    public void processBooking(Reservation r) {

        try {
            // FAIL FAST validation
            BookingValidator.validate(r, inventory);

            // If validation passes → proceed
            inventory.decrement(r.roomType());

            System.out.println("✅ Booking successful for " + r.guestName() +
                    " (" + r.roomType() + ")");

        } catch (InvalidBookingException e) {
            // Graceful failure
            System.out.println("❌ Booking failed: " + e.getMessage());
        }
    }
}

/**
 * Main Class
 */
public class HotelBookingApp {

    public static void main(String[] args) {

        RoomInventory inventory = new RoomInventory();
        BookingService service = new BookingService(inventory);

        // Test cases
        Reservation r1 = new Reservation("Swarali", "Single Room"); // valid
        Reservation r2 = new Reservation("", "Double Room");        // invalid name
        Reservation r3 = new Reservation("Aditya", "Suite Room");   // invalid type
        Reservation r4 = new Reservation("Krish", "Double Room");   // valid
        Reservation r5 = new Reservation("Shaurya", "Double Room"); // no availability

        service.processBooking(r1);
        service.processBooking(r2);
        service.processBooking(r3);
        service.processBooking(r4);
        service.processBooking(r5);

        // System continues running ✅
    }
}