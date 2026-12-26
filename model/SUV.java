package carrentalsystem.model;

/**
 * SUV is a kind of Car (inheritance: SUV extends Car).
 *
 * Extra attribute: whether the car has four-wheel drive (4WD).
 */
public class SUV extends Car {

    private boolean fourWheelDrive;   // true = the SUV has 4WD

    public SUV(int id, String brand, String model, double dailyPrice, boolean fourWheelDrive) {
        super(id, brand, model, dailyPrice);   // let Car store the common data
        this.fourWheelDrive = fourWheelDrive;
    }

    public boolean isFourWheelDrive() {
        return fourWheelDrive;
    }

    public void setFourWheelDrive(boolean fourWheelDrive) {
        this.fourWheelDrive = fourWheelDrive;
    }

    @Override
    public CarType getCarType() {
        return CarType.SUV;
    }

    @Override
    public String getExtraInfo() {
        return "4WD: " + (fourWheelDrive ? "Yes" : "No");
    }
}
