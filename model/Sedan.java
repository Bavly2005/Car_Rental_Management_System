package carrentalsystem.model;

import java.util.Locale;

/**
 * Sedan is a kind of Car (inheritance: Sedan extends Car).
 *
 * Extra attribute: the trunk capacity in liters.
 */
public class Sedan extends Car {

    private double trunkCapacity;   // trunk size in liters

    public Sedan(int id, String brand, String model, double dailyPrice, double trunkCapacity) {
        super(id, brand, model, dailyPrice);   // let Car store the common data
        this.trunkCapacity = trunkCapacity;
    }

    public double getTrunkCapacity() {
        return trunkCapacity;
    }

    public void setTrunkCapacity(double trunkCapacity) {
        this.trunkCapacity = trunkCapacity;
    }

    @Override
    public CarType getCarType() {
        return CarType.SEDAN;
    }

    @Override
    public String getExtraInfo() {
        return String.format(Locale.US, "Trunk: %.1f L", trunkCapacity);
    }
}
