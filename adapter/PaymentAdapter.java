package carrentalsystem.adapter;

/**
 * DESIGN PATTERN 3: ADAPTER - the "Adapter".
 *
 * PaymentAdapter implements the interface our application expects
 * (PaymentProcessor) and internally calls the old system
 * (OldPaymentSystem). It translates between the two:
 *
 *     processPayment(amount)  --->  makeTransaction(amount)
 *     true / false            <---  status code 0 / 1 / 2
 *
 * With this class the application can use the old payment system without
 * changing a single line of the old system.
 */
public class PaymentAdapter implements PaymentProcessor {

    /** The object being adapted. */
    private OldPaymentSystem oldPaymentSystem;

    public PaymentAdapter(OldPaymentSystem oldPaymentSystem) {
        this.oldPaymentSystem = oldPaymentSystem;
    }

    @Override
    public boolean processPayment(double amount) {
        // Call the old method and translate its status code into true/false.
        int statusCode = oldPaymentSystem.makeTransaction(amount);
        return statusCode == OldPaymentSystem.SUCCESS;
    }
}
