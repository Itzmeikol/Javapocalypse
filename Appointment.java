public class Appointment {
    public static final String PENDING = "Pending";
    public static final String COMPLETED = "Completed";
    public static final String CANCELLED = "Cancelled";

    private final String appointmentId;
    private final Patient patient;
    private final Doctor doctor;
    private String date;      // yyyy-MM-dd
    private String timeSlot;
    private int queueNumber;
    private String status;

    public Appointment(String appointmentId, Patient patient, Doctor doctor, String date,
                       String timeSlot, int queueNumber, String status) {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.date = date;
        this.timeSlot = timeSlot;
        this.queueNumber = queueNumber;
        setStatus(status);
    }

    public String getAppointmentId() { return appointmentId; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public String getDate() { return date; }
    public String getTimeSlot() { return timeSlot; }
    public int getQueueNumber() { return queueNumber; }
    public String getStatus() { return status; }

    public void setQueueNumber(int queueNumber) { this.queueNumber = queueNumber; }

    public void setStatus(String status) {
        if (!PENDING.equals(status) && !COMPLETED.equals(status) && !CANCELLED.equals(status))
            throw new IllegalArgumentException("Invalid status: " + status);
        this.status = status;
    }

    public void reschedule(String newDate, String newTimeSlot) {
        this.date = newDate;
        this.timeSlot = newTimeSlot;
    }

    public boolean isCancelled() { return CANCELLED.equals(status); }

    @Override
    public String toString() {
        return appointmentId + " | " + patient.getName() + " with " + doctor + " on " + date
                + " at " + timeSlot + " | Queue #" + queueNumber + " | " + status;
    }
}
