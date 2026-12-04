import javax.swing.JTabbedPane;
import java.awt.Component;

/** Implemented by screens that reload their data when they are shown. */
public interface Refreshable {
    void refresh();

    /** Makes a tabbed pane refresh whichever tab is selected. */
    static void wire(JTabbedPane tabs) {
        tabs.addChangeListener(e -> refreshSelected(tabs));
    }

    static void refreshSelected(JTabbedPane tabs) {
        Component c = tabs.getSelectedComponent();
        if (c instanceof Refreshable) ((Refreshable) c).refresh();
    }
}
