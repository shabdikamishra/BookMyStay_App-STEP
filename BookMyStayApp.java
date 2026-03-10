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

        System.out.println("Room Search Results\n");

        SearchService searchService = new SearchService(inventory);
        searchService.search(singleRoom);
        searchService.search(doubleRoom);
        searchService.search(suiteRoom);

        System.out.println("\nBooking Requests (FIFO Queue)\n");

        Queue<Reservation> bookingQueue = new LinkedList<>();

        bookingQueue.add(new Reservation("Alice", "Single Room"));
        bookingQueue.add(new Reservation("Bob", "Double Room"));
        bookingQueue.add(new Reservation("Charlie", "Single Room"));
        bookingQueue.add(new Reservation("David", "Suite Room"));

        for (Reservation r : bookingQueue) {
            System.out.println(r);
        }

        System.out.println("\nProcessing Reservations\n");

        BookingService bookingService = new BookingService(inventory);

        while (!bookingQueue.isEmpty()) {
            Reservation request = bookingQueue.poll();
            bookingService.processReservation(request);
        }

        System.out.println("\nUpdated Inventory\n");
        inventory.displayInventory();

        System.out.println("\nThank you for using Book My Stay!");
    }

    private static void displayWelcomeMessage() {

        System.out.println("==============================================");
        System.out.println("        Welcome to " + APP_NAME);
        System.out.println("        Version: " + VERSION);
        System.out.println("==============================================");
        System.out.println();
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

    public String getDetails() {
        return "Room Type: " + type + "\nBeds: " + beds + "\nPrice: ₹" + price;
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

    public void decrementRoom(String type) {
        int count = inventory.getOrDefault(type, 0);
        if (count > 0) {
            inventory.put(type, count - 1);
        }
    }

    public void displayInventory() {
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " -> Available Rooms: " + entry.getValue());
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

        if (available > 0) {
            System.out.println(room.getDetails());
            System.out.println("Available: " + available + "\n");
        }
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

    public String toString() {
        return "Guest: " + guestName + " | Requested Room: " + roomType;
    }
}

class BookingService {

    private RoomInventory inventory;
    private Set<String> allocatedRoomIds;
    private Map<String, Set<String>> roomAllocations;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
        allocatedRoomIds = new HashSet<>();
        roomAllocations = new HashMap<>();
    }

    public void processReservation(Reservation reservation) {

        String roomType = reservation.getRoomType();

        int available = inventory.getAvailability(roomType);

        if (available <= 0) {
            System.out.println("Reservation failed for " + reservation.getGuestName() + " (No rooms available)");
            return;
        }

        String roomId = generateRoomId(roomType);

        allocatedRoomIds.add(roomId);

        roomAllocations.putIfAbsent(roomType, new HashSet<>());
        roomAllocations.get(roomType).add(roomId);

        inventory.decrementRoom(roomType);

        System.out.println("Reservation confirmed for " + reservation.getGuestName()
                + " | Room Type: " + roomType
                + " | Room ID: " + roomId);
    }

    private String generateRoomId(String roomType) {

        String prefix = roomType.replaceAll(" ", "").substring(0, 2).toUpperCase();
        String roomId;

        do {
            roomId = prefix + (100 + new Random().nextInt(900));
        } while (allocatedRoomIds.contains(roomId));

        return roomId;
    }
}