package carrentalsystem.gui;

import carrentalsystem.decorator.GPSDecorator;
import carrentalsystem.decorator.InsuranceDecorator;
import carrentalsystem.decorator.RentalCost;
import carrentalsystem.model.Car;
import carrentalsystem.model.Customer;
import carrentalsystem.model.Rental;
import carrentalsystem.prototype.RentalTemplate;
import carrentalsystem.service.CarService;
import carrentalsystem.service.CustomerService;
import carrentalsystem.service.PaymentService;
import carrentalsystem.service.RentalService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * RentalPanel is the "Rental Management" tab.
 *
 * Top part:    customer data, car, package, days, extras, total price and the
 *              "Confirm Rental" button.
 * Bottom part: table of active rentals and the "Return Car" button.
 *
 * Order of steps when "Confirm Rental" is pressed:
 *   1. validate the input (nothing is changed yet),
 *   2. process the payment,
 *   3. only if the payment succeeded: add the customer (if new) and create the rental.
 * So a failed payment leaves no customer, no rental, and the car stays available.
 */
public class RentalPanel extends JPanel {

    private static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final Font TOTAL_FONT = new Font("SansSerif", Font.BOLD, 22);

    private CarService carService;
    private CustomerService customerService;
    private RentalService rentalService;
    private PaymentService paymentService;

    // Customer fields
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField licenseField;

    // Rental fields
    private JComboBox<Car> carCombo;
    private JComboBox<RentalTemplate> templateCombo;
    private JTextField daysField;
    private JCheckBox insuranceBox;
    private JCheckBox gpsBox;

    // Price display
    private JLabel totalLabel;
    private JTextArea breakdownArea;

    // Buttons
    private JButton confirmButton;
    private JButton clearButton;
    private JButton returnButton;

    // Active rentals table
    private JTable rentalTable;
    private DefaultTableModel tableModel;

    public RentalPanel(CarService carService, CustomerService customerService,
                       RentalService rentalService, PaymentService paymentService) {
        this.carService = carService;
        this.customerService = customerService;
        this.rentalService = rentalService;
        this.paymentService = paymentService;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        createComponents();
        add(createTopArea(), BorderLayout.NORTH);
        add(createActiveRentalsArea(), BorderLayout.CENTER);

        loadTemplates();          // fill the package drop-down list
        refreshCarCombo();        // fill the car drop-down list
        refreshActiveRentals();   // fill the table
        addListeners();           // connect buttons and fields to their actions
        applyTemplate();          // show the default values of the first package
    }

    // ------------------------------------------------------------------
    // Building the screen
    // ------------------------------------------------------------------

    /** Creates all components (no layout yet). */
    private void createComponents() {
        nameField = new JTextField(18);
        nameField.setName("customerNameField");
        phoneField = new JTextField(18);
        phoneField.setName("customerPhoneField");
        licenseField = new JTextField(18);
        licenseField.setName("customerLicenseField");

        carCombo = new JComboBox<>();
        carCombo.setName("carCombo");
        templateCombo = new JComboBox<>();
        templateCombo.setName("templateCombo");
        daysField = new JTextField(8);
        daysField.setName("daysField");

        insuranceBox = new JCheckBox(String.format(Locale.US,
                "Add insurance (+$%.2f)", InsuranceDecorator.DEFAULT_FEE));
        insuranceBox.setName("insuranceBox");
        gpsBox = new JCheckBox(String.format(Locale.US,
                "Add GPS (+$%.2f)", GPSDecorator.DEFAULT_FEE));
        gpsBox.setName("gpsBox");

        totalLabel = new JLabel("Total: --");
        totalLabel.setName("totalLabel");
        totalLabel.setFont(TOTAL_FONT);

        // A read-only text area that looks like a label and wraps long text
        breakdownArea = new JTextArea(3, 40);
        breakdownArea.setName("breakdownArea");
        breakdownArea.setEditable(false);
        breakdownArea.setLineWrap(true);
        breakdownArea.setWrapStyleWord(true);
        breakdownArea.setOpaque(false);

        confirmButton = new JButton("Confirm Rental");
        confirmButton.setName("confirmRentalButton");
        clearButton = new JButton("Clear Form");
        clearButton.setName("clearRentalFormButton");
        returnButton = new JButton("Return Selected Car");
        returnButton.setName("returnCarButton");

        // Use the same readable font everywhere
        JComponent[] components = {nameField, phoneField, licenseField, carCombo, templateCombo,
            daysField, insuranceBox, gpsBox, breakdownArea, confirmButton, clearButton, returnButton};
        for (JComponent component : components) {
            component.setFont(LABEL_FONT);
        }
        confirmButton.setFont(BOLD_FONT);
    }

