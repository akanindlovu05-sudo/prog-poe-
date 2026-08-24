package hospital;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents the single hospital ward containing exactly 20 beds,
 * arranged in a 4 x 5 layout (B01 .. B20).
 * Maps each bed number to the Patient ID currently occupying it
 * (or null if the bed is free).
 */
public class Ward {

    public static final int TOTAL_BEDS = 20;
    public static final int ROWS = 4;
    public static final int COLS = 5;

    // bedNumber -> patientId occupying it (null = available)
    private final Map<String, String> beds = new LinkedHashMap<>();

    public Ward() {
        for (int i = 1; i <= TOTAL_BEDS; i++) {
            beds.put(String.format("B%02d", i), null);
        }
    }

    public boolean bedExists(String bedNumber) {
        return beds.containsKey(bedNumber);
    }

    public boolean isBedOccupied(String bedNumber) {
        return beds.get(bedNumber) != null;
    }

    public boolean isFull() {
        return beds.values().stream().allMatch(v -> v != null);
    }

    /**
     * Allocates a specific bed to a patient.
     * Returns false if the bed does not exist or is already occupied.
     */
    public boolean allocateBed(String bedNumber, String patientId) {
        if (!bedExists(bedNumber)) return false;
        if (isBedOccupied(bedNumber)) return false;
        beds.put(bedNumber, patientId);
        return true;
    }

    /**
     * Allocates the next available bed to a patient.
     * Returns the bed number allocated, or null if the ward is full.
     */
    public String allocateNextAvailableBed(String patientId) {
        if (isFull()) return null;
        for (Map.Entry<String, String> entry : beds.entrySet()) {
            if (entry.getValue() == null) {
                beds.put(entry.getKey(), patientId);
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Releases a bed (e.g. when a patient is discharged).
     * Returns false if the bed does not exist or is already free.
     */
    public boolean releaseBed(String bedNumber) {
        if (!bedExists(bedNumber)) return false;
        if (!isBedOccupied(bedNumber)) return false;
        beds.put(bedNumber, null);
        return true;
    }

    /** Releases whatever bed a given patient currently occupies, if any. */
    public boolean releaseBedByPatientId(String patientId) {
        for (Map.Entry<String, String> entry : beds.entrySet()) {
            if (patientId.equals(entry.getValue())) {
                beds.put(entry.getKey(), null);
                return true;
            }
        }
        return false;
    }

    public String getBedOccupant(String bedNumber) {
        return beds.get(bedNumber);
    }

    public Map<String, String> getAllBeds() {
        return beds;
    }

    public int getOccupiedBedCount() {
        return (int) beds.values().stream().filter(v -> v != null).count();
    }

    public int getAvailableBedCount() {
        return TOTAL_BEDS - getOccupiedBedCount();
    }

    public double getOccupancyPercentage() {
        return (getOccupiedBedCount() * 100.0) / TOTAL_BEDS;
    }

    /** Prints the full 4 x 5 ward layout, marking each bed as [Free] or occupied by a patient ID. */
    public void displayWardLayout() {
        System.out.println("\n=== Ward Layout (4 x 5) ===");
        int bedNum = 1;
        for (int r = 0; r < ROWS; r++) {
            StringBuilder line = new StringBuilder();
            for (int c = 0; c < COLS; c++) {
                String key = String.format("B%02d", bedNum);
                String occupant = beds.get(key);
                String cell = occupant == null ? key + "[Free]" : key + "[" + occupant + "]";
                line.append(String.format("%-14s", cell));
                bedNum++;
            }
            System.out.println(line.toString());
        }
    }

    public void displayAvailableBeds() {
        System.out.println("\n=== Available Beds ===");
        beds.forEach((bed, occupant) -> {
            if (occupant == null) System.out.println(bed);
        });
    }

    public void displayOccupiedBeds() {
        System.out.println("\n=== Occupied Beds ===");
        beds.forEach((bed, occupant) -> {
            if (occupant != null) System.out.println(bed + " -> Patient ID: " + occupant);
        });
    }
}
