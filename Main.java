import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank("Mini Bank");
        loadDemoData(bank);

        Scanner scanner = new Scanner(System.in);
        ATM atm = new ATM(bank, scanner);

        boolean running = true;
        while (running) {
            System.out.println("\n========== MINI BANKING SYSTEM ==========");
            System.out.println("1. ATM (login and use)");
            System.out.println("2. Open a new account");
            System.out.println("3. Show all accounts (Admin)");
            System.out.println("4. Multi-thread ATM simulation");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    atm.start();
                    break;
                case "2":
                    openNewAccount(bank, scanner);
                    break;
                case "3":
                    bank.showAllAccounts();
                    break;
                case "4":
                    runSimulation(bank);
                    break;
                case "0":
                    running = false;
                    System.out.println("Program closed. Thank you!");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        }
        scanner.close();
    }

    private static void loadDemoData(Bank bank) {
        Customer c1 = bank.createCustomer("Rahim", "01711000001");
        Customer c2 = bank.createCustomer("Karim", "01811000002");
        Customer c3 = bank.createCustomer("Sumi", "01911000003");

        bank.openAccount("SAVINGS", c1, 10000, 1234); // ACC1001
        bank.openAccount("CURRENT", c2, 20000, 4321); // ACC1002
        bank.openAccount("SAVINGS", c3, 5000, 1111);  // ACC1003
    }

    private static void openNewAccount(Bank bank, Scanner scanner) {
        try {
            System.out.print("Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Phone: ");
            String phone = scanner.nextLine().trim();
            System.out.print("Account type (SAVINGS / CURRENT): ");
            String type = scanner.nextLine().trim();
            System.out.print("Initial deposit: ");
            double amount = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("4 digit PIN: ");
            int pin = Integer.parseInt(scanner.nextLine().trim());

            Customer customer = bank.createCustomer(name, phone);
            Account acc = bank.openAccount(type, customer, amount, pin);
            System.out.println("Account created! Account Number: " + acc.getAccountNumber());
        } catch (NumberFormatException e) {
            System.out.println("Error: please enter numbers correctly.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void runSimulation(Bank bank) {
        try {
            Account shared = bank.findAccount("ACC1001");
            double before = shared.getBalance();
            System.out.println("\n--- Simulation started (4 users, same account, at the same time) ---");
            System.out.println("Starting balance: " + String.format("%.2f", before));

            Thread[] threads = new Thread[4];
            for (int i = 0; i < threads.length; i++) {
                threads[i] = new Thread(new UserSimulation(shared, "User-" + (i + 1), 3));
                threads[i].start();
            }
            for (Thread t : threads) {
                t.join();
            }

            System.out.println("\nFinal balance   : " + String.format("%.2f", shared.getBalance()));
            System.out.println("Expected balance: " + String.format("%.2f", before));
            System.out.println(Math.abs(before - shared.getBalance()) < 0.001
                    ? "Thread-safe: balance is correct!"
                    : "Problem: balance mismatch!");
        } catch (AccountNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
