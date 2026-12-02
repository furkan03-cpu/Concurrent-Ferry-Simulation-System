import java.util.concurrent.Semaphore;

public class TollManager {
    private final Semaphore[][] tollGates;

    public TollManager(int numTollGatesPerSide) {
        tollGates = new Semaphore[2][numTollGatesPerSide];

        // Initialize toll gates for both sides
        for (int side = 0; side < 2; side++) {
            for (int i = 0; i < numTollGatesPerSide; i++) {
                tollGates[side][i] = new Semaphore(1); // One vehicle at a time
            }
        }
    }

    public void enterToll(int tollGate, Vehicle v) throws InterruptedException {
        int side = v.getCurrentSide();
        Semaphore gate = tollGates[side][tollGate];

        gate.acquire(); // Wait for toll gate
        try {
            System.out.println(v.getDisplayName() + " passing through toll gate " + tollGate +
                    " on side " + sideName(side));
            Thread.sleep(500); // Simulate toll processing time
            System.out.println(v.getDisplayName() + " completed toll payment on gate " + tollGate);
        } finally {
            gate.release(); // Release toll gate
        }
    }

    private String sideName(int side) {
        return (side == Vehicle.LEFT) ? "LEFT" : "RIGHT";
    }
}