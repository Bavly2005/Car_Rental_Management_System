package carrentalsystem.factory;

import carrentalsystem.model.Car;
import carrentalsystem.model.CarType;
import carrentalsystem.model.SUV;
import carrentalsystem.model.Sedan;

/**
 * DESIGN PATTERN 2: FACTORY (mandatory)
 *
 * CarFactory is the only place in the program that decides which concrete
 * class (Sedan or SUV) must be created. Other classes (for example
 * CarService) just ask the factory for a car and give it a CarType.
 * They never write "new Sedan(...)" or "new SUV(...)" themselves.
 *
 * Benefit: if a new car type (for example Van) is added later, only this
 * class and the CarType enum have to change.
 */
public class CarFactory {

    /**
     * Creates a Sedan or an SUV depending on the CarType.
     *
     * @param type           which kind of car to create
     * @param id             unique id of the new car
     * @param brand          brand, e.g. "Toyota"
     * @param model          model, e.g. "Camry"
     * @param dailyPrice     price per day
     * @param trunkCapacity  trunk size in liters (only used for a SEDAN)
     * @param fourWheelDrive 4WD flag (only used for an SUV)
     * @return the new car, returned as the parent type Car
     * @throws IllegalArgumentException if the type is null
     */
    public Car createCar(CarType type, int id, String brand, String model,
                         double dailyPrice, double trunkCapacity, boolean fourWheelDrive) {

        if (type == null) {
            throw new IllegalArgumentException("Car type must not be null.");
        }

        switch (type) {
            case SEDAN:
                return new Sedan(id, brand, model, dailyPrice, trunkCapacity);
            case SUV:
                return new SUV(id, brand, model, dailyPrice, fourWheelDrive);
            default:
                // Only reached if a new CarType is added but the factory is not updated.
                throw new IllegalArgumentException("Unknown car type: " + type);
        }
    }
}
