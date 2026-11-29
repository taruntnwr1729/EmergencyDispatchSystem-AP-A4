import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * VIEW: the single main window.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final StatusPanel statusPanel;
    private final UnitFormPanel unitForm = new UnitFormPanel();
    private final IncidentFormPanel incidentForm = new IncidentFormPanel();
    private final ResupplyPanel resupplyPanel = new ResupplyPanel();
    private final OperationsPanel operationsPanel = new OperationsPanel();
    private final OutputPanel outputPanel = new OutputPanel();
    private final JLabel messageLabel = new JLabel(" ");
    private final JLabel activeSimulationsLabel = new JLabel("Active simulations: none");

    private final JMenuItem loadItem = new JMenuItem("Load", KeyEvent.VK_L);
    private final JMenuItem saveItem = new JMenuItem("Save", KeyEvent.VK_S);
    private final JMenuItem exitItem = new JMenuItem("Exit", KeyEvent.VK_X);

    public MainFrame(DispatchManager model) {
        super("Emergency Response Control Centre");
        statusPanel = new StatusPanel(model);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setJMenuBar(buildMenuBar());

        JTabbedPane formTabs = new JTabbedPane();
        formTabs.addTab("Add Response Unit", unitForm);
        formTabs.addTab("Report Incident", incidentForm);
        formTabs.addTab("Resupply", resupplyPanel);
        JPanel createArea = new JPanel(new BorderLayout());
        createArea.setBorder(BorderFactory.createTitledBorder("Create"));
        createArea.add(formTabs, BorderLayout.CENTER);

        JPanel centre = new JPanel(new BorderLayout(0, 6));
        centre.add(outputPanel, BorderLayout.CENTER);
        centre.add(operationsPanel, BorderLayout.SOUTH);

        messageLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 4));
        activeSimulationsLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 0, 4));
        activeSimulationsLabel.setFont(activeSimulationsLabel.getFont().deriveFont(Font.BOLD));
        activeSimulationsLabel.setForeground(new Color(80, 80, 90));

        JPanel southBar = new JPanel(new BorderLayout(8, 0));
        southBar.add(messageLabel, BorderLayout.CENTER);
        southBar.add(activeSimulationsLabel, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(6, 6));
        content.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        content.add(statusPanel, BorderLayout.NORTH);
        content.add(createArea, BorderLayout.WEST);
        content.add(centre, BorderLayout.CENTER);
        content.add(southBar, BorderLayout.SOUTH);
        setContentPane(content);

        pack();
        setMinimumSize(new Dimension(920, 610));
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(getWidth(), screen.width), Math.min(getHeight(), screen.height));
        setLocationRelativeTo(null);
    }

    private JMenuBar buildMenuBar() {
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        fileMenu.add(loadItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenuBar bar = new JMenuBar();
        bar.add(fileMenu);
        return bar;
    }

    /** Shows the one-line message at the bottom of the window (green for success, red for an error). */
    public void setMessage(String text, boolean isError) {
        messageLabel.setForeground(isError ? new Color(190, 30, 30) : new Color(30, 110, 40));
        messageLabel.setText(text);
    }

    /** Updates the compact indicator of currently active background response simulations. */
    public void setActiveSimulationsText(String text, boolean hasActive) {
        activeSimulationsLabel.setForeground(hasActive ? new Color(20, 95, 175) : new Color(80, 80, 90));
        activeSimulationsLabel.setText(text);
    }

    public String askForFilePrefix(String title, List<String> suggestions, String initialValue) {
        JComboBox<String> prefixBox = new JComboBox<String>(suggestions.toArray(new String[0]));
        prefixBox.setEditable(true);
        prefixBox.setSelectedItem(initialValue);

        Object[] message = {
            "Choose or type a file prefix. The files <prefix>_units.csv and\n"
                    + "<prefix>_incidents.csv in the working directory are used:",
            prefixBox
        };
        int answer = JOptionPane.showConfirmDialog(this, message, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return null;

        Object typed = prefixBox.getEditor().getItem();
        return typed == null ? "" : typed.toString().trim();
    }

    // ---- access for the controller ----

    public StatusPanel getStatusPanel() { return statusPanel; }
    public UnitFormPanel getUnitForm() { return unitForm; }
    public IncidentFormPanel getIncidentForm() { return incidentForm; }
    public ResupplyPanel getResupplyPanel() { return resupplyPanel; }
    public OperationsPanel getOperationsPanel() { return operationsPanel; }
    public OutputPanel getOutputPanel() { return outputPanel; }
    public JMenuItem getLoadItem() { return loadItem; }
    public JMenuItem getSaveItem() { return saveItem; }
    public JMenuItem getExitItem() { return exitItem; }
}
