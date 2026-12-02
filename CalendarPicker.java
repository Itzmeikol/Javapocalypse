import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * A month calendar. Only the days the caller marks as available are highlighted and can be clicked;
 * every other day is greyed out. Use setAvailability(...) to say which days are open.
 */
public class CalendarPicker extends JPanel {
    private static final int MAX_MONTHS_AHEAD = 5;
    private static final int CELL_W = 46, CELL_H = 36, HEAD_H = 26;

    private YearMonth month = YearMonth.now();
    private LocalDate selected;
    private Predicate<LocalDate> available = d -> false;
    private Consumer<LocalDate> onPick = d -> { };
    /** Queue mode (doctor screen): every day can be opened and is coloured by how many patients are booked. */
    private Function<LocalDate, Integer> counts;
    private int monthsBack;
    private static final Color NO_PATIENTS = new Color(0xE9EEF3);
    private final JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 4));

    private final JLabel title = Theme.label("", Font.BOLD, 16f, Theme.INK);
    private final JButton prev = Theme.link("\u2039", Theme.PRIMARY, 24f);
    private final JButton next = Theme.link("\u203A", Theme.PRIMARY, 24f);
    private final Grid grid = new Grid();

    public CalendarPicker() {
        setLayout(new BorderLayout(0, 6));
        setOpaque(false);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(new EmptyBorder(0, 4, 0, 4));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        prev.setBorder(new EmptyBorder(0, 10, 2, 10));
        next.setBorder(new EmptyBorder(0, 10, 2, 10));
        prev.addActionListener(e -> showMonth(month.minusMonths(1)));
        next.addActionListener(e -> showMonth(month.plusMonths(1)));
        head.add(prev, BorderLayout.WEST);
        head.add(title, BorderLayout.CENTER);
        head.add(next, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
        legendPanel.setOpaque(false);
        fillLegend();
        add(legendPanel, BorderLayout.SOUTH);
        showMonth(month);
    }

    // ---------- public API ----------
    public void setAvailability(Predicate<LocalDate> available) {
        this.available = available == null ? d -> false : available;
        repaint();
    }

    public void setOnPick(Consumer<LocalDate> onPick) { this.onPick = onPick; }

    /**
     * Switches to queue mode: all days (also past ones, up to six months back) can be clicked, days with at least one
     * patient are green and days without a patient are grey. {@code patientsOn} says how many patients a day has.
     */
    public void setQueueMode(Function<LocalDate, Integer> patientsOn) {
        this.counts = patientsOn;
        this.monthsBack = patientsOn == null ? 0 : 6;
        fillLegend();
        showMonth(YearMonth.now());
    }

    private boolean clickable(LocalDate d) { return counts != null || available.test(d); }

    public LocalDate getSelectedDate() { return selected; }

    public void setSelectedDate(LocalDate d) { selected = d; repaint(); }

    /** Moves to the month of the first available day (looking up to six months ahead) so the user sees one at once. */
    public void jumpToFirstAvailable() {
        LocalDate d = LocalDate.now();
        LocalDate end = d.plusMonths(MAX_MONTHS_AHEAD + 1);
        while (d.isBefore(end)) {
            if (available.test(d)) { showMonth(YearMonth.from(d)); return; }
            d = d.plusDays(1);
        }
        showMonth(YearMonth.now());
    }

    public void showMonth(YearMonth m) {
        YearMonth first = YearMonth.now().minusMonths(monthsBack), last = YearMonth.now().plusMonths(MAX_MONTHS_AHEAD);
        if (m.isBefore(first)) m = first;
        if (m.isAfter(last)) m = last;
        month = m;
        title.setText(m.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + m.getYear());
        prev.setEnabled(m.isAfter(first));
        next.setEnabled(m.isBefore(last));
        prev.setForeground(prev.isEnabled() ? Theme.PRIMARY : Theme.LINE_DARK);
        next.setForeground(next.isEnabled() ? Theme.PRIMARY : Theme.LINE_DARK);
        grid.repaint();
    }

    // ---------- legend ----------
    private void fillLegend() {
        legendPanel.removeAll();
        if (counts == null) {
            legendPanel.add(legendItem(Theme.SKY, Theme.GREEN, "Available"));
            legendPanel.add(legendItem(Theme.PRIMARY, null, "Selected"));
            legendPanel.add(legendItem(Theme.ROW_ALT, null, "Not available"));
        } else {
            legendPanel.add(legendItem(Theme.GREEN, null, "Has patients"));
            legendPanel.add(legendItem(NO_PATIENTS, null, "No patients"));
            legendPanel.add(legendItem(Theme.PRIMARY, null, "Selected"));
        }
        legendPanel.revalidate();
        legendPanel.repaint();
    }

    private JComponent legendItem(Color fill, Color dot, String text) {
        JLabel l = Theme.label(text, Font.PLAIN, 12f, Theme.MUTED);
        l.setIcon(new Icon() {
            @Override public int getIconWidth() { return 14; }
            @Override public int getIconHeight() { return 14; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fill);
                g2.fill(new Ellipse2D.Double(x, y, 13, 13));
                g2.setColor(Theme.LINE_DARK);
                g2.draw(new Ellipse2D.Double(x, y, 13, 13));
                if (dot != null) {
                    g2.setColor(dot);
                    g2.fill(new Ellipse2D.Double(x + 4.5, y + 4.5, 4, 4));
                }
                g2.dispose();
            }
        });
        l.setIconTextGap(6);
        return l;
    }

    // ---------- the day grid ----------
    private final class Grid extends JComponent {
        private LocalDate hover;

        Grid() {
            setPreferredSize(new Dimension(7 * CELL_W, HEAD_H + 6 * CELL_H));
            addMouseMotionListener(new MouseAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    LocalDate d = dateAt(e.getX(), e.getY());
                    boolean ok = d != null && clickable(d);
                    LocalDate h = ok ? d : null;
                    setCursor(Cursor.getPredefinedCursor(ok ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    if (h == null ? hover != null : !h.equals(hover)) { hover = h; repaint(); }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override public void mouseExited(MouseEvent e) { hover = null; repaint(); }
                @Override public void mouseClicked(MouseEvent e) {
                    LocalDate d = dateAt(e.getX(), e.getY());
                    if (d != null && clickable(d)) { selected = d; repaint(); onPick.accept(d); }
                }
            });
        }

        private int originX() { return (getWidth() - 7 * CELL_W) / 2; }

        /** Column 0 is Sunday. */
        private LocalDate dateAt(int x, int y) {
            int col = (x - originX()) / CELL_W;
            int row = (y - HEAD_H) / CELL_H;
            if (x < originX() || y < HEAD_H || col < 0 || col > 6 || row < 0 || row > 5) return null;
            int lead = month.atDay(1).getDayOfWeek().getValue() % 7;      // Sunday = 0
            int day = row * 7 + col - lead + 1;
            return day < 1 || day > month.lengthOfMonth() ? null : month.atDay(day);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int ox = originX();
            DayOfWeek[] order = {DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY};

            g2.setFont(Theme.font(Font.BOLD, 11.5f));
            FontMetrics hm = g2.getFontMetrics();
            g2.setColor(Theme.MUTED);
            for (int c = 0; c < 7; c++) {
                String s = order[c].getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toUpperCase();
                g2.drawString(s, ox + c * CELL_W + (CELL_W - hm.stringWidth(s)) / 2, HEAD_H - 9);
            }
            g2.setColor(Theme.LINE);
            g2.drawLine(ox, HEAD_H - 3, ox + 7 * CELL_W, HEAD_H - 3);

            int lead = month.atDay(1).getDayOfWeek().getValue() % 7;
            LocalDate today = LocalDate.now();
            for (int day = 1; day <= month.lengthOfMonth(); day++) {
                LocalDate d = month.atDay(day);
                int idx = lead + day - 1;
                int cx = ox + (idx % 7) * CELL_W + CELL_W / 2;
                int cy = HEAD_H + (idx / 7) * CELL_H + CELL_H / 2;
                boolean queue = counts != null;
                boolean ok = queue || available.test(d);
                int n = queue ? counts.apply(d) : 0;
                boolean sel = d.equals(selected);
                double r = 15.5;
                Ellipse2D circle = new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r);

                if (sel) {
                    g2.setColor(Theme.PRIMARY);
                    g2.fill(circle);
                } else if (queue) {                                  // green = patients that day, grey = none
                    boolean h = d.equals(hover);
                    g2.setColor(n > 0 ? (h ? Theme.GREEN_DARK : Theme.GREEN) : (h ? Theme.LINE : NO_PATIENTS));
                    g2.fill(circle);
                } else if (ok) {
                    g2.setColor(d.equals(hover) ? new Color(0xC4DDF3) : Theme.SKY);
                    g2.fill(circle);
                }
                if (d.equals(today) && !sel) {                       // today gets a thin ring
                    g2.setColor(ok ? Theme.PRIMARY : Theme.LINE_DARK);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.draw(circle);
                }

                g2.setFont(Theme.font(ok && (!queue || n > 0) ? Font.BOLD : Font.PLAIN, 14f));
                FontMetrics fm = g2.getFontMetrics();
                String s = String.valueOf(day);
                g2.setColor(sel ? Color.WHITE : queue ? (n > 0 ? Color.WHITE : Theme.MUTED) : ok ? Theme.PRIMARY_DARK : new Color(0xB8C6D3));
                g2.drawString(s, cx - fm.stringWidth(s) / 2f, cy + fm.getAscent() / 2f - 1);

                if (ok && !sel && !queue) {                          // green dot = this doctor is in that day
                    g2.setColor(Theme.GREEN);
                    g2.fill(new Ellipse2D.Double(cx - 2, cy + 7.5, 4, 4));
                }
            }
            g2.dispose();
        }
    }
}
