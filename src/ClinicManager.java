import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

/** Controls the main operations and keeps all records. GUI screens only call its methods. */
public class ClinicManager {
    /** Fixed array of time slots used to fill the drop-down lists. */
    /** The most patients one doctor can take on one working day. */
    public static final int MAX_PATIENTS_PER_DAY = 20;

    public static final String[] TIME_SLOTS = {
        "08:00 AM", "09:00 AM", "10:00 AM", "11:00 AM",
        "01:00 PM", "02:00 PM", "03:00 PM", "04:00 PM"
    };

    private Patient[] patients = new Patient[10];
    private Doctor[] doctors = new Doctor[10];
    private Appointment[] appointments = new Appointment[20];
    private int patientCount, doctorCount, appointmentCount;

    // ---------- patients ----------
    public Patient registerPatient(String name, int age, String contact, String gender, String email) {
        Patient p = new Patient(nextId("P", patientIds()), name, age, contact, gender, email);
        addPatient(p);
        return p;
    }

    /** Adds an already-built patient (used when loading from file). */
    public void addPatient(Patient p) {
        if (patientCount == patients.length) patients = Arrays.copyOf(patients, patients.length * 2);
        patients[patientCount++] = p;
    }

    public Patient[] getPatients() { return Arrays.copyOf(patients, patientCount); }

    public Patient findPatient(String id) {
        for (int i = 0; i < patientCount; i++) if (patients[i].getPatientId().equals(id)) return patients[i];
        return null;
    }

    /** Finds a returning patient by name and contact number (same person booking again). */
    public Patient findPatient(String name, String contact) {
        if (name == null || contact == null) return null;
        for (int i = 0; i < patientCount; i++)
            if (patients[i].getName().equalsIgnoreCase(name.trim())
                    && patients[i].getContactNumber().equals(contact.trim())) return patients[i];
        return null;
    }

    /** Checks the patient's details without saving anything. Throws IllegalArgumentException if one is wrong. */
    public void validatePatientDetails(String name, int age, String contact, String gender, String email) {
        new Patient("TEMP", name, age, contact, gender, email);   // the setters in Person do the checking
    }

    /** True if the patient still has a Pending (not completed / cancelled) appointment. */
    public boolean hasPendingAppointments(Patient p) {
        for (int i = 0; i < appointmentCount; i++)
            if (appointments[i].getPatient().getPatientId().equals(p.getPatientId())
                    && Appointment.PENDING.equals(appointments[i].getStatus())) return true;
        return false;
    }

    /**
     * Removes a patient. A patient with Pending appointments cannot be removed (cancel or complete them first).
     * The patient's old Completed / Cancelled appointments are removed together with the patient.
     */
    public void removePatient(Patient p) {
        if (p == null) throw new IllegalArgumentException("Select a patient to remove.");
        if (hasPendingAppointments(p))
            throw new IllegalArgumentException(p + " still has pending appointments.\n"
                    + "Cancel or complete them first, then remove the patient.");
        int keep = 0;
        for (int i = 0; i < appointmentCount; i++)
            if (!appointments[i].getPatient().getPatientId().equals(p.getPatientId()))
                appointments[keep++] = appointments[i];
        for (int i = keep; i < appointmentCount; i++) appointments[i] = null;
        appointmentCount = keep;

        int idx = -1;
        for (int i = 0; i < patientCount; i++)
            if (patients[i].getPatientId().equals(p.getPatientId())) { idx = i; break; }
        if (idx < 0) return;
        for (int i = idx; i < patientCount - 1; i++) patients[i] = patients[i + 1];
        patients[--patientCount] = null;
    }

    // ---------- doctors ----------
    public Doctor addDoctor(String name, int age, String contact, String gender, String email,
                            String specialization, String[] slots) {
        return addDoctor(name, age, contact, gender, email, specialization, slots, Doctor.WEEKDAYS);
    }

    public Doctor addDoctor(String name, int age, String contact, String gender, String email,
                            String specialization, String[] slots, DayOfWeek[] days) {
        Doctor d = new Doctor(nextId("D", doctorIds()), name, age, contact, gender, email,
                specialization, slots, days);
        addDoctor(d);
        return d;
    }

    /** Adds a doctor with their own password (needed to open their queue). */
    public Doctor addDoctor(String name, int age, String contact, String gender, String email,
                            String specialization, String[] slots, DayOfWeek[] days, String password) {
        Doctor d = new Doctor(nextId("D", doctorIds()), name, age, contact, gender, email,
                specialization, slots, days, password);
        addDoctor(d);
        return d;
    }

    public void addDoctor(Doctor d) {
        if (doctorCount == doctors.length) doctors = Arrays.copyOf(doctors, doctors.length * 2);
        doctors[doctorCount++] = d;
    }

