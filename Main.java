import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Create system components
        Ferry ferry = new Ferry();
        WaitingArea waitingArea = new WaitingArea();
        TollManager tollManager = new TollManager(2); // 2 toll gates per side

        // Start ferry operation
        ferry.start();

        // Store all vehicle threads for monitoring
        List<Vehicle> allVehicles = new ArrayList<>();

        // Create vehicles: 12 cars, 10 minibuses, 8 trucks
        int vehicleId = 1;

        // Create 12 cars
        for (int i = 0; i < 12; i++) {
            int tollGate = (int)(Math.random() * 2); // Random toll gate (0 or 1)
            Vehicle car = new Vehicle(vehicleId++, Vehicle.CAR, tollGate, ferry, tollManager, waitingArea);
            allVehicles.add(car);
            car.start();
        }

        // Create 10 minibuses
        for (int i = 0; i < 10; i++) {
            int tollGate = (int)(Math.random() * 2);
            Vehicle minibus = new Vehicle(vehicleId++, Vehicle.MINIBUS, tollGate, ferry, tollManager, waitingArea);
            allVehicles.add(minibus);
            minibus.start();
        }

        // Create 8 trucks
        for (int i = 0; i < 8; i++) {
            int tollGate = (int)(Math.random() * 2);
            Vehicle truck = new Vehicle(vehicleId++, Vehicle.TRUCK, tollGate, ferry, tollManager, waitingArea);
            allVehicles.add(truck);
            truck.start();
        }

        System.out.println("Ferry simulation started with 12 cars, 10 minibuses, and 8 trucks.");

        // Monitor simulation completion
        Thread monitorThread = new Thread(() -> {
            try {
                // Wait for all vehicles to complete their journeys
                for (Vehicle vehicle : allVehicles) {
                    vehicle.join();
                }

                System.out.println("\n=== ALL VEHICLES COMPLETED THEIR JOURNEYS ===");
                System.out.println("Simulation ending...");

                // Give ferry some time to finish current operation
                Thread.sleep(2000);

                // Interrupt ferry to stop simulation
                if (ferry.isAlive()) {
                    ferry.interrupt();
                    ferry.join(5000); // Wait max 5 seconds for ferry to stop
                }

                System.out.println("Simulation completed successfully!");
                System.exit(0); // Force program termination

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        monitorThread.start();
    }
}