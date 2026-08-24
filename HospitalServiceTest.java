package hospital;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for HospitalService, covering:
 *  - Register / search / update / delete a patient
 *  - Allocate / release a bed
 *  - Prevent duplicate Patient IDs
 *  - Prevent allocating an occupied bed
 *  - Prevent bed allocation when all beds are occupied
 *  - Sort patients by surname or Patient ID
 */
class HospitalServiceTest {

    private HospitalService service;

    @BeforeEach
    void setUp() {
        service = new HospitalService();
    }

    // ----- Registration -----

    @Test
    void testRegisterPatient_success() {
        Patient p = new Patient("P001", "John", "Smith", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        assertTrue(service.registerPatient(p));
        assertEquals(1, service.getTotalRegisteredPatients());
    }

    @Test
    void testRegisterPatient_preventDuplicateIds() {
        Patient p1 = new Patient("P001", "John", "Smith", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        Patient p2 = new Patient("P001", "Jane", "Doe", 25, "Female", "Cold", PatientCategory.OUTPATIENT);

        assertTrue(service.registerPatient(p1));
        assertFalse(service.registerPatient(p2), "Registering a duplicate Patient ID should fail");
        assertEquals(1, service.getTotalRegisteredPatients());
    }

    // ----- Search -----

    @Test
    void testSearchPatient_found() {
        Patient p = new Patient("P002", "Alice", "Brown", 40, "Female", "Asthma", PatientCategory.EMERGENCY);
        service.registerPatient(p);

        Patient found = service.searchPatient("P002");
        assertNotNull(found);
        assertEquals("Alice", found.getFirstName());
    }

    @Test
    void testSearchPatient_notFound() {
        assertNull(service.searchPatient("DOES_NOT_EXIST"));
    }

    // ----- Update -----

    @Test
    void testUpdatePatient_success() {
        Patient p = new Patient("P003", "Bob", "Jones", 50, "Male", "Cold", PatientCategory.OUTPATIENT);
        service.registerPatient(p);

        boolean updated = service.updatePatient("P003", "Robert", "Jones", 51, "Male", "Recovered");
        assertTrue(updated);

        Patient result = service.searchPatient("P003");
        assertEquals("Robert", result.getFirstName());
        assertEquals(51, result.getAge());
        assertEquals("Recovered", result.getMedicalCondition());
    }

    @Test
    void testUpdatePatient_notFound() {
        assertFalse(service.updatePatient("NOPE", "A", "B", 1, "M", "X"));
    }

    // ----- Delete -----

    @Test
    void testDeletePatient_success() {
        Patient p = new Patient("P004", "Carl", "White", 60, "Male", "Diabetes", PatientCategory.OUTPATIENT);
        service.registerPatient(p);

        assertTrue(service.deletePatient("P004"));
        assertNull(service.searchPatient("P004"));
        assertEquals(0, service.getTotalRegisteredPatients());
    }

    @Test
    void testDeletePatient_releasesBedIfInpatient() {
        Inpatient inpatient = new Inpatient("P005", "Dana", "Green", 35, "Female", "Surgery", "W1");
        service.registerPatient(inpatient);
        service.allocateBed("P005", "B01");
        assertTrue(service.getWard().isBedOccupied("B01"));

        assertTrue(service.deletePatient("P005"));
        assertFalse(service.getWard().isBedOccupied("B01"), "Bed should be freed when its patient is deleted");
    }

    // ----- Bed allocation -----

    @Test
    void testAllocateBed_success() {
        Inpatient inpatient = new Inpatient("P006", "Eve", "Adams", 28, "Female", "Fracture", "W1");
        service.registerPatient(inpatient);

        HospitalService.AllocationResult result = service.allocateBed("P006", "B01");
        assertEquals(HospitalService.AllocationResult.SUCCESS, result);
        assertTrue(service.getWard().isBedOccupied("B01"));
        assertEquals("B01", inpatient.getBedNumber());
    }

    @Test
    void testAllocateBed_onlyInpatientsAllowed() {
        Patient outpatient = new Patient("P007", "Fay", "Clark", 22, "Female", "Checkup", PatientCategory.OUTPATIENT);
        service.registerPatient(outpatient);

        HospitalService.AllocationResult result = service.allocateBed("P007", "B01");
        assertEquals(HospitalService.AllocationResult.NOT_AN_INPATIENT, result);
        assertFalse(service.getWard().isBedOccupied("B01"));
    }

    @Test
    void testAllocateBed_preventOccupiedBed() {
        Inpatient p1 = new Inpatient("P008", "Gus", "Hall", 45, "Male", "Pneumonia", "W1");
        Inpatient p2 = new Inpatient("P009", "Hana", "Ito", 33, "Female", "Injury", "W1");
        service.registerPatient(p1);
        service.registerPatient(p2);

        assertEquals(HospitalService.AllocationResult.SUCCESS, service.allocateBed("P008", "B01"));
        HospitalService.AllocationResult result = service.allocateBed("P009", "B01");
        assertEquals(HospitalService.AllocationResult.BED_ALREADY_OCCUPIED, result,
                "Should not be able to allocate an already-occupied bed");
    }

    @Test
    void testAllocateBed_preventAllocationWhenWardFull() {
        // Fill all 20 beds
        for (int i = 1; i <= 20; i++) {
            String id = "F" + i;
            Inpatient inpatient = new Inpatient(id, "First" + i, "Last" + i, 20 + i, "Male", "Test", "W1");
            service.registerPatient(inpatient);
            assertEquals(HospitalService.AllocationResult.SUCCESS, service.allocateNextAvailableBed(id));
        }
        assertTrue(service.getWard().isFull());

        // 21st inpatient should be rejected
        Inpatient extra = new Inpatient("F21", "Extra", "Patient", 40, "Male", "Test", "W1");
        service.registerPatient(extra);
        HospitalService.AllocationResult result = service.allocateNextAvailableBed("F21");
        assertEquals(HospitalService.AllocationResult.WARD_FULL, result);
    }

    // ----- Bed release -----

    @Test
    void testReleaseBed_success() {
        Inpatient inpatient = new Inpatient("P010", "Ivy", "Jung", 29, "Female", "Observation", "W1");
        service.registerPatient(inpatient);
        service.allocateBed("P010", "B05");

        assertTrue(service.releaseBed("B05"));
        assertFalse(service.getWard().isBedOccupied("B05"));
        assertNull(inpatient.getBedNumber());
    }

    @Test
    void testReleaseBed_notOccupied() {
        assertFalse(service.releaseBed("B05"), "Releasing a bed that is not occupied should fail");
    }

    // ----- Sorting -----

    @Test
    void testSortPatientsBySurname() {
        service.registerPatient(new Patient("P100", "Zack", "Young", 20, "Male", "X", PatientCategory.OUTPATIENT));
        service.registerPatient(new Patient("P101", "Amy", "Adams", 21, "Female", "X", PatientCategory.OUTPATIENT));
        service.registerPatient(new Patient("P102", "Mike", "Brown", 22, "Male", "X", PatientCategory.OUTPATIENT));

        List<Patient> sorted = service.getPatientsSortedBySurname();
        assertEquals("Adams", sorted.get(0).getLastName());
        assertEquals("Brown", sorted.get(1).getLastName());
        assertEquals("Young", sorted.get(2).getLastName());
    }

    @Test
    void testSortPatientsById() {
        service.registerPatient(new Patient("P300", "A", "A", 20, "Male", "X", PatientCategory.OUTPATIENT));
        service.registerPatient(new Patient("P100", "B", "B", 21, "Female", "X", PatientCategory.OUTPATIENT));
        service.registerPatient(new Patient("P200", "C", "C", 22, "Male", "X", PatientCategory.OUTPATIENT));

        List<Patient> sorted = service.getPatientsSortedById();
        assertEquals("P100", sorted.get(0).getPatientId());
        assertEquals("P200", sorted.get(1).getPatientId());
        assertEquals("P300", sorted.get(2).getPatientId());
    }

    // ----- Reports -----

    @Test
    void testOccupancyPercentage() {
        Inpatient p1 = new Inpatient("P400", "A", "A", 20, "Male", "X", "W1");
        service.registerPatient(p1);
        service.allocateBed("P400", "B01");

        // 1 out of 20 beds occupied = 5%
        assertEquals(5.0, service.getWardOccupancyPercentage(), 0.001);
    }
}
