import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * A small rounded "pill" the user can click: a time slot, or a day of the week.
 * Looks: normal = white with a blue outline, hover = light blue, selected = solid blue,
 * unavailable (taken) = grey and not clickable.
 */
public class Chip extends JComponent {
    private final String text;
    private String note;              // small second line, e.g. "Booked"
    private boolean selected, hover;
    private Runnable onClick = () -> { };

    public Chip(String text, int width, int height) {
        this.text = text;
        setPreferredSize(new Dimension(width, height));
        setMinimumSize(new Dimension(width, height));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            @Override public void mouseClicked(MouseEvent e) { if (isEnabled()) onClick.run(); }
        });
    }

    public void onClick(Runnable r) { this.onClick = r; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean s) { selected = s; repaint(); }

    /** Small second line under the text (e.g. "3 left") on a chip that can still be clicked. */
    public void setNote(String note) { this.note = note; repaint(); }

    /** A disabled chip is drawn grey; the note (if any) is shown under the text. */
    public void setUnavailable(String note) {
        this.note = note;
        setEnabled(false);
        setCursor(Cursor.getDefaultCursor());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        RoundRectangle2D box = new RoundRectangle2D.Double(1, 1, w - 3, h - 3, 14, 14);

        Color fill, line, fg;
        if (!isEnabled())      { fill = Theme.ROW_ALT; line = Theme.LINE;      fg = new Color(0xA3B4C4); }
        else if (selected)     { fill = Theme.PRIMARY; line = Theme.PRIMARY;   fg = Color.WHITE; }
        else if (hover)        { fill = Theme.SKY;     line = Theme.PRIMARY;   fg = Theme.INK; }
        else                   { fill = Color.WHITE;   line = Theme.LINE_DARK; fg = Theme.INK; }
        g2.setColor(fill);
        g2.fill(box);
        g2.setColor(line);
        g2.setStroke(new BasicStroke(selected ? 1.5f : 1f));
        g2.draw(box);

        Font f = Theme.font(Font.BOLD, 12f);
        g2.setFont(f);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(fg);
        if (note == null) {
            g2.drawString(text, (w - fm.stringWidth(text)) / 2f, (h - fm.getHeight()) / 2f + fm.getAscent());
        } else {
            g2.drawString(text, (w - fm.stringWidth(text)) / 2f, h / 2f - 1);
            g2.setFont(Theme.font(Font.PLAIN, 10.5f));
            FontMetrics nm = g2.getFontMetrics();
            if (isEnabled()) g2.setColor(selected ? new Color(0xDCEBFA) : Theme.GREEN_DARK);
            g2.drawString(note, (w - nm.stringWidth(note)) / 2f, h / 2f + nm.getAscent() + 0f);
        }
        g2.dispose();
    }
}
