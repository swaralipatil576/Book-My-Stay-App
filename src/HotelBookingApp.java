import java.util.*;

/**
 * AddOnService - Represents an optional service
 */
record AddOnService(String name, double price) {
}

/**
 * AddOnServiceManager
 * <p>
 * Manages mapping of reservationId -> list of services
 */
class AddOnServiceManager {

    // One-to-many mapping
    private final Map<String, List<AddOnService>> serviceMap = new HashMap<>();

    // Add service to a reservation
    public void addService(String reservationId, AddOnService service) {

        serviceMap.putIfAbsent(reservationId, new ArrayList<>());
        serviceMap.get(reservationId).add(service);

        System.out.println("Added service: " + service.name() +
                " to Reservation ID: " + reservationId);
    }

    // Get services for a reservation
    public List<AddOnService> getServices(String reservationId) {
        return serviceMap.getOrDefault(reservationId, new ArrayList<>());
    }

    // Calculate total add-on cost
    public double calculateTotalCost(String reservationId) {

        double total = 0;
        List<AddOnService> services = getServices(reservationId);

        for (AddOnService s : services) {
            total += s.price();
        }

        return total;
    }

    // Display services
    public void displayServices(String reservationId) {

        System.out.println("\nServices for Reservation ID: " + reservationId);

        List<AddOnService> services = getServices(reservationId);

        if (services.isEmpty()) {
            System.out.println("No add-on services selected.");
            return;
        }

        for (AddOnService s : services) {
            System.out.println("- " + s.name() + " (₹" + s.price() + ")");
        }

        System.out.println("Total Add-On Cost: ₹" + calculateTotalCost(reservationId));
    }
}

/**
 * Demo Main Class
 */
public class HotelBookingApp {

    public static void main(String[] args) {

        // Assume reservation already created (from BookingService)
        String reservationId = "SI1";

        // Initialize service manager
        AddOnServiceManager manager = new AddOnServiceManager();

        // Available services
        AddOnService wifi = new AddOnService("WiFi", 500);
        AddOnService breakfast = new AddOnService("Breakfast", 300);
        AddOnService spa = new AddOnService("Spa", 1500);

        // Guest selects services
        manager.addService(reservationId, wifi);
        manager.addService(reservationId, breakfast);
        manager.addService(reservationId, spa);

        // Display selected services and cost
        manager.displayServices(reservationId);

        // NOTE:
        // No booking logic modified ✅
        // No inventory change ✅
    }
}