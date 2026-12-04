import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Staff list of every patient, with a remove (trash can) button on each row. Patients are added by booking. */
public class PatientListPanel extends JPanel implements Refreshable {
    private static final int REMOVE_COL = 6;
    private final ClinicManager manager;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Age", "Gender", "Contact", "Email", ""}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private Patient[] shown = new Patient[0];

    public PatientListPanel(ClinicManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 28, 16, 28));
        Theme.styleTable(table);
        RemoveColumn.install(table, REMOVE_COL, "Remove patient", this::removeAt);

        JLabel hint = Theme.label("Patients are added automatically when they book an appointment.",
                Font.PLAIN, 13f, Theme.MUTED);
        add(hint, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        shown = manager.getPatients();
        for (Patient p : shown)
            model.addRow(new Object[]{p.getPatientId(), p.getName(), p.getAge(), p.getGender(),
                    p.getContactNumber(), p.getEmail(), ""});
    }

    private void removeAt(int row) {
        if (row < 0 || row >= shown.length) return;
        Patient p = shown[row];
        int r = JOptionPane.showConfirmDialog(this,
                "Remove " + p + "?\nTheir past appointments will be removed too. This cannot be undone.",
                "Remove Patient", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            manager.removePatient(p);
            refresh();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Remove Patient", JOptionPane.ERROR_MESSAGE);
        }
    }
}
