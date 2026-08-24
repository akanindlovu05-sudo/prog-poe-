package hospital;

import java.util.List;
import java.util.Scanner;

/**
 * Console-based, menu-driven entry point for the MediCare Hospital
 * Patient Admission System.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final HospitalService service = new HospitalService();

    public static void main(String[] args) {
        try (scanner) {
            boolean running = true;
            while (running) {
                printMainMenu();
                int choice = readInt("Enter your choice: ");
                switch (choice) {
                    case 1 -> patientManagementMenu();
                    case 2 -> bedManagementMenu();
                    case 3 -> reportsMenu();
                    case 0 -> {
                        running = false;
                        System.out.println("Goodbye!");
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("\n===== MediCare Hospital Patient Admission System =====");
        System.out.println("1. Patient Management");
        System.out.println("2. Bed Management");
        System.out.println("3. Reports");
        System.out.println("0. Exit");
    }

  
    private static void patientManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Patient Management ---");
            System.out.println("1. Register a new patient");
            System.out.println("2. Search for a patient");
            System.out.println("3. Update patient details");
            System.out.println("4. Delete a patient");
            System.out.println("5. Display all patients (sorted by surname)");
            System.out.println("6. Display all patients (sorted by Patient ID)");
            System.out.println("0. Back to main menu");
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> registerPatient();
                case 2 -> searchPatient();
                case 3 -> updatePatient();
                case 4 -> deletePatient();
                case 5 -> sortedDisplay(service.getPatientsSortedBySurname());
                case 6 -> sortedDisplay(service.getPatientsSortedById());
                case 0 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void registerPatient() {
        System.out.println("\n-- Register New Patient --");
        String id = readLine("Patient ID: ");
        if (service.searchPatient(id) != null) {
            System.out.println("Error: A patient with this ID already exists.");
            return;
        }
        String firstName = readLine("First Name: ");
        String lastName = readLine("Last Name: ");
        int age = readInt("Age: ");
        String gender = readLine("Gender: ");
        String condition = readLine("Medical Condition: ");
        PatientCategory category = readCategory();

        Patient patient;
        if (category == PatientCategory.INPATIENT) {
            String wardNumber = readLine("Ward Number (e.g. W1): ");
            patient = new Inpatient(id, firstName, lastName, age, gender, condition, wardNumber);
        } else {
            patient = new Patient(id, firstName, lastName, age, gender, condition, category);
        }

        boolean success = service.registerPatient(patient);
        System.out.println(success ? "Patient registered successfully."
                : "Error: Could not register patient (duplicate ID).");
    }

    private static void searchPatient() {
        String id = readLine("Enter Patient ID to search: ");
        Patient p = service.searchPatient(id);
        if (p == null) {
            System.out.println("No patient found with ID: " + id);
        } else {
            p.displayDetails();
        }
    }

    private static void updatePatient() {
        String id = readLine("Enter Patient ID to update: ");
        Patient p = service.searchPatient(id);
        if (p == null) {
            System.out.println("No patient found with ID: " + id);
            return;
        }
        System.out.println("Leave a field blank to keep its current value.");
        String firstName = readLineDefault("First Name [" + p.getFirstName() + "]: ", p.getFirstName());
        String lastName = readLineDefault("Last Name [" + p.getLastName() + "]: ", p.getLastName());
        int age = readIntDefault("Age [" + p.getAge() + "]: ", p.getAge());
        String gender = readLineDefault("Gender [" + p.getGender() + "]: ", p.getGender());
        String condition = readLineDefault("Medical Condition [" + p.getMedicalCondition() + "]: ", p.getMedicalCondition());

        boolean success = service.updatePatient(id, firstName, lastName, age, gender, condition);
        System.out.println(success ? "Patient updated successfully." : "Update failed.");
    }

    private static void deletePatient() {
        String id = readLine("Enter Patient ID to delete: ");
        boolean success = service.deletePatient(id);
        System.out.println(success ? "Patient deleted successfully (any allocated bed was released)."
                : "No patient found with ID: " + id);
    }

    private static void sortedDisplay(List<Patient> list) {
        if (list.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        System.out.println("\n=== Patients ===");
        for (Patient p : list) {
            System.out.println(p);
        }
    }

  
    private static void bedManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Bed Management ---");
            System.out.println("1. Allocate a bed to an inpatient");
            System.out.println("2. Release a bed");
            System.out.println("3. Display complete ward layout");
            System.out.println("4. Display available beds");
            System.out.println("5. Display occupied beds");
            System.out.println("0. Back to main menu");
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> allocateBed();
                case 2 -> releaseBed();
                case 3 -> service.getWard().displayWardLayout();
                case 4 -> service.getWard().displayAvailableBeds();
                case 5 -> service.getWard().displayOccupiedBeds();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void allocateBed() {
        String id = readLine("Enter Patient ID: ");
        String bedChoice = readLine("Enter bed number (e.g. B01), or leave blank to auto-assign: ");

        HospitalService.AllocationResult result = bedChoice.isBlank()
                ? service.allocateNextAvailableBed(id)
                : service.allocateBed(id, bedChoice);

        switch (result) {
            case SUCCESS -> System.out.println("Bed allocated successfully.");
            case NOT_AN_INPATIENT -> System.out.println("Error: Only Inpatients may be allocated a bed.");
            case PATIENT_NOT_FOUND -> System.out.println("Error: No patient found with that ID.");
            case BED_ALREADY_OCCUPIED -> System.out.println("Error: That bed is already occupied.");
            case BED_DOES_NOT_EXIST -> System.out.println("Error: That bed number does not exist.");
            case WARD_FULL -> System.out.println("Error: The ward is full. No beds available.");
            case ALREADY_HAS_BED -> System.out.println("Error: This patient already occupies a bed.");
        }
    }

    private static void releaseBed() {
        String bedNumber = readLine("Enter bed number to release (e.g. B01): ");
        boolean success = service.releaseBed(bedNumber);
        System.out.println(success ? "Bed released successfully." : "Error: That bed is not currently occupied.");
    }

    
    private static void reportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Reports ---");
            System.out.println("1. Display all registered patients");
            System.out.println("2. Display all available beds");
            System.out.println("3. Display all occupied beds");
            System.out.println("4. Total registered patients");
            System.out.println("5. Total occupied beds");
            System.out.println("6. Ward occupancy percentage");
            System.out.println("7. Full combined report");
            System.out.println("0. Back to main menu");
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> service.displayAllPatients();
                case 2 -> service.getWard().displayAvailableBeds();
                case 3 -> service.getWard().displayOccupiedBeds();
                case 4 -> System.out.println("Total registered patients: " + service.getTotalRegisteredPatients());
                case 5 -> System.out.println("Total occupied beds: " + service.getTotalOccupiedBeds());
                case 6 -> System.out.printf("Ward occupancy: %.1f%%%n", service.getWardOccupancyPercentage());
                case 7 -> service.printFullReport();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    
    private static PatientCategory readCategory() {
        while (true) {
            System.out.println("Patient Category: 1) Inpatient  2) Outpatient  3) Emergency");
            int c = readInt("Choose category: ");
            switch (c) {
                case 1: return PatientCategory.INPATIENT;
                case 2: return PatientCategory.OUTPATIENT;
                case 3: return PatientCategory.EMERGENCY;
                default: System.out.println("Invalid category, try again.");
            }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static String readLineDefault(String prompt, String defaultValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static int readIntDefault(String prompt, int defaultValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number, keeping previous value.");
            return defaultValue;
        }
    }
}
