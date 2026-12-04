import java.awt.Component;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Password protection for the Clinic Staff screen.
 * The area is asked for its password when it is opened, and stays open until the user goes back to the Home screen
 * (or exits), which locks it again.
 * (Doctors do NOT use this: each doctor has their own password, see Doctor.java and DoctorPanel.java.)
 *
 * TO CHANGE THE STAFF PASSWORD: edit the constant below.
 */
public final class Access {
    private Access() { }

    public static final String STAFF = "STAFF";

    private static final String STAFF_PASSWORD = "clinicqstaff";
    private static final int MAX_TRIES = 3;

    private static final Map<String, String> PASSWORDS = new HashMap<>();
    private static final Set<String> unlocked = new HashSet<>();

    static {
        PASSWORDS.put(STAFF, STAFF_PASSWORD);
    }

    public static boolean isUnlocked(String area) { return unlocked.contains(area); }

    /** True (and unlocks the area) if the typed password is right for that area. */
    public static boolean verify(String area, char[] typed) {
        String pw = PASSWORDS.get(area);
        boolean ok = pw != null && typed != null && pw.equals(new String(typed));
        if (ok) unlocked.add(area);
        return ok;
    }

    /** Locks every area again (called when the user returns to the Home screen). */
    public static void lockAll() { unlocked.clear(); }

    /**
     * Asks for the password if the area is still locked, in the floating password box. A wrong password shows
     * the "Access denied" card with "Try again"; after three wrong passwords access is refused.
     * Returns true if the area is open (already unlocked, or the right password was typed).
     */
    public static boolean unlock(Component parent, String area, String title, String message) {
        if (isUnlocked(area)) return true;
        return AccessDialog.show(parent, title, message, typed -> verify(area, typed), MAX_TRIES);
    }
}
