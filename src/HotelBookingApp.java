import java.io.*;
import java.util.*;

/**
 * Reservation (Serializable)
 */
class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private String reservationId;
    private String guestName;
    private String roomType;

    public Reservation(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getRoomType() {
        return roomType;
    }

    public void display() {
        System.out.println(reservationId + " | " + guestName + " | " + roomType);
    }
}

/**
 * RoomInventory (Serializable)
 */
class RoomInventory implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 1);
    }

    public Map<String, Integer> getInventory() {
        return inventory;
    }

    public void setInventory(Map<String, Integer> inventory) {
        this.inventory = inventory;
    }

    public void display() {
        System.out.println("Inventory: " + inventory);
    }
}

/**
 * BookingHistory (Serializable)
 */
class BookingHistory implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Reservation> history = new ArrayList<>();

    public void add(Reservation r) {
        history.add(r);
    }

    public List<Reservation> getHistory() {
        return history;
    }

    public void display() {
        System.out.println("\nBooking History:");
        for (Reservation r : history) {
            r.display();
        }
    }
}

/**
 * PersistenceService
 */
class PersistenceService {

    private static final String FILE_NAME = "hotel_data.ser";

    // SAVE STATE
    public static void save(RoomInventory inventory, BookingHistory history) {

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {

            oos.writeObject(inventory);
            oos.writeObject(history);

            System.out.println("✅ System state saved successfully.");

        } catch (IOException e) {
            System.out.println("❌ Error saving data: " + e.getMessage());
        }
    }

    // LOAD STATE
    public static Object[] load() {

        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(FILE_NAME))) {

            RoomInventory inventory = (RoomInventory) ois.readObject();
            BookingHistory history = (BookingHistory) ois.readObject();

            System.out.println("✅ System state restored successfully.");
            return new Object[]{inventory, history};

        } catch (FileNotFoundException e) {
            System.out.println("⚠️ No previous data found. Starting fresh.");
        } catch (Exception e) {
            System.out.println("❌ Error loading data. Starting with safe defaults.");
        }

        // fallback (failure tolerance)
        return new Object[]{new RoomInventory(), new BookingHistory()};
    }
}

/**
 * Main Application
 */
public class HotelBookingApp {

    public static void main(String[] args) {

        // LOAD state (startup)
        Object[] data = PersistenceService.load();

        RoomInventory inventory = (RoomInventory) data[0];
        BookingHistory history = (BookingHistory) data[1];

        // Simulate new booking
        Reservation r = new Reservation("SI1", "Swarali", "Single Room");
        history.add(r);

        // Display current state
        inventory.display();
        history.display();

        // SAVE state (shutdown)
        PersistenceService.save(inventory, history);
    }
}
