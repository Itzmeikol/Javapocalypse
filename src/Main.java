import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Main window: home screen that switches between the role screens. */
public class MainFrame extends JFrame {
    public static final String WELCOME = "WELCOME";
    public static final String PATIENT = "PATIENT";
    public static final String STAFF = "STAFF";
    public static final String DOCTOR = "DOCTOR";

    private final ClinicManager manager;
    private final FileHandler fileHandler;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final PatientPanel patientPanel;
    private final StaffPanel staffPanel;
    private final DoctorPanel doctorPanel;

    public MainFrame(ClinicManager manager, FileHandler fileHandler) {
        super("Clinic Q: Clinic Appointment System");
        this.manager = manager;
        this.fileHandler = fileHandler;
        patientPanel = new PatientPanel(manager, this);
        staffPanel = new StaffPanel(manager, this);
        doctorPanel = new DoctorPanel(manager, this);

        cardPanel.add(new HomePanel(this), WELCOME);
        cardPanel.add(patientPanel, PATIENT);
        cardPanel.add(staffPanel, STAFF);
        cardPanel.add(doctorPanel, DOCTOR);
        add(cardPanel);

        setIconImage(Theme.appIcon(64));
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { saveAndExit(); }
        });
        setSize(1120, 820);
        setMinimumSize(new Dimension(980, 680));
        setLocationRelativeTo(null);
    }

    /** Asks for the password if this screen is protected (Clinic Staff; doctors sign in on their own screen). Returns false if access was not granted. */
    private boolean allowed(String name, int tab) {
        if (WELCOME.equals(name)) {            // going home locks everything again
            Access.lockAll();
            doctorPanel.lock();                // each doctor's queue closes again too
            return true;
        }
        if (STAFF.equals(name))
            return Access.unlock(this, Access.STAFF, "Clinic Staff", "Enter the staff password to continue.");
        return true;               // Patient (booking) is open to everyone; Doctor asks for the doctor's own password on its screen
    }

    /** Shows a screen, keeping whichever tab was open last. */
    public void showScreen(String name) {
        if (!allowed(name, -1)) return;
        if (PATIENT.equals(name)) patientPanel.refresh();
        else if (STAFF.equals(name)) staffPanel.refresh();
        else if (DOCTOR.equals(name)) doctorPanel.refresh();
        cardLayout.show(cardPanel, name);
    }

    /** Shows a screen and opens one of its tabs (0 = first tab). */
    public void showScreen(String name, int tab) {
        if (!allowed(name, tab)) return;
        if (PATIENT.equals(name)) patientPanel.selectTab(tab);
        else if (STAFF.equals(name)) staffPanel.selectTab(tab);
        showScreen(name);
    }

    public void saveAndExit() {
        if (!fileHandler.saveData(manager)) {
            int r = JOptionPane.showConfirmDialog(this, fileHandler.getMessage() + "\nExit without saving?",
                    "Save Error", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
            if (r != JOptionPane.YES_OPTION) return;
        }
        dispose();
        System.exit(0);
    }
}