    /** Creates the upper part: customer box, rental box and the price/buttons box. */
    private JPanel createTopArea() {
        // Left box: customer information
        JPanel customerPanel = new JPanel(new GridBagLayout());
        customerPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Customer Information"));
        addFormRow(customerPanel, 0, "Full name:", nameField);
        addFormRow(customerPanel, 1, "Phone:", phoneField);
        addFormRow(customerPanel, 2, "License number:", licenseField);

        // A short hint. Its "weighty" value pushes the form rows to the top of the box.
        JLabel customerHint = new JLabel("New customers are added automatically (matched by license number).");
        customerHint.setFont(new Font("SansSerif", Font.ITALIC, 12));
        GridBagConstraints hintConstraints = new GridBagConstraints();
        hintConstraints.gridx = 0;
        hintConstraints.gridy = 3;
        hintConstraints.gridwidth = 2;
        hintConstraints.weighty = 1.0;
        hintConstraints.anchor = GridBagConstraints.NORTHWEST;
        hintConstraints.insets = new Insets(8, 8, 4, 8);
        customerPanel.add(customerHint, hintConstraints);

        // Right box: rental details
        JPanel rentalPanel = new JPanel(new GridBagLayout());
        rentalPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Rental Details"));
        addFormRow(rentalPanel, 0, "Available car:", carCombo);
        addFormRow(rentalPanel, 1, "Rental package:", templateCombo);
        addFormRow(rentalPanel, 2, "Rental days:", daysField);
        addFormRow(rentalPanel, 3, "Extras:", insuranceBox);
        addFormRow(rentalPanel, 4, "", gpsBox);

        JPanel formArea = new JPanel(new GridLayout(1, 2, 10, 0));
        formArea.add(customerPanel);
        formArea.add(rentalPanel);

        // Bottom box: price and buttons
        JPanel pricePanel = new JPanel(new BorderLayout(10, 5));
        pricePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Cost Summary"));
        JPanel priceText = new JPanel(new BorderLayout());
        priceText.add(totalLabel, BorderLayout.NORTH);
        priceText.add(breakdownArea, BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.add(clearButton);
        buttonPanel.add(confirmButton);
        pricePanel.add(priceText, BorderLayout.CENTER);
        pricePanel.add(buttonPanel, BorderLayout.EAST);

        JPanel topArea = new JPanel(new BorderLayout(0, 10));
        topArea.add(formArea, BorderLayout.CENTER);
        topArea.add(pricePanel, BorderLayout.SOUTH);
        return topArea;
    }

    /** Creates the active rentals table with the "Return" button. */
    private JPanel createActiveRentalsArea() {
        JPanel area = new JPanel(new BorderLayout(5, 5));
        area.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Active Rentals"));

        String[] columns = {"Rental ID", "Customer", "License No.", "Car", "Package",
            "Days", "Extras", "Total Price"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // the user cannot edit table cells
            }
        };
        rentalTable = new JTable(tableModel);
        rentalTable.setName("activeRentalsTable");
        rentalTable.setFont(LABEL_FONT);
        rentalTable.setRowHeight(26);
        rentalTable.getTableHeader().setFont(BOLD_FONT);

        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        bottomButtons.add(returnButton);

        area.add(new JScrollPane(rentalTable), BorderLayout.CENTER);
        area.add(bottomButtons, BorderLayout.SOUTH);
        return area;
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
        // Text fields and drop-down lists fill the width; check boxes keep their size.
        gbc.fill = (field instanceof JCheckBox) ? GridBagConstraints.NONE
                : GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    /** Connects the buttons and input fields to their actions. */
    private void addListeners() {
        confirmButton.addActionListener(e -> confirmRental());
        clearButton.addActionListener(e -> clearForm());
        returnButton.addActionListener(e -> returnSelectedCar());

        // Selecting a package fills the days and extras from a COPY of the package.
        templateCombo.addActionListener(e -> applyTemplate());

        // Every change that can change the price recalculates the total.
        carCombo.addActionListener(e -> updateTotal());
        insuranceBox.addActionListener(e -> updateTotal());
        gpsBox.addActionListener(e -> updateTotal());
        daysField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateTotal();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateTotal();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateTotal();
            }
        });
    }

    // ------------------------------------------------------------------
    // Filling the drop-down lists and the table
    // ------------------------------------------------------------------

    /** Puts the original rental packages into the drop-down list. */
    private void loadTemplates() {
        templateCombo.removeAllItems();
        for (RentalTemplate template : rentalService.getTemplates()) {
            templateCombo.addItem(template);
        }
    }

    /** Reloads the list of AVAILABLE cars and keeps the old selection if the car is still available. */
    private void refreshCarCombo() {
        Car previouslySelected = (Car) carCombo.getSelectedItem();

        carCombo.removeAllItems();
        for (Car car : carService.getAvailableCars()) {
            carCombo.addItem(car);
        }

        if (previouslySelected != null && previouslySelected.isAvailable()) {
            carCombo.setSelectedItem(previouslySelected);
        }
    }

    /** Reloads the table of active rentals. */
    private void refreshActiveRentals() {
        tableModel.setRowCount(0);
        for (Rental rental : rentalService.getActiveRentals()) {
            RentalTemplate template = rental.getSelectedTemplate();
            Car car = rental.getCar();
            tableModel.addRow(new Object[]{
                rental.getId(),
                rental.getCustomer().getName(),
                rental.getCustomer().getLicenseNumber(),
                car.getBrand() + " " + car.getModel(),
                template.getName(),
                rental.getRentalDays(),
                describeExtras(template),
                String.format(Locale.US, "$%.2f", rental.getTotalPrice())
            });
        }
    }

    /** Refreshes everything on this tab. Called when the tab is opened. */
    public void refreshAll() {
        refreshCarCombo();
        refreshActiveRentals();
        updateTotal();
    }

    /** Text such as "Insurance, GPS" or "None" for the table. */
    private String describeExtras(RentalTemplate template) {
        ArrayList<String> extras = new ArrayList<>();
        if (template.isIncludesInsurance()) {
            extras.add("Insurance");
        }
        if (template.isIncludesGPS()) {
            extras.add("GPS");
        }
        return extras.isEmpty() ? "None" : String.join(", ", extras);
    }

    // ------------------------------------------------------------------
    // Package selection (PROTOTYPE pattern) and price display (DECORATOR pattern)
    // ------------------------------------------------------------------

    /**
     * Fills the days field and the extras check boxes from the selected package.
     * We use a COPY of the package, so the original package is never touched.
     */
    private void applyTemplate() {
        RentalTemplate selected = (RentalTemplate) templateCombo.getSelectedItem();
        if (selected == null) {
            return;
        }
        RentalTemplate copy = selected.copy();   // PROTOTYPE: work with a copy
        daysField.setText(String.valueOf(copy.getDefaultDays()));
        insuranceBox.setSelected(copy.isIncludesInsurance());
        gpsBox.setSelected(copy.isIncludesGPS());
        updateTotal();
    }

    /** Recalculates the total price and shows it with its explanation. */
    private void updateTotal() {
        Car car = (Car) carCombo.getSelectedItem();
        if (car == null) {
            showNoTotal("Select an available car to see the price.");
            return;
        }

        int days;
        try {
            days = Integer.parseInt(daysField.getText().trim());
        } catch (NumberFormatException ex) {
            showNoTotal("Enter the number of rental days (a whole number).");
            return;
        }
        if (days < RentalService.MIN_RENTAL_DAYS || days > RentalService.MAX_RENTAL_DAYS) {
            showNoTotal("Rental days must be between " + RentalService.MIN_RENTAL_DAYS
                    + " and " + RentalService.MAX_RENTAL_DAYS + ".");
            return;
        }

        boolean withInsurance = insuranceBox.isSelected();
        boolean withGps = gpsBox.isSelected();

        // The service builds the decorated cost object; the description explains the price.
        RentalCost cost = rentalService.buildRentalCost(car, days, withInsurance, withGps);
        double total = rentalService.calculateTotalCost(car, days, withInsurance, withGps);

        totalLabel.setText(String.format(Locale.US, "Total: $%.2f", total));
        breakdownArea.setText(cost.getDescription());
    }

    private void showNoTotal(String hint) {
        totalLabel.setText("Total: --");
        breakdownArea.setText(hint);
    }

    // ------------------------------------------------------------------
    // Button actions
    // ------------------------------------------------------------------

    /** Validates the input, processes the payment and creates the rental. */
    private void confirmRental() {
        Car car = (Car) carCombo.getSelectedItem();
        RentalTemplate selectedTemplate = (RentalTemplate) templateCombo.getSelectedItem();

        if (car == null) {
            showError("Please select an available car.\n"
                    + "(If the list is empty, add cars on the Cars Management tab or return a rented car.)");
            return;
        }
        if (selectedTemplate == null) {
            showError("Please select a rental package.");
            return;
        }

        int days;
        try {
            days = Integer.parseInt(daysField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Rental days must be a whole number, for example 3.");
            return;
        }

        boolean withInsurance = insuranceBox.isSelected();
        boolean withGps = gpsBox.isSelected();
        String name = nameField.getText();
        String phone = phoneField.getText();
        String license = licenseField.getText();

        // ---- Step 1: validate everything BEFORE taking any money ----
        try {
            customerService.validateCustomerData(name, phone, license);
            rentalService.validateRental(car, days);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
            return;
        }

        // ---- Step 2: payment (goes through PaymentService -> PaymentAdapter -> OldPaymentSystem) ----
        double total = rentalService.calculateTotalCost(car, days, withInsurance, withGps);
        boolean paymentApproved = paymentService.processPayment(total);
        if (!paymentApproved) {
            // Nothing was saved: no rental, no new customer, and the car is still available.
            JOptionPane.showMessageDialog(this,
                    String.format(Locale.US, "Payment of $%.2f failed.%n"
                            + "The payment system declined the transaction "
                            + "(it rejects amounts above $5,000.00).%n"
                            + "The rental was NOT created and the car is still available.", total),
                    "Payment Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ---- Step 3: the payment worked, so now create the customer and the rental ----
        try {
            Customer customer = customerService.findOrCreateCustomer(name, phone, license);

            // PROTOTYPE: copy the selected package, then adjust the copy to the customer's choices.
            RentalTemplate rentalTemplate = selectedTemplate.copy();
            rentalTemplate.setDefaultDays(days);
            rentalTemplate.setIncludesInsurance(withInsurance);
            rentalTemplate.setIncludesGPS(withGps);

            Rental rental = rentalService.createRental(customer, car, days, rentalTemplate);

            JOptionPane.showMessageDialog(this,
                    String.format(Locale.US, "Rental #%d confirmed. Payment approved.%n%n"
                            + "Customer: %s%nCar: %s %s%nPackage: %s%nDays: %d%nExtras: %s%nTotal paid: $%.2f",
                            rental.getId(), customer.getName(), car.getBrand(), car.getModel(),
                            rentalTemplate.getName(), days, describeExtras(rentalTemplate),
                            rental.getTotalPrice()),
                    "Rental Confirmed", JOptionPane.INFORMATION_MESSAGE);

            refreshAll();
            clearForm();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError("The rental could not be completed: " + ex.getMessage());
        }
    }

    /** Returns the car of the rental that is selected in the table. */
    private void returnSelectedCar() {
        int selectedRow = rentalTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Please select a rental in the Active Rentals table first.");
            return;
        }

        int rentalId = (Integer) tableModel.getValueAt(selectedRow, 0);
        try {
            Rental rental = rentalService.returnCar(rentalId);
            refreshAll();   // the car is back in the "available cars" list
            JOptionPane.showMessageDialog(this,
                    "Rental #" + rental.getId() + " is finished.\n"
                    + rental.getCar().getBrand() + " " + rental.getCar().getModel()
                    + " has been returned and is available again.",
                    "Car Returned", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
            refreshAll();
        }
    }

    /** Empties the customer fields and resets days/extras to the selected package. */
    private void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        licenseField.setText("");
        applyTemplate();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
