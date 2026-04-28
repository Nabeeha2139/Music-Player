/**
 * Main entry point of the Music Streaming Platform application.
 * 
 * This class launches the GUI using Java Swing.
 * The application is started on the Event Dispatch Thread (EDT)
 * to ensure thread-safe GUI operations.
 * Ensures that all GUI components are created and updated safely.
 */
public class MainApp {

    /**
     * The main method that starts the program.
     * 
     * It initializes the GUI and makes the main window visible.
     * 
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        // Run GUI on the Event Dispatch Thread (best practice for Swing)
        javax.swing.SwingUtilities.invokeLater(() -> {

            // Create and display the main application window
            new MusicGUI().setVisible(true);
        });

    }
}
