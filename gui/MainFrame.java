package carrentalsystem.gui;

import carrentalsystem.service.CarService;
import carrentalsystem.service.CustomerService;
import carrentalsystem.service.PaymentService;
import carrentalsystem.service.RentalService;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

/**
 * MainFrame is the main window. It contains two tabs:
 *   1. Cars Management   (CarPanel)
 *   2. Rental Management (RentalPanel)
 *
 * The services are passed in from Main ("dependency injection") and handed
 * on to the panels, so the whole application shares the same services.
 */
public class MainFrame extends JFrame {

    private CarService carService;
    private CustomerService customerService;
    private RentalService rentalService;
    private PaymentService paymentService;

    private CarPanel carPanel;
    private RentalPanel rentalPanel;
    private JTabbedPane tabbedPane;

    public MainFrame(CarService carService, CustomerService customerService,
                     RentalService rentalService, PaymentService paymentService) {
        super("Car Rental Management System");

        this.carService = carService;
        this.customerService = customerService;
        this.rentalService = rentalService;
        this.paymentService = paymentService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // closing the window ends the program
        setMinimumSize(new Dimension(900, 650));
        setSize(1050, 760);

        carPanel = new CarPanel(carService);
        rentalPanel = new RentalPanel(carService, customerService, rentalService, paymentService);

        tabbedPane = new JTabbedPane();
        tabbedPane.setName("mainTabs");
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 15));
        tabbedPane.addTab("Cars Management", carPanel);
        tabbedPane.addTab("Rental Management", rentalPanel);

        // Whenever the user switches the tab, reload that tab's data.
        // This keeps both tabs in sync: for example a car that was just rented
        // shows as "Rented" in the cars table, and a newly added car appears in
        // the rental screen's drop-down list.
        tabbedPane.addChangeListener(e -> {
            Component selected = tabbedPane.getSelectedComponent();
            if (selected == carPanel) {
                carPanel.refreshTable();
            } else if (selected == rentalPanel) {
                rentalPanel.refreshAll();
            }
        });

        add(tabbedPane);
        setLocationRelativeTo(null);   // show the window in the middle of the screen
    }
}
