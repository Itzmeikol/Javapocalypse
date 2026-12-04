import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.function.IntConsumer;

/** Turns the last column of a table into a row of trash-can "remove" buttons. */
public final class RemoveColumn {
    private RemoveColumn() { }

    public static void install(JTable table, int column, String tooltip, IntConsumer onRemove) {
        TableColumn col = table.getColumnModel().getColumn(column);
        col.setMinWidth(56); col.setMaxWidth(56); col.setPreferredWidth(56);
        col.setHeaderValue("");
        final Icon normal = Icons.trash(18, new Color(0xB4443A));
        final Icon hover = Icons.trash(18, new Color(0x7E2A22));
        final int[] hoverRow = {-1};
        col.setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, "", false, false, r, c);
                setIcon(r == hoverRow[0] ? hover : normal);
                setHorizontalAlignment(CENTER);
                setBackground(r % 2 == 0 ? Theme.WHITE : Theme.ROW_ALT);
                setToolTipText(tooltip);
                return this;
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int c = table.columnAtPoint(e.getPoint());
                if (row >= 0 && c == column) onRemove.accept(row);
            }
            @Override public void mouseExited(MouseEvent e) {
                if (hoverRow[0] != -1) { hoverRow[0] = -1; table.repaint(); }
            }
        });
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int c = table.columnAtPoint(e.getPoint());
                int h = (c == column) ? row : -1;
                table.setCursor(Cursor.getPredefinedCursor(h >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                if (h != hoverRow[0]) { hoverRow[0] = h; table.repaint(); }
            }
        });
    }
}
