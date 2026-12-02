import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Builds the header shown at the top of every role screen: the navigation bar plus a light title band. */
public final class Screens {
    private Screens() { }

    public static JComponent header(String title, MainFrame frame) {
        String active = title.startsWith("Patient") ? MainFrame.PATIENT
                : title.startsWith("Clinic") ? MainFrame.STAFF : MainFrame.DOCTOR;
        JPanel p = new JPanel(new BorderLayout());
        p.add(new TopBar(frame, active), BorderLayout.NORTH);
        p.add(titleBand(title, subtitle(title), frame), BorderLayout.CENTER);
        return p;
    }

    private static String subtitle(String title) {
        if (title.startsWith("Patient")) return "Book an appointment in two quick steps.";
        if (title.startsWith("Clinic")) return "Manage patients, doctors, and the appointment schedule.";
        return "Open your own patient queue with your personal password.";
    }

    private static JPanel titleBand(String title, String subtitle, MainFrame frame) {
        JPanel band = new JPanel(new BorderLayout());
        band.setBackground(Theme.SKY);
        band.setBorder(new EmptyBorder(14, 32, 14, 32));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JPanel accent = new JPanel();
        accent.setBackground(Theme.PRIMARY);
        accent.setMaximumSize(new Dimension(36, 3));
        accent.setPreferredSize(new Dimension(36, 3));
        accent.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel t = Theme.label(title, Font.BOLD, 24f, Theme.INK);
        JLabel s = Theme.label(subtitle, Font.PLAIN, 13f, Theme.MUTED);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(accent);
        text.add(Box.createVerticalStrut(8));
        text.add(t);
        text.add(Box.createVerticalStrut(2));
        text.add(s);
        band.add(text, BorderLayout.CENTER);

        JButton back = Theme.link("\u2039  Back to Home", Theme.PRIMARY_DARK, 13f);
        back.addActionListener(e -> frame.showScreen(MainFrame.WELCOME));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(back);
        band.add(right, BorderLayout.EAST);
        return band;
    }
}
