import java.util.*;

/**
 * Reservation - Represents a booking request
 */
record Reservation(String guestName, String roomType) {
}

/**
 * BookingRequestQueue - FIFO Queue
 */
class BookingRequestQueue {
    private final Queue<Reservation> queue = new LinkedList<>();

    public void addRequest(Reservation r) {
        queue.offer(r);
    }

    public Reservation getNextRequest() {
        return queue.poll(); // removes from queue (FIFO)
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}

/**
 * RoomInventory - Centralized availability
 */
class RoomInventory {
    private final Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 1);
        inventory.put("Suite Room", 1);
    }

    public int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    public void decrement(String roomType) {
        inventory.put(roomType, getAvailability(roomType) - 1);
    }

    public void displayInventory() {
        System.out.println("\nCurrent Inventory:");
        for (String key : inventory.keySet()) {
            System.out.println(key + " -> " + inventory.get(key));
        }
    }
}

/**
 * BookingService - Handles allocation safely
 */
class BookingService {

    private final RoomInventory inventory;

    // Prevent duplicate room IDs
    private final Set<String> allocatedRoomIds = new HashSet<>();

    // Track room type -> allocated IDs
    private final Map<String, Set<String>> allocationMap = new HashMap<>();

    // Counter for unique ID generation
    private int roomCounter = 1;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public void processBooking(Reservation r) {

        String type = r.roomType();

        System.out.println("\nProcessing request for " + r.guestName());

        // Check availability
        if (inventory.getAvailability(type) <= 0) {
            System.out.println("❌ No rooms available for " + type);
            return;
        }

        // Generate unique room ID
        String roomId = type.replace(" ", "").substring(0, 2).toUpperCase() + roomCounter++;

        // Ensure uniqueness (Set check)
        if (allocatedRoomIds.contains(roomId)) {
            System.out.println("⚠️ Duplicate ID detected! Allocation failed.");
            return;
        }

        // Allocate room (atomic step)
        allocatedRoomIds.add(roomId);

        allocationMap.putIfAbsent(type, new HashSet<>());
        allocationMap.get(type).add(roomId);

        // Update inventory immediately
        inventory.decrement(type);

        // Confirm booking
        System.out.println("✅ Booking Confirmed!");
        System.out.println("Guest: " + r.guestName());
        System.out.println("Room Type: " + type);
        System.out.println("Assigned Room ID: " + roomId);
    }

    public void displayAllocations() {
        System.out.println("\n===== ALLOCATED ROOMS =====");
        for (String type : allocationMap.keySet()) {
            System.out.println(type + " -> " + allocationMap.get(type));
        }
        System.out.println("===========================");
    }
}

/**
 * Main Application
 */
public class HotelBookingApp {

    public static void main(String[] args) {

        // Initialize components
        RoomInventory inventory = new RoomInventory();
        BookingRequestQueue queue = new BookingRequestQueue();
        BookingService bookingService = new BookingService(inventory);

        // Add requests (FIFO)
        queue.addRequest(new Reservation("Swarali", "Single Room"));
        queue.addRequest(new Reservation("Aditya", "Single Room"));
        queue.addRequest(new Reservation("Krish", "Single Room")); // should fail
        queue.addRequest(new Reservation("Shaurya", "Suite Room"));

        // Process queue
        while (!queue.isEmpty()) {
            Reservation r = queue.getNextRequest();
            bookingService.processBooking(r);
        }

        // Final state
        bookingService.displayAllocations();
        inventory.displayInventory();
    }
}
}