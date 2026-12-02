import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Add doctors (specialization drop-down, available days, time slots) and list them. */
public class DoctorFormPanel extends JPanel implements Refreshable {
    private static final int REMOVE_COL = 5;
    private static final String[] DAY_LABELS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private static final DayOfWeek[] DAYS = {
        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
    };

    private final ClinicManager manager;
    private final JTextField nameField = new JTextField(18);
    private final JTextField ageField = new JTextField(18);
    private final JTextField contactField = new JTextField(18);
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField emailField = new JTextField(18);
    private final JComboBox<String> specBox = new JComboBox<>(Doctor.SPECIALIZATIONS);
    private final JPasswordField passField = new JPasswordField(18);
    private final JPasswordField confirmField = new JPasswordField(18);
    private final Chip[] dayChips = new Chip[DAYS.length];
    private final Chip[] slotChips = new Chip[ClinicManager.TIME_SLOTS.length];
    private final JTable table;
    private Doctor[] shown = new Doctor[0];
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Specialization", "Available Days", "Available Slots", ""}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public DoctorFormPanel(ClinicManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 20, 16, 20));
        JPanel form = new JPanel(new GridBagLayout());
        FormUtil.addRow(form, 0, "Full name:", nameField, 262);
        FormUtil.addRow(form, 1, "Age:", ageField, 262);
        FormUtil.addRow(form, 2, "Contact number:", contactField, 262);
        FormUtil.addRow(form, 3, "Gender:", genderBox, 262);
        FormUtil.addRow(form, 4, "Email:", emailField, 262);
        FormUtil.addRow(form, 5, "Specialization:", specBox, 262);
        FormUtil.addRow(form, 6, "Available days:", dayPanel(), 262);
        FormUtil.addRow(form, 7, "Time slots:", slotPanel(), 262);
        JButton add = new JButton("Add Doctor");
        add.addActionListener(e -> handleAdd());
        FormUtil.addRow(form, 8, "Doctor password:", passField, 262);
        FormUtil.addRow(form, 9, "Confirm password:", confirmField, 262);
        FormUtil.addButton(form, 10, add);
        JPanel left = new JPanel(new BorderLayout());
        left.add(form, BorderLayout.NORTH);
        JScrollPane leftScroll = new JScrollPane(left, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        leftScroll.setBorder(null);
        add(leftScroll, BorderLayout.WEST);
        table = new JTable(model);
        Theme.styleTable(table);
        RemoveColumn.install(table, REMOVE_COL, "Remove doctor", this::removeDoctorAt);
        JButton changePw = new JButton("Change Doctor Password");
        changePw.putClientProperty("style", "outline");
        changePw.addActionListener(e -> changePassword());
        JPanel below = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        below.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        below.add(changePw);
        JPanel right = new JPanel(new BorderLayout());
        right.add(new JScrollPane(table), BorderLayout.CENTER);
        right.add(below, BorderLayout.SOUTH);
        add(right, BorderLayout.CENTER);
    }

    /** Sets a new password for the doctor selected in the list (the doctor uses it to open their own queue). */
    private void changePassword() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.length) {
            JOptionPane.showMessageDialog(this, "Select a doctor in the list first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Doctor d = shown[row];
        JPasswordField a = new JPasswordField(16), b = new JPasswordField(16);
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 6));
        p.add(new JLabel("New password for " + d + ":"));
        p.add(a);
        p.add(new JLabel("Confirm new password:"));
        p.add(b);
        if (JOptionPane.showConfirmDialog(this, p, "Change Doctor Password", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        String x = new String(a.getPassword()), y = new String(b.getPassword());
        if (!x.equals(y)) {
            JOptionPane.showMessageDialog(this, "The two passwords do not match.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            d.setPassword(x);
            JOptionPane.showMessageDialog(this, "The password of " + d + " was changed.", "Password Changed",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** One small button per weekday: click to switch the day on or off. */
    private JPanel dayPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        p.setOpaque(false);
        for (int i = 0; i < DAYS.length; i++) {
            Chip c = new Chip(DAY_LABELS[i], 34, 30);
            c.onClick(() -> c.setSelected(!c.isSelected()));
            dayChips[i] = c;
            p.add(c);
        }
        return p;
    }

    /** One small button per time slot: click to switch the slot on or off. */
    private JPanel slotPanel() {
        JPanel p = new JPanel(new GridLayout(0, 4, 4, 4));
        p.setOpaque(false);
        for (int i = 0; i < slotChips.length; i++) {
            Chip c = new Chip(ClinicManager.TIME_SLOTS[i], 62, 30);
            c.onClick(() -> c.setSelected(!c.isSelected()));
            slotChips[i] = c;
            p.add(c);
        }
        return p;
    }

    private void removeDoctorAt(int row) {
        if (row < 0 || row >= shown.length) return;
        Doctor d = shown[row];
        int r = JOptionPane.showConfirmDialog(this,
                "Remove " + d + " (" + d.getDoctorId() + ")?\nThis cannot be undone.",
                "Remove Doctor", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            manager.removeDoctor(d);
            refresh();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Remove Doctor", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAdd() {
        try {
            int age = Integer.parseInt(ageField.getText().trim());
            List<DayOfWeek> days = new ArrayList<>();
            for (int i = 0; i < dayChips.length; i++) if (dayChips[i].isSelected()) days.add(DAYS[i]);
            List<String> slots = new ArrayList<>();
            for (int i = 0; i < slotChips.length; i++) if (slotChips[i].isSelected()) slots.add(ClinicManager.TIME_SLOTS[i]);
            String pw = new String(passField.getPassword());
            if (!pw.equals(new String(confirmField.getPassword())))
                throw new IllegalArgumentException("The two passwords do not match.");
            Doctor d = manager.addDoctor(nameField.getText(), age, contactField.getText(),
                    (String) genderBox.getSelectedItem(), emailField.getText(), (String) specBox.getSelectedItem(),
                    slots.toArray(new String[0]), days.toArray(new DayOfWeek[0]), pw);
            JOptionPane.showMessageDialog(this, "Doctor added with ID " + d.getDoctorId() + ".\nThe doctor opens their own queue with the password you set.",
                    "Doctor Added", JOptionPane.INFORMATION_MESSAGE);
            nameField.setText(""); ageField.setText(""); contactField.setText(""); emailField.setText("");
            passField.setText(""); confirmField.setText("");
            specBox.setSelectedIndex(0);
            for (Chip c : dayChips) c.setSelected(false);
            for (Chip c : slotChips) c.setSelected(false);
            refresh();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a whole number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String shortTime(String t) { return (t.startsWith("0") ? t.substring(1) : t).replace(":00", ""); }

    /** "8 AM - 4 PM (8)": first and last slot, and how many slots. */
    private static String slotSummary(Doctor d) {
        String[] s = d.getAvailableSlots();
        List<String> all = Arrays.asList(ClinicManager.TIME_SLOTS);
        int lo = Integer.MAX_VALUE, hi = -1;
        for (String x : s) {
            int i = all.indexOf(x);
            if (i < 0) return String.join(", ", s);
            lo = Math.min(lo, i);
            hi = Math.max(hi, i);
        }
        return shortTime(all.get(lo)) + "\u2013" + shortTime(all.get(hi)) + " (" + s.length + ")";
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        shown = manager.getDoctors();
        for (Doctor d : shown)
            model.addRow(new Object[]{d.getDoctorId(), "Dr. " + d.getName(), d.getSpecialization(),
                    d.daysCompact(), slotSummary(d), ""});
    }
}
