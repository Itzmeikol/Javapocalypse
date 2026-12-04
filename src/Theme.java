import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.IconUIResource;
import javax.swing.plaf.InsetsUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Colors, fonts and look-and-feel setup for the Clinic Q interface.
 * Call Theme.install() once, before any Swing component is created.
 */
public final class Theme {
    private Theme() { }

    // ---------- palette ----------
    // Clinic palette: calm medical blue and white, with a fresh "health" green as the accent.
    public static final Color DEEP         = new Color(0x0B3C5D);  // hero panel, utility bar, footer (navy)
    public static final Color PRIMARY      = new Color(0x1E78C8);  // icons, primary buttons (medical blue)
    public static final Color PRIMARY_DARK = new Color(0x155EA0);  // hover
    public static final Color GREEN        = new Color(0x2DB67C);  // accent: logo cross, "available" marks
    public static final Color GREEN_DARK   = new Color(0x1E9462);
    public static final Color MINT         = new Color(0xA6E6CE);  // light green highlight
    public static final Color SKY          = new Color(0xE4F1FB);  // light blue band
    public static final Color INK          = new Color(0x0B2F4A);  // headings
    public static final Color TEXT         = new Color(0x2B4257);  // body text
    public static final Color MUTED        = new Color(0x5C7285);
    public static final Color LINE         = new Color(0xDAE6F0);
    public static final Color LINE_DARK    = new Color(0xB3C6D8);
    public static final Color ROW_ALT      = new Color(0xF5F9FD);
    public static final Color WHITE     = Color.WHITE;

    // ---------- fonts ----------
    private static String family;

    public static Font font(int style, float size) {
        if (family == null) family = pickFamily();
        return new Font(family, Font.PLAIN, 12).deriveFont(style, size);
    }

