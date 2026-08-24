package hospital;

/**
 * An Inpatient is a Patient who requires a hospital bed and therefore
 * stores additional ward/bed information. Only Inpatients may be
 * allocated a bed.
 */
public class Inpatient extends Patient {

    private String wardNumber;
    private String bedNumber; // e.g. "B01" .. "B20", null if not yet allocated

    public Inpatient(String patientId, String firstName, String lastName, int age,
                      String gender, String medicalCondition, String wardNumber) {
        // Category always INPATIENT for this subclass.
        super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = null;
    }

    public String getWardNumber() {
        return wardNumber;
    }

    public void setWardNumber(String wardNumber) {
        this.wardNumber = wardNumber;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }

    public void displayDetails() {
        super.displayDetails();
        System.out.println("Ward Number      : " + wardNumber);
        System.out.println("Bed Number       : " + (bedNumber == null ? "Not allocated" : bedNumber));
    }

    public String toString() {
        return super.toString() + String.format("  Ward:%-6s Bed:%-6s",
                wardNumber, bedNumber == null ? "-" : bedNumber);
    }
}
