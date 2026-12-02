import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Pick a date and a time for one doctor: a calendar that only lights up the days the doctor works,
 * and, once a day is chosen, that day's time slots (already-booked slots are shown greyed out).
 */
public class SchedulePicker extends JPanel {
    private static final DateTimeFormatter NICE = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH);

    private final ClinicManager manager;
    private final CalendarPicker calendar = new CalendarPicker();
    private final JLabel slotTitle = Theme.label("Available times", Font.BOLD, 16f, Theme.INK);
    private final JLabel slotSub = Theme.label(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final JPanel slotArea = new JPanel(new BorderLayout());
    private Doctor doctor;
    private Appointment ignore;
    private String selectedSlot;
    private Runnable onChange = () -> { };

    public SchedulePicker(ClinicManager manager) {
        this.manager = manager;
        setOpaque(false);
        setLayout(new GridBagLayout());

        calendar.setOnPick(d -> { selectedSlot = null; showSlots(); onChange.run(); });
        slotArea.setOpaque(false);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBorder(new EmptyBorder(4, 0, 0, 0));
        slotTitle.setAlignmentX(LEFT_ALIGNMENT);
        slotSub.setAlignmentX(LEFT_ALIGNMENT);
        slotArea.setAlignmentX(LEFT_ALIGNMENT);
        right.add(slotTitle);
        right.add(Box.createVerticalStrut(2));
        right.add(slotSub);
        right.add(Box.createVerticalStrut(14));
        right.add(slotArea);

        JPanel divider = new JPanel();
        divider.setBackground(Theme.LINE);
        divider.setPreferredSize(new Dimension(1, 10));

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0; c.fill = GridBagConstraints.VERTICAL; c.anchor = GridBagConstraints.NORTH;
        c.gridx = 0; c.insets = new Insets(0, 0, 0, 24);
        add(calendar, c);
        c.gridx = 1; c.insets = new Insets(4, 0, 4, 0);
        add(divider, c);
        c.gridx = 2; c.insets = new Insets(0, 28, 0, 0); c.weightx = 1; c.fill = GridBagConstraints.BOTH;
        add(right, c);
        showSlots();
    }

    public void setOnChange(Runnable r) { this.onChange = r; }

    /** Shows this doctor's calendar. {@code ignore} is an appointment being moved: its own slot counts as free. */
    public void setDoctor(Doctor d, Appointment ignore) {
        this.doctor = d;
        this.ignore = ignore;
        selectedSlot = null;
        calendar.setSelectedDate(null);
        calendar.setAvailability(day -> manager.hasOpenSlot(doctor, day, this.ignore));
        calendar.jumpToFirstAvailable();
        showSlots();
        onChange.run();
    }

    /** Re-reads the bookings (e.g. after someone else took a slot). */
    public void reload() {
        selectedSlot = null;
        calendar.repaint();
        showSlots();
        onChange.run();
    }

    public String getSelectedDate() {
        LocalDate d = calendar.getSelectedDate();
        return d == null ? null : d.toString();
    }

    public String getSelectedSlot() { return selectedSlot; }

    /** "Monday, November 30, 2026 at 09:00 AM", or null until both are chosen. */
    public String describeChoice() {
        LocalDate d = calendar.getSelectedDate();
        return d == null || selectedSlot == null ? null : NICE.format(d) + " at " + selectedSlot;
    }

    private void showSlots() {
        slotArea.removeAll();
        LocalDate d = calendar.getSelectedDate();
        if (doctor == null || d == null) {
            slotTitle.setText("Available times");
            slotSub.setText(doctor == null ? " " : "Pick a highlighted day on the calendar.");
            JLabel hint = new JLabel("<html><div style='width:230px'>Days with a green dot are when "
                    + (doctor == null ? "the doctor" : "Dr. " + doctor.getName()) + " is in. Grey days are "
                    + "off days or fully booked (20 patients a day).</div></html>");
            hint.setFont(Theme.font(Font.PLAIN, 13f));
            hint.setForeground(Theme.MUTED);
            slotArea.add(hint, BorderLayout.NORTH);
        } else {
            slotTitle.setText(NICE.format(d));
            int left = manager.spotsLeftOnDay(doctor, d.toString(), ignore);
            slotSub.setText("Choose a time slot   \u2022   " + left + " of " + ClinicManager.MAX_PATIENTS_PER_DAY
                    + " spots left today");
            JPanel grid = new JPanel(new GridLayout(0, 3, 8, 8));
            grid.setOpaque(false);
            java.util.List<Chip> chips = new java.util.ArrayList<>();
            for (String slot : doctor.getAvailableSlots()) {
                int spots = manager.spotsLeftInSlot(doctor, d.toString(), slot, ignore);
                boolean free = spots > 0;
                Chip chip = new Chip(slot, 100, 44);
                if (!free) chip.setUnavailable("Full");
                else {
                    chip.setNote(spots + (spots == 1 ? " spot left" : " spots left"));
                    chip.onClick(() -> {
                        selectedSlot = slot;
                        for (Chip x : chips) x.setSelected(x == chip);
                        onChange.run();
                    });
                }
                chips.add(chip);
                grid.add(chip);
            }
            JPanel wrap = new JPanel(new BorderLayout());
            wrap.setOpaque(false);
            wrap.add(grid, BorderLayout.NORTH);
            slotArea.add(wrap, BorderLayout.NORTH);
        }
        slotArea.revalidate();
        slotArea.repaint();
    }
}
