import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.EnumSet;
import java.util.Locale;

public class Doctor extends Person {
    /** The specializations offered in the drop-down list. */
    public static final String[] SPECIALIZATIONS = {
        "Family Medicine", "Internal Medicine", "Pediatrics", "Obstetrics & Gynecology (OB/GYN)",
        "Dermatology", "Cardiology", "Endocrinology", "Orthopedics",
        "ENT (Otolaryngology) & Ophthalmology", "Dentist"
    };

    /** Monday to Friday: used when a doctor has no days saved (older data files). */
    public static final DayOfWeek[] WEEKDAYS = {
        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
    };

    private final String doctorId;
    private String specialization;
    private String[] availableSlots;
    private DayOfWeek[] availableDays;
    private String passwordHash;      // SHA-256 of the doctor's own password (the password itself is never stored)

    public static final int MIN_PASSWORD_LENGTH = 4;

    public Doctor(String doctorId, String name, int age, String contactNumber, String gender,
                  String email, String specialization, String[] availableSlots) {
        this(doctorId, name, age, contactNumber, gender, email, specialization, availableSlots, WEEKDAYS);
    }

    public Doctor(String doctorId, String name, int age, String contactNumber, String gender,
                  String email, String specialization, String[] availableSlots, DayOfWeek[] availableDays) {
        super(name, age, contactNumber, gender, email);
        this.doctorId = doctorId;
        setSpecialization(specialization);
        setAvailableSlots(availableSlots);
        setAvailableDays(availableDays);
        this.passwordHash = hash(defaultPassword(doctorId));    // until staff set a personal one
    }

    /** Same as above, with the doctor's own password. */
    public Doctor(String doctorId, String name, int age, String contactNumber, String gender,
                  String email, String specialization, String[] availableSlots, DayOfWeek[] availableDays,
                  String password) {
        this(doctorId, name, age, contactNumber, gender, email, specialization, availableSlots, availableDays);
        setPassword(password);
    }

    // ---------- the doctor's own password ----------
    /** Password given to a doctor who has none yet (e.g. records from an older file): "clinicq" + id, like clinicqd001. */
    public static String defaultPassword(String doctorId) { return "clinicq" + doctorId.toLowerCase(); }

    public boolean checkPassword(char[] typed) {
        if (typed == null || typed.length == 0) return false;
        return MessageDigest.isEqual(passwordHash.getBytes(StandardCharsets.UTF_8),
                hash(new String(typed)).getBytes(StandardCharsets.UTF_8));
    }

    public void setPassword(String plain) {
        if (plain == null || plain.length() < MIN_PASSWORD_LENGTH)
            throw new IllegalArgumentException("The doctor password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        this.passwordHash = hash(plain);
    }

    /** What is saved in the data file. */
    public String getPasswordHash() { return passwordHash; }

    public void setPasswordHash(String h) {
        if (h == null || !h.matches("[0-9a-f]{64}")) throw new IllegalArgumentException("Damaged password.");
        this.passwordHash = h;
    }

    private static String hash(String s) {
        try {
            byte[] b = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public String getDoctorId() { return doctorId; }
    public String getSpecialization() { return specialization; }
    public String[] getAvailableSlots() { return availableSlots.clone(); }
    public DayOfWeek[] getAvailableDays() { return availableDays.clone(); }

    public void setSpecialization(String specialization) {
        if (specialization == null || specialization.trim().isEmpty())
            throw new IllegalArgumentException("Please select a specialization.");
        this.specialization = specialization.trim();
    }

    public void setAvailableSlots(String[] slots) {
        if (slots == null || slots.length == 0)
            throw new IllegalArgumentException("Select at least one available time slot.");
        this.availableSlots = slots.clone();
    }

    /** Days are kept in week order (Monday first) and without duplicates. */
    public void setAvailableDays(DayOfWeek[] days) {
        if (days == null || days.length == 0)
            throw new IllegalArgumentException("Select at least one available day.");
        EnumSet<DayOfWeek> set = EnumSet.noneOf(DayOfWeek.class);
        for (DayOfWeek d : days) set.add(d);
        this.availableDays = set.toArray(new DayOfWeek[0]);
    }

    public boolean offersSlot(String slot) {
        for (String s : availableSlots) if (s.equals(slot)) return true;
        return false;
    }

    public boolean worksOn(DayOfWeek day) {
        for (DayOfWeek d : availableDays) if (d == day) return true;
        return false;
    }

    /** "Mon, Wed, Fri" */
    public String daysText() {
        StringBuilder sb = new StringBuilder();
        for (DayOfWeek d : availableDays) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(d.getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
        }
        return sb.toString();
    }

    /** Short form for tables and hints: runs of 3+ days become a range, e.g. "Mon\u2013Fri" or "Mon\u2013Wed, Sat". */
    public String daysCompact() {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < availableDays.length) {
            int j = i;
            while (j + 1 < availableDays.length && availableDays[j + 1].getValue() == availableDays[j].getValue() + 1) j++;
            if (sb.length() > 0) sb.append(", ");
            String first = availableDays[i].getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            if (j - i >= 2) sb.append(first).append('\u2013')
                    .append(availableDays[j].getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            else for (int k = i; k <= j; k++) {
                if (k > i) sb.append(", ");
                sb.append(availableDays[k].getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            }
            i = j + 1;
        }
        return sb.toString();
    }

    /** Saved form of the days: "MONDAY;WEDNESDAY". */
    public String daysCode() {
        StringBuilder sb = new StringBuilder();
        for (DayOfWeek d : availableDays) {
            if (sb.length() > 0) sb.append(';');
            sb.append(d.name());
        }
        return sb.toString();
    }

    /** Reads the saved form back. Throws IllegalArgumentException if it is damaged. */
    public static DayOfWeek[] parseDays(String code) {
        String[] parts = code.split(";");
        DayOfWeek[] out = new DayOfWeek[parts.length];
        for (int i = 0; i < parts.length; i++) out[i] = DayOfWeek.valueOf(parts[i].trim());
        return out;
    }

    @Override
    public String displayInfo() {
        return "Dr. " + getName() + " (" + specialization + "), Days: " + daysText()
                + ", Slots: " + String.join(", ", availableSlots);
    }

    @Override
    public String toString() { return "Dr. " + getName() + " (" + specialization + ")"; }
}
