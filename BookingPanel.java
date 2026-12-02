import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Booking in two steps, with no registration:
 *   Step 1 - type your details and pick a specialization and doctor, then press Next.
 *   Step 2 - pick a day the doctor is available (calendar) and a free time slot, then confirm.
 * The patient record is created automatically when the booking is confirmed.
 */
public class BookingPanel extends JPanel implements Refreshable {
    private static final String STEP_DETAILS = "details";
    private static final String STEP_DATE = "date";

    private final ClinicManager manager;

    // step 1
    private final JTextField nameField = new JTextField(20);
    private final JTextField ageField = new JTextField(20);
    private final JTextField contactField = new JTextField(20);
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField emailField = new JTextField(20);
    private final JComboBox<String> specBox = new JComboBox<>();
    private final JComboBox<Doctor> doctorBox = new JComboBox<>();
    private final JLabel daysHint = new JLabel(" ");
    private boolean loading;

    // step 2
    private final SchedulePicker schedule;
    private final JLabel doctorName = Theme.label(" ", Font.BOLD, 15f, Theme.INK);
    private final JLabel doctorInfo = Theme.label(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final JLabel chosen = Theme.label("Select a date and a time", Font.PLAIN, 13f, Theme.MUTED);
    private final JButton confirmButton = new JButton("Confirm Appointment");

    /** A card layout that is as tall as the step being shown (and as wide as the widest step). */
    private final CardLayout steps = new CardLayout() {
        @Override
        public Dimension preferredLayoutSize(Container parent) {
            int w = 0, h = 0;
            for (Component c : parent.getComponents()) {
                Dimension d = c.getPreferredSize();
                w = Math.max(w, d.width);
                if (c.isVisible()) h = d.height;
            }
            Insets in = parent.getInsets();
            return new Dimension(w + in.left + in.right, h + in.top + in.bottom);
        }
    };
    private final JPanel stepPanel = new JPanel(steps);
    private final StepBar stepBar = new StepBar();
    private boolean onDateStep;

    public BookingPanel(ClinicManager manager) {
        this.manager = manager;
        this.schedule = new SchedulePicker(manager);

        stepPanel.setOpaque(false);
        stepPanel.add(detailsStep(), STEP_DETAILS);
        stepPanel.add(dateStep(), STEP_DATE);

        JPanel wizard = new JPanel(new BorderLayout(0, 14));
        wizard.setOpaque(false);
        JPanel barWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        barWrap.setOpaque(false);
        barWrap.add(stepBar);
        wizard.add(barWrap, BorderLayout.NORTH);
        wizard.add(stepPanel, BorderLayout.CENTER);

        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(Theme.ROW_ALT);
        page.setBorder(new EmptyBorder(10, 20, 10, 20));
        page.add(FormUtil.card("Book an Appointment", wizard));

        JScrollPane scroll = new JScrollPane(page, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.ROW_ALT);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        setLayout(new BorderLayout());
        add(scroll, BorderLayout.CENTER);

        specBox.addActionListener(e -> { if (!loading) loadDoctors(); });
        doctorBox.addActionListener(e -> { if (!loading) showDoctorDays(); });
        schedule.setOnChange(this::updateChoice);
        refresh();
    }

    // ---------- step 1: details + doctor ----------
    private JComponent detailsStep() {
        JPanel left = new JPanel(new GridBagLayout());
        left.setOpaque(false);
        FormUtil.addRow(left, 0, "Full name:", nameField, 240);
        FormUtil.addRow(left, 1, "Age:", ageField, 240);
        FormUtil.addRow(left, 2, "Contact number:", contactField, 240);
        FormUtil.addRow(left, 3, "Gender:", genderBox, 240);
        FormUtil.addRow(left, 4, "Email:", emailField, 240);

        doctorBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, false);
                if (value instanceof Doctor) setText("Dr. " + ((Doctor) value).getName());
                setBorder(new EmptyBorder(5, 10, 5, 10));
                return this;
            }
        });
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        FormUtil.addRow(right, 0, "Specialization:", specBox, 290);
        FormUtil.addRow(right, 1, "Doctor:", doctorBox, 290);
        daysHint.setFont(Theme.font(Font.BOLD, 13f));
        daysHint.setForeground(Theme.GREEN_DARK);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 2; c.gridx = 1; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(4, 8, 0, 8);
        right.add(daysHint, c);

        JPanel columns = new JPanel(new GridBagLayout());
        columns.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.NORTH;
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(0, 0, 0, 36);
        columns.add(column("Your details", left), g);
        g.gridx = 1; g.insets = new Insets(0, 0, 0, 0);
        columns.add(column("Choose a doctor", right), g);

        JButton next = new JButton("Next  \u203A");
        next.addActionListener(e -> handleNext());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.setOpaque(false);
        buttons.setBorder(new EmptyBorder(14, 0, 0, 8));
        buttons.add(next);

        JPanel step = new JPanel(new BorderLayout());
        step.setOpaque(false);
        step.add(columns, BorderLayout.CENTER);
        step.add(buttons, BorderLayout.SOUTH);
        return step;
    }

    private static JPanel column(String heading, JPanel form) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        JLabel h = Theme.label(heading, Font.BOLD, 14f, Theme.PRIMARY);
        h.setBorder(new EmptyBorder(0, 8, 4, 0));
        p.add(h, BorderLayout.NORTH);
        p.add(form, BorderLayout.CENTER);
        return p;
    }

    // ---------- step 2: calendar + time ----------
    private JComponent dateStep() {
        JPanel summary = new RoundPanel(Theme.SKY);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setBorder(new EmptyBorder(10, 16, 10, 16));
        doctorName.setAlignmentX(LEFT_ALIGNMENT);
        doctorInfo.setAlignmentX(LEFT_ALIGNMENT);
        summary.add(doctorName);
        summary.add(Box.createVerticalStrut(2));
        summary.add(doctorInfo);

        JButton back = new JButton("\u2039  Back");
        back.putClientProperty("style", "outline");
        back.addActionListener(e -> showDetails());
        confirmButton.addActionListener(e -> handleConfirm());
        confirmButton.setEnabled(false);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        right.add(chosen);
        right.add(confirmButton);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(10, 0, 0, 0));
        bottom.add(back, BorderLayout.WEST);
        bottom.add(right, BorderLayout.EAST);

        JPanel step = new JPanel(new BorderLayout(0, 14));
        step.setOpaque(false);
        step.add(summary, BorderLayout.NORTH);
        step.add(schedule, BorderLayout.CENTER);
        step.add(bottom, BorderLayout.SOUTH);
        return step;
    }

    private void updateChoice() {
        String s = schedule.describeChoice();
        confirmButton.setEnabled(s != null);
        chosen.setText(s == null ? "Select a date and a time" : s);
        chosen.setForeground(s == null ? Theme.MUTED : Theme.INK);
        chosen.setFont(Theme.font(s == null ? Font.PLAIN : Font.BOLD, 13f));
    }

    // ---------- loading the drop-downs ----------
    @Override
    public void refresh() {
        loading = true;
        String selSpec = (String) specBox.getSelectedItem();
        specBox.removeAllItems();
        java.util.List<String> specs = new java.util.ArrayList<>(java.util.Arrays.asList(Doctor.SPECIALIZATIONS));
        for (Doctor d : manager.getDoctors())      // doctors saved with another title still appear
            if (!specs.contains(d.getSpecialization())) specs.add(d.getSpecialization());
        for (String s : specs) specBox.addItem(s);
        if (selSpec != null && specs.contains(selSpec)) specBox.setSelectedItem(selSpec);
        else {                                     // first time: start on a specialization that has a doctor
            for (String s : specs)
                if (manager.getDoctorsBySpecialization(s).length > 0) { specBox.setSelectedItem(s); break; }
        }
        loading = false;
        loadDoctors();

        if (onDateStep) {
            Doctor d = (Doctor) doctorBox.getSelectedItem();
            if (d == null) showDetails(); else schedule.reload();
        }
    }

    private void loadDoctors() {
        loading = true;
        Doctor sel = (Doctor) doctorBox.getSelectedItem();
        doctorBox.removeAllItems();
        for (Doctor d : manager.getDoctorsBySpecialization((String) specBox.getSelectedItem())) doctorBox.addItem(d);
        if (sel != null)
            for (int i = 0; i < doctorBox.getItemCount(); i++)
                if (doctorBox.getItemAt(i).getDoctorId().equals(sel.getDoctorId())) doctorBox.setSelectedIndex(i);
        loading = false;
        showDoctorDays();
    }

    private void showDoctorDays() {
        Doctor d = (Doctor) doctorBox.getSelectedItem();
        if (d == null) {
            daysHint.setForeground(Theme.MUTED);
            daysHint.setText("No doctor for this specialization yet");
        } else {
            daysHint.setForeground(Theme.GREEN_DARK);
            daysHint.setText("\u25CF Available: " + d.daysCompact());
        }
    }

    // ---------- moving between the steps ----------
    private void handleNext() {
        try {
            int age = Integer.parseInt(ageField.getText().trim());
            manager.validatePatientDetails(nameField.getText(), age, contactField.getText(),
                    (String) genderBox.getSelectedItem(), emailField.getText());
            Doctor d = (Doctor) doctorBox.getSelectedItem();
            if (d == null)
                throw new IllegalArgumentException("No doctor is available for " + specBox.getSelectedItem()
                        + " yet.\nPlease choose another specialization.");
            showDate(d);
        } catch (NumberFormatException ex) {
            error("Age must be a whole number.", "Invalid Input");
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage(), "Invalid Input");
        }
    }

    private void showDate(Doctor d) {
        doctorName.setText("Dr. " + d.getName());
        doctorInfo.setText(d.getSpecialization() + "   \u2022   Available: " + d.daysCompact());
        schedule.setDoctor(d, null);
        onDateStep = true;
        stepBar.setStep(2);
        steps.show(stepPanel, STEP_DATE);
        stepPanel.revalidate();
    }

    private void showDetails() {
        onDateStep = false;
        stepBar.setStep(1);
        steps.show(stepPanel, STEP_DETAILS);
        stepPanel.revalidate();
    }

    private void handleConfirm() {
        Doctor d = (Doctor) doctorBox.getSelectedItem();
        String date = schedule.getSelectedDate(), slot = schedule.getSelectedSlot();
        if (d == null || date == null || slot == null) return;
        try {
            int age = Integer.parseInt(ageField.getText().trim());
            Appointment a = manager.bookAppointment(nameField.getText(), age, contactField.getText(),
                    (String) genderBox.getSelectedItem(), emailField.getText(), d, date, slot);
            ConfirmationDialog.show(this, a);
            clearForm();
        } catch (SlotTakenException ex) {
            error(ex.getMessage() + "\nPlease pick another time slot.", "Slot Already Booked");
            schedule.reload();
        } catch (NumberFormatException ex) {
            error("Age must be a whole number.", "Invalid Input");
            showDetails();
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage(), "Invalid Input");
            schedule.reload();
        }
    }

    public void clearForm() {
        nameField.setText(""); ageField.setText(""); contactField.setText(""); emailField.setText("");
        genderBox.setSelectedIndex(0);
        showDetails();
    }

    private void error(String msg, String title) {
        JOptionPane.showMessageDialog(this, msg, title, JOptionPane.ERROR_MESSAGE);
    }

    // ---------- small drawing helpers ----------
    /** A panel with a rounded colored background. */
    private static class RoundPanel extends JPanel {
        private final Color color;
        RoundPanel(Color color) { this.color = color; setOpaque(false); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** "1 Your details ---- 2 Date & time" */
    private static class StepBar extends JComponent {
        private int step = 1;

        StepBar() { setPreferredSize(new Dimension(380, 36)); }

        void setStep(int s) { step = s; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int cy = getHeight() / 2, r = 13;
            String[] labels = {"Your details", "Date & time"};
            int x = 2;
            for (int i = 1; i <= 2; i++) {
                boolean done = i < step, now = i == step;
                g2.setColor(done ? Theme.GREEN : now ? Theme.PRIMARY : Theme.LINE);
                g2.fill(new Ellipse2D.Double(x, cy - r, 2 * r, 2 * r));
                g2.setColor(done || now ? Color.WHITE : Theme.MUTED);
                g2.setFont(Theme.font(Font.BOLD, 13f));
                FontMetrics fm = g2.getFontMetrics();
                if (done) {                                   // a drawn check mark (no font needed)
                    g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x + r - 6, cy, x + r - 2, cy + 4);
                    g2.drawLine(x + r - 2, cy + 4, x + r + 6, cy - 4);
                } else {
                    String n = String.valueOf(i);
                    g2.drawString(n, x + r - fm.stringWidth(n) / 2f, cy + fm.getAscent() / 2f - 1);
                }
                g2.setColor(now ? Theme.INK : Theme.MUTED);
                g2.setFont(Theme.font(now ? Font.BOLD : Font.PLAIN, 13f));
                g2.drawString(labels[i - 1], x + 2 * r + 8, cy + g2.getFontMetrics().getAscent() / 2f - 1);
                x += 2 * r + 8 + g2.getFontMetrics().stringWidth(labels[i - 1]) + 14;
                if (i == 1) {
                    g2.setColor(step > 1 ? Theme.GREEN : Theme.LINE_DARK);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawLine(x, cy, x + 46, cy);
                    x += 46 + 14;
                }
            }
            g2.dispose();
        }
    }
}
