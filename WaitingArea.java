import java.util.ArrayList;
import java.util.List;

public class WaitingArea {
    private final List<Vehicle> leftQueue = new ArrayList<>();
    private final List<Vehicle> rightQueue = new ArrayList<>();
    private final Object lock = new Object();

    public void addVehicle(Vehicle v) {
        synchronized (lock) {
            if (v.getCurrentSide() == Vehicle.LEFT) {
                leftQueue.add(v);
                System.out.println(v.getDisplayName() + " added to LEFT waiting area (queue size: " + leftQueue.size() + ")");
            } else {
                rightQueue.add(v);
                System.out.println(v.getDisplayName() + " added to RIGHT waiting area (queue size: " + rightQueue.size() + ")");
            }
        }
    }

    public void removeVehicle(Vehicle v) {
        synchronized (lock) {
            if (v.getCurrentSide() == Vehicle.LEFT) {
                leftQueue.remove(v);
            } else {
                rightQueue.remove(v);
            }
        }
    }

    public int getQueueSize(int side) {
        synchronized (lock) {
            return (side == Vehicle.LEFT) ? leftQueue.size() : rightQueue.size();
        }
    }
}