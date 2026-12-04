import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** The website-style header: a dark utility strip on top and a white navigation bar below it. */
public class TopBar extends JPanel {
    /**
     * @param frame  the main window (used to switch screens)
     * @param active which nav item to underline: MainFrame.PATIENT, STAFF or DOCTOR, or null on the home screen
     */
    public TopBar(MainFrame frame, String active) {
        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(Theme.WHITE);
        add(utilityStrip(frame), BorderLayout.NORTH);
        add(navBar(frame, active), BorderLayout.CENTER);
    }

    private JPanel utilityStrip(MainFrame frame) {
        JPanel strip = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        strip.setBackground(Theme.DEEP);
        strip.setBorder(new EmptyBorder(3, 24, 3, 24));
        strip.add(stripLink("Home", e -> frame.showScreen(MainFrame.WELCOME)));
        strip.add(stripLink("Book an Appointment", e -> frame.showScreen(MainFrame.PATIENT, 0)));
        strip.add(stripLink("Exit", e -> frame.saveAndExit()));
        return strip;
    }

    private JButton stripLink(String text, java.awt.event.ActionListener action) {
        JButton b = Theme.link(text, Color.WHITE, 12f);
        b.setFont(Theme.font(Font.PLAIN, 12f));
        b.setBorder(new EmptyBorder(4, 10, 4, 10));
        b.addActionListener(action);
        return b;
    }

    private JPanel navBar(MainFrame frame, String active) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, Theme.LINE), new EmptyBorder(0, 32, 0, 22)));
        bar.add(logo(frame), BorderLayout.WEST);

        JPanel items = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        items.setOpaque(false);
        items.add(navMenu("Patient", MainFrame.PATIENT.equals(active), frame, MainFrame.PATIENT,
                new String[]{"Book Appointment"}));
        items.add(navMenu("Clinic Staff", MainFrame.STAFF.equals(active), frame, MainFrame.STAFF,
                new String[]{"Patients", "Doctors", "Book Appointment", "Appointments"}));
        items.add(navMenu("Doctor", MainFrame.DOCTOR.equals(active), frame, MainFrame.DOCTOR,
                new String[]{"Daily Queue"}));

        JButton search = Theme.link("", Theme.INK, 14f);
        search.setIcon(Icons.search(20, Theme.INK));
        search.setBorder(new EmptyBorder(22, 14, 22, 8));
        search.setToolTipText("Search appointments");
        search.addActionListener(e -> frame.showScreen(MainFrame.STAFF, 3));
        items.add(search);
        bar.add(items, BorderLayout.CENTER);
        return bar;
    }

    /** A nav item with a small chevron that opens a drop-down list of its screens. */
    private JButton navMenu(String text, boolean active, MainFrame frame, String screen, String[] entries) {
        JButton b = Theme.link(text, Theme.INK, 14f);
        b.setIcon(Icons.chevronDown(12, Theme.PRIMARY));
        b.setHorizontalTextPosition(SwingConstants.LEADING);
        b.setIconTextGap(7);
        b.setBorder(new EmptyBorder(22, 14, 22, 14));
        b.putClientProperty("active", active);

        JPopupMenu menu = new JPopupMenu();
        for (int i = 0; i < entries.length; i++) {
            final int tab = i;
            JMenuItem item = new JMenuItem(entries[i]);
            item.addActionListener(e -> frame.showScreen(screen, tab));
            menu.add(item);
        }
        b.addActionListener(e -> menu.show(b, 0, b.getHeight()));
        return b;
    }

    private JPanel logo(MainFrame frame) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setBorder(new EmptyBorder(8, 0, 8, 0));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel mark = new JLabel(Icons.logo(44));
        JLabel clinic = Theme.label("Clinic", Font.BOLD, 26f, Theme.DEEP);
        JLabel q = Theme.label("Q", Font.BOLD, 26f, Theme.GREEN);
        JPanel name = new JPanel();
        name.setOpaque(false);
        name.setLayout(new BoxLayout(name, BoxLayout.X_AXIS));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        name.add(clinic);
        name.add(Box.createHorizontalStrut(4));
        name.add(q);
        JLabel tag = Theme.label("APPOINTMENT SYSTEM", Font.BOLD, 9.5f, Theme.MUTED);
        tag.setFont(tag.getFont().deriveFont(java.util.Map.of(java.awt.font.TextAttribute.TRACKING, 0.14f)));
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel words = new JPanel();
        words.setOpaque(false);
        words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
        words.add(name);
        words.add(tag);
        p.add(mark);
        p.add(Box.createHorizontalStrut(10));
        p.add(words);
        p.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { frame.showScreen(MainFrame.WELCOME); }
        });
        return p;
    }
}
