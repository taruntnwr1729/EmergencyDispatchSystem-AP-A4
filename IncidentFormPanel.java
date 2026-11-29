import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;

/**
 * VIEW: the "Report Incident" form.
 *
 * Every incident has an ID, description, distance from base and a severity (a JSlider, 1 to 5).
 * The remaining details depend on the incident type, so the form has two generic number fields and
 * one JCheckBox whose labels are re-written (and which are enabled or greyed out) by an
 * ItemListener on the type JComboBox. A ChangeListener on the slider keeps the severity label current.
 * Both listeners only change the appearance of the form, so they live in the view.
 *
 * The form returns raw values; parsing, validation and object construction are the controller's job.
 */
public class IncidentFormPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    /**
     * Incident kinds offered in the combo box, with the caption of each optional input.
     * A null caption means the input is not used by that incident type.
     */
    public enum IncidentType {
        MEDICAL("Medical",               "Patient count:",      "Critical patients:", null),
        FIRE("Fire",                     "Affected area:",      null,                 "Hazardous material:"),
        INFRASTRUCTURE("Infrastructure", "Affected users:",     null,                 "Critical service:"),
        SEARCH("Search and Rescue",      "Missing persons:",    "Search area:",       null),
        POWER_FAILURE("Power Failure",   "Households affected:", null,                "Hospital affected:"),
        GENERAL("General",               null,                  null,                 null);

        private final String label;
        final String firstCaption;
        final String secondCaption;
        final String flagCaption;

        IncidentType(String label, String firstCaption, String secondCaption, String flagCaption) {
            this.label = label;
            this.firstCaption = firstCaption;
            this.secondCaption = secondCaption;
            this.flagCaption = flagCaption;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final String NOT_USED = "(not used)";
    private static final String DEFAULT_NUMBER = "0";

    private final JTextField idField = new JTextField(10);
    private final JTextField descriptionField = new JTextField(10);
    private final JTextField distanceField = new JTextField(10);
    private final JComboBox<IncidentType> typeBox = new JComboBox<IncidentType>(IncidentType.values());

    private final JLabel severityLabel = new JLabel();
    private final JSlider severitySlider = new JSlider(JSlider.HORIZONTAL, 1, 5, 3);

    private final JLabel firstLabel = new JLabel();
    private final JTextField firstField = new JTextField(DEFAULT_NUMBER, 10);
    private final JLabel secondLabel = new JLabel();
    private final JTextField secondField = new JTextField(DEFAULT_NUMBER, 10);
    private final JLabel flagLabel = new JLabel();
    private final JCheckBox flagBox = new JCheckBox("Yes");

    private final JButton reportButton = new JButton("Report Incident");
    private final JButton clearButton = new JButton("Clear Form");

    public IncidentFormPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        severitySlider.setMajorTickSpacing(1);
        severitySlider.setPaintTicks(true);
        severitySlider.setPaintLabels(true);
        severitySlider.setSnapToTicks(true);

        JPanel grid = new JPanel(new GridLayout(0, 2, 6, 6));
        addRow(grid, new JLabel("Incident ID:"), idField);
        addRow(grid, new JLabel("Description:"), descriptionField);
        addRow(grid, new JLabel("Distance from base:"), distanceField);
        addRow(grid, new JLabel("Incident type:"), typeBox);
        addRow(grid, severityLabel, severitySlider);
        addRow(grid, firstLabel, firstField);
        addRow(grid, secondLabel, secondField);
        addRow(grid, flagLabel, flagBox);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(reportButton);
        buttons.add(clearButton);

        JLabel hint = new JLabel("Extra fields depend on the incident type.");

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.add(hint, BorderLayout.NORTH);
        top.add(grid, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // View-only behaviour (does not touch the model):
        severitySlider.addChangeListener(e -> updateSeverityLabel());
        typeBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) updateTypeFields();
        });
        clearButton.addActionListener(e -> clearForm());

        // Pressing Enter in any text field submits the form, exactly like clicking "Report Incident".
        JTextField[] fields = {idField, descriptionField, distanceField, firstField, secondField};
        for (JTextField field : fields) field.addActionListener(e -> reportButton.doClick());

        addToolTips();
        updateSeverityLabel();
        updateTypeFields();
    }

    private void addToolTips() {
        idField.setToolTipText("Unique ID of the incident, e.g. I01");
        descriptionField.setToolTipText("Short description, e.g. Road accident");
        distanceField.setToolTipText("Distance from the base in km (0 or more)");
        typeBox.setToolTipText("The kind of incident; the extra fields below depend on it");
        severitySlider.setToolTipText("Drag to choose the severity: 1 = minor, 5 = critical");
        firstField.setToolTipText("Whole number or amount, depending on the incident type");
        secondField.setToolTipText("Whole number or amount, depending on the incident type");
        flagBox.setToolTipText("Tick if this applies to the incident");
        reportButton.setToolTipText("Create the incident and add it to the system");
        clearButton.setToolTipText("Empty the form");
    }

    private static void addRow(JPanel grid, JLabel label, Component input) {
        grid.add(label);
        grid.add(input);
    }

    private void updateSeverityLabel() {
        severityLabel.setText("Severity (1-5): " + severitySlider.getValue());
    }

    /** Re-captions and enables/disables the type-specific inputs for the selected incident type. */
    private void updateTypeFields() {
        IncidentType type = getSelectedType();

        configureNumberInput(firstLabel, firstField, type.firstCaption);
        configureNumberInput(secondLabel, secondField, type.secondCaption);

        boolean hasFlag = type.flagCaption != null;
        flagLabel.setText(hasFlag ? type.flagCaption : NOT_USED);
        flagLabel.setEnabled(hasFlag);
        flagBox.setEnabled(hasFlag);
        if (!hasFlag) flagBox.setSelected(false);
    }

    private static void configureNumberInput(JLabel label, JTextField field, String caption) {
        boolean used = caption != null;
        label.setText(used ? caption : NOT_USED);
        label.setEnabled(used);
        field.setEnabled(used);
        field.setText(DEFAULT_NUMBER);
    }

    public void clearForm() {
        idField.setText("");
        descriptionField.setText("");
        distanceField.setText("");
        severitySlider.setValue(3);
        firstField.setText(DEFAULT_NUMBER);
        secondField.setText(DEFAULT_NUMBER);
        flagBox.setSelected(false);
        idField.requestFocusInWindow();
    }

    // ---- access for the controller ----

    public JButton getReportButton() { return reportButton; }

    public IncidentType getSelectedType() { return (IncidentType) typeBox.getSelectedItem(); }
    public String getIncidentId() { return idField.getText().trim(); }
    public String getDescription() { return descriptionField.getText().trim(); }
    public String getDistanceText() { return distanceField.getText().trim(); }
    public int getSeverity() { return severitySlider.getValue(); }
    public String getFirstText() { return firstField.getText().trim(); }
    public String getSecondText() { return secondField.getText().trim(); }
    public boolean isFlagSelected() { return flagBox.isSelected(); }
}
