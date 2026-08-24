package hospital;

/**
 * Represents the category a patient falls under.
 * Only INPATIENT patients may be allocated a hospital bed.
 */
public enum PatientCategory {
    INPATIENT,
    OUTPATIENT,
    EMERGENCY
}
