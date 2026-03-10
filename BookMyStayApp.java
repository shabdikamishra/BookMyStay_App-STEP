public class BookMyStayApp {

    private static final String APP_NAME = "Book My Stay - Hotel Booking System";
    private static final String VERSION = "1.0.0";

    public static void main(String[] args) {

        displayWelcomeMessage();

        Room singleRoom = new SingleRoom(1, 2000);
        Room doubleRoom = new DoubleRoom(2, 3500);
        Room suiteRoom = new SuiteRoom(3, 6000);

        int singleAvailable = 5;
        int doubleAvailable = 3;
        int suiteAvailable = 2;

        System.out.println("Available Room Types\n");

        System.out.println(singleRoom.getDetails());
        System.out.println("Available: " + singleAvailable + "\n");

        System.out.println(doubleRoom.getDetails());
        System.out.println("Available: " + doubleAvailable + "\n");

        System.out.println(suiteRoom.getDetails());
        System.out.println("Available: " + suiteAvailable + "\n");

        System.out.println("Thank you for using Book My Stay!");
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