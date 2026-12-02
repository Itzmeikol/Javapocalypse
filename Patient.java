public class Patient extends Person {
    private final String patientId;

    public Patient(String patientId, String name, int age, String contactNumber, String gender, String email) {
        super(name, age, contactNumber, gender, email);
        this.patientId = patientId;
    }

    public String getPatientId() { return patientId; }

    @Override
    public String displayInfo() {
        return "Patient " + patientId + ": " + getName() + ", " + getAge() + " yrs, " + getGender()
                + ", Contact: " + getContactNumber() + ", Email: " + getEmail();
    }

    @Override
    public String toString() { return patientId + " - " + getName(); }
}
