import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** The welcome screen, laid out like a website home page: banner, role tiles, contact details, footer. */
public class HomePanel extends JPanel {
    public HomePanel(MainFrame frame) {
        setLayout(new BorderLayout());
        add(new TopBar(frame, null), BorderLayout.NORTH);

        ScrollContent content = new ScrollContent();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        HeroPanel hero = new HeroPanel(() -> frame.showScreen(MainFrame.PATIENT, 0));
        content.add(fullWidth(hero));
        content.add(fullWidth(quickLinks(frame)));
        content.add(fullWidth(aboutBand()));
        content.add(fullWidth(contactBand()));
        content.add(fullWidth(footer()));

        JScrollPane scroll = new JScrollPane(content, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        add(scroll, BorderLayout.CENTER);
    }

    /** Makes a block stretch across the whole window width while keeping its own height. */
    private static <T extends JComponent> T fullWidth(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    /** Lets the scroll pane stretch the content to the window width. */
    private static class ScrollContent extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 40; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    // ---------- one row of tiles: Patient, Clinic Staff, Doctor ----------
    private JPanel quickLinks(MainFrame frame) {
        JPanel row = new JPanel(new GridLayout(1, 3, 14, 0));
        row.setBorder(new EmptyBorder(22, 56, 22, 56));
        row.setBackground(Color.WHITE);
        row.add(tile(Icons.calendar(42, Theme.PRIMARY), "PATIENT", "Book an Appointment",
                () -> frame.showScreen(MainFrame.PATIENT, 0)));
        row.add(tile(Icons.staff(42, Theme.PRIMARY), "CLINIC STAFF", "Manage Clinic",
                () -> frame.showScreen(MainFrame.STAFF)));
        row.add(tile(Icons.doctor(42, Theme.PRIMARY), "DOCTOR", "Doctor's Queue",
                () -> frame.showScreen(MainFrame.DOCTOR)));
        return row;
    }

    /** An icon tile: the role name in small letters on top, the action under it. */
    private JButton tile(Icon icon, String role, String text, Runnable action) {
        JButton b = new JButton("<html><div style='text-align:center'><span style='font-size:9px;color:#1E78C8'>"
                + role + "</span><br>" + text + "  \u203A</div></html>");
        b.putClientProperty("style", "tile");
        b.setIcon(icon);
        b.setVerticalTextPosition(SwingConstants.BOTTOM);
        b.setHorizontalTextPosition(SwingConstants.CENTER);
        b.setIconTextGap(12);
        b.setFont(Theme.font(Font.BOLD, 14f));
        b.setForeground(Theme.INK);
        b.setBorder(new EmptyBorder(12, 10, 12, 10));
        b.addActionListener(e -> action.run());
        return b;
    }

    // ---------- about the clinic, between the tiles and the contact details ----------
    // TODO: replace these sample details with the clinic's real ones.
    private static final String CLINIC_ADDRESS = "123 Sample Street, Your City";
    private static final String CLINIC_HOURS = "Monday to Saturday, 8:00 AM \u2013 5:00 PM";
    private static final String CLINIC_ABOUT = "Clinic Q is a neighborhood clinic that makes seeing a doctor simple. "
            + "Book online without creating an account, choose a doctor and an open date, and get your queue number "
            + "right away, so you spend less time waiting and more time getting care. Our doctors cover family "
            + "medicine and several specialties, and each doctor's schedule is shown live so you only see days that are open.";

    private JPanel aboutBand() {
        JPanel band = new JPanel();
        band.setLayout(new BoxLayout(band, BoxLayout.Y_AXIS));
        band.setBackground(Theme.SKY);
        band.setBorder(new EmptyBorder(30, 56, 32, 56));

        JLabel title = Theme.label("About Clinic Q", Font.BOLD, 22f, Theme.INK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        band.add(title);
        band.add(Box.createVerticalStrut(12));

        JLabel about = new JLabel("<html><div style='width:330px'>" + CLINIC_ABOUT + "</div></html>");
        about.setFont(Theme.font(Font.PLAIN, 13.5f));
        about.setForeground(Theme.TEXT);
        about.setVerticalAlignment(SwingConstants.TOP);

        JPanel facts = new JPanel();
        facts.setOpaque(false);
        facts.setLayout(new BoxLayout(facts, BoxLayout.Y_AXIS));
        facts.add(contactColumn("CLINIC HOURS", contactLink(CLINIC_HOURS, null)));
        facts.add(Box.createVerticalStrut(12));
        facts.add(contactColumn("LOCATION", contactLink(CLINIC_ADDRESS, null)));
        facts.add(Box.createVerticalStrut(12));
        facts.add(contactColumn("BOOKING", contactLink("20 patients per doctor per working day", null),
                contactLink("No registration or account needed", null)));

        JPanel top = new JPanel(new GridLayout(1, 2, 40, 0));
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel aboutWrap = new JPanel(new BorderLayout());
        aboutWrap.setOpaque(false);
        aboutWrap.add(about, BorderLayout.NORTH);
        top.add(aboutWrap);
        top.add(facts);
        band.add(top);
        band.add(Box.createVerticalStrut(18));

        JPanel specs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        specs.setOpaque(false);
        specs.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel head = Theme.label("SPECIALIZATIONS", Font.BOLD, 11.5f, Theme.PRIMARY);
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        band.add(head);
        band.add(Box.createVerticalStrut(8));
        StringBuilder sb = new StringBuilder("<html><div style='width:700px'>");
        for (String sp : Doctor.SPECIALIZATIONS) sb.append(sp).append("&nbsp;&nbsp;\u2022&nbsp;&nbsp; ");
        int cut = sb.lastIndexOf("&nbsp;&nbsp;\u2022");
        sb.setLength(cut);
        sb.append("</div></html>");
        JLabel specLabel = new JLabel(sb.toString());
        specLabel.setFont(Theme.font(Font.PLAIN, 13.5f));
        specLabel.setForeground(Theme.TEXT);
        specLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        band.add(specLabel);
        return band;
    }

    // ---------- contact details, below the role options ----------
    // TODO: replace these sample details with the clinic's real ones.
    private static final String CLINIC_EMAIL = "clinicq.appointments@gmail.com";
    private static final String CLINIC_PHONE = "(043) 123-4567";
    private static final String CLINIC_MOBILE = "0917 123 4567";
    private static final String FACEBOOK_URL = "https://www.facebook.com/ClinicQ";
    private static final String INSTAGRAM_URL = "https://www.instagram.com/clinicq";
    private static final String MESSENGER_URL = "https://m.me/ClinicQ";

    private JPanel contactBand() {
        JPanel band = new JPanel();
        band.setLayout(new BoxLayout(band, BoxLayout.Y_AXIS));
        band.setBackground(Color.WHITE);
        band.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.MatteBorder(1, 0, 0, 0, Theme.LINE), new EmptyBorder(28, 56, 30, 56)));

        JLabel title = Theme.label("Contact the Clinic", Font.BOLD, 22f, Theme.INK);
        JLabel sub = Theme.label("Questions about your appointment? Reach us any of these ways.", Font.PLAIN, 13f, Theme.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        band.add(title);
        band.add(Box.createVerticalStrut(3));
        band.add(sub);
        band.add(Box.createVerticalStrut(18));

        JPanel cols = new JPanel(new GridLayout(1, 4, 20, 0));
        cols.setOpaque(false);
        cols.setAlignmentX(Component.LEFT_ALIGNMENT);
        cols.add(contactColumn("EMAIL", contactLink(CLINIC_EMAIL, "mailto:" + CLINIC_EMAIL)));
        cols.add(contactColumn("PHONE / HOTLINE", contactLink("Hotline: " + CLINIC_PHONE, null),
                contactLink("Mobile: " + CLINIC_MOBILE, null)));
        cols.add(contactColumn("FACEBOOK PAGE", contactLink("facebook.com/ClinicQ", FACEBOOK_URL)));
        cols.add(contactColumn("OTHER MEDIA", contactLink("Instagram: @clinicq", INSTAGRAM_URL),
                contactLink("Messenger: m.me/ClinicQ", MESSENGER_URL)));
        band.add(cols);
        return band;
    }

    private JPanel contactColumn(String heading, JComponent... lines) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel h = Theme.label(heading, Font.BOLD, 11.5f, Theme.PRIMARY);
        h.setFont(h.getFont().deriveFont(java.util.Map.of(java.awt.font.TextAttribute.TRACKING, 0.12f)));
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(h);
        p.add(Box.createVerticalStrut(6));
        for (JComponent l : lines) {
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(l);
        }
        return p;
    }

    /** A line of contact info. With a link it opens in the browser / mail program; without one it is plain text. */
    private JComponent contactLink(String text, String uri) {
        if (uri == null) {
            JLabel l = Theme.label(text, Font.PLAIN, 13.5f, Theme.TEXT);
            l.setBorder(new EmptyBorder(3, 0, 3, 0));
            return l;
        }
        JButton b = Theme.link(text, Theme.PRIMARY_DARK, 13.5f);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(3, 0, 3, 0));
        b.setToolTipText(uri);
        b.addActionListener(e -> openLink(uri, text));
        return b;
    }

    private void openLink(String uri, String text) {
        try {
            if (!Desktop.isDesktopSupported()) throw new UnsupportedOperationException();
            Desktop.getDesktop().browse(new java.net.URI(uri));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not open the link automatically.\n" + uri,
                    "Contact", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ---------- footer ----------
    private JPanel footer() {
        JPanel f = new JPanel(new BorderLayout());
        f.setBackground(Theme.DEEP);
        f.setBorder(new EmptyBorder(16, 56, 16, 56));
        JLabel l = Theme.label("Clinic Q  \u2022  OOP101 Final Project  \u2022  Team Javapocalypse",
                Font.PLAIN, 12f, new Color(0xCCDDEB));
        f.add(l, BorderLayout.WEST);
        return f;
    }
}
