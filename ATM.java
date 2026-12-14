import java.util.List;
import java.util.Scanner;

public class ATM {
    private static final double MAX_WITHDRAW_PER_TRANSACTION = 20000.0;
    private static final int MAX_PIN_ATTEMPTS = 3;

    private final Bank bank;
    private final Scanner scanner;

    public ATM(Bank bank, Scanner scanner) {
        this.bank = bank;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("\n===== Welcome to " + bank.getBankName() + " ATM =====");
        System.out.print("Account Number (e.g. ACC1001): ");
        String accNo = scanner.nextLine().trim();

        Account account;
        try {
            account = bank.findAccount(accNo);
        } catch (AccountNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        if (!authenticate(account)) {
            return;
        }

        System.out.println("\nLogin successful! Welcome, " + account.getOwner().getName());
        runMenu(account);
    }

    private boolean authenticate(Account account) {
        for (int attempt = 1; attempt <= MAX_PIN_ATTEMPTS; attempt++) {
            System.out.print("Enter PIN: ");
            int pin = readInt();
            if (account.verifyPin(pin)) {
                return true;
            }
            System.out.println("Wrong PIN! Attempts left: " + (MAX_PIN_ATTEMPTS - attempt));
        }
        System.out.println("Wrong PIN 3 times! Card blocked.");
        return false;
    }

    private void runMenu(Account account) {
        boolean running = true;
        while (running) {
            System.out.println("\n------ ATM MENU ------");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Mini Statement");
            System.out.println("6. Add Monthly Interest");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            int choice = readInt();

            try {
                switch (choice) {
                    case 1:
                        System.out.println(account);
                        break;
                    case 2:
                        System.out.print("Deposit amount: ");
                        account.deposit(readDouble());
                        System.out.println("Deposit successful! New balance: " + String.format("%.2f", account.getBalance()));
                        break;
                    case 3:
                        System.out.print("Withdraw amount: ");
                        double w = readDouble();
                        if (w > MAX_WITHDRAW_PER_TRANSACTION) {
                            System.out.println("ATM limit: maximum " + MAX_WITHDRAW_PER_TRANSACTION + " per transaction");
                            break;
                        }
                        account.withdraw(w);
                        System.out.println("Withdraw successful! New balance: " + String.format("%.2f", account.getBalance()));
                        break;
                    case 4:
                        System.out.print("Receiver Account Number: ");
                        String toNo = scanner.nextLine().trim();
                        System.out.print("Transfer amount: ");
                        double t = readDouble();
                        bank.transfer(account.getAccountNumber(), toNo, t);
                        System.out.println("Transfer successful! New balance: " + String.format("%.2f", account.getBalance()));
                        break;
                    case 5:
                        printStatement(account);
                        break;
                    case 6:
                        double before = account.getBalance();
                        account.addInterest();
                        System.out.println("Interest added: " + String.format("%.2f", account.getBalance() - before));
                        break;
                    case 0:
                        running = false;
                        System.out.println("Logged out. Thank you!");
                        break;
                    default:
                        System.out.println("Invalid choice! Try again.");
                }
            } catch (InvalidAmountException | InsufficientBalanceException | AccountNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printStatement(Account account) {
        System.out.println("\n--- Mini Statement (last 5) ---");
        List<Transaction> list = account.getMiniStatement(5);
        if (list.isEmpty()) {
            System.out.println("No transactions yet.");
        }
        for (Transaction t : list) {
            System.out.println(t);
        }
    }

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private double readDouble() {
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1; 
        }
    }
}
