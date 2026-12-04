import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;

/** Tabs drawn as plain text with a blue underline under the selected one. */
public class FlatTabbedPaneUI extends BasicTabbedPaneUI {
    public static ComponentUI createUI(JComponent c) { return new FlatTabbedPaneUI(); }

    @Override protected Insets getTabInsets(int tabPlacement, int tabIndex) { return new Insets(11, 20, 11, 20); }
    @Override protected Insets getSelectedTabPadInsets(int tabPlacement) { return new Insets(0, 0, 0, 0); }
    @Override protected Insets getTabAreaInsets(int tabPlacement) { return new Insets(4, 28, 0, 0); }
    @Override protected Insets getContentBorderInsets(int tabPlacement) { return new Insets(1, 0, 0, 0); }

    @Override protected int getTabLabelShiftX(int tabPlacement, int tabIndex, boolean isSelected) { return 0; }
    @Override protected int getTabLabelShiftY(int tabPlacement, int tabIndex, boolean isSelected) { return 0; }

    @Override
    protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h,
                                      boolean isSelected) { }

    @Override
    protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h,
                                  boolean isSelected) {
        if (!isSelected) return;
        g.setColor(Theme.PRIMARY);
        g.fillRect(x + 8, y + h - 2, w - 16, 3);
    }

    @Override
    protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex,
                                       Rectangle iconRect, Rectangle textRect, boolean isSelected) { }

    @Override
    protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics, int tabIndex,
                             String title, Rectangle textRect, boolean isSelected) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(font);
        g2.setColor(isSelected ? Theme.INK : Theme.MUTED);
        g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
        g2.dispose();
    }

    @Override
    protected void paintContentBorderTopEdge(Graphics g, int tabPlacement, int selectedIndex,
                                             int x, int y, int w, int h) {
        g.setColor(Theme.LINE);
        g.fillRect(x, y, w, 1);
    }

    @Override protected void paintContentBorderLeftEdge(Graphics g, int tabPlacement, int selectedIndex,
                                                        int x, int y, int w, int h) { }
    @Override protected void paintContentBorderBottomEdge(Graphics g, int tabPlacement, int selectedIndex,
                                                          int x, int y, int w, int h) { }
    @Override protected void paintContentBorderRightEdge(Graphics g, int tabPlacement, int selectedIndex,
                                                         int x, int y, int w, int h) { }
}
