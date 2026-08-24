package hospital;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Core service layer holding all business logic for the Hospital
 * Patient Admission System: patient management, bed management,
 * and reporting. Kept separate from Main so it can be unit tested
 * directly with JUnit.
 */
public class HospitalService {

    private final Map<String, Patient> patients = new LinkedHashMap<>();
    private final Ward ward = new Ward();

    public Ward getWard() {
        return ward;
    }

    /**
     * Registers a new patient.
     * Returns false if a patient with the same ID is already registered
     * (prevents duplicate Patient IDs).
     */
    public boolean registerPatient(Patient patient) {
        if (patients.containsKey(patient.getPatientId())) {
            return false;
        }
        patients.put(patient.getPatientId(), patient);
        return true;
    }

    public Patient searchPatient(String patientId) {
        return patients.get(patientId);
    }

    /**
     * Updates an existing patient's editable details.
     * Returns false if the patient does not exist.
     */
    public boolean updatePatient(String patientId, String firstName, String lastName,
                                  int age, String gender, String medicalCondition) {
        Patient p = patients.get(patientId);
        if (p == null) return false;
        p.setFirstName(firstName);
        p.setLastName(lastName);
        p.setAge(age);
        p.setGender(gender);
        p.setMedicalCondition(medicalCondition);
        return true;
    }

    /**
     * Deletes a patient. If the patient is an Inpatient occupying a bed,
     * the bed is automatically released first.
     * Returns false if the patient does not exist.
     */
    public boolean deletePatient(String patientId) {
        Patient p = patients.get(patientId);
        if (p == null) return false;
        ward.releaseBedByPatientId(patientId);
        patients.remove(patientId);
        return true;
    }

    public List<Patient> getAllPatients() {
        return new ArrayList<>(patients.values());
    }

    public int getTotalRegisteredPatients() {
        return patients.size();
    }

    /**
     * Returns all patients sorted by surname (last name), then first name.
     */
    public List<Patient> getPatientsSortedBySurname() {
        List<Patient> list = getAllPatients();
        list.sort(Comparator.comparing(Patient::getLastName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Patient::getFirstName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    /**
     * Returns all patients sorted by Patient ID.
     */
    public List<Patient> getPatientsSortedById() {
        List<Patient> list = getAllPatients();
        list.sort(Comparator.comparing(Patient::getPatientId, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public void displayAllPatients() {
        if (patients.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        System.out.println("\n=== All Registered Patients ===");
        for (Patient p : patients.values()) {
            System.out.println(p);
        }
    }

    public enum AllocationResult {
        SUCCESS,
        NOT_AN_INPATIENT,
        PATIENT_NOT_FOUND,
        BED_ALREADY_OCCUPIED,
        BED_DOES_NOT_EXIST,
        WARD_FULL,
        ALREADY_HAS_BED
    }

    /**
     * Allocates a specific bed to an Inpatient.
     * Enforces: only Inpatients get beds, bed must exist and be free,
     * and a patient may only occupy one bed at a time.
     */
    public AllocationResult allocateBed(String patientId, String bedNumber) {
        Patient p = patients.get(patientId);
        if (p == null) return AllocationResult.PATIENT_NOT_FOUND;
        if (!(p instanceof Inpatient)) return AllocationResult.NOT_AN_INPATIENT;
        Inpatient inpatient = (Inpatient) p;
        if (inpatient.getBedNumber() != null) return AllocationResult.ALREADY_HAS_BED;
        if (!ward.bedExists(bedNumber)) return AllocationResult.BED_DOES_NOT_EXIST;
        if (ward.isFull()) return AllocationResult.WARD_FULL;
        if (ward.isBedOccupied(bedNumber)) return AllocationResult.BED_ALREADY_OCCUPIED;

        ward.allocateBed(bedNumber, patientId);
        inpatient.setBedNumber(bedNumber);
        return AllocationResult.SUCCESS;
    }

    /**
     * Allocates the next available bed automatically to an Inpatient.
     */
    public AllocationResult allocateNextAvailableBed(String patientId) {
        Patient p = patients.get(patientId);
        if (p == null) return AllocationResult.PATIENT_NOT_FOUND;
        if (!(p instanceof Inpatient)) return AllocationResult.NOT_AN_INPATIENT;
        Inpatient inpatient = (Inpatient) p;
        if (inpatient.getBedNumber() != null) return AllocationResult.ALREADY_HAS_BED;
        if (ward.isFull()) return AllocationResult.WARD_FULL;

        String bed = ward.allocateNextAvailableBed(patientId);
        inpatient.setBedNumber(bed);
        return AllocationResult.SUCCESS;
    }

    /**
     * Releases a bed when a patient is discharged.
     * Returns false if the bed is not occupied or does not exist.
     */
    public boolean releaseBed(String bedNumber) {
        String occupantId = ward.getBedOccupant(bedNumber);
        if (occupantId == null) return false;
        boolean released = ward.releaseBed(bedNumber);
        if (released) {
            Patient p = patients.get(occupantId);
            if (p instanceof Inpatient inpatient) {
                inpatient.setBedNumber(null);
            }
        }
        return released;
    }

    public int getTotalOccupiedBeds() {
        return ward.getOccupiedBedCount();
    }

    public double getWardOccupancyPercentage() {
        return ward.getOccupancyPercentage();
    }

    public void printFullReport() {
        System.out.println("\n================ WARD REPORT ================");
        displayAllPatients();
        ward.displayAvailableBeds();
        ward.displayOccupiedBeds();
        System.out.println("\nTotal Registered Patients : " + getTotalRegisteredPatients());
        System.out.println("Total Occupied Beds       : " + getTotalOccupiedBeds());
        System.out.printf("Ward Occupancy Percentage : %.1f%%%n", getWardOccupancyPercentage());
        System.out.println("===============================================");
    }
}
