import java.util.*;

class ParkingSpot {
    String licensePlate;
    long entryTime;
    boolean occupied;

    ParkingSpot() {
        this.licensePlate = null;
        this.entryTime = 0;
        this.occupied = false;
    }
}

public class Problem8 {
    private ParkingSpot[] lot;
    private int capacity = 500;
    private int occupiedCount = 0;
    private int totalProbes = 0;
    private int probeOperations = 0;
    private Map<Integer, Integer> hourlyOccupancy = new HashMap<>();

    public Problem8() {
        lot = new ParkingSpot[capacity];
        for (int i = 0; i < capacity; i++) {
            lot[i] = new ParkingSpot();
        }
    }

    // Custom hash function
    private int hash(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % capacity;
    }

    // Park vehicle using open addressing (linear probing)
    public String parkVehicle(String licensePlate) {
        int preferredSpot = hash(licensePlate);
        int probes = 0;

        for (int i = 0; i < capacity; i++) {
            int spot = (preferredSpot + i) % capacity;
            probes++;
            if (!lot[spot].occupied) {
                lot[spot].licensePlate = licensePlate;
                lot[spot].entryTime = System.currentTimeMillis();
                lot[spot].occupied = true;
                occupiedCount++;
                totalProbes += probes;
                probeOperations++;

                // Track hourly occupancy
                Calendar cal = Calendar.getInstance();
                int hour = cal.get(Calendar.HOUR_OF_DAY);
                hourlyOccupancy.put(hour, hourlyOccupancy.getOrDefault(hour, 0) + 1);

                return "Assigned spot #" + spot + " (" + (probes - 1) + " probes)";
            }
        }
        return "Parking lot full!";
    }

    // Exit vehicle
    public String exitVehicle(String licensePlate, long simulatedDurationMs) {
        for (int i = 0; i < capacity; i++) {
            if (lot[i].occupied && lot[i].licensePlate.equals(licensePlate)) {
                lot[i].occupied = false;
                occupiedCount--;

                long minutes = simulatedDurationMs / (1000 * 60);
                long hours = minutes / 60;
                long remainingMinutes = minutes % 60;

                double fee = (hours + remainingMinutes / 60.0) * 5.0; // $5 per hour

                return "Spot #" + i + " freed, Duration: " +
                        hours + "h " + remainingMinutes + "m, Fee: $" +
                        String.format("%.2f", fee);
            }
        }
        return "Vehicle not found!";
    }

    // Get statistics
    public String getStatistics() {
        double occupancyRate = (occupiedCount * 100.0) / capacity;
        double avgProbes = probeOperations == 0 ? 0 : (double) totalProbes / probeOperations;

        // Find peak hour
        int peakHour = -1;
        int maxCount = 0;
        for (Map.Entry<Integer, Integer> entry : hourlyOccupancy.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                peakHour = entry.getKey();
            }
        }
        String peakHourStr = (peakHour == -1) ? "N/A" : peakHour + "-" + (peakHour + 1) + " PM";

        return "Occupancy: " + String.format("%.1f", occupancyRate) + "%, " +
                "Avg Probes: " + String.format("%.2f", avgProbes) + ", " +
                "Peak Hour: " + peakHourStr;
    }

    // Demo
    public static void main(String[] args) {
        Problem8 parkingLot = new Problem8();

        System.out.println(parkingLot.parkVehicle("ABC-1234"));
        System.out.println(parkingLot.parkVehicle("ABC-1235"));
        System.out.println(parkingLot.parkVehicle("XYZ-9999"));

        // Simulate exit after 2h 15m (8100000 ms)
        System.out.println(parkingLot.exitVehicle("ABC-1234", 8100000));

        // Simulate occupancy ~78% for demo
        parkingLot.occupiedCount = 390; // 78% of 500
        parkingLot.totalProbes = 39;
        parkingLot.probeOperations = 30;
        parkingLot.hourlyOccupancy.put(14, 50); // Peak at 2-3 PM

        System.out.println(parkingLot.getStatistics());
    }
}