    private static String pickFamily() {
        String[] wanted = {"Segoe UI", "Helvetica Neue", "SF Pro Text", "Arial", "Liberation Sans", "DejaVu Sans"};
        Set<String> have = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : wanted) if (have.contains(f)) return f;
        return Font.SANS_SERIF;
    }

    // ---------- field borders ----------
    public static Border fieldBorder() {
        return new CompoundBorder(new LineBorder(LINE_DARK, 1), new EmptyBorder(6, 10, 6, 10));
    }

    public static Border fieldBorderFocus() {
        return new CompoundBorder(new LineBorder(PRIMARY, 2), new EmptyBorder(5, 9, 5, 9));
    }

    // ---------- install ----------
    public static void install() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try { UIManager.setLookAndFeel(new MetalLookAndFeel()); }
        catch (UnsupportedLookAndFeelException ignored) { }

        // Our own flat components replace the default Metal ones.
        UIManager.put("ButtonUI", "FlatButtonUI");
        UIManager.put("TabbedPaneUI", "FlatTabbedPaneUI");
        UIManager.put("ComboBoxUI", "FlatComboBoxUI");
        UIManager.put("ScrollBarUI", "FlatScrollBarUI");

        // Fonts
        FontUIResource regular = new FontUIResource(font(Font.PLAIN, 14f));
        FontUIResource bold = new FontUIResource(font(Font.BOLD, 14f));
        for (String key : new String[]{"Label.font", "TextField.font", "TextArea.font", "ComboBox.font", "List.font",
                "Table.font", "MenuItem.font", "PopupMenu.font", "OptionPane.font", "OptionPane.messageFont",
                "CheckBox.font", "RadioButton.font", "ToolTip.font", "FormattedTextField.font", "PasswordField.font"})
            UIManager.put(key, regular);
        for (String key : new String[]{"Button.font", "TabbedPane.font", "OptionPane.buttonFont"})
            UIManager.put(key, bold);
        UIManager.put("TableHeader.font", new FontUIResource(font(Font.BOLD, 13f)));

        // Colors
        UIManager.put("Panel.background", new ColorUIResource(WHITE));
        UIManager.put("OptionPane.background", new ColorUIResource(WHITE));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(INK));
        UIManager.put("Label.foreground", new ColorUIResource(TEXT));
        UIManager.put("Viewport.background", new ColorUIResource(WHITE));
        UIManager.put("ScrollPane.background", new ColorUIResource(WHITE));
        UIManager.put("TextField.background", new ColorUIResource(WHITE));
        UIManager.put("TextField.foreground", new ColorUIResource(TEXT));
        UIManager.put("TextField.caretForeground", new ColorUIResource(PRIMARY));
        UIManager.put("TextField.selectionBackground", new ColorUIResource(PRIMARY));
        UIManager.put("TextField.selectionForeground", new ColorUIResource(WHITE));
        UIManager.put("ComboBox.background", new ColorUIResource(WHITE));
        UIManager.put("ComboBox.foreground", new ColorUIResource(TEXT));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(SKY));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(INK));
        UIManager.put("List.background", new ColorUIResource(WHITE));
        UIManager.put("List.foreground", new ColorUIResource(TEXT));
        UIManager.put("List.selectionBackground", new ColorUIResource(PRIMARY));
        UIManager.put("List.selectionForeground", new ColorUIResource(WHITE));
        UIManager.put("TabbedPane.background", new ColorUIResource(WHITE));
        UIManager.put("TabbedPane.foreground", new ColorUIResource(INK));

        // Borders
        UIManager.put("Button.border", new BorderUIResource.EmptyBorderUIResource(10, 24, 10, 24));
        UIManager.put("TextField.border", new BorderUIResource(fieldBorder()));
        UIManager.put("PasswordField.border", new BorderUIResource(fieldBorder()));
        UIManager.put("PasswordField.background", new ColorUIResource(WHITE));
        UIManager.put("PasswordField.foreground", new ColorUIResource(TEXT));
        UIManager.put("PasswordField.caretForeground", new ColorUIResource(PRIMARY));
        UIManager.put("ScrollPane.border", new BorderUIResource(new LineBorder(LINE, 1)));
        UIManager.put("ScrollBar.width", 12);

        // Dialog box icons in the same palette
        UIManager.put("OptionPane.informationIcon", new IconUIResource(Icons.badge(PRIMARY, "i", 40)));
        UIManager.put("OptionPane.questionIcon", new IconUIResource(Icons.badge(PRIMARY, "?", 40)));
        UIManager.put("OptionPane.warningIcon", new IconUIResource(Icons.badge(new Color(0xD99A00), "!", 40)));
        UIManager.put("OptionPane.errorIcon", new IconUIResource(Icons.badge(new Color(0xC0443A), "\u00D7", 40)));

        // Menus (used by the drop-down items in the top navigation)
        UIManager.put("PopupMenu.background", new ColorUIResource(WHITE));
        UIManager.put("PopupMenu.border", new BorderUIResource(new LineBorder(LINE_DARK, 1)));
        UIManager.put("MenuItem.background", new ColorUIResource(WHITE));
        UIManager.put("MenuItem.foreground", new ColorUIResource(INK));
        UIManager.put("MenuItem.selectionBackground", new ColorUIResource(SKY));
        UIManager.put("MenuItem.selectionForeground", new ColorUIResource(INK));
        UIManager.put("MenuItem.border", new BorderUIResource.EmptyBorderUIResource(9, 18, 9, 30));
        UIManager.put("MenuItem.margin", new InsetsUIResource(0, 0, 0, 0));

        // Text fields get a blue outline while they have the keyboard focus.
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addPropertyChangeListener("permanentFocusOwner", e -> {
            if (e.getOldValue() instanceof JTextField) ((JTextField) e.getOldValue()).setBorder(fieldBorder());
            if (e.getNewValue() instanceof JTextField) ((JTextField) e.getNewValue()).setBorder(fieldBorderFocus());
        });
    }

    // ---------- small factories ----------
    /** A plain text link button (used in the navigation bars). */
    public static JButton link(String text, Color fg, float size) {
        JButton b = new JButton(text);
        b.putClientProperty("style", "link");
        b.setForeground(fg);
        b.setFont(font(Font.BOLD, size));
        b.setBorder(new EmptyBorder(6, 10, 6, 10));
        return b;
    }

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    // ---------- tables ----------
    public static void styleTable(JTable t) {
        t.setRowHeight(36);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(LINE);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(SKY);
        t.setSelectionForeground(INK);
        t.setFillsViewportHeight(true);
        t.setFocusable(true);
        TableCellRenderer cell = new CellRenderer();
        t.setDefaultRenderer(Object.class, cell);
        t.setDefaultRenderer(Number.class, cell);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 40));
        h.setDefaultRenderer(new HeaderRenderer());
        for (int i = 0; i < t.getColumnCount(); i++) {
            int w;
            switch (t.getColumnName(i)) {
                case "ID": w = 64; break;
                case "Queue #": w = 80; break;
                case "Time": w = 96; break;
                case "Date": w = 110; break;
                case "Status": w = 100; break;
                case "Contact": w = 130; break;
                case "Doctor": w = 230; break;
                case "Patient": w = 170; break;
                case "Name": w = 140; break;
                case "Specialization": w = 170; break;
                case "Available Days": w = 125; break;
                case "Available Slots": w = 140; break;
                case "Age": w = 60; break;
                case "Gender": w = 90; break;
                case "Email": w = 210; break;
                default: w = 150;
            }
            t.getColumnModel().getColumn(i).setPreferredWidth(w);
            if (w <= 140 && !t.getColumnName(i).equals("Name")) t.getColumnModel().getColumn(i).setMinWidth(w);   // short columns never get squeezed
        }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() { setHorizontalAlignment(LEFT); }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            setOpaque(true);
            setBackground(SKY);
            setForeground(INK);
            setFont(font(Font.BOLD, 13f));
            setBorder(new CompoundBorder(new MatteBorder(0, 0, 2, 0, PRIMARY), new EmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    private static final class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, false, r, c);
            setHorizontalAlignment(LEFT);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setBackground(sel ? SKY : (r % 2 == 0 ? WHITE : ROW_ALT));
            setForeground(sel ? INK : TEXT);
            setFont(font(Font.PLAIN, 14f));
            setToolTipText(v == null || v.toString().isEmpty() ? null : v.toString());   // full text on hover
            if ("Status".equals(t.getColumnName(c)) && v != null) {
                setFont(font(Font.BOLD, 13f));
                switch (v.toString()) {
                    case "Completed": setForeground(GREEN_DARK); break;
                    case "Cancelled": setForeground(new Color(0xB4443A)); break;
                    default:          setForeground(new Color(0xA66A00)); break;   // Pending
                }
            }
            return this;
        }
    }

    // ---------- window icon ----------
    public static Image appIcon(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Icons.logo(size).paintIcon(null, g, 0, 0);
        g.dispose();
        return img;
    }

    /** Shared helper: a soft drop shadow under a rounded rectangle. */
    public static void shadow(Graphics2D g2, int x, int y, int w, int h, int arc) {
        for (int i = 10; i >= 1; i--) {
            g2.setColor(new Color(11, 60, 93, 5));
            g2.fill(new RoundRectangle2D.Double(x - i, y - i + 6, w + 2 * i, h + 2 * i, arc + i, arc + i));
        }
    }
}
