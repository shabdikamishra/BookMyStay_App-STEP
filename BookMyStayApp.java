import java.util.*;

public class BookMyStayApp {

    public static void main(String[] args) {

        RoomInventory inventory = new RoomInventory();
        inventory.addRoomType("Single Room", 2);

        Queue<Reservation> queue = new LinkedList<>();
        queue.add(new Reservation("Alice", "Single Room"));
        queue.add(new Reservation("Bob", "Single Room"));
        queue.add(new Reservation("Charlie", "Single Room"));
        queue.add(new Reservation("David", "Single Room"));

        BookingService bookingService = new BookingService(inventory);
        BookingValidator validator = new BookingValidator(inventory);
        BookingHistory history = new BookingHistory();
        CancellationService cancelService = new CancellationService(inventory, history);

        Thread t1 = new ConcurrentBookingProcessor(queue, bookingService, validator, history);
        Thread t2 = new ConcurrentBookingProcessor(queue, bookingService, validator, history);

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\nInventory After Booking");
        inventory.displayInventory();

        System.out.println("\nBooking History");
        history.displayHistory();

        if (!history.getAll().isEmpty()) {
            String roomId = history.getAll().get(0).roomId;
            System.out.println("\nCancelling: " + roomId);
            cancelService.cancel(roomId);
        }

        System.out.println("\nInventory After Cancellation");
        inventory.displayInventory();
    }
}

class RoomInventory {

    private HashMap<String, Integer> map = new HashMap<>();

    public void addRoomType(String type, int count) {
        map.put(type, count);
    }

    public synchronized int getAvailability(String type) {
        return map.getOrDefault(type, 0);
    }

    public synchronized boolean isValidRoomType(String type) {
        return map.containsKey(type);
    }

    public synchronized void decrement(String type) {
        map.put(type, map.get(type) - 1);
    }

    public synchronized void increment(String type) {
        map.put(type, map.get(type) + 1);
    }

    public void displayInventory() {
        for (String k : map.keySet())
            System.out.println(k + " -> " + map.get(k));
    }
}

class Reservation {

    private String guest;
    private String type;

    public Reservation(String g, String t) {
        guest = g;
        type = t;
    }

    public String getGuest() {
        return guest;
    }

    public String getType() {
        return type;
    }
}

class BookingService {

    private RoomInventory inventory;
    private Set<String> usedIds = new HashSet<>();
    private Map<String, String> idToType = new HashMap<>();

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public synchronized String book(Reservation r) {

        if (inventory.getAvailability(r.getType()) <= 0) {
            System.out.println("No rooms for " + r.getGuest());
            return null;
        }

        String id = generateId(r.getType());

        usedIds.add(id);
        idToType.put(id, r.getType());

        inventory.decrement(r.getType());

        System.out.println(Thread.currentThread().getName()
                + " booked " + id + " for " + r.getGuest());

        return id;
    }

    private String generateId(String type) {
        return type.substring(0, 2).toUpperCase() + new Random().nextInt(1000);
    }
}

class BookingValidator {

    private RoomInventory inventory;

    public BookingValidator(RoomInventory inv) {
        inventory = inv;
    }

    public void validate(Reservation r) {

        if (r.getGuest() == null || r.getGuest().isEmpty())
            throw new InvalidBookingException("Invalid guest");

        if (!inventory.isValidRoomType(r.getType()))
            throw new InvalidBookingException("Invalid room type");
    }
}

class InvalidBookingException extends RuntimeException {
    public InvalidBookingException(String msg) {
        super(msg);
    }
}

class BookingRecord {

    String guest;
    String type;
    String roomId;
    boolean cancelled = false;

    public BookingRecord(String g, String t, String id) {
        guest = g;
        type = t;
        roomId = id;
    }

    public String toString() {
        return guest + " | " + type + " | " + roomId + (cancelled ? " CANCELLED" : "");
    }
}

class BookingHistory {

    private List<BookingRecord> list = new ArrayList<>();

    public synchronized void add(Reservation r, String id) {
        list.add(new BookingRecord(r.getGuest(), r.getType(), id));
    }

    public synchronized List<BookingRecord> getAll() {
        return list;
    }

    public synchronized BookingRecord find(String id) {
        for (BookingRecord b : list)
            if (b.roomId.equals(id))
                return b;
        return null;
    }

    public void displayHistory() {
        for (BookingRecord b : list)
            System.out.println(b);
    }
}

class CancellationService {

    private RoomInventory inventory;
    private BookingHistory history;

    public CancellationService(RoomInventory inv, BookingHistory hist) {
        inventory = inv;
        history = hist;
    }

    public void cancel(String id) {

        BookingRecord r = history.find(id);

        if (r == null) {
            System.out.println("Not found");
            return;
        }

        if (r.cancelled) {
            System.out.println("Already cancelled");
            return;
        }

        inventory.increment(r.type);
        r.cancelled = true;

        System.out.println("Cancelled " + id);
    }
}

class ConcurrentBookingProcessor extends Thread {

    private Queue<Reservation> queue;
    private BookingService service;
    private BookingValidator validator;
    private BookingHistory history;

    public ConcurrentBookingProcessor(Queue<Reservation> q,
                                      BookingService s,
                                      BookingValidator v,
                                      BookingHistory h) {
        queue = q;
        service = s;
        validator = v;
        history = h;
    }

    public void run() {

        while (true) {

            Reservation r;

            synchronized (queue) {
                if (queue.isEmpty())
                    break;
                r = queue.poll();
            }

            try {
                validator.validate(r);

                String id = service.book(r);

                if (id != null)
                    history.add(r, id);

            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }
}