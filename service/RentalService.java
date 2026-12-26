package carrentalsystem.service;

import carrentalsystem.decorator.BaseRentalCost;
import carrentalsystem.decorator.GPSDecorator;
import carrentalsystem.decorator.InsuranceDecorator;
import carrentalsystem.decorator.RentalCost;
import carrentalsystem.model.Car;
import carrentalsystem.model.Customer;
import carrentalsystem.model.Rental;
import carrentalsystem.prototype.RentalTemplate;
import carrentalsystem.singleton.InMemoryDataStore;
import java.util.ArrayList;

/**
 * RentalService contains the business logic for rentals:
 *  - calculating the price (using the Decorator pattern),
 *  - validating a rental,
 *  - creating a rental (the car becomes unavailable),
 *  - returning a car (the car becomes available again),
 *  - listing rentals and rental packages.
 */
public class RentalService {

    /** Shortest allowed rental. */
    public static final int MIN_RENTAL_DAYS = 1;

    /** Longest allowed rental. */
    public static final int MAX_RENTAL_DAYS = 365;

    private InMemoryDataStore dataStore;   // the shared Singleton data store

    public RentalService(InMemoryDataStore dataStore) {
        this.dataStore = dataStore;
    }

    // ------------------------------------------------------------------
    // Price calculation (DECORATOR pattern)
    // ------------------------------------------------------------------

    /**
     * Builds the cost object for a rental.
     * It starts with the BaseRentalCost and then WRAPS it with an
     * InsuranceDecorator and/or a GPSDecorator when the extras are wanted.
     */
    public RentalCost buildRentalCost(Car car, int rentalDays,
                                      boolean withInsurance, boolean withGps) {
        RentalCost cost = new BaseRentalCost(car, rentalDays);

        if (withInsurance) {
            cost = new InsuranceDecorator(cost, InsuranceDecorator.DEFAULT_FEE);
        }
        if (withGps) {
            cost = new GPSDecorator(cost, GPSDecorator.DEFAULT_FEE);
        }
        return cost;
    }

    /** Returns the final price rounded to two decimals. */
    public double calculateTotalCost(Car car, int rentalDays,
                                     boolean withInsurance, boolean withGps) {
        RentalCost cost = buildRentalCost(car, rentalDays, withInsurance, withGps);
        return Math.round(cost.calculateTotal() * 100.0) / 100.0;
    }

    // ------------------------------------------------------------------
    // Rentals
    // ------------------------------------------------------------------

    /**
     * Checks that a rental is allowed, without changing anything.
     *
     * @throws IllegalArgumentException if the car is null or the days are out of range
     * @throws IllegalStateException    if the car is already rented
     */
    public void validateRental(Car car, int rentalDays) {
        if (car == null) {
            throw new IllegalArgumentException("Please select a car.");
        }
        if (rentalDays < MIN_RENTAL_DAYS || rentalDays > MAX_RENTAL_DAYS) {
            throw new IllegalArgumentException("Rental days must be between "
                    + MIN_RENTAL_DAYS + " and " + MAX_RENTAL_DAYS + ".");
        }
        if (!car.isAvailable()) {
            throw new IllegalStateException("This car is not available. It is already rented.");
        }
    }

    /**
     * Creates a rental, saves it, and marks the car as unavailable.
     * The price is calculated here from the days and from the extras that are
     * stored in the template copy.
     *
     * @param selectedTemplate a COPY of the chosen package (days/extras already adjusted)
     * @return the new rental
     */
    public Rental createRental(Customer customer, Car car, int rentalDays,
                               RentalTemplate selectedTemplate) {
        validateRental(car, rentalDays);
        if (customer == null) {
            throw new IllegalArgumentException("Customer is required.");
        }
        if (selectedTemplate == null) {
            throw new IllegalArgumentException("Please select a rental package.");
        }

        double totalPrice = calculateTotalCost(car, rentalDays,
                selectedTemplate.isIncludesInsurance(), selectedTemplate.isIncludesGPS());

        Rental rental = new Rental(dataStore.generateRentalId(), customer, car,
                rentalDays, totalPrice, selectedTemplate);

        dataStore.getRentals().add(rental);   // keep the record
        car.setAvailable(false);              // the car is now rented
        return rental;
    }

    /**
     * Returns a rented car: the rental becomes inactive and the car is
     * available again.
     *
     * @throws IllegalArgumentException if no rental has this id
     * @throws IllegalStateException    if the car was already returned
     */
    public Rental returnCar(int rentalId) {
        for (Rental rental : dataStore.getRentals()) {
            if (rental.getId() == rentalId) {
                if (!rental.isActive()) {
                    throw new IllegalStateException("This car has already been returned.");
                }
                rental.setActive(false);
                rental.getCar().setAvailable(true);
                return rental;
            }
        }
        throw new IllegalArgumentException("Rental #" + rentalId + " was not found.");
    }

    /** Returns all rentals (active and finished). */
    public ArrayList<Rental> getAllRentals() {
        return new ArrayList<>(dataStore.getRentals());
    }

    /** Returns only the rentals whose car has not been returned yet. */
    public ArrayList<Rental> getActiveRentals() {
        ArrayList<Rental> activeRentals = new ArrayList<>();
        for (Rental rental : dataStore.getRentals()) {
            if (rental.isActive()) {
                activeRentals.add(rental);
            }
        }
        return activeRentals;
    }

    // ------------------------------------------------------------------
    // Rental packages (templates)
    // ------------------------------------------------------------------

    /** Adds an ORIGINAL rental package (template) to the data store. */
    public void addTemplate(RentalTemplate template) {
        if (template == null) {
            throw new IllegalArgumentException("Template must not be null.");
        }
        dataStore.getTemplates().add(template);
    }

    /** Returns the list of original packages. They must be COPIED before they are changed. */
    public ArrayList<RentalTemplate> getTemplates() {
        return new ArrayList<>(dataStore.getTemplates());
    }
}
