import java.util.LinkedList;
import java.util.Queue;

/**
 * Reservation
 * <p>
 * Represents a guest's booking request.
 */
record Reservation(String guestName, String roomType) {

    public void display() {
        System.out.println("Guest: " + guestName + " | Requested: " + roomType);
    }
}

/**
 * BookingRequestQueue
 * <p>
 * Handles incoming booking requests using FIFO queue.
 */
class BookingRequestQueue {

    private final Queue<Reservation> queue;

    public BookingRequestQueue() {
        queue = new LinkedList<>();
    }

    // Add request to queue
    public void addRequest(Reservation reservation) {
        queue.offer(reservation); // FIFO insertion
        System.out.println("Request added for " + reservation.guestName());
    }

    // View next request (without removing)
    public Reservation peekNext() {
        return queue.peek();
    }

    // Display all queued requests
    public void displayQueue() {
        System.out.println("\n===== BOOKING REQUEST QUEUE =====");

        for (Reservation r : queue) {
            r.display();
        }

        System.out.println("=================================");
    }
}

/**
 * Main Application
 */
public class HotelBookingApp {

    public static void main(String[] args) {

        // Initialize queue system
        BookingRequestQueue requestQueue = new BookingRequestQueue();

        // Guests submit booking requests
        requestQueue.addRequest(new Reservation("Swarali", "Single Room"));
        requestQueue.addRequest(new Reservation("Aditya", "Double Room"));
        requestQueue.addRequest(new Reservation("Krish", "Suite Room"));
        requestQueue.addRequest(new Reservation("Dishaa", "Single Room"));

        // Display queue (arrival order preserved)
        requestQueue.displayQueue();

        // Peek next request (FIFO check)
        System.out.println("\nNext to be processed:");
        requestQueue.peekNext().display();

        // NOTE: No inventory updates here ✅
    }
}