import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Small helpers for building label + field forms. */
public final class FormUtil {
    private FormUtil() { }

    public static void addRow(JPanel p, int row, String label, JComponent field) {
        addRow(p, row, label, field, 320);
    }

    /** Adds "label: field" as one row; every field gets the same width so the form lines up. */
    public static void addRow(JPanel p, int row, String label, JComponent field, int width) {
        if (field instanceof JTextField) ((JTextField) field).setColumns(0);   // so the width below is respected
        boolean single = field instanceof JTextField || field instanceof JComboBox;
        field.setPreferredSize(new Dimension(width, single ? 34 : field.getPreferredSize().height));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 8, 5, 8);
        c.gridy = row;
        c.gridx = 0; c.anchor = GridBagConstraints.EAST;
        JLabel l = new JLabel(label);
        l.setFont(Theme.font(Font.BOLD, 13f));
        l.setForeground(Theme.INK);
        p.add(l, c);
        c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        p.add(field, c);
    }

    public static void addButton(JPanel p, int row, JButton b) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(14, 8, 5, 8);
        c.gridy = row; c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        p.add(b, c);
    }

    /** Puts a form inside a white rounded card with a heading. */
    public static JPanel card(String title, JPanel form) {
        JPanel card = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                RoundRectangle2D box = new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, 22, 22);
                g2.setColor(Color.WHITE);
                g2.fill(box);
                g2.setColor(Theme.LINE);
                g2.draw(box);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(24, 30, 26, 34));
        JLabel t = Theme.label(title, Font.BOLD, 20f, Theme.INK);
        t.setBorder(new EmptyBorder(0, 8, 6, 0));
        form.setOpaque(false);
        card.add(t, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        return card;
    }
}
