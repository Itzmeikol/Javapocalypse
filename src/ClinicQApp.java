import javax.swing.*;

/** Entry point: loads saved records, then opens the main window. */
public class ClinicQApp {
    public static void main(String[] args) {
        Theme.install();   // Clinic Q look: clinic blue and green colors, flat buttons, website-style tabs

        ClinicManager manager = new ClinicManager();
        FileHandler fileHandler = new FileHandler("clinicq_data.txt");
        boolean ok = fileHandler.loadData(manager);

        SwingUtilities.invokeLater(() -> {
            if (!ok) JOptionPane.showMessageDialog(null, fileHandler.getMessage(), "Load Error", JOptionPane.WARNING_MESSAGE);
            new MainFrame(manager, fileHandler).setVisible(true);
        });
    }
}
