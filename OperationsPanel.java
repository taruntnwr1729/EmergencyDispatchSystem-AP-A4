import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

/**
 * VIEW: the second main area - inspecting the current state and the dispatch-related operations.
 *
 * Three titled groups sit side by side:
 *   1. View                - show all units / all incidents / available units / system report
 *   2. Incident status     - OPEN / ASSIGNED / RESOLVED radio buttons (one ButtonGroup) + a show button
 *   3. Dispatch            - incident-ID field with Preview / Dispatch / Start Response / Resolve buttons
 */
public class OperationsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JButton allUnitsButton = new JButton("All Units");
    private final JButton allIncidentsButton = new JButton("All Incidents");
    private final JButton availableUnitsButton = new JButton("Available Units");
    private final JButton reportButton = new JButton("System Report");

    private final JRadioButton openRadio = new JRadioButton(Incident.OPEN, true);
    private final JRadioButton assignedRadio = new JRadioButton(Incident.ASSIGNED);
    private final JRadioButton resolvedRadio = new JRadioButton(Incident.RESOLVED);
    private final ButtonGroup statusGroup = new ButtonGroup();
    private final JButton showByStatusButton = new JButton();

    private final JTextField incidentIdField = new JTextField(7);
    private final JButton previewButton = new JButton("Preview Dispatch");
    private final JButton dispatchButton = new JButton("Dispatch Incident");
    private final JButton startResponseButton = new JButton("Start Response");
    private final JButton resolveButton = new JButton("Resolve Incident");

    public OperationsPanel() {
        setLayout(new GridLayout(1, 0, 6, 0));
        setBorder(BorderFactory.createTitledBorder("Inspect and dispatch"));

        openRadio.setActionCommand(Incident.OPEN);
        assignedRadio.setActionCommand(Incident.ASSIGNED);
        resolvedRadio.setActionCommand(Incident.RESOLVED);
        statusGroup.add(openRadio);
        statusGroup.add(assignedRadio);
        statusGroup.add(resolvedRadio);

        ItemListener radioListener = e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) updateShowByStatusText();
        };
        openRadio.addItemListener(radioListener);
        assignedRadio.addItemListener(radioListener);
        resolvedRadio.addItemListener(radioListener);
        updateShowByStatusText();

        addToolTips();

        add(group("View", allUnitsButton, allIncidentsButton, availableUnitsButton, reportButton));
        add(group("Incident status", openRadio, assignedRadio, resolvedRadio, showByStatusButton));
        add(group("Dispatch", labelled("Incident ID:", incidentIdField),
                previewButton, dispatchButton, startResponseButton, resolveButton));
    }

    private void updateShowByStatusText() {
        showByStatusButton.setText("Show " + getSelectedStatus());
    }

    private void addToolTips() {
        allUnitsButton.setToolTipText("List every response unit in the system");
        allIncidentsButton.setToolTipText("List every incident in the system");
        availableUnitsButton.setToolTipText("List only the response units that are currently available");
        reportButton.setToolTipText("Show the system report");
        showByStatusButton.setToolTipText("List the incidents whose status matches the selected radio button");
        incidentIdField.setToolTipText("Type an incident ID, then press Preview, Dispatch, Start Response or Resolve");
        previewButton.setToolTipText("Show which units are suitable or rejected for an OPEN incident (changes nothing)");
        dispatchButton.setToolTipText("Assign the best suitable unit to an OPEN incident");
        startResponseButton.setToolTipText("Start a background response simulation thread for an ASSIGNED incident");
        resolveButton.setToolTipText("Immediately resolve an ASSIGNED incident and release its unit");
    }

    private static JPanel group(String title, JComponent... rows) {
        JPanel inner = new JPanel(new GridLayout(0, 1, 4, 4));
        for (JComponent row : rows) inner.add(row);
        JPanel group = new JPanel(new BorderLayout());
        group.setBorder(BorderFactory.createTitledBorder(title));
        group.add(inner, BorderLayout.NORTH);
        return group;
    }

    private static JPanel labelled(String text, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.add(new JLabel(text), BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    // ---- access for the controller ----

    public JButton getAllUnitsButton() { return allUnitsButton; }
    public JButton getAllIncidentsButton() { return allIncidentsButton; }
    public JButton getAvailableUnitsButton() { return availableUnitsButton; }
    public JButton getReportButton() { return reportButton; }
    public JButton getShowByStatusButton() { return showByStatusButton; }
    public JButton getPreviewButton() { return previewButton; }
    public JButton getDispatchButton() { return dispatchButton; }
    public JButton getStartResponseButton() { return startResponseButton; }
    public JButton getResolveButton() { return resolveButton; }

    public String getSelectedStatus() { return statusGroup.getSelection().getActionCommand(); }
    public String getIncidentIdText() { return incidentIdField.getText().trim(); }
}
