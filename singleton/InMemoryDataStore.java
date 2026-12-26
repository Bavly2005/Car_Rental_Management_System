package carrentalsystem.singleton;

import carrentalsystem.model.Car;
import carrentalsystem.model.Customer;
import carrentalsystem.model.Rental;
import carrentalsystem.prototype.RentalTemplate;
import java.util.ArrayList;

/**
 * DESIGN PATTERN 1: SINGLETON (mandatory)
 *
 * InMemoryDataStore keeps ALL application data in ArrayLists while the
 * program is running. The Singleton pattern guarantees that only ONE object
 * of this class can ever exist, so every service sees exactly the same data.
 *
 * How the pattern works here:
 *   1. The constructor is private, so nobody can write "new InMemoryDataStore()".
 *   2. The only instance is stored in a private static variable.
 *   3. getInstance() creates the instance the first time and then always
 *      returns the same object.
 */
public class InMemoryDataStore {

    /** The one and only instance (null until getInstance() is called the first time). */
    private static InMemoryDataStore instance;

    // The "tables" of our in-memory database
    private final ArrayList<Car> cars;
    private final ArrayList<Customer> customers;
    private final ArrayList<Rental> rentals;
    private final ArrayList<RentalTemplate> templates;

    // Counters used to give every new object a unique id (1, 2, 3, ...)
    private int nextCarId;
    private int nextCustomerId;
    private int nextRentalId;

    /** Private constructor: prevents creating more than one data store. */
    private InMemoryDataStore() {
        cars = new ArrayList<>();
        customers = new ArrayList<>();
        rentals = new ArrayList<>();
        templates = new ArrayList<>();
        nextCarId = 1;
        nextCustomerId = 1;
        nextRentalId = 1;
    }

    /**
     * Returns the shared instance. The instance is created the first time this
     * method is called ("lazy initialization"). The method is synchronized so
     * that two threads can never create two instances by accident.
     */
    public static synchronized InMemoryDataStore getInstance() {
        if (instance == null) {
            instance = new InMemoryDataStore();
        }
        return instance;
    }

    // ------------------------------------------------------------------
    // Access to the stored data
    // ------------------------------------------------------------------

    public ArrayList<Car> getCars() {
        return cars;
    }

    public ArrayList<Customer> getCustomers() {
        return customers;
    }

    public ArrayList<Rental> getRentals() {
        return rentals;
    }

    public ArrayList<RentalTemplate> getTemplates() {
        return templates;
    }

    // ------------------------------------------------------------------
    // Id generators: every call returns a new unique number
    // ------------------------------------------------------------------

    public int generateCarId() {
        return nextCarId++;
    }

    public int generateCustomerId() {
        return nextCustomerId++;
    }

    public int generateRentalId() {
        return nextRentalId++;
    }
}
