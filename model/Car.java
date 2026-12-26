package carrentalsystem.model;

import java.util.Locale;

/**
 * Car is the abstract parent class of every car in the system.
 *
 * It holds the data that all cars share (id, brand, model, daily price and
 * availability). The child classes Sedan and SUV add their own extra data.
 * Because the class is abstract, you cannot write "new Car(...)": you must
 * create a Sedan or an SUV (this is done by the CarFactory).
 */
public abstract class Car {

    private int id;                 // unique number of the car
    private String brand;           // for example "Toyota"
    private String model;           // for example "Camry"
    private double dailyPrice;      // rental price for one day
    private boolean isAvailable;    // true = can be rented, false = currently rented

    /**
     * Constructor used by the child classes (Sedan and SUV).
     * A new car is always available.
     */
    protected Car(int id, String brand, String model, double dailyPrice) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.dailyPrice = dailyPrice;
        this.isAvailable = true;
    }

    // ------------------------------------------------------------------
    // Abstract methods: every child class MUST implement them.
    // ------------------------------------------------------------------

    /** Returns the type of this car (SEDAN or SUV). */
    public abstract CarType getCarType();

    /** Returns a short text with the type-specific data (used in the GUI table). */
    public abstract String getExtraInfo();

    // ------------------------------------------------------------------
    // Getters and setters
    // ------------------------------------------------------------------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public double getDailyPrice() {
        return dailyPrice;
    }

    public void setDailyPrice(double dailyPrice) {
        this.dailyPrice = dailyPrice;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        this.isAvailable = available;
    }

    /**
     * Text shown for a car in drop-down lists, for example:
     * "#1 Toyota Camry (SEDAN) - $50.00/day"
     */
    @Override
    public String toString() {
        return String.format(Locale.US, "#%d %s %s (%s) - $%.2f/day",
                id, brand, model, getCarType(), dailyPrice);
    }
}
