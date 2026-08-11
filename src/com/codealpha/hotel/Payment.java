package com.codealpha.hotel;

import java.util.Random;

/**
 * Simulated payment gateway.
 *
 * No real money moves. The class validates the card details in a basic way,
 * generates a transaction ID, and occasionally fails - because a booking system
 * that assumes payments always succeed is not a realistic one.
 */
public class Payment {

    public enum Status { SUCCESS, FAILED, REFUNDED }

    private static final Random RANDOM = new Random();

    private final String transactionId;
    private final double amount;
    private final String method;
    private Status status;

    private Payment(String transactionId, double amount, String method, Status status) {
        this.transactionId = transactionId;
        this.amount = amount;
        this.method = method;
        this.status = status;
    }

    /**
     * Attempts a payment. A card number must be 16 digits; anything else is
     * declined immediately. Valid cards succeed about 90% of the time.
     */
    public static Payment process(double amount, String method, String cardNumber) {
        String txnId = "TXN" + (100000 + RANDOM.nextInt(900000));

        String digitsOnly = cardNumber == null ? "" : cardNumber.replaceAll("\\s+", "");
        boolean validCard = digitsOnly.matches("\\d{16}");

        boolean approved = validCard && RANDOM.nextInt(100) < 90;
        return new Payment(txnId, amount, method, approved ? Status.SUCCESS : Status.FAILED);
    }

    /** Used by the file loader to rebuild a payment that already happened. */
    public static Payment restore(String transactionId, double amount, String method, Status status) {
        return new Payment(transactionId, amount, method, status);
    }

    public void markRefunded() {
        this.status = Status.REFUNDED;
    }

    public boolean isSuccessful() {
        return status == Status.SUCCESS;
    }

    public String getTransactionId() { return transactionId; }
    public double getAmount()        { return amount; }
    public String getMethod()        { return method; }
    public Status getStatus()        { return status; }
}
