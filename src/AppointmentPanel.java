import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Staff view of all appointments in a table: search, reschedule, cancel, update status.
 */
public class AppointmentPanel extends JPanel implements Refreshable {
    private final ClinicManager manager;
    private final JTable table;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Patient", "Doctor", "Date", "Time", "Queue #", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTextField searchField = new JTextField(18);
    private Appointment[] shown = new Appointment[0];

    public AppointmentPanel(ClinicManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 28, 16, 28));
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTable(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search (patient, doctor or date):"));
        top.add(searchField);
        JButton search = new JButton("Search");
        search.addActionListener(e -> search());
        searchField.addActionListener(e -> search());
        JButton all = new JButton("Show All");
        all.addActionListener(e -> { searchField.setText(""); refreshTable(); });
        top.add(search);
        top.add(all);
        JButton resched = new JButton("Reschedule");
        resched.addActionListener(e -> rescheduleSelected());
        JButton status = new JButton("Update Status");
        status.addActionListener(e -> updateStatus());
        bottom.add(resched);
        bottom.add(status);
        JButton cancel = new JButton("Cancel Selected");
        cancel.addActionListener(e -> cancelSelected());
        bottom.add(cancel);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        refresh();
    }

    @Override
    public void refresh() {
        refreshTable();
    }

    public void refreshTable() {
        shown = manager.searchAppointments(searchField.getText());
        tableModel.setRowCount(0);
        for (Appointment a : shown)
            tableModel.addRow(new Object[]{a.getAppointmentId(), a.getPatient().getName(), a.getDoctor(),
                    a.getDate(), a.getTimeSlot(), a.getQueueNumber(), a.getStatus()});
    }

    public void search() { refreshTable(); }

    private Appointment selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.length) {
            JOptionPane.showMessageDialog(this, "Select an appointment in the table first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return shown[row];
    }

    public void cancelSelected() {
        Appointment a = selected();
        if (a == null) return;
        if (JOptionPane.showConfirmDialog(this, "Cancel appointment " + a.getAppointmentId() + "?\nThe time slot will be freed.",
                "Confirm Cancel", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            manager.cancelAppointment(a);
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Cancel", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rescheduleSelected() {
        Appointment a = selected();
        if (a == null) return;
        SchedulePicker picker = new SchedulePicker(manager);
        picker.setDoctor(a.getDoctor(), a);
        JPanel box = new JPanel(new BorderLayout(0, 12));
        box.add(Theme.label("Dr. " + a.getDoctor().getName() + "  \u2022  available " + a.getDoctor().daysText()
                + "  \u2022  now " + a.getDate() + " at " + a.getTimeSlot(), Font.BOLD, 13f, Theme.INK), BorderLayout.NORTH);
        box.add(picker, BorderLayout.CENTER);
        while (picker.describeChoice() == null) {
            if (JOptionPane.showConfirmDialog(this, box, "Reschedule " + a.getAppointmentId(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            if (picker.describeChoice() == null)
                JOptionPane.showMessageDialog(this, "Pick a new date and a time slot first.",
                        "Nothing Selected", JOptionPane.WARNING_MESSAGE);
        }
        try {
            manager.rescheduleAppointment(a, picker.getSelectedDate(), picker.getSelectedSlot());
            refreshTable();
            JOptionPane.showMessageDialog(this, "Rescheduled to " + a.getDate() + " at " + a.getTimeSlot()
                    + " (queue #" + a.getQueueNumber() + ").", "Rescheduled", JOptionPane.INFORMATION_MESSAGE);
        } catch (SlotTakenException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage() + "\nPlease pick another slot.",
                    "Slot Already Booked", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Reschedule", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void updateStatus() {
        Appointment a = selected();
        if (a == null) return;
        String[] options = {Appointment.PENDING, Appointment.COMPLETED, Appointment.CANCELLED};
        String choice = (String) JOptionPane.showInputDialog(this, "New status for " + a.getAppointmentId() + ":",
                "Update Status", JOptionPane.PLAIN_MESSAGE, null, options, a.getStatus());
        if (choice == null) return;
        try {
            manager.updateStatus(a, choice);
            refreshTable();
        } catch (SlotTakenException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Update", JOptionPane.ERROR_MESSAGE);
        }
    }
}
