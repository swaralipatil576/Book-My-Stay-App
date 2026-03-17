import java.util.*;

/**
 * Reservation
 */
class Reservation {
    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }
}

/**
 * Thread-Safe Booking Queue
 */
class BookingQueue {
    private Queue<Reservation> queue = new LinkedList<>();

    public synchronized void addRequest(Reservation r) {
        queue.offer(r);
    }

    public synchronized Reservation getRequest() {
        return queue.poll();
    }
}

/**
 * Thread-Safe Inventory
 */
class RoomInventory {
    private Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 2);
    }

    // CRITICAL SECTION
    public synchronized boolean bookRoom(String roomType) {
        int available = inventory.getOrDefault(roomType, 0);

        if (available > 0) {
            // simulate delay (to expose race condition if not synchronized)
            try { Thread.sleep(100); } catch (Exception e) {}

            inventory.put(roomType, available - 1);
            return true;
        }
        return false;
    }

    public void display() {
        System.out.println("\nFinal Inventory: " + inventory);
    }
}

/**
 * Booking Processor (Thread)
 */
class BookingProcessor extends Thread {

    private BookingQueue queue;
    private RoomInventory inventory;

    public BookingProcessor(BookingQueue queue, RoomInventory inventory) {
        this.queue = queue;
        this.inventory = inventory;
    }

    @Override
    public void run() {
        Reservation r;

        while ((r = queue.getRequest()) != null) {

            System.out.println(Thread.currentThread().getName() +
                    " processing " + r.getGuestName());

            // CRITICAL SECTION (safe allocation)
            boolean success = inventory.bookRoom(r.getRoomType());

            if (success) {
                System.out.println("✅ Booking confirmed for " + r.getGuestName());
            } else {
                System.out.println("❌ No room available for " + r.getGuestName());
            }
        }
    }
}

/**
 * Main Class
 */
public class HotelBookingApp {

    public static void main(String[] args) {

        BookingQueue queue = new BookingQueue();
        RoomInventory inventory = new RoomInventory();

        // Simulate multiple users (same time requests)
        queue.addRequest(new Reservation("Swarali", "Single Room"));
        queue.addRequest(new Reservation("Aditya", "Single Room"));
        queue.addRequest(new Reservation("Krish", "Single Room")); // should fail

        // Multiple threads (concurrent processors)
        Thread t1 = new BookingProcessor(queue, inventory);
        Thread t2 = new BookingProcessor(queue, inventory);

        t1.start();
        t2.start();

        // Wait for threads to finish
        try {
            t1.join();
            t2.join();
        } catch (Exception e) {}

        // Final state
        inventory.display();
    }
}