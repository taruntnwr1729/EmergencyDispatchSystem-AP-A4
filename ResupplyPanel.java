import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * VIEW: the "Resupply" tab. Tops up one kind of resource (fuel, battery, water or supplies) for every
 * unit that uses it. This is the GUI counterpart of the Assignment 2 menu items "Refuel / Recharge /
 * Refill / Restock"; the controller calls the matching DispatchManager method.
 */
public class ResupplyPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JComboBox<String> typeBox =
            new JComboBox<String>(new String[] {"Fuel", "Battery", "Water", "Supplies"});
    private final JTextField amountField = new JTextField("10", 10);
    private final JButton resupplyButton = new JButton("Resupply All Units");

    public ResupplyPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel grid = new JPanel(new GridLayout(0, 2, 6, 8));
        grid.add(new JLabel("Resource:"));
        grid.add(typeBox);
        grid.add(new JLabel("Amount to add:"));
        grid.add(amountField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(resupplyButton);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.add(new JLabel("Tops up every unit that uses the resource."), BorderLayout.NORTH);
        top.add(grid, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        typeBox.setToolTipText("Which resource to top up");
        amountField.setToolTipText("Amount to add to every unit that uses this resource (units cannot exceed their capacity)");
        resupplyButton.setToolTipText("Top up the selected resource for every unit that uses it");
        amountField.addActionListener(e -> resupplyButton.doClick());   // Enter submits
    }

    // ---- access for the controller ----

    public JButton getResupplyButton() { return resupplyButton; }
    public String getResupplyType() { return (String) typeBox.getSelectedItem(); }
    public String getAmountText() { return amountField.getText().trim(); }
}
