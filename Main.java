import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of the Assignment 3 GUI application.
 *
 * Creates the three MVC parts and connects them:
 *   model      = DispatchManager (the Assignment 2 model: HashMap storage, polymorphic units/incidents)
 *   view       = MainFrame and its panels (Swing components only)
 *   controller = AppController (listeners that call the model and update the view)
 *
 * All Swing objects must be created on the event-dispatch thread, hence SwingUtilities.invokeLater.
 *
 * (The Assignment 2 command-line menu is still available as the class ConsoleMain.)
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            useCrossPlatformLookAndFeel();
            DispatchManager model = new DispatchManager();
            MainFrame view = new MainFrame(model);
            new AppController(model, view);
            view.setVisible(true);
        });
    }

    /** Uses Swing's own (Metal) look and feel so the layout is identical on every operating system. */
    private static void useCrossPlatformLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // keep the platform default if Metal cannot be installed; the program still works
        }
    }
}
