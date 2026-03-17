import java.util.*;

/**
 * Reservation - Extended with booking details
 */
record Reservation(String reservationId, String guestName, String roomType) {

    public void display() {
        System.out.println("ID: " + reservationId +
                " | Guest: " + guestName +
                " | Room: " + roomType);
    }
}

/**
 * BookingHistory - Stores confirmed bookings
 */
class BookingHistory {

    // List preserves insertion order
    private final List<Reservation> history = new ArrayList<>();

    // Add confirmed booking
    public void addReservation(Reservation r) {
        history.add(r);
    }

    // Retrieve all bookings (read-only usage)
    public List<Reservation> getAllReservations() {
        return history;
    }

    // Display history
    public void displayHistory() {
        System.out.println("\n===== BOOKING HISTORY =====");

        for (Reservation r : history) {
            r.display();
        }

        System.out.println("===========================");
    }
}

/**
 * BookingReportService - Generates reports
 */
record BookingReportService(BookingHistory history) {

    // Generate summary report
    public void generateSummaryReport() {

        System.out.println("\n===== BOOKING SUMMARY REPORT =====");

        List<Reservation> reservations = history.getAllReservations();

        System.out.println("Total Bookings: " + reservations.size());

        // Count bookings by room type
        Map<String, Integer> countMap = new HashMap<>();

        for (Reservation r : reservations) {
            countMap.put(r.roomType(),
                    countMap.getOrDefault(r.roomType(), 0) + 1);
        }

        System.out.println("\nBookings by Room Type:");
        for (String type : countMap.keySet()) {
            System.out.println(type + " -> " + countMap.get(type));
        }

        System.out.println("==================================");
    }
}

/**
 * Demo Main Class
 */
public class HotelBookingApp {

    public static void main(String[] args) {

        // Initialize history
        BookingHistory history = new BookingHistory();

        // Simulate confirmed bookings (from BookingService)
        history.addReservation(new Reservation("SI1", "Swarali", "Single Room"));
        history.addReservation(new Reservation("SI2", "Aditya", "Single Room"));
        history.addReservation(new Reservation("SU3", "Shaurya", "Suite Room"));

        // Admin views history
        history.displayHistory();

        // Generate report
        BookingReportService reportService = new BookingReportService(history);
        reportService.generateSummaryReport();

        // NOTE:
        // No modification to stored data during reporting ✅
    }
}