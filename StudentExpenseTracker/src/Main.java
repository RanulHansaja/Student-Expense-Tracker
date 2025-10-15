import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Main {
    private List<Expense> expenses;
    private String current_User;
    private Scanner scanner;

    public Main() {
        expenses = new ArrayList<>();
        scanner = new Scanner(System.in);
    }

    private boolean login() {
        System.out.println("\n=== STUDENT EXPENSE TRACKER LOGIN ===");

        for (int attempts = 0; attempts < 3; attempts++) {
            System.out.print("Enter username: ");
            String username = scanner.nextLine().trim();
            System.out.print("Enter password: ");
            String password = scanner.nextLine().trim();

            if (username.isEmpty() || password.isEmpty()) {
                System.out.println("ERROR: Username and password cannot be empty!");
                continue;
            }

            Map<String, String> users = load_User_Credentials();

            if (users.containsKey(username)) {
                if (users.get(username).equals(password)) {
                    current_User = username;
                    load_Expenses_From_File();
                    System.out.println("LOGIN SUCCESSFUL! Welcome back, " + current_User + "!");
                    return true;
                } else {
                    System.out.println("ERROR: Invalid password for user '" + username + "'!");
                    System.out.println("Attempts remaining: " + (2 - attempts));
                    if (attempts < 2) {
                        System.out.println("Please try again.\n");
                    }
                }
            } else {
                System.out.print("Do you want to register as a new user? (yes/no): ");
                String response = scanner.nextLine().trim().toLowerCase();

                if (response.equals("yes") || response.equals("y")) {
                    if (register_New_User(username, password)) {
                        current_User = username;
                        System.out.println("NEW USER REGISTERED! Welcome, " + current_User + "!");
                        return true;
                    } else {
                        System.out.println("Registration failed. Please try again.");
                    }
                } else {
                    System.out.println("Registration cancelled. Please try again with existing credentials.");
                    System.out.println("Attempts remaining: " + (2 - attempts));
                    if (attempts < 2) {
                        System.out.println("Please try again.\n");
                    }
                }
            }
        }

        System.out.println("ACCESS DENIED: Too many failed attempts!");
        return false;
    }

    private boolean register_New_User(String username, String password) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("users.txt", true))) {
            writer.println(username + "," + password);
            return true;
        } catch (IOException e) {
            System.out.println("ERROR: Could not save user credentials!");
            return false;
        }
    }


    private Map<String, String> load_User_Credentials() {
        Map<String, String> users = new HashMap<>();
        File file = new File("users.txt");

        if (!file.exists()) {
            return users;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader("users.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    users.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading user credentials.");
        }

        return users;
    }

    public void show_Menu() {
        if (!login()) {
            return;
        }

        while (true) {
            System.out.println("\n=== EXPENSE TRACKER MENU ===");
            System.out.println("1. Add Expense");
            System.out.println("2. View All Expenses");
            System.out.println("3. Generate Report");
            System.out.println("4. Save & Exit");
            System.out.printf("Total: $%.2f | User: %s\n", get_Total_Amount(), current_User);
            System.out.print("Choose option (1-4): ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1: add_Expense(); break;
                    case 2: view_All_Expenses(); break;
                    case 3: generate_Report(); break;
                    case 4:
                        save_Expenses_To_File();
                        System.out.println("Data saved. Goodbye, " + current_User + "!");
                        return;
                    default:
                        System.out.println("Invalid choice! Please select 1-4.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number!");
                scanner.nextLine();
            }
        }
    }

    private void add_Expense() {
        System.out.println("\n--- ADD EXPENSE ---");
        System.out.print("Description: ");
        String description = scanner.nextLine().trim();

        if (description.isEmpty()) {
            System.out.println("ERROR: Description cannot be empty!");
            return;
        }
        System.out.print("Amount: $");
        try {
            double amount = scanner.nextDouble();
            scanner.nextLine();

            if (amount <= 0) {
                System.out.println("ERROR: Amount must be greater than zero!");
                return;
            }

            String category = select_Category();
            if (category != null) {
                expenses.add(new Regular_Expense(description, amount, category));
                System.out.println("Expense added successfully!");
            }
        } catch (InputMismatchException e) {
            System.out.println("ERROR: Please enter a valid amount!");
            scanner.nextLine();
        }
    }

    private String select_Category() {
        System.out.println("Categories: \n 1.Food \n 2.Transport \n 3.Books \n 4.Entertainment\n 5.Other");
        System.out.print("Choose (1-5): ");

        try {
            int choice = scanner.nextInt();
            scanner.nextLine();
            String[] categories = {"Food", "Transport", "Books", "Entertainment", "Other"};
            if (choice >= 1 && choice <= 5) {
                return categories[choice - 1];
            }
        } catch (InputMismatchException e) {
            scanner.nextLine();
        }
        System.out.println("Invalid selection!");
        return null;
    }

    private void view_All_Expenses() {
        System.out.println("\n--- ALL EXPENSES ---");
        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded yet.");
            return;
        }

        System.out.println("| Description          | Amount   | Category     | Date         |");
        System.out.println("|" + "-".repeat(65) + "|");

        for (int i = 0; i < expenses.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, expenses.get(i).get_Expense_Details());
        }

        double total = get_Total_Amount();
        System.out.printf("\nTotal: %d expenses, $%.2f\n", expenses.size(), total);
        System.out.printf("Average: $%.2f\n", total / expenses.size());
    }

    private void generate_Report() {
        System.out.println("\n--- GENERATE REPORT ---");
        if (expenses.isEmpty()) {
            System.out.println("No expenses to report.");
            return;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = "report_" + current_User + "_" + timestamp + ".txt";

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("EXPENSE REPORT - USER: " + current_User);
            writer.println("Generated: " + LocalDateTime.now());
            writer.println("=" + "=".repeat(50));

            writer.printf("Total Expenses: %d\n", expenses.size());
            writer.printf("Total Amount: $%.2f\n", get_Total_Amount());
            writer.println("\nDETAILED EXPENSES:");
            writer.println("-".repeat(50));

            for (Expense expense : expenses) {
                writer.println(expense.get_Expense_Details());
            }

            System.out.println("Report saved as: " + filename);
        } catch (IOException e) {
            System.out.println("Error generating report: " + e.getMessage());
        }
    }

    private double get_Total_Amount() {
        return expenses.stream().mapToDouble(Expense::get_Amount).sum();
    }

    private void save_Expenses_To_File() {
        String filename = "expenses_" + current_User + ".txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Expense expense : expenses) {
                writer.println("REGULAR," + expense.to_File_String());
            }
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private void load_Expenses_From_File() {
        String filename = "expenses_" + current_User + ".txt";
        File file = new File(filename);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(",");
                    if (parts.length >= 5) {
                        String type = parts[0];
                        String description = parts[1];
                        double amount = Double.parseDouble(parts[2]);
                        String category = parts[3];
                        String date = parts[4];

                        expenses.add(new Regular_Expense(description, amount, category, date));
                    }
                } catch (Exception e) {
                }
            }
            System.out.println("Loaded " + expenses.size() + " previous expenses.");
        } catch (IOException e) {
            System.out.println("Could not load previous data.");
        }
    }

    public static void main(String[] args) {
        Main tracker = new Main();
        tracker.show_Menu();
    }
}
