package carrentalsystem.service;

import carrentalsystem.adapter.PaymentProcessor;

/**
 * PaymentService handles payments for the application.
 *
 * It only knows the PaymentProcessor INTERFACE. Main injects a PaymentAdapter
 * (which hides the old payment system), but this class would work with any
 * other PaymentProcessor too.
 */
public class PaymentService {

    private PaymentProcessor paymentProcessor;

    public PaymentService(PaymentProcessor paymentProcessor) {
        this.paymentProcessor = paymentProcessor;
    }

    /**
     * Processes a payment.
     *
     * @return true if the payment was approved, false if it failed
     */
    public boolean processPayment(double amount) {
        if (Double.isNaN(amount) || amount <= 0) {
            return false;   // never charge an invalid amount
        }
        return paymentProcessor.processPayment(amount);
    }
}
