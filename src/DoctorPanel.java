import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Doctor screen. Two pages:
 *   1) SIGN-IN: pick your name and type YOUR OWN password (a doctor can only open their own queue).
 *   2) QUEUE: a calendar (green days = you have patients, grey days = none). Click a day to see that day's queue
 *      and mark patients as Completed. "Lock" returns to the sign-in page; going Home also locks it.
 */
public class DoctorPanel extends JPanel implements Refreshable {
    private static final String PICK = "pick", QUEUE = "queue";
    private static final DateTimeFormatter NICE = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH);
    private static final int MAX_TRIES = 3;

    private final ClinicManager manager;
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);

    // sign-in page
    private final JComboBox<Doctor> doctorBox = new JComboBox<>();

    // queue page
    private Doctor current;                 // the doctor who is signed in (null = locked)
    private LocalDate selectedDate;
    private final CalendarPicker calendar = new CalendarPicker();
    private final JLabel doctorTitle = Theme.label(" ", Font.BOLD, 16f, Theme.INK);
    private final JLabel doctorSub = Theme.label(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final JLabel dayTitle = Theme.label(" ", Font.BOLD, 17f, Theme.INK);
    private final JLabel daySub = Theme.label(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Queue #", "Time", "Patient", "Contact", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private Appointment[] queue = new Appointment[0];

    public DoctorPanel(ClinicManager manager, MainFrame frame) {
        this.manager = manager;
        setLayout(new BorderLayout());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTable(table);

        body.add(signInPage(), PICK);
        body.add(queuePage(), QUEUE);
        add(Screens.header("Doctor", frame), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        cards.show(body, PICK);
        refresh();
    }

    // ---------- page 1: sign-in ----------
    private JComponent signInPage() {
        JPanel form = new JPanel(new GridBagLayout());
        FormUtil.addRow(form, 0, "Doctor:", doctorBox, 300);
        JLabel hint = new JLabel("<html><div style='width:300px'>Choose your name, then enter your own password. "
                + "You can only open your own patient queue. Ask the clinic staff if you forgot your password.</div></html>");
        hint.setFont(Theme.font(Font.PLAIN, 13f));
        hint.setForeground(Theme.MUTED);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 1; c.gridx = 1; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(6, 8, 0, 8);
        form.add(hint, c);
        JButton open = new JButton("Open My Queue");
        open.addActionListener(e -> signIn());
        FormUtil.addButton(form, 2, open);

        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(Theme.ROW_ALT);
        page.add(FormUtil.card("Doctor Sign-in", form));
        return page;
    }

    private void signIn() {
        Doctor d = (Doctor) doctorBox.getSelectedItem();
        if (d == null) {
            JOptionPane.showMessageDialog(this, "There are no doctors yet. Clinic staff can add doctors.",
                    "No Doctor", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        boolean ok = AccessDialog.show(this, "Dr. " + d.getName(),
                "Enter the password of Dr. " + d.getName() + " to open this doctor's patient queue.",
                d::checkPassword, MAX_TRIES);
        if (!ok) return;
        current = d;
        doctorTitle.setText("Dr. " + d.getName());
        doctorSub.setText(d.getSpecialization() + "   \u2022   Available: " + d.daysCompact());
        calendar.setQueueMode(day -> current == null ? 0 : manager.getDoctorQueue(current, day.toString()).length);
        calendar.setOnPick(this::loadDay);
        LocalDate today = LocalDate.now();
        calendar.showMonth(YearMonth.from(today));
        calendar.setSelectedDate(today);
        loadDay(today);
        cards.show(body, QUEUE);
    }

    // ---------- page 2: calendar + queue ----------
    private JComponent queuePage() {
        JButton lock = new JButton("Lock  /  Switch doctor");
        lock.putClientProperty("style", "outline");
        lock.addActionListener(e -> lock());
        JPanel who = new JPanel();
        who.setOpaque(false);
        who.setLayout(new BoxLayout(who, BoxLayout.Y_AXIS));
        doctorTitle.setAlignmentX(LEFT_ALIGNMENT);
        doctorSub.setAlignmentX(LEFT_ALIGNMENT);
        who.add(doctorTitle);
        who.add(doctorSub);
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(Theme.SKY);
        banner.setBorder(new EmptyBorder(10, 16, 10, 16));
        banner.add(who, BorderLayout.CENTER);
        banner.add(lock, BorderLayout.EAST);

        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setOpaque(false);
        left.add(Theme.label("Pick a day", Font.BOLD, 15f, Theme.PRIMARY), BorderLayout.NORTH);
        left.add(calendar, BorderLayout.CENTER);
        JPanel leftTop = new JPanel(new BorderLayout());      // keeps the calendar and its legend together at the top
        leftTop.setOpaque(false);
        leftTop.add(left, BorderLayout.NORTH);

        JButton complete = new JButton("Mark Selected as Completed");
        complete.addActionListener(e -> markCompleted());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottom.setBorder(new EmptyBorder(8, 0, 0, 0));
        bottom.add(complete);
        JPanel head = new JPanel();
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        dayTitle.setAlignmentX(LEFT_ALIGNMENT);
        daySub.setAlignmentX(LEFT_ALIGNMENT);
        head.add(dayTitle);
        head.add(daySub);
        head.setBorder(new EmptyBorder(0, 0, 8, 0));
        JPanel right = new JPanel(new BorderLayout());
        right.add(head, BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);
        right.add(bottom, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(28, 0));
        center.add(leftTop, BorderLayout.WEST);
        center.add(right, BorderLayout.CENTER);

        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBorder(new EmptyBorder(16, 28, 16, 28));
        page.add(banner, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private void loadDay(LocalDate day) {
        selectedDate = day;
        model.setRowCount(0);
        queue = manager.getDoctorQueue(current, day.toString());
        int pending = 0;
        for (Appointment a : queue) {
            if (Appointment.PENDING.equals(a.getStatus())) pending++;
            model.addRow(new Object[]{a.getQueueNumber(), a.getTimeSlot(), a.getPatient().getName(),
                    a.getPatient().getContactNumber(), a.getStatus()});
        }
        dayTitle.setText(NICE.format(day));
        daySub.setText(queue.length == 0 ? "No patients scheduled on this day."
                : queue.length + (queue.length == 1 ? " patient" : " patients") + "   \u2022   "
                  + pending + " pending, " + (queue.length - pending) + " completed");
        calendar.repaint();
    }

    private void markCompleted() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= queue.length) {
            JOptionPane.showMessageDialog(this, "Select a patient in the queue first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            manager.updateStatus(queue[row], Appointment.COMPLETED);
            loadDay(selectedDate);
        } catch (SlotTakenException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Update", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Signs the doctor out and shows the sign-in page again (also called when going back to Home). */
    public void lock() {
        current = null;
        selectedDate = null;
        queue = new Appointment[0];
        model.setRowCount(0);
        cards.show(body, PICK);
    }

    @Override
    public void refresh() {
        Doctor sel = (Doctor) doctorBox.getSelectedItem();
        doctorBox.removeAllItems();
        for (Doctor d : manager.getDoctors()) doctorBox.addItem(d);
        if (sel != null)
            for (int i = 0; i < doctorBox.getItemCount(); i++)
                if (doctorBox.getItemAt(i).getDoctorId().equals(sel.getDoctorId())) doctorBox.setSelectedIndex(i);
        if (current != null) {
            if (manager.findDoctor(current.getDoctorId()) == null) lock();       // the doctor was removed
            else if (selectedDate != null) loadDay(selectedDate);
        }
    }
}
