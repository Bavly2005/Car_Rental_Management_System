package carrentalsystem.gui;

import carrentalsystem.model.Car;
import carrentalsystem.model.CarType;
import carrentalsystem.service.CarService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * CarPanel is the "Cars Management" tab.
 *
 * Top part:    a form to add a new Sedan or SUV.
 * Bottom part: a table that shows all cars and whether they are available.
 */
public class CarPanel extends JPanel {

    private static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 14);

    private CarService carService;

    // Form components
    private JComboBox<CarType> typeCombo;
    private JTextField brandField;
    private JTextField modelField;
    private JTextField priceField;
    private JTextField trunkField;        // only used for a Sedan
    private JCheckBox fourWheelBox;       // only used for an SUV
    private JButton addButton;
    private JButton clearButton;
    private JButton refreshButton;

    // Table components
    private JTable carTable;
    private DefaultTableModel tableModel;
    private JLabel countLabel;

    public CarPanel(CarService carService) {
        this.carService = carService;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(createFormPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        updateTypeFields();   // enable/disable the Sedan/SUV specific fields
        refreshTable();       // show the cars that already exist
    }

    // ------------------------------------------------------------------
    // Building the screen
    // ------------------------------------------------------------------

    /** Creates the "Add New Car" form. */
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Add New Car"));

        typeCombo = new JComboBox<>(CarType.values());
        typeCombo.setName("carTypeCombo");
        brandField = new JTextField(18);
        brandField.setName("brandField");
        modelField = new JTextField(18);
        modelField.setName("modelField");
        priceField = new JTextField(18);
        priceField.setName("priceField");
        trunkField = new JTextField(18);
        trunkField.setName("trunkField");
        fourWheelBox = new JCheckBox("Four-wheel drive (4WD)");
        fourWheelBox.setName("fourWheelBox");

        addButton = new JButton("Add Car");
        addButton.setName("addCarButton");
        clearButton = new JButton("Clear Form");
        clearButton.setName("clearCarFormButton");
        refreshButton = new JButton("Refresh List");
        refreshButton.setName("refreshCarsButton");

        // Make the components use the same readable font
        JComponent[] components = {typeCombo, brandField, modelField, priceField,
            trunkField, fourWheelBox, addButton, clearButton, refreshButton};
        for (JComponent component : components) {
            component.setFont(LABEL_FONT);
        }

        addFormRow(formPanel, 0, "Car type:", typeCombo);
        addFormRow(formPanel, 1, "Brand:", brandField);
        addFormRow(formPanel, 2, "Model:", modelField);
        addFormRow(formPanel, 3, "Daily price ($):", priceField);
        addFormRow(formPanel, 4, "Trunk capacity (liters, Sedan only):", trunkField);
        addFormRow(formPanel, 5, "SUV option:", fourWheelBox);

        // Buttons in the last row
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(buttonPanel, gbc);

        // ---- Button and combo box actions ----
        typeCombo.addActionListener((ActionEvent e) -> updateTypeFields());
        addButton.addActionListener((ActionEvent e) -> addCar());
        clearButton.addActionListener((ActionEvent e) -> clearForm());
        refreshButton.addActionListener((ActionEvent e) -> refreshTable());

        return formPanel;
    }

    /** Creates the panel with the cars table. */
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "All Cars"));

        String[] columns = {"ID", "Type", "Brand", "Model", "Daily Price", "Details", "Availability"};

        // The table model holds the data; cells are not editable by the user.
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        carTable = new JTable(tableModel);
        carTable.setName("carTable");
        carTable.setFont(LABEL_FONT);
        carTable.setRowHeight(26);
        carTable.getTableHeader().setFont(BOLD_FONT);

        // Show "Available" in green and "Rented" in red.
        carTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTER);
                if (!isSelected) {
                    cell.setForeground("Available".equals(value)
                            ? new Color(0, 128, 0) : new Color(180, 0, 0));
                }
                return cell;
            }
        });

        countLabel = new JLabel(" ");
        countLabel.setName("carCountLabel");
        countLabel.setFont(LABEL_FONT);

        tablePanel.add(new JScrollPane(carTable), BorderLayout.CENTER);
        tablePanel.add(countLabel, BorderLayout.SOUTH);
        return tablePanel;
    }

    /** Adds "label + component" as one row of a GridBagLayout form. */
    private void addFormRow(JPanel panel, int row, String labelText, JComponent field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        gbc.gridx = 0;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(field, gbc);
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    /** Enables only the fields that belong to the selected car type. */
    private void updateTypeFields() {
        boolean isSedan = typeCombo.getSelectedItem() == CarType.SEDAN;
        trunkField.setEnabled(isSedan);        // trunk capacity: Sedan only
        fourWheelBox.setEnabled(!isSedan);     // 4WD option: SUV only
        if (isSedan) {
            fourWheelBox.setSelected(false);
        } else {
            trunkField.setText("");
        }
    }

    /** Reads the form, asks the service to add the car, and refreshes the table. */
    private void addCar() {
        CarType type = (CarType) typeCombo.getSelectedItem();

        // Check the fields from top to bottom, so the user always sees the FIRST problem.
        if (brandField.getText().trim().isEmpty()) {
            showError("Brand cannot be empty.");
            return;
        }
        if (modelField.getText().trim().isEmpty()) {
            showError("Model cannot be empty.");
            return;
        }

        // Convert the text fields into numbers; show a message if the text is not a number.
        double dailyPrice;
        try {
            dailyPrice = Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Daily price must be a valid number, for example 55.50");
            return;
        }

        double trunkCapacity = 0;
        if (type == CarType.SEDAN) {
            try {
                trunkCapacity = Double.parseDouble(trunkField.getText().trim());
            } catch (NumberFormatException ex) {
                showError("Trunk capacity must be a valid number, for example 450");
                return;
            }
        }

        try {
            Car car = carService.addCar(type, brandField.getText(), modelField.getText(),
                    dailyPrice, trunkCapacity, fourWheelBox.isSelected());
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this,
                    String.format(Locale.US, "%s added successfully:%n%s %s ($%.2f per day)",
                            type, car.getBrand(), car.getModel(), car.getDailyPrice()),
                    "Car Added", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            // Validation errors from CarService (empty brand, duplicate car, ...)
            showError(ex.getMessage());
        }
    }

    /** Empties the form fields. */
    private void clearForm() {
        brandField.setText("");
        modelField.setText("");
        priceField.setText("");
        trunkField.setText("");
        fourWheelBox.setSelected(false);
        typeCombo.setSelectedItem(CarType.SEDAN);
        updateTypeFields();
    }

    /** Reloads all cars from the service into the table. (Also called when the tab is opened.) */
    public void refreshTable() {
        tableModel.setRowCount(0);   // remove all old rows

        ArrayList<Car> cars = carService.getAllCars();
        int availableCount = 0;
        for (Car car : cars) {
            if (car.isAvailable()) {
                availableCount++;
            }
            tableModel.addRow(new Object[]{
                car.getId(),
                car.getCarType(),
                car.getBrand(),
                car.getModel(),
                String.format(Locale.US, "$%.2f", car.getDailyPrice()),
                car.getExtraInfo(),
                car.isAvailable() ? "Available" : "Rented"
            });
        }
        countLabel.setText("Total cars: " + cars.size() + "   |   Available: " + availableCount
                + "   |   Rented: " + (cars.size() - availableCount));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
