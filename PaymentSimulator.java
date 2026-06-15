package hotel;

import java.util.Random;

public class PaymentSimulator {
    private final Random random = new Random();

    public String processPayment(String guestName, double amount) {
        boolean success = random.nextBoolean();
        String status = success ? "Paid" : "Payment failed";
        System.out.println("[Payment] " + guestName + " attempted payment of $" + String.format("%.2f", amount) + " -> " + status);
        return status;
    }
}
