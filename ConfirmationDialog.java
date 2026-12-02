import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * The floating "Appointment Confirmed" card that pops up over the window when the booking is confirmed.
 * It shows the date and time, the queue number and the booking details, and closes with the Done button.
 */
public final class ConfirmationDialog {
    private ConfirmationDialog() { }

    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy", Locale.ENGLISH);

    /** Shows the card and waits until Done is pressed. */
    public static void show(Component parent, Appointment a) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Booking Confirmed", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        boolean floating = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                .isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT);
        if (floating) dialog.setBackground(new Color(0, 0, 0, 0));          // lets the rounded corners and shadow show

        JPanel card = buildCard(a, dialog::dispose);
        JPanel shadow = new ShadowPanel(floating);
        shadow.add(card);
        dialog.setContentPane(shadow);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    /** The card itself (also used to preview it without a window). */
    static JPanel buildCard(Appointment a, Runnable onDone) {
        LocalDate date = LocalDate.parse(a.getDate());

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                RoundRectangle2D r = new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
                g2.setColor(Color.WHITE);
                g2.fill(r);
                g2.setColor(Theme.LINE);
                g2.draw(r);
                g2.setColor(Theme.GREEN);                       // thin green strip along the top edge
                g2.setClip(r);
                g2.fillRect(0, 0, getWidth(), 6);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 32, 26, 32));

        CheckBadge badge = new CheckBadge();
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel title = Theme.label("Appointment Confirmed", Font.BOLD, 23f, Theme.INK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = Theme.label("Your booking has been saved.", Font.PLAIN, 14f, Theme.MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        // date + time + queue number
        JPanel strip = new JPanel(new BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SKY);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
                g2.dispose();
            }
        };
        strip.setOpaque(false);
        strip.setBorder(new EmptyBorder(14, 14, 14, 14));
        strip.setAlignmentX(Component.CENTER_ALIGNMENT);
        strip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        JPanel words = new JPanel();
        words.setOpaque(false);
        words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
        JLabel when = Theme.label(LONG_DATE.format(date), Font.BOLD, 14.5f, Theme.INK);
        JLabel time = Theme.label("at " + a.getTimeSlot(), Font.BOLD, 20f, Theme.PRIMARY);
        words.add(Box.createVerticalGlue());
        words.add(when);
        words.add(Box.createVerticalStrut(2));
        words.add(time);
        words.add(Box.createVerticalGlue());
        strip.add(new DateTile(date), BorderLayout.WEST);
        strip.add(words, BorderLayout.CENTER);
        strip.add(new QueueBadge(a.getQueueNumber()), BorderLayout.EAST);

        // details
        JPanel details = new JPanel(new GridBagLayout());
        details.setOpaque(false);
        details.setAlignmentX(Component.CENTER_ALIGNMENT);
        String[][] rows = {
            {"Patient", a.getPatient().getName()},
            {"Doctor", "Dr. " + a.getDoctor().getName()},
            {"Specialization", a.getDoctor().getSpecialization()},
            {"Appointment ID", a.getAppointmentId()},
            {"Status", a.getStatus()},
        };
        for (int i = 0; i < rows.length; i++) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = i; c.insets = new Insets(7, 0, 7, 0);
            c.gridx = 0; c.anchor = GridBagConstraints.WEST; c.weightx = 0;
            details.add(Theme.label(rows[i][0], Font.PLAIN, 13.5f, Theme.MUTED), c);
            c.gridx = 1; c.anchor = GridBagConstraints.EAST; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
            JLabel v = Theme.label(rows[i][1], Font.BOLD, 14f, "Status".equals(rows[i][0]) ? new Color(0x9A6200) : Theme.INK);
            v.setHorizontalAlignment(SwingConstants.RIGHT);
            details.add(v, c);
        }

        JButton done = new JButton("Done");
        done.setAlignmentX(Component.CENTER_ALIGNMENT);
        done.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        done.addActionListener(e -> onDone.run());

        card.add(badge);
        card.add(Box.createVerticalStrut(12));
        card.add(title);
        card.add(Box.createVerticalStrut(2));
        card.add(sub);
        card.add(Box.createVerticalStrut(18));
        card.add(strip);
        card.add(Box.createVerticalStrut(10));
        card.add(details);
        card.add(Box.createVerticalStrut(16));
        card.add(done);
        card.setPreferredSize(new Dimension(480, card.getPreferredSize().height));   // fixed width, height from contents
        return card;
    }

    // ---------- pieces ----------
    /** Soft drop shadow around the card, so it looks like it floats above the window. */
    static final class ShadowPanel extends JPanel {
        private static final int PAD = 22;
        private final boolean floating;

        ShadowPanel(boolean floating) {
            this.floating = floating;
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(PAD - 6, PAD, PAD + 2, PAD));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (!floating) { g.setColor(Theme.LINE_DARK); g.fillRect(0, 0, getWidth(), getHeight()); return; }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (int i = 0; i < 14; i++) {                          // stacked, fading rounded rectangles
                int grow = 14 - i;
                g2.setColor(new Color(11, 60, 93, 4 + i / 2));
                g2.fill(new RoundRectangle2D.Double(PAD - grow, PAD - 6 - grow + 6, getWidth() - 2 * (PAD - grow),
                        getHeight() - 2 * (PAD - grow) - 4, 28 + grow, 28 + grow));
            }
            g2.dispose();
        }
    }

    private static final class CheckBadge extends JComponent {
        CheckBadge() { setPreferredSize(new Dimension(76, 76)); setMaximumSize(new Dimension(76, 76)); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(new Color(45, 182, 124, 40));
            g2.fill(new Ellipse2D.Double(0, 0, 76, 76));
            g2.setColor(Theme.GREEN);
            g2.fill(new Ellipse2D.Double(9, 9, 58, 58));
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(25, 39, 34, 48);
            g2.drawLine(34, 48, 52, 29);
            g2.dispose();
        }
    }

    /** A little calendar page: month on a blue band, big day number below. */
    private static final class DateTile extends JComponent {
        private final LocalDate date;

        DateTile(LocalDate date) {
            this.date = date;
            setPreferredSize(new Dimension(66, 68));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            RoundRectangle2D r = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 14, 14);
            g2.setColor(Color.WHITE);
            g2.fill(r);
            g2.setClip(r);
            g2.setColor(Theme.PRIMARY);
            g2.fillRect(0, 0, w, 22);
            g2.setClip(null);
            g2.setColor(Theme.LINE_DARK);
            g2.draw(r);

            String m = date.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toUpperCase();
            g2.setFont(Theme.font(Font.BOLD, 12f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString(m, (w - fm.stringWidth(m)) / 2f, 15.5f);
            String d = String.valueOf(date.getDayOfMonth());
            g2.setFont(Theme.font(Font.BOLD, 26f));
            fm = g2.getFontMetrics();
            g2.setColor(Theme.INK);
            g2.drawString(d, (w - fm.stringWidth(d)) / 2f, 22 + (h - 22 + fm.getAscent() - fm.getDescent()) / 2f - 1);
            g2.dispose();
        }
    }

    /** "QUEUE NO." with the queue number big. */
    private static final class QueueBadge extends JComponent {
        private final int number;

        QueueBadge(int number) { this.number = number; setPreferredSize(new Dimension(80, 68)); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, w, h, Theme.PRIMARY_DARK));
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 16, 16));
            g2.setColor(new Color(0xD6E8F7));
            g2.setFont(Theme.font(Font.BOLD, 10f));
            FontMetrics fm = g2.getFontMetrics();
            String t = "QUEUE NO.";
            g2.drawString(t, (w - fm.stringWidth(t)) / 2f, 18);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 30f));
            fm = g2.getFontMetrics();
            String n = String.valueOf(number);
            g2.drawString(n, (w - fm.stringWidth(n)) / 2f, 18 + (h - 18 + fm.getAscent() - fm.getDescent()) / 2f - 2);
            g2.dispose();
        }
    }
}
