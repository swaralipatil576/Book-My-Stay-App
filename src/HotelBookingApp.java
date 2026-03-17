import java.util.*;

/**
 * Reservation
 */
class Reservation {
    private String reservationId;
    private String guestName;
    private String roomType;
    private boolean active; // to prevent double cancellation

    public Reservation(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
        this.active = true;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getRoomType() {
        return roomType;
    }

    public boolean isActive() {
        return active;
    }

    public void cancel() {
        this.active = false;
    }

    public void display() {
        System.out.println(reservationId + " | " + guestName +
                " | " + roomType + " | Active: " + active);
    }
}

/**
 * Inventory
 */
class RoomInventory {
    private Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 1);
        inventory.put("Double Room", 1);
    }

    public void increment(String type) {
        inventory.put(type, inventory.getOrDefault(type, 0) + 1);
    }

    public void display() {
        System.out.println("\nInventory:");
        for (String key : inventory.keySet()) {
            System.out.println(key + " -> " + inventory.get(key));
        }
    }
}

/**
 * BookingHistory
 */
class BookingHistory {
    private List<Reservation> history = new ArrayList<>();

    public void add(Reservation r) {
        history.add(r);
    }

    public Reservation findById(String id) {
        for (Reservation r : history) {
            if (r.getReservationId().equals(id)) {
                return r;
            }
        }
        return null;
    }

    public void display() {
        System.out.println("\nBooking History:");
        for (Reservation r : history) {
            r.display();
        }
    }
}

/**
 * CancellationService - Handles rollback
 */
class CancellationService {

    private RoomInventory inventory;
    private BookingHistory history;

    // Stack for rollback tracking
    private Stack<String> rollbackStack = new Stack<>();

    public CancellationService(RoomInventory inventory, BookingHistory history) {
        this.inventory = inventory;
        this.history = history;
    }

    public void cancelBooking(String reservationId) {

        System.out.println("\nProcessing cancellation for: " + reservationId);

        // Validate existence
        Reservation r = history.findById(reservationId);

        if (r == null) {
            System.out.println("❌ Reservation not found.");
            return;
        }

        // Prevent double cancellation
        if (!r.isActive()) {
            System.out.println("❌ Booking already cancelled.");
            return;
        }

        // Step 1: Record rollback (LIFO)
        rollbackStack.push(reservationId);

        // Step 2: Restore inventory
        inventory.increment(r.getRoomType());

        // Step 3: Mark as cancelled
        r.cancel();

        System.out.println("✅ Booking cancelled successfully.");
    }

    public void displayRollbackStack() {
        System.out.println("\nRollback Stack: " + rollbackStack);
    }
}

/**
 * Main
 */
public class HotelBookingApp {

    public static void main(String[] args) {

        // Setup
        RoomInventory inventory = new RoomInventory();
        BookingHistory history = new BookingHistory();

        // Simulate confirmed bookings
        Reservation r1 = new Reservation("SI1", "Swarali", "Single Room");
        Reservation r2 = new Reservation("DO2", "Aditya", "Double Room");

        history.add(r1);
        history.add(r2);

        // Cancellation service
        CancellationService cancelService =
                new CancellationService(inventory, history);

        // Valid cancellation
        cancelService.cancelBooking("SI1");

        // Duplicate cancellation
        cancelService.cancelBooking("SI1");

        // Invalid ID
        cancelService.cancelBooking("XX9");

        // Final state
        history.display();
        inventory.display();
        cancelService.displayRollbackStack();
    }
}
