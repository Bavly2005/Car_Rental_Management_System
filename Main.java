package carrentalsystem;

import carrentalsystem.adapter.OldPaymentSystem;
import carrentalsystem.adapter.PaymentAdapter;
import carrentalsystem.factory.CarFactory;
import carrentalsystem.gui.MainFrame;
import carrentalsystem.model.CarType;
import carrentalsystem.prototype.RentalTemplate;
import carrentalsystem.service.CarService;
import carrentalsystem.service.CustomerService;
import carrentalsystem.service.PaymentService;
import carrentalsystem.service.RentalService;
import carrentalsystem.singleton.InMemoryDataStore;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main is the entry point of the application.
 *
 * It only WIRES the application together (creates the objects and connects
 * them) and starts the window. All business logic is in the service classes.
 */
public class Main {

    public static void main(String[] args) {

        // 1. Get the one shared (Singleton) data store.
        InMemoryDataStore dataStore = InMemoryDataStore.getInstance();

        // 2. Create the car factory.
        CarFactory carFactory = new CarFactory();

        // 3. Create the services. All of them use the same data store.
        CarService carService = new CarService(dataStore, carFactory);
        CustomerService customerService = new CustomerService(dataStore);
        RentalService rentalService = new RentalService(dataStore);

        // 4. Create the old payment system and the adapter that wraps it.
        OldPaymentSystem oldPaymentSystem = new OldPaymentSystem();
        PaymentAdapter paymentAdapter = new PaymentAdapter(oldPaymentSystem);

        // 5. Inject the adapter into the payment service
        //    (the service only sees the PaymentProcessor interface).
        PaymentService paymentService = new PaymentService(paymentAdapter);

        // 6. Add a few sample cars so the program is not empty at the start.
        addSampleCars(carService);

        // 7. Add the default rental packages (the originals, which are never modified).
        rentalService.addTemplate(new RentalTemplate("Daily Package", 1, false, false));
        rentalService.addTemplate(new RentalTemplate("Weekly Package", 7, true, false));

        // 8 + 9. Create and show the window on the Swing thread (Event Dispatch Thread).
        SwingUtilities.invokeLater(() -> {
            try {
                // Use the look and feel of the operating system (nicer than the default).
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                // If it is not available, Swing simply keeps its default look.
            }
            MainFrame mainFrame = new MainFrame(carService, customerService,
                    rentalService, paymentService);
            mainFrame.setVisible(true);
        });
    }

    /** Adds sample data through the service (so the normal validation and the factory are used). */
    private static void addSampleCars(CarService carService) {
        // type, brand, model, daily price, trunk capacity (Sedan), four-wheel drive (SUV)
        carService.addCar(CarType.SEDAN, "Toyota", "Camry", 50.00, 425, false);
        carService.addCar(CarType.SEDAN, "Honda", "Accord", 55.00, 450, false);
        carService.addCar(CarType.SEDAN, "Hyundai", "Elantra", 45.00, 400, false);
        carService.addCar(CarType.SUV, "Toyota", "RAV4", 75.00, 0, true);
        carService.addCar(CarType.SUV, "Nissan", "X-Trail", 70.00, 0, false);
        carService.addCar(CarType.SUV, "Ford", "Explorer", 90.00, 0, true);
    }
}
