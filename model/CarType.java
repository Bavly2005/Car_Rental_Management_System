package carrentalsystem.model;

/**
 * CarType is an enum (a fixed list of constants).
 *
 * It tells the CarFactory which kind of car object it must create.
 * Using an enum instead of Strings such as "sedan" avoids spelling mistakes,
 * because the compiler checks the allowed values for us.
 */
public enum CarType {
    SEDAN,
    SUV
}
