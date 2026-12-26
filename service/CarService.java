package carrentalsystem.service;

import carrentalsystem.factory.CarFactory;
import carrentalsystem.model.Car;
import carrentalsystem.model.CarType;
import carrentalsystem.singleton.InMemoryDataStore;
import java.util.ArrayList;

/**
 * CarService contains the business logic for cars: adding a car (with
 * validation), listing cars and finding a car.
 *
 * It uses the Singleton data store to keep the cars and the Factory to
 * create the car objects.
 */
public class CarService {

    /** Highest daily price we accept (protects against typing mistakes). */
    public static final double MAX_DAILY_PRICE = 100000.00;

    private InMemoryDataStore dataStore;   // the shared Singleton data store
    private CarFactory carFactory;         // creates Sedan / SUV objects

    public CarService(InMemoryDataStore dataStore, CarFactory carFactory) {
        this.dataStore = dataStore;
        this.carFactory = carFactory;
    }

    /**
     * Validates the input, asks the factory to create the car and stores it.
     *
     * @param type           SEDAN or SUV
     * @param brand          brand text (must not be empty)
     * @param model          model text (must not be empty)
     * @param dailyPrice     price per day (must be greater than 0)
     * @param trunkCapacity  trunk liters (must be greater than 0 for a SEDAN, ignored for an SUV)
     * @param fourWheelDrive 4WD flag (used only for an SUV)
     * @return the car that was added
     * @throws IllegalArgumentException if any value is invalid or the car already exists
     */
    public Car addCar(CarType type, String brand, String model, double dailyPrice,
                      double trunkCapacity, boolean fourWheelDrive) {

        // ---------- 1. Validation ----------
        if (type == null) {
            throw new IllegalArgumentException("Please select a car type.");
        }
        String cleanBrand = (brand == null) ? "" : brand.trim();
        String cleanModel = (model == null) ? "" : model.trim();

        if (cleanBrand.isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be empty.");
        }
        if (cleanModel.isEmpty()) {
            throw new IllegalArgumentException("Model cannot be empty.");
        }
        if (Double.isNaN(dailyPrice) || Double.isInfinite(dailyPrice) || dailyPrice <= 0) {
            throw new IllegalArgumentException("Daily price must be greater than 0.");
        }
        if (dailyPrice > MAX_DAILY_PRICE) {
            throw new IllegalArgumentException("Daily price is too high (maximum is "
                    + (int) MAX_DAILY_PRICE + ").");
        }
        if (type == CarType.SEDAN
                && (Double.isNaN(trunkCapacity) || Double.isInfinite(trunkCapacity) || trunkCapacity <= 0)) {
            throw new IllegalArgumentException("Trunk capacity must be greater than 0.");
        }

        // Keep the price with two decimals (e.g. 49.999 becomes 50.0).
        double roundedPrice = Math.round(dailyPrice * 100.0) / 100.0;

        // ---------- 2. Duplicate check ----------
        // Cars have no plate number, so the same type + brand + model is treated as a duplicate.
        for (Car existing : dataStore.getCars()) {
            if (existing.getCarType() == type
                    && existing.getBrand().equalsIgnoreCase(cleanBrand)
                    && existing.getModel().equalsIgnoreCase(cleanModel)) {
                throw new IllegalArgumentException("This car already exists: "
                        + cleanBrand + " " + cleanModel + " (" + type + ").");
            }
        }

        // ---------- 3. Create the car through the FACTORY and store it ----------
        int newId = dataStore.generateCarId();
        Car car = carFactory.createCar(type, newId, cleanBrand, cleanModel,
                roundedPrice, trunkCapacity, fourWheelDrive);
        dataStore.getCars().add(car);
        return car;
    }

    /** Returns a list with all cars (rented and available). */
    public ArrayList<Car> getAllCars() {
        // A copy is returned so the GUI cannot change the stored list by accident.
        return new ArrayList<>(dataStore.getCars());
    }

    /** Returns only the cars that can be rented right now. */
    public ArrayList<Car> getAvailableCars() {
        ArrayList<Car> availableCars = new ArrayList<>();
        for (Car car : dataStore.getCars()) {
            if (car.isAvailable()) {
                availableCars.add(car);
            }
        }
        return availableCars;
    }

    /** Finds a car by its id. Returns null if there is no such car. */
    public Car findCarById(int id) {
        for (Car car : dataStore.getCars()) {
            if (car.getId() == id) {
                return car;
            }
        }
        return null;
    }
}
