import java.util.ArrayList;
import java.util.List;

public class Ferry extends Thread {
    public static final int CAPACITY = 20;
    private int currentLoad = 0;
    private final List<Vehicle> vehiclesOnBoard = new ArrayList<>();
    private final Object lock = new Object();
    private int currentSide = Vehicle.LEFT; // Start at LEFT side
    private boolean isWaitingToDepart = false;
    private long lastBoardingTime = 0;
    private static final long MAX_WAIT_TIME = 5000; // 5 seconds max wait

    public boolean tryToBoard(Vehicle v) {
        synchronized (lock) {
            // Vehicle must be on the same side as ferry and ferry must not be in transit
            if (v.getCurrentSide() != currentSide || isWaitingToDepart) {
                return false;
            }

            // Check if there's enough capacity
            if (currentLoad + v.getCapacityEquivalent() <= CAPACITY) {
                currentLoad += v.getCapacityEquivalent();
                vehiclesOnBoard.add(v);
                lastBoardingTime = System.currentTimeMillis();
                System.out.println(v.getDisplayName() + " boarded ferry on side " + sideName(currentSide) +
                        " (load: " + currentLoad + "/" + CAPACITY + ")");

                // Notify ferry that a vehicle has boarded
                lock.notifyAll();
                return true;
            }
            return false;
        }
    }

    public void waitForArrival() throws InterruptedException {
        // Called by vehicles to wait during ferry travel
        Vehicle currentVehicle = (Vehicle) Thread.currentThread();

        while (true) {
            synchronized (lock) {
                if (!vehiclesOnBoard.contains(currentVehicle)) {
                    return; // Vehicle has been unloaded
                }
            }
            Thread.sleep(100);
        }
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                synchronized (lock) {
                    // Wait for vehicles to board or timeout
                    while (currentLoad == 0) {
                        lock.wait(3000); // Wait for boarding or timeout

                        // If still no vehicles after timeout, continue loop
                        if (currentLoad == 0) {
                            continue;
                        }
                    }

                    // Wait for more vehicles or until ferry is full or timeout
                    while (currentLoad < CAPACITY && !isTimeToDepart()) {
                        lock.wait(1000);
                    }

                    if (currentLoad > 0) {
                        isWaitingToDepart = true;
                        System.out.println("\n=== Ferry departing from " + sideName(currentSide) +
                                " to " + sideName(oppositeSide(currentSide)) +
                                " with load: " + currentLoad + " ===");

                        // Travel to other side
                        currentSide = oppositeSide(currentSide);
                    }
                }

                if (isWaitingToDepart) {
                    // Simulate travel time outside of synchronized block
                    Thread.sleep(2000);

                    synchronized (lock) {
                        // Unload vehicles
                        unloadVehicles();
                        isWaitingToDepart = false;
                        System.out.println("=== Ferry ready for boarding on side " + sideName(currentSide) + " ===\n");
                    }
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private boolean isTimeToDepart() {
        return System.currentTimeMillis() - lastBoardingTime > MAX_WAIT_TIME;
    }

    private void unloadVehicles() {
        for (Vehicle v : vehiclesOnBoard) {
            System.out.println(v.getDisplayName() + " leaving ferry on side " + sideName(currentSide));
            v.setCurrentSide(currentSide);
        }
        vehiclesOnBoard.clear();
        currentLoad = 0;
        lastBoardingTime = 0;
    }

    public int getCurrentSide() {
        synchronized (lock) {
            return currentSide;
        }
    }

    private int oppositeSide(int side) {
        return (side == Vehicle.LEFT) ? Vehicle.RIGHT : Vehicle.LEFT;
    }

    private String sideName(int side) {
        return (side == Vehicle.LEFT) ? "LEFT" : "RIGHT";
    }
}