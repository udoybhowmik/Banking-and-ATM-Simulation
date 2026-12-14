import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class Transaction {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String type;
    private final double amount;
    private final double balanceAfter;
    private final String time;

    public Transaction(String type, double amount, double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.time = LocalDateTime.now().format(FORMATTER);
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public String getTime() {
        return time;
    }

    @Override
    public String toString() {
        return String.format("%s | %-14s | %10.2f | Balance: %10.2f", time, type, amount, balanceAfter);
    }
}
