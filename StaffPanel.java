import javax.swing.*;
import java.awt.*;

/** Clinic staff screen: manage patients, doctors and all appointments. */
public class StaffPanel extends JPanel implements Refreshable {
    private final JTabbedPane tabs = new JTabbedPane();

    public StaffPanel(ClinicManager manager, MainFrame frame) {
        setLayout(new BorderLayout());
        tabs.addTab("Patients", new PatientListPanel(manager));
        tabs.addTab("Doctors", new DoctorFormPanel(manager));
        tabs.addTab("Book Appointment", new BookingPanel(manager));
        tabs.addTab("Appointments", new AppointmentPanel(manager));
        Refreshable.wire(tabs);
        add(Screens.header("Clinic Staff / Receptionist", frame), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    @Override public void refresh() { Refreshable.refreshSelected(tabs); }

    /** Opens the tab with this index (used by the navigation bar). */
    public void selectTab(int index) {
        if (index >= 0 && index < tabs.getTabCount()) tabs.setSelectedIndex(index);
    }
}
