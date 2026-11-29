import javax.swing.SwingUtilities;

/** Entry point of StudyFlow. Only job: start the GUI. */
public class Main {
    public static void main(String[] args) {
        // Swing must be created on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            frame.showDeadlineAlerts();
        });
    }
}