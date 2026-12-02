import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import java.awt.*;

/**
 * Flat, rounded buttons for the whole application. A button picks its look from the client property "style":
 * none = blue pill, "light" = white pill, "outline" = white pill with a blue border, "link" = plain text, "tile" = icon tile with a hover background.
 */
public class FlatButtonUI extends BasicButtonUI {
    public static ComponentUI createUI(JComponent c) { return new FlatButtonUI(); }

    @Override
    protected void installDefaults(AbstractButton b) {
        super.installDefaults(b);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static String style(AbstractButton b) {
        Object s = b.getClientProperty("style");
        return s == null ? "primary" : s.toString();
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        paintBackground(g2, b);
        super.paint(g2, c);
        g2.dispose();
    }

    private void paintBackground(Graphics2D g2, AbstractButton b) {
        ButtonModel m = b.getModel();
        int w = b.getWidth(), h = b.getHeight();
        boolean hover = m.isRollover() || m.isArmed();
        switch (style(b)) {
            case "link":
                if (Boolean.TRUE.equals(b.getClientProperty("active"))) {
                    g2.setColor(Theme.PRIMARY);
                    g2.fillRect(10, h - 3, w - 20, 3);
                }
                break;
            case "tile":
                if (hover) {
                    g2.setColor(m.isPressed() ? new Color(0xC4DDF3) : Theme.SKY);
                    g2.fillRoundRect(0, 0, w, h, 22, 22);
                }
                break;
            case "outline":
                g2.setColor(m.isPressed() ? new Color(0xC4DDF3) : hover ? Theme.SKY : Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, h, h);
                g2.setColor(Theme.PRIMARY);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, h, h);
                break;
            case "light":
                g2.setColor(m.isPressed() ? new Color(0xDCE8F2) : hover ? new Color(0xEDF4FA) : Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, h, h);
                break;
            default:
                Color bg = !b.isEnabled() ? Theme.LINE_DARK
                        : m.isPressed() ? Theme.PRIMARY_DARK.darker()
                        : hover ? Theme.PRIMARY_DARK : Theme.PRIMARY;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, w, h, h, h);
        }
    }

    private Color textColor(AbstractButton b) {
        switch (style(b)) {
            case "light": return Theme.INK;
            case "outline": return Theme.PRIMARY_DARK;
            case "tile":  return Theme.INK;
            case "link":  return b.getForeground();
            default:      return Color.WHITE;
        }
    }

    @Override
    protected void paintText(Graphics g, AbstractButton b, Rectangle tr, String text) {
        FontMetrics fm = g.getFontMetrics(b.getFont());
        int y = tr.y + fm.getAscent();
        g.setColor(b.isEnabled() ? textColor(b) : Theme.MUTED);
        BasicGraphicsUtils.drawStringUnderlineCharAt(g, text, b.getDisplayedMnemonicIndex(), tr.x, y);
        if ("link".equals(style(b)) && b.getModel().isRollover()) {
            g.drawLine(tr.x, y + 3, tr.x + tr.width, y + 3);
        }
    }
}
