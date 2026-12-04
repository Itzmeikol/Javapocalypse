import javax.swing.*;
import java.awt.*;

/** Patient screen: just the booking page (no registration, no password). */
public class PatientPanel extends JPanel implements Refreshable {
    private final BookingPanel booking;

    public PatientPanel(ClinicManager manager, MainFrame frame) {
        setLayout(new BorderLayout());
        booking = new BookingPanel(manager);
        add(Screens.header("Patient", frame), BorderLayout.NORTH);
        add(booking, BorderLayout.CENTER);
    }

    @Override public void refresh() { booking.refresh(); }

    /** The patient screen has only one page, so there is nothing to switch (kept so the navigation bar can call it). */
    public void selectTab(int index) { }
}
