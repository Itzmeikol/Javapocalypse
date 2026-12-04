/** Thrown when the chosen doctor/date/time slot is already booked. */
public class SlotTakenException extends Exception {
    public SlotTakenException(String message) { super(message); }
}
