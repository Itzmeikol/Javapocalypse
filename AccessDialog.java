import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Predicate;

/**
 * The floating password box. Two cards share one window:
 *   - the PASSWORD card: logo, title, divider, a short message, a password box and a blue button;
 *   - the ACCESS DENIED card (dark): shown after a wrong password, with a "Try again" button.
 * After the third wrong password the denied card has a "Close" button instead and access is refused.
 */
public class AccessDialog {
    public enum Outcome { GRANTED, RETRY, LOCKED_OUT }

    private final String title, message;
    private final Predicate<char[]> verifier;
    private final int maxTries;
    private int failed;

    // window pieces (only created when the dialog is shown)
    private JDialog dialog;
    private Window owner;
    private CardLayout cards;
    private JPanel stage, deniedHolder;
    private JPasswordField field;
    private JLabel errorLabel;
    private JButton continueButton;
    private boolean granted;

    AccessDialog(String title, String message, Predicate<char[]> verifier, int maxTries) {
        this.title = title;
        this.message = message;
        this.verifier = verifier;
        this.maxTries = maxTries;
    }

    /** Shows the box and waits. True if the right password was typed within the allowed tries. */
    public static boolean show(Component parent, String title, String message,
                               Predicate<char[]> verifier, int maxTries) {
        return new AccessDialog(title, message, verifier, maxTries).open(parent);
    }

    // ---------- the rules (no window needed) ----------
    /** Checks one attempt. Three wrong passwords in a row (maxTries) lock the box. */
    Outcome submit(char[] typed) {
        if (verifier.test(typed)) return Outcome.GRANTED;
        failed++;
        return failed >= maxTries ? Outcome.LOCKED_OUT : Outcome.RETRY;
    }

    int triesLeft() { return Math.max(0, maxTries - failed); }

    // ---------- the window ----------
    private boolean open(Component parent) {
        owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        dialog = new JDialog(owner, title + " - Password Required", Dialog.ModalityType.APPLICATION_MODAL);   // not drawn (no frame), but used by the taskbar and screen readers
        dialog.setUndecorated(true);
        boolean floating = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                .isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT);
        if (floating) dialog.setBackground(new Color(0, 0, 0, 0));

        cards = new CardLayout() {          // the window is as big as the card being shown
            @Override public Dimension preferredLayoutSize(Container p) {
                for (Component c : p.getComponents()) if (c.isVisible()) return c.getPreferredSize();
                return super.preferredLayoutSize(p);
            }
        };
        stage = new JPanel(cards);
        stage.setOpaque(false);
        deniedHolder = new JPanel(new BorderLayout());
        deniedHolder.setOpaque(false);
        stage.add(passwordCard(), "password");
        stage.add(deniedHolder, "denied");

