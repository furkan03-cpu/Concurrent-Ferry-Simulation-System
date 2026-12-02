import java.util.Random;

public class Vehicle extends Thread {
    // Vehicle type constants
    public static final int CAR = 1;
    public static final int MINIBUS = 2;
    public static final int TRUCK = 3;

    // Side constants
    public static final int LEFT = 0;
    public static final int RIGHT = 1;

    private int id;
    private int type;
    private int capacityEquivalent;
    private int startSide;
    private int currentSide;
    private int tollGate;
    private boolean hasReturned = false;

    // System components
    private Ferry ferry;
    private TollManager tollManager;
    private WaitingArea waitingArea;

    public Vehicle(int id, int type, int tollGate, Ferry ferry, TollManager tollManager, WaitingArea waitingArea) {
        this.id = id;
        this.type = type;
        this.tollGate = tollGate;
        this.ferry = ferry;
        this.tollManager = tollManager;
        this.waitingArea = waitingArea;

        // Random starting side
        Random random = new Random();
        this.startSide = random.nextInt(2);
        this.currentSide = startSide;

        // Set capacity based on vehicle type
        switch (type) {
            case CAR:
                capacityEquivalent = 1;
                break;
            case MINIBUS:
                capacityEquivalent = 2;
                break;
            case TRUCK:
                capacityEquivalent = 3;
                break;
        }
    }

    @Override
    public void run() {
        System.out.println(getDisplayName() + " started at side " + sideName(currentSide));

        try {
            // First trip: go to other side
            makeTrip("Going to other side");

            // Wait at destination before returning
            int waitTime = 2000 + (int)(Math.random() * 3000); // 2-5 seconds
            System.out.println(getDisplayName() + " waiting " + (waitTime/1000) + " seconds before returning");
            Thread.sleep(waitTime);

            // Return trip: go back to starting side
            makeTrip("Returning to starting side");

            hasReturned = true;
            System.out.println(getDisplayName() + " has completed the round trip and returned to starting side " + sideName(currentSide));

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void makeTrip(String purpose) throws InterruptedException {
        System.out.println(getDisplayName() + " - " + purpose);

        // 1. Pass through toll gate
        tollManager.enterToll(tollGate, this);

        // 2. Wait in the square
        waitingArea.addVehicle(this);
        System.out.println(getDisplayName() + " entered waiting area on side " + sideName(currentSide));

        // 3. Try to board ferry
        while (!ferry.tryToBoard(this)) {
            Thread.sleep(100); // Wait and retry
        }

        // 4. Remove from waiting area once boarded
        waitingArea.removeVehicle(this);

        // 5. Wait for ferry to complete journey
        ferry.waitForArrival();

        // 6. Update current side after ferry journey

        System.out.println(getDisplayName() + " arrived at side " + sideName(currentSide));
    }

    // Getters
    public String getDisplayName() {
        return getTypeName() + " " + id;
    }

    public String getTypeName() {
        switch (type) {
            case CAR: return "Car";
            case MINIBUS: return "Minibus";
            case TRUCK: return "Truck";
            default: return "Unknown";
        }
    }

    private String sideName(int side) {
        return (side == LEFT) ? "LEFT" : "RIGHT";
    }

    public int getCapacityEquivalent() { return capacityEquivalent; }
    public int getCurrentSide() { return currentSide; }
    public void setCurrentSide(int side) { this.currentSide = side; }
    public int getStartSide() { return startSide; }
    public int getType() { return type; }
    public int getTollGate() { return tollGate; }
    public boolean hasReturned() { return hasReturned; }
}