    public Doctor[] getDoctors() { return Arrays.copyOf(doctors, doctorCount); }

    /** The doctors of one specialization (used by the booking screen). */
    public Doctor[] getDoctorsBySpecialization(String specialization) {
        Doctor[] out = new Doctor[doctorCount];
        int n = 0;
        for (int i = 0; i < doctorCount; i++)
            if (doctors[i].getSpecialization().equalsIgnoreCase(specialization)) out[n++] = doctors[i];
        return Arrays.copyOf(out, n);
    }

    /** True if the doctor still has a Pending (not completed / cancelled) appointment. */
    public boolean hasPendingAppointments(Doctor d) {
        for (int i = 0; i < appointmentCount; i++)
            if (appointments[i].getDoctor().getDoctorId().equals(d.getDoctorId())
                    && Appointment.PENDING.equals(appointments[i].getStatus())) return true;
        return false;
    }

    /**
     * Removes a doctor. A doctor with Pending appointments cannot be removed (cancel or complete them first).
     * The doctor's old Completed / Cancelled appointments are removed together with the doctor.
     */
    public void removeDoctor(Doctor d) {
        if (d == null) throw new IllegalArgumentException("Select a doctor to remove.");
        if (hasPendingAppointments(d))
            throw new IllegalArgumentException(d + " still has pending appointments.\n"
                    + "Cancel or complete them first, then remove the doctor.");
        int keep = 0;
        for (int i = 0; i < appointmentCount; i++)
            if (!appointments[i].getDoctor().getDoctorId().equals(d.getDoctorId()))
                appointments[keep++] = appointments[i];
        for (int i = keep; i < appointmentCount; i++) appointments[i] = null;
        appointmentCount = keep;

        int idx = -1;
        for (int i = 0; i < doctorCount; i++)
            if (doctors[i].getDoctorId().equals(d.getDoctorId())) { idx = i; break; }
        if (idx < 0) return;
        for (int i = idx; i < doctorCount - 1; i++) doctors[i] = doctors[i + 1];
        doctors[--doctorCount] = null;
    }

    public Doctor findDoctor(String id) {
        for (int i = 0; i < doctorCount; i++) if (doctors[i].getDoctorId().equals(id)) return doctors[i];
        return null;
    }

    // ---------- appointments ----------
    public Appointment bookAppointment(Patient patient, Doctor doctor, String date, String slot)
            throws SlotTakenException {
        if (patient == null || doctor == null) throw new IllegalArgumentException("Choose a patient and a doctor.");
        checkBookable(doctor, date, slot, null);
        if (hasAppointmentOnDay(patient, doctor, date, null))
            throw new IllegalArgumentException(patient.getName() + " already has an appointment with " + doctor
                    + " on " + date + ".");
        Appointment a = new Appointment(nextId("A", appointmentIds()), patient, doctor, date, slot,
                nextQueueNumber(doctor, date), Appointment.PENDING);
        addAppointment(a);
        return a;
    }

    /**
     * Books for someone who did not register first: the details typed on the booking screen are checked,
     * the slot is checked, and only then the patient record is created (or found again if the same person
     * booked before) and the appointment is saved.
     */
    public Appointment bookAppointment(String name, int age, String contact, String gender, String email,
                                       Doctor doctor, String date, String slot) throws SlotTakenException {
        if (doctor == null) throw new IllegalArgumentException("Choose a doctor.");
        validatePatientDetails(name, age, contact, gender, email);
        checkBookable(doctor, date, slot, null);
        Patient p = findPatient(name, contact);
        if (p == null) p = registerPatient(name, age, contact, gender, email);
        return bookAppointment(p, doctor, date, slot);
    }

    /** True if the doctor works that day and still has at least one free time slot. */
    public boolean hasOpenSlot(Doctor doctor, LocalDate date) {
        return hasOpenSlot(doctor, date, null);
    }

    public boolean hasOpenSlot(Doctor doctor, LocalDate date, Appointment ignore) {
        if (doctor == null || date.isBefore(LocalDate.now()) || !doctor.worksOn(date.getDayOfWeek())) return false;
        for (String slot : doctor.getAvailableSlots())
            if (isSlotAvailable(doctor, date.toString(), slot, ignore)) return true;
        return false;
    }

    public void addAppointment(Appointment a) {
        if (appointmentCount == appointments.length) appointments = Arrays.copyOf(appointments, appointments.length * 2);
        appointments[appointmentCount++] = a;
    }

    public boolean isSlotAvailable(Doctor doctor, String date, String slot) {
        return isSlotAvailable(doctor, date, slot, null);
    }

    /** Cancelled appointments free their slot. {@code ignore} lets an appointment move within its own slot. */
    public boolean isSlotAvailable(Doctor doctor, String date, String slot, Appointment ignore) {
        return spotsLeftInSlot(doctor, date, slot, ignore) > 0;
    }

    /** How many patients one time slot can take: the day's 20 spread over the doctor's slots (rounded up). */
    public int slotCapacity(Doctor doctor) {
        int slots = Math.max(1, doctor.getAvailableSlots().length);
        return (MAX_PATIENTS_PER_DAY + slots - 1) / slots;
    }

    /** Patients (not cancelled) the doctor already has on that date. */
    public int patientsOnDay(Doctor doctor, String date, Appointment ignore) {
        int n = 0;
        for (int i = 0; i < appointmentCount; i++) {
            Appointment a = appointments[i];
            if (a != ignore && !a.isCancelled() && a.getDoctor().getDoctorId().equals(doctor.getDoctorId())
                    && a.getDate().equals(date)) n++;
        }
        return n;
    }

    public int spotsLeftOnDay(Doctor doctor, String date, Appointment ignore) {
        return Math.max(0, MAX_PATIENTS_PER_DAY - patientsOnDay(doctor, date, ignore));
    }

    /** Spots left in one time slot, never more than what is left on the whole day. */
    public int spotsLeftInSlot(Doctor doctor, String date, String slot, Appointment ignore) {
        int inSlot = 0;
        for (int i = 0; i < appointmentCount; i++) {
            Appointment a = appointments[i];
            if (a != ignore && !a.isCancelled() && a.getDoctor().getDoctorId().equals(doctor.getDoctorId())
                    && a.getDate().equals(date) && a.getTimeSlot().equals(slot)) inSlot++;
        }
        return Math.max(0, Math.min(slotCapacity(doctor) - inSlot, spotsLeftOnDay(doctor, date, ignore)));
    }

    /** True if this patient already has an active appointment with the doctor on that date. */
    public boolean hasAppointmentOnDay(Patient p, Doctor doctor, String date, Appointment ignore) {
        for (int i = 0; i < appointmentCount; i++) {
            Appointment a = appointments[i];
            if (a != ignore && !a.isCancelled() && a.getPatient().getPatientId().equals(p.getPatientId())
                    && a.getDoctor().getDoctorId().equals(doctor.getDoctorId()) && a.getDate().equals(date)) return true;
        }
        return false;
    }

    public void rescheduleAppointment(Appointment a, String newDate, String newSlot) throws SlotTakenException {
        if (a.isCancelled()) throw new IllegalArgumentException("A cancelled appointment cannot be rescheduled.");
        if (Appointment.COMPLETED.equals(a.getStatus()))
            throw new IllegalArgumentException("A completed appointment cannot be rescheduled.");
        checkBookable(a.getDoctor(), newDate, newSlot, a);
        if (hasAppointmentOnDay(a.getPatient(), a.getDoctor(), newDate, a))
            throw new IllegalArgumentException(a.getPatient().getName() + " already has an appointment with "
                    + a.getDoctor() + " on " + newDate + ".");
        a.reschedule(newDate, newSlot);
        a.setQueueNumber(nextQueueNumber(a.getDoctor(), newDate, a));
    }

    public void cancelAppointment(Appointment a) {
        if (Appointment.COMPLETED.equals(a.getStatus()))
            throw new IllegalArgumentException("A completed appointment cannot be cancelled.");
        a.setStatus(Appointment.CANCELLED);
    }

    public void updateStatus(Appointment a, String status) throws SlotTakenException {
        if (Appointment.CANCELLED.equals(status)) { cancelAppointment(a); return; }
        if (a.isCancelled() && !isSlotAvailable(a.getDoctor(), a.getDate(), a.getTimeSlot(), a))
            throw new SlotTakenException("That slot was taken after this appointment was cancelled.");
        a.setStatus(status);
    }

    public Appointment[] getAppointments() { return Arrays.copyOf(appointments, appointmentCount); }

    /** A patient's appointments, found by the contact number they booked with. */
    public Appointment[] getAppointmentsForContact(String contact) {
        Appointment[] out = new Appointment[appointmentCount];
        int n = 0;
        String c = contact == null ? "" : contact.trim();
        for (int i = 0; i < appointmentCount; i++)
            if (!c.isEmpty() && appointments[i].getPatient().getContactNumber().equals(c)) out[n++] = appointments[i];
        return Arrays.copyOf(out, n);
    }

    public Appointment[] getAppointmentsForPatient(Patient p) {
        Appointment[] out = new Appointment[appointmentCount];
        int n = 0;
        for (int i = 0; i < appointmentCount; i++)
            if (p != null && appointments[i].getPatient().getPatientId().equals(p.getPatientId())) out[n++] = appointments[i];
        return Arrays.copyOf(out, n);
    }

    /** Search by one keyword: matches patient name, doctor name or date. Blank returns everything. */
    public Appointment[] searchAppointments(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        Appointment[] out = new Appointment[appointmentCount];
        int n = 0;
        for (int i = 0; i < appointmentCount; i++) {
            Appointment a = appointments[i];
            if (k.isEmpty() || a.getPatient().getName().toLowerCase().contains(k)
                    || a.getDoctor().getName().toLowerCase().contains(k) || a.getDate().contains(k)) out[n++] = a;
        }
        return Arrays.copyOf(out, n);
    }

    /** Overloaded search: any blank field is ignored. */
    public Appointment[] searchAppointments(String patientName, String doctorName, String date) {
        Appointment[] out = new Appointment[appointmentCount];
        int n = 0;
        for (int i = 0; i < appointmentCount; i++) {
            Appointment a = appointments[i];
            if (matches(a.getPatient().getName(), patientName) && matches(a.getDoctor().getName(), doctorName)
                    && matches(a.getDate(), date)) out[n++] = a;
        }
        return Arrays.copyOf(out, n);
    }

    /** A doctor's non-cancelled appointments for a day, in queue order. */
    public Appointment[] getDoctorQueue(Doctor d, String date) {
        Appointment[] out = new Appointment[appointmentCount];
        int n = 0;
        for (int i = 0; i < appointmentCount; i++) {
            Appointment a = appointments[i];
            if (d != null && !a.isCancelled() && a.getDoctor().getDoctorId().equals(d.getDoctorId())
                    && a.getDate().equals(date)) out[n++] = a;
        }
        out = Arrays.copyOf(out, n);
        Arrays.sort(out, (x, y) -> Integer.compare(x.getQueueNumber(), y.getQueueNumber()));
        return out;
    }

    // ---------- helpers ----------
    private boolean matches(String value, String filter) {
        return filter == null || filter.trim().isEmpty() || value.toLowerCase().contains(filter.trim().toLowerCase());
    }

    private int nextQueueNumber(Doctor d, String date) { return nextQueueNumber(d, date, null); }

    private int nextQueueNumber(Doctor d, String date, Appointment ignore) {
        int max = 0;
        for (int i = 0; i < appointmentCount; i++) {
            Appointment a = appointments[i];
            if (a != ignore && a.getDoctor().getDoctorId().equals(d.getDoctorId()) && a.getDate().equals(date))
                max = Math.max(max, a.getQueueNumber());
        }
        return max + 1;
    }

    private void validateDate(String date) {
        try {
            if (LocalDate.parse(date.trim()).isBefore(LocalDate.now()))
                throw new IllegalArgumentException("The date cannot be in the past.");
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Choose a date from the calendar (or enter it as yyyy-MM-dd).");
        }
    }

    /** The date must be today or later, on a day the doctor works, in one of the doctor's slots, and still free. */
    private void checkBookable(Doctor doctor, String date, String slot, Appointment ignore) throws SlotTakenException {
        validateDate(date);
        validateDay(doctor, date);
        validateSlot(doctor, slot);
        if (spotsLeftOnDay(doctor, date, ignore) == 0)
            throw new SlotTakenException(doctor + " is fully booked on " + date
                    + " (maximum of " + MAX_PATIENTS_PER_DAY + " patients a day).");
        if (!isSlotAvailable(doctor, date, slot, ignore))
            throw new SlotTakenException("The " + slot + " slot with " + doctor + " on " + date + " is full.");
    }

    private void validateDay(Doctor d, String date) {
        DayOfWeek day = LocalDate.parse(date.trim()).getDayOfWeek();
        if (!d.worksOn(day))
            throw new IllegalArgumentException(d + " is not available on "
                    + day.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH)
                    + "s.\nAvailable days: " + d.daysText() + ".");
    }

    private void validateSlot(Doctor d, String slot) {
        if (slot == null || !d.offersSlot(slot))
            throw new IllegalArgumentException(d + " does not accept the time slot " + slot + ".");
    }

    private String[] patientIds() {
        String[] ids = new String[patientCount];
        for (int i = 0; i < patientCount; i++) ids[i] = patients[i].getPatientId();
        return ids;
    }

    private String[] doctorIds() {
        String[] ids = new String[doctorCount];
        for (int i = 0; i < doctorCount; i++) ids[i] = doctors[i].getDoctorId();
        return ids;
    }

    private String[] appointmentIds() {
        String[] ids = new String[appointmentCount];
        for (int i = 0; i < appointmentCount; i++) ids[i] = appointments[i].getAppointmentId();
        return ids;
    }

    /** Next unique id such as P003: highest existing number + 1. */
    private String nextId(String prefix, String[] existing) {
        int max = 0;
        for (String id : existing) {
            try { max = Math.max(max, Integer.parseInt(id.substring(prefix.length()))); }
            catch (NumberFormatException ignored) { }
        }
        return prefix + String.format("%03d", max + 1);
    }
}