        JPanel shadow = new ConfirmationDialog.ShadowPanel(floating);
        shadow.add(stage);
        dialog.setContentPane(shadow);
        dialog.getRootPane().setDefaultButton(continueButton);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        showCard("password");
        dialog.setVisible(true);              // blocks until the dialog is closed
        return granted;
    }

    private void showCard(String name) {
        cards.show(stage, name);
        stage.revalidate();
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        if ("password".equals(name)) SwingUtilities.invokeLater(field::requestFocusInWindow);
    }

    private void attempt() {
        char[] typed = field.getPassword();
        Outcome o = submit(typed);
        Arrays.fill(typed, ' ');
        if (o == Outcome.GRANTED) { granted = true; dialog.dispose(); return; }
        boolean locked = o == Outcome.LOCKED_OUT;
        deniedHolder.removeAll();
        deniedHolder.add(deniedCard(locked));
        showCard("denied");
        if (!locked) {                         // get the password card ready for the next try
            field.setText("");
            int left = triesLeft();
            errorLabel.setText("Incorrect password. " + left + (left == 1 ? " try left." : " tries left."));
        }
    }

    // ---------- card 1: the password card (white, like the reset-password email) ----------
    JPanel passwordCard() {
        RoundCard card = new RoundCard(Color.WHITE, 16, Theme.LINE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel(Icons.logo(40));
        JLabel word = Theme.label("CLINIC Q", Font.BOLD, 15f, Theme.INK);
        word.setFont(word.getFont().deriveFont(Map.of(TextAttribute.TRACKING, 0.28f)));
        JLabel head = Theme.label("Enter your password", Font.BOLD, 23f, Theme.INK);
        JPanel top = column(new EmptyBorder(28, 32, 22, 32));
        for (JComponent c : new JComponent[]{logo, word, head}) c.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(logo);
        top.add(Box.createVerticalStrut(8));
        top.add(word);
        top.add(Box.createVerticalStrut(12));
        top.add(head);

        JPanel line = new JPanel();
        line.setBackground(Theme.LINE);
        line.setPreferredSize(new Dimension(1, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JLabel hello = Theme.label("Hello,", Font.BOLD, 14f, Theme.INK);
        JLabel text = Theme.label("<html><div style='width:350px'>" + message + "</div></html>", Font.PLAIN, 13.5f, Theme.TEXT);
        JLabel pw = Theme.label("Password", Font.BOLD, 13f, Theme.INK);
        field = new JPasswordField(20);
        field.setPreferredSize(new Dimension(100, 42));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        errorLabel = Theme.label(" ", Font.PLAIN, 12.5f, new Color(0xB4443A));
        continueButton = new JButton("Continue");
        continueButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        continueButton.addActionListener(e -> attempt());
        JButton cancel = Theme.link("Cancel", Theme.MUTED, 13f);
        cancel.addActionListener(e -> dialog.dispose());

        JPanel cancelRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));    // keeps "Cancel" centered, full size
        cancelRow.setOpaque(false);
        cancelRow.add(cancel);
        cancelRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JPanel body = column(new EmptyBorder(22, 32, 20, 32));
        for (JComponent c : new JComponent[]{hello, text, pw, field, errorLabel, continueButton, cancelRow})
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(hello);
        body.add(Box.createVerticalStrut(8));
        body.add(text);
        body.add(Box.createVerticalStrut(18));
        body.add(pw);
        body.add(Box.createVerticalStrut(5));
        body.add(field);
        body.add(Box.createVerticalStrut(5));
        body.add(errorLabel);
        body.add(Box.createVerticalStrut(10));
        body.add(continueButton);
        body.add(Box.createVerticalStrut(8));
        body.add(cancelRow);

        for (JComponent c : new JComponent[]{top, line, body}) c.setAlignmentX(Component.LEFT_ALIGNMENT);   // same edge, so each section fills the card width
        card.add(top);
        card.add(line);
        card.add(body);
        card.setPreferredSize(new Dimension(430, card.getPreferredSize().height));
        return card;
    }

    // ---------- card 2: access denied (dark card with a button across the bottom) ----------
    JPanel deniedCard(boolean lockedOut) {
        RoundCard card = new RoundCard(new Color(0x0F3B54), 20, null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel head = Theme.label("Access denied", Font.BOLD, 27f, new Color(0x8DBFE3));
        JLabel sub = Theme.label(lockedOut ? "Too many incorrect passwords." : "You need to try again.",
                Font.PLAIN, 14f, Color.WHITE);
        JPanel top = column(new EmptyBorder(36, 30, 26, 30));
        head.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(head);
        top.add(Box.createVerticalStrut(10));
        top.add(sub);
        if (!lockedOut) {
            int left = triesLeft();
            JLabel tries = Theme.label(left + (left == 1 ? " try left" : " tries left"), Font.PLAIN, 12.5f, new Color(0xA9CBE4));
            tries.setAlignmentX(Component.CENTER_ALIGNMENT);
            top.add(Box.createVerticalStrut(4));
            top.add(tries);
        }

        JPanel line = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(255, 255, 255, 50));
                g.fillRect(0, 0, getWidth(), 1);
            }
        };
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(1, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        FooterButton footer = new FooterButton(lockedOut ? "Close" : "Try again",
                () -> { if (lockedOut) dialog.dispose(); else showCard("password"); });

        for (JComponent c : new JComponent[]{top, line, footer}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(top);
        card.add(line);
        card.add(footer);
        card.setPreferredSize(new Dimension(390, card.getPreferredSize().height));
        SwingUtilities.invokeLater(footer::requestFocusInWindow);
        return card;
    }

    private static JPanel column(EmptyBorder border) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(border);
        return p;
    }

    // ---------- pieces ----------
    /** A panel with a rounded background (and an optional thin outline). */
    private static final class RoundCard extends JPanel {
        private final Color fill, outline;
        private final int radius;

        RoundCard(Color fill, int radius, Color outline) {
            this.fill = fill; this.radius = radius; this.outline = outline;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D r = new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius * 2, radius * 2);
            g2.setColor(fill);
            g2.fill(r);
            if (outline != null) { g2.setColor(outline); g2.draw(r); }
            g2.dispose();
        }

        @Override
        protected void paintChildren(Graphics g) {      // keep children inside the rounded corners
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setClip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), radius * 2, radius * 2));
            super.paintChildren(g2);
            g2.dispose();
        }
    }

    /** The wide text button along the bottom of the dark card. */
    private static final class FooterButton extends JComponent {
        private final String text;
        private boolean hover;

        FooterButton(String text, Runnable action) {
            this.text = text;
            setPreferredSize(new Dimension(100, 58));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFocusable(true);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { action.run(); }
            });
            for (int key : new int[]{KeyEvent.VK_ENTER, KeyEvent.VK_SPACE}) {
                getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(key, 0), "press" + key);
                getActionMap().put("press" + key, new AbstractAction() {
                    @Override public void actionPerformed(java.awt.event.ActionEvent e) { action.run(); }
                });
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (hover || isFocusOwner()) {
                g2.setColor(new Color(255, 255, 255, 26));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 17f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2f, (getHeight() + fm.getAscent() - fm.getDescent()) / 2f);
            g2.dispose();
        }
    }
}
