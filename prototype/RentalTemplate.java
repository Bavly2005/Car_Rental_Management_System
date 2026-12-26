package carrentalsystem.prototype;

/**
 * DESIGN PATTERN 5: PROTOTYPE - the "Concrete Prototype".
 *
 * A RentalTemplate is a ready-made rental package (for example "Weekly
 * Package"). The original templates are stored once in the data store and
 * are NEVER changed. When a customer selects a package, the application
 * calls copy() and works with the copy, so the customer can change the
 * days or the extras without damaging the original package.
 */
public class RentalTemplate implements RentalPrototype {

    private String name;                 // package name, e.g. "Weekly Package"
    private int defaultDays;             // suggested number of days
    private boolean includesInsurance;   // does the package include insurance?
    private boolean includesGPS;         // does the package include GPS?

    public RentalTemplate(String name, int defaultDays,
                          boolean includesInsurance, boolean includesGPS) {
        this.name = name;
        this.defaultDays = defaultDays;
        this.includesInsurance = includesInsurance;
        this.includesGPS = includesGPS;
    }

    /**
     * Returns a NEW RentalTemplate with exactly the same values.
     * All fields are a String (immutable) or primitive values, so copying the
     * values is enough to make the copy completely independent.
     * The return type is RentalTemplate (more specific than RentalPrototype),
     * which Java allows and which saves the caller a type cast.
     */
    @Override
    public RentalTemplate copy() {
        return new RentalTemplate(name, defaultDays, includesInsurance, includesGPS);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getDefaultDays() {
        return defaultDays;
    }

    public void setDefaultDays(int defaultDays) {
        this.defaultDays = defaultDays;
    }

    public boolean isIncludesInsurance() {
        return includesInsurance;
    }

    public void setIncludesInsurance(boolean includesInsurance) {
        this.includesInsurance = includesInsurance;
    }

    public boolean isIncludesGPS() {
        return includesGPS;
    }

    public void setIncludesGPS(boolean includesGPS) {
        this.includesGPS = includesGPS;
    }

    /** Text shown in the package drop-down list, e.g. "Weekly Package (7 days)". */
    @Override
    public String toString() {
        return name + " (" + defaultDays + (defaultDays == 1 ? " day)" : " days)");
    }
}
