import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;

/**
 * VIEW: the "Add Response Unit" form.
 *
 * The common fields (ID, name, maximum speed) are always enabled. The subtype-specific fields
 * (traffic factor, fuel, water, battery, supplies, patients) are enabled or greyed out by an
 * ItemListener on the unit-type JComboBox. That listener only changes how the form looks, so it
 * lives here in the view. The Add button is wired to the controller from outside, because adding
 * a unit changes the model.
 *
 * The form returns raw text; parsing, validation and object construction are the controller's job.
 */
public class UnitFormPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    /**
     * The unit kinds offered in the combo box. Each constant also records which of the optional
     * fields applies to it, which is what drives the enabling/disabling of the form fields.
     */
    public enum UnitType {
        AMBULANCE("Ambulance",                 true,  true,  false, false, false, true),
        FIRE_ENGINE("Fire Engine",             true,  true,  true,  false, false, false),
        REPAIR_VAN("Repair Van",               true,  true,  false, false, true,  false),
        SEARCH_DRONE("Search Drone",           false, false, false, true,  false, false),
        POWER_UNIT("Emergency Power Unit",     true,  true,  false, false, true,  false),
        GENERIC("Generic Unit",            false, false, false, false, false, false);

        private final String label;
        final boolean usesTraffic;
        final boolean usesFuel;
        final boolean usesWater;
        final boolean usesBattery;
        final boolean usesSupplies;
        final boolean usesPatients;

        UnitType(String label, boolean traffic, boolean fuel, boolean water,
                 boolean battery, boolean supplies, boolean patients) {
            this.label = label;
            this.usesTraffic = traffic;
            this.usesFuel = fuel;
            this.usesWater = water;
            this.usesBattery = battery;
            this.usesSupplies = supplies;
            this.usesPatients = patients;
        }

        /** The combo box shows toString(), so return the friendly name. */
        @Override
        public String toString() {
            return label;
        }
    }

    // Starting values chosen to be valid for every unit type, so a quick "Add Unit" gives a unit
    // that can actually be dispatched. The model still performs the real capacity checks.
    private static final String DEFAULT_TRAFFIC = "1.0";
    private static final String DEFAULT_FUEL = "50";
    private static final String DEFAULT_WATER = "2000";
    private static final String DEFAULT_BATTERY = "100";
    private static final String DEFAULT_SUPPLIES = "10";
    private static final String DEFAULT_PATIENTS = "0";

    private final JTextField idField = new JTextField(10);
    private final JTextField nameField = new JTextField(10);
    private final JTextField speedField = new JTextField(10);
    private final JComboBox<UnitType> typeBox = new JComboBox<UnitType>(UnitType.values());

    private final JLabel trafficLabel = new JLabel("Traffic factor:");
    private final JTextField trafficField = new JTextField(DEFAULT_TRAFFIC, 10);
    private final JLabel fuelLabel = new JLabel("Initial fuel (L):");
    private final JTextField fuelField = new JTextField(DEFAULT_FUEL, 10);
    private final JLabel waterLabel = new JLabel("Initial water (L):");
    private final JTextField waterField = new JTextField(DEFAULT_WATER, 10);
    private final JLabel batteryLabel = new JLabel("Initial battery:");
    private final JTextField batteryField = new JTextField(DEFAULT_BATTERY, 10);
    private final JLabel suppliesLabel = new JLabel("Initial supplies:");
    private final JTextField suppliesField = new JTextField(DEFAULT_SUPPLIES, 10);
    private final JLabel patientsLabel = new JLabel("Patients on board:");
    private final JTextField patientsField = new JTextField(DEFAULT_PATIENTS, 10);

    private final JButton addButton = new JButton("Add Unit");
    private final JButton clearButton = new JButton("Clear Form");

    public UnitFormPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel grid = new JPanel(new GridLayout(0, 2, 6, 6));
        addRow(grid, new JLabel("Unit ID:"), idField);
        addRow(grid, new JLabel("Name:"), nameField);
        addRow(grid, new JLabel("Max speed (km/h):"), speedField);
        addRow(grid, new JLabel("Unit type:"), typeBox);
        addRow(grid, trafficLabel, trafficField);
        addRow(grid, fuelLabel, fuelField);
        addRow(grid, waterLabel, waterField);
        addRow(grid, batteryLabel, batteryField);
        addRow(grid, suppliesLabel, suppliesField);
        addRow(grid, patientsLabel, patientsField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(addButton);
        buttons.add(clearButton);

        JLabel hint = new JLabel("Greyed fields do not apply to this type.");

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.add(hint, BorderLayout.NORTH);
        top.add(grid, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // View-only behaviour: choosing a unit type enables just the fields that type needs.
        // An ItemListener fires twice per change (DESELECTED, then SELECTED), so react only to SELECTED.
        typeBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) updateEnabledFields();
        });
        clearButton.addActionListener(e -> clearForm());

        // Pressing Enter in any text field submits the form, exactly like clicking "Add Unit".
        JTextField[] fields = {idField, nameField, speedField, trafficField, fuelField,
                               waterField, batteryField, suppliesField, patientsField};
        for (JTextField field : fields) field.addActionListener(e -> addButton.doClick());

        addToolTips();
        updateEnabledFields();
    }

    private void addToolTips() {
        idField.setToolTipText("Unique ID of the new unit, e.g. U01");
        nameField.setToolTipText("Display name, e.g. Central Ambulance");
        speedField.setToolTipText("Maximum speed in km/h (must be greater than 0)");
        typeBox.setToolTipText("The kind of response unit to create");
        trafficField.setToolTipText("Traffic factor: 1.0 means no delay, larger values slow the unit down");
        fuelField.setToolTipText("Litres of fuel at the start (0 up to the tank capacity of this unit type)");
        waterField.setToolTipText("Litres of water at the start (0 up to the tank capacity)");
        batteryField.setToolTipText("Battery charge at the start (0 up to the maximum)");
        suppliesField.setToolTipText("Supply units at the start (whole number, 0 up to the capacity)");
        patientsField.setToolTipText("Patients already on board (whole number, 0 up to the capacity)");
        addButton.setToolTipText("Create the unit and add it to the system");
        clearButton.setToolTipText("Empty the form");
    }

    private static void addRow(JPanel grid, JLabel label, java.awt.Component input) {
        grid.add(label);
        grid.add(input);
    }

    private void updateEnabledFields() {
        UnitType type = getSelectedType();
        setFieldEnabled(trafficLabel, trafficField, type.usesTraffic);
        setFieldEnabled(fuelLabel, fuelField, type.usesFuel);
        setFieldEnabled(waterLabel, waterField, type.usesWater);
        setFieldEnabled(batteryLabel, batteryField, type.usesBattery);
        setFieldEnabled(suppliesLabel, suppliesField, type.usesSupplies);
        setFieldEnabled(patientsLabel, patientsField, type.usesPatients);
    }

    private static void setFieldEnabled(JLabel label, JTextField field, boolean enabled) {
        label.setEnabled(enabled);
        field.setEnabled(enabled);
    }

    /** Empties the common fields and restores the starting values of the optional ones. */
    public void clearForm() {
        idField.setText("");
        nameField.setText("");
        speedField.setText("");
        trafficField.setText(DEFAULT_TRAFFIC);
        fuelField.setText(DEFAULT_FUEL);
        waterField.setText(DEFAULT_WATER);
        batteryField.setText(DEFAULT_BATTERY);
        suppliesField.setText(DEFAULT_SUPPLIES);
        patientsField.setText(DEFAULT_PATIENTS);
        idField.requestFocusInWindow();
    }

    // ---- access for the controller ----

    public JButton getAddButton() { return addButton; }

    public UnitType getSelectedType() { return (UnitType) typeBox.getSelectedItem(); }
    public String getUnitId() { return idField.getText().trim(); }
    public String getUnitName() { return nameField.getText().trim(); }
    public String getSpeedText() { return speedField.getText().trim(); }
    public String getTrafficText() { return trafficField.getText().trim(); }
    public String getFuelText() { return fuelField.getText().trim(); }
    public String getWaterText() { return waterField.getText().trim(); }
    public String getBatteryText() { return batteryField.getText().trim(); }
    public String getSuppliesText() { return suppliesField.getText().trim(); }
    public String getPatientsText() { return patientsField.getText().trim(); }
}
