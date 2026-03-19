import java.util.*;

public class BookMyStayApp {

    private static final String APP_NAME = "Book My Stay - Hotel Booking System";
    private static final String VERSION = "1.0.0";

    public static void main(String[] args) {

        displayWelcomeMessage();

        Room singleRoom = new SingleRoom(1, 2000);
        Room doubleRoom = new DoubleRoom(2, 3500);
        Room suiteRoom = new SuiteRoom(3, 6000);

        RoomInventory inventory = new RoomInventory();

        inventory.addRoomType("Single Room", 5);
        inventory.addRoomType("Double Room", 3);
        inventory.addRoomType("Suite Room", 1);

        SearchService searchService = new SearchService(inventory);

        Queue<Reservation> bookingQueue = new LinkedList<>();
        bookingQueue.add(new Reservation("Alice", "Single Room"));
        bookingQueue.add(new Reservation("Bob", "Double Room"));
        bookingQueue.add(new Reservation("Charlie", "Single Room"));

        BookingService bookingService = new BookingService(inventory);
        BookingHistory bookingHistory = new BookingHistory();
        BookingValidator validator = new BookingValidator(inventory);
        CancellationService cancellationService = new CancellationService(inventory, bookingHistory);

        List<String> bookedRoomIds = new ArrayList<>();

        while (!bookingQueue.isEmpty()) {

            Reservation request = bookingQueue.poll();

            try {
                validator.validate(request);

                String roomId = bookingService.processReservation(request);

                if (roomId != null) {
                    bookingHistory.addRecord(request, roomId);
                    bookedRoomIds.add(roomId);
                }

            } catch (InvalidBookingException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println("\nInventory Before Cancellation\n");
        inventory.displayInventory();

        if (!bookedRoomIds.isEmpty()) {
            String cancelRoomId = bookedRoomIds.get(0);
            System.out.println("\nCancelling Room ID: " + cancelRoomId + "\n");
            cancellationService.cancel(cancelRoomId);
        }

        System.out.println("\nInventory After Cancellation\n");
        inventory.displayInventory();

        System.out.println("\nUpdated Booking History\n");
        bookingHistory.displayHistory();

        System.out.println("\nThank you for using Book My Stay!");
    }

    private static void displayWelcomeMessage() {
        System.out.println("==============================================");
        System.out.println("        Welcome to " + APP_NAME);
        System.out.println("==============================================\n");
    }
}

abstract class Room {

    protected String type;
    protected int beds;
    protected double price;

    public Room(String type, int beds, double price) {
        this.type = type;
        this.beds = beds;
        this.price = price;
    }

    public String getType() {
        return type;
    }
}

class SingleRoom extends Room {
    public SingleRoom(int beds, double price) {
        super("Single Room", beds, price);
    }
}

class DoubleRoom extends Room {
    public DoubleRoom(int beds, double price) {
        super("Double Room", beds, price);
    }
}

class SuiteRoom extends Room {
    public SuiteRoom(int beds, double price) {
        super("Suite Room", beds, price);
    }
}

class RoomInventory {

    private HashMap<String, Integer> inventory;

    public RoomInventory() {
        inventory = new HashMap<>();
    }

    public void addRoomType(String type, int count) {
        inventory.put(type, count);
    }

    public int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }

    public boolean isValidRoomType(String type) {
        return inventory.containsKey(type);
    }

    public void decrementRoom(String type) {
        inventory.put(type, inventory.get(type) - 1);
    }

    public void incrementRoom(String type) {
        inventory.put(type, inventory.get(type) + 1);
    }

    public void displayInventory() {
        for (Map.Entry<String, Integer> e : inventory.entrySet()) {
            System.out.println(e.getKey() + " -> " + e.getValue());
        }
    }
}

class SearchService {

    private RoomInventory inventory;

    public SearchService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public void search(Room room) {
        int available = inventory.getAvailability(room.getType());
        if (available > 0)
            System.out.println(room.getType() + " Available: " + available);
    }
}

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

class BookingService {

    private RoomInventory inventory;
    private Set<String> allocatedRoomIds = new HashSet<>();
    private Map<String, String> roomIdToType = new HashMap<>();

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public String processReservation(Reservation r) {

        if (inventory.getAvailability(r.getRoomType()) <= 0) {
            System.out.println("No rooms available for " + r.getGuestName());
            return null;
        }

        String roomId = generateRoomId(r.getRoomType());
        allocatedRoomIds.add(roomId);
        roomIdToType.put(roomId, r.getRoomType());

        inventory.decrementRoom(r.getRoomType());

        System.out.println("Booked " + roomId + " for " + r.getGuestName());
        return roomId;
    }

    private String generateRoomId(String type) {
        return type.substring(0, 2).toUpperCase() + new Random().nextInt(1000);
    }

    public String getRoomType(String roomId) {
        return roomIdToType.get(roomId);
    }
}

class BookingRecord {

    String guestName;
    String roomType;
    String roomId;
    boolean cancelled = false;

    public BookingRecord(String g, String t, String id) {
        guestName = g;
        roomType = t;
        roomId = id;
    }

    public String toString() {
        return guestName + " | " + roomType + " | " + roomId +
                (cancelled ? " | CANCELLED" : "");
    }
}

class BookingHistory {

    private List<BookingRecord> history = new ArrayList<>();

    public void addRecord(Reservation r, String roomId) {
        history.add(new BookingRecord(r.getGuestName(), r.getRoomType(), roomId));
    }

    public BookingRecord find(String roomId) {
        for (BookingRecord b : history) {
            if (b.roomId.equals(roomId))
                return b;
        }
        return null;
    }

    public void displayHistory() {
        for (BookingRecord b : history)
            System.out.println(b);
    }
}

class BookingValidator {

    private RoomInventory inventory;

    public BookingValidator(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public void validate(Reservation r) {
        if (r.getGuestName() == null || r.getGuestName().isEmpty())
            throw new InvalidBookingException("Invalid guest name");

        if (!inventory.isValidRoomType(r.getRoomType()))
            throw new InvalidBookingException("Invalid room type");
    }
}

class InvalidBookingException extends RuntimeException {
    public InvalidBookingException(String msg) {
        super(msg);
    }
}

class CancellationService {

    private RoomInventory inventory;
    private BookingHistory history;

    public CancellationService(RoomInventory inventory, BookingHistory history) {
        this.inventory = inventory;
        this.history = history;
    }

    public void cancel(String roomId) {

        BookingRecord record = history.find(roomId);

        if (record == null) {
            System.out.println("Cancellation failed: Booking not found");
            return;
        }

        if (record.cancelled) {
            System.out.println("Cancellation failed: Already cancelled");
            return;
        }

        inventory.incrementRoom(record.roomType);

        record.cancelled = true;

        System.out.println("Cancellation successful for Room ID: " + roomId);
    }
}