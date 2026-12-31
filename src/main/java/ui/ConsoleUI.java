package ui;

import exception.*;
import model.Category;
import model.Expense;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.AuthenticationService;
import service.FinanceService;

import java.time.*;
import java.util.*;

public class ConsoleUI {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleUI.class);
    private final Scanner sc;
    private final AuthenticationService authService;
    private final FinanceService financeService;
    private User currentUser;

    public ConsoleUI(Scanner sc, AuthenticationService authService, FinanceService financeService) {
        this.sc = sc;
        this.authService = authService;
        this.financeService = financeService;
    }

    public void start() {
        System.out.println("=== Finance Tracker ===");

        while (true) {
            if (!authMenu()) {
                return;
            }
            if (!mainMenu()) {
                return;
            }
            currentUser = null;
        }
    }

    private boolean authMenu() {
        while (true) {
            System.out.println();
            System.out.println("1 - Log in");
            System.out.println("2 - Sign up");
            System.out.println("0 - Exit");

            String choice = readLine("> ");

            switch (choice) {
                case "1" -> {
                    if (logIn()) return true;
                }
                case "2" -> signUp();
                case "0" -> {
                    return false;
                }
                default -> System.out.println("Unknown option.");
            }
        }
    }

    private boolean logIn() {
        String username = readLine("Username: ");
        String password = readLine("Password: ");

        try {
            currentUser = authService.login(username, password);
            System.out.println("Welcome back, " + currentUser.getUsername() + ".");
            return true;
        } catch (ServiceException e) {
            System.out.println(e.getMessage());
            return false;
        } catch (RepositoryException e) {
            logger.error("Login failed due to a database error", e);
            System.out.println(e.getMessage());
            return false;
        }
    }

    private void signUp() {
        String username = readLine("Choose a username (3-20 characters): ");
        String password = readLine("Choose a password (8-32 characters): ");

        try {
            authService.register(username, password);
            System.out.println("Account created. You can log in now.");
        } catch (ServiceException e) {
            System.out.println(e.getMessage());
        } catch (RepositoryException e) {
            logger.error("Registration failed due to a database error", e);
            System.out.println(e.getMessage());
        }
    }

    private boolean mainMenu() {
        while (true) {
            System.out.println("\n--- Session: " + currentUser.getUsername() + "---");
            System.out.println("1 - Show expenses\n2 - Add an expense" +
                    "\n3 - Delete an expense\n4 - Monthly report\n5 - Log out\n0 - Exit");

            String choice = readLine("> ");

            try {
                switch (choice) {
                    case "1" -> showExpenses();
                    case "2" -> addExpense();
                    case "3" -> deleteExpense();
                    case "4" -> generateReport();
                    case "5" -> {
                        System.out.println("Logged out.");
                        return true;
                    }
                    case "0" -> {
                        return false;
                    }
                    default -> System.out.println("Unknown option.");
                }
            } catch (ServiceException e) {
                System.out.println(e.getMessage());
            } catch (RepositoryException e) {
                logger.error("Operation failed due to a database error", e);
                System.out.println(e.getMessage());
            }
        }
    }

    private List<Expense> showExpenses() {
        List<Expense> expenses = financeService.getExpenses(currentUser);
        if (expenses.isEmpty()) {
            System.out.println("List of expenses is empty.");
            return expenses;
        }

        System.out.printf("%-4s | %-10s | %-10s | %-14s | %s%n", "nr", "date", "value", "category", "description");
        System.out.println("----------------------------------------------------------------------");

        for (int i = 0; i < expenses.size(); i++) {
            Expense expense = expenses.get(i);
            System.out.printf("%-4d | %-10s | %-10.2f | %-14s | %s%n",
                    (i + 1),
                    expense.getTransactionDate(),
                    expense.getValue(),
                    expense.getCategory(),
                    expense.getDescription()
            );
        }
        return expenses;
    }

    private void addExpense() {
        System.out.println("\n--- New expense ---");

        LocalDate transactionDate = readDate();
        double amount = readValue();
        Category category = readCategory();
        String description = readLine("Description (max 100 characters): ");

        financeService.addExpense(transactionDate, amount, category, description, currentUser);
        System.out.printf("Added: %.2f, %s, %s%n", amount, category, transactionDate);
    }

    private void deleteExpense() {
        List<Expense> expenses = showExpenses();
        if (expenses.isEmpty()) {
            return;
        }

        System.out.println();
        int number = readInt("Number of the expense to delete (0 to cancel): ");
        if (number == 0) {
            return;
        }
        if (number < 1 || number > expenses.size()) {
            System.out.println("Invalid choice.");
            return;
        }

        financeService.removeExpense(expenses.get(number - 1).getId(), currentUser);
        System.out.println("Deleted.");
    }

    private void generateReport() {
        int year = readInt("Year: ");
        int earliestYear = FinanceService.EXPENSE_EARLIEST_DATE.getYear();
        int latestYear = LocalDate.now().getYear();
        if (year < earliestYear || year > latestYear) {
            System.out.println("Year must be between " + earliestYear + " and " + latestYear + ".");
            return;
        }

        int month = readInt("Month (1-12): ");
        if (month < 1 || month > 12) {
            System.out.println("Month must be between 1 and 12.");
            return;
        }

        System.out.println("\n--- " + Month.of(month) + " " + year + " ---");
        System.out.printf("Total: %.2f%n", financeService.getMonthlyTotalValue(currentUser, year, month));

        Map<Category, Double> byCategory = financeService.getMonthlyReportByCategory(currentUser, year, month);
        if (byCategory.isEmpty()) {
            System.out.println("No expenses in this month.");
            return;
        }

        System.out.println("-".repeat(30));
        for (Map.Entry<Category, Double> entry : byCategory.entrySet()) {
            System.out.printf("%-16s %.2f%n", entry.getKey(), entry.getValue());
        }
    }

    private Category readCategory() {
        Category[] categories = Category.values();

        while (true) {
            System.out.println("Choose a category:");
            for (int i = 0; i < categories.length; i++) {
                System.out.println((i + 1) + " - " + categories[i]);
            }

            int choice = readInt("> ");
            if (choice >= 1 && choice <= categories.length) {
                return categories[choice - 1];
            }

            System.out.println("Invalid choice.");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Enter a number.");
            }
        }
    }

    private double readValue() {
        while (true) {
            try {
                double value = Double.parseDouble(readLine("Value: ").replace(',', '.'));
                if (!Double.isFinite(value)) {
                    System.out.println("Enter a real number.");
                    continue;
                }
                if (value <= 0) {
                    System.out.println("Value must be greater than 0.");
                    continue;
                }
                if (value > FinanceService.EXPENSE_MAX_VALUE) {
                    System.out.println("Value is too large.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Enter a number, for example 24.99");
            }
        }
    }

    private LocalDate readDate() {
        while (true) {
            String input = readLine("Date (YYYY-MM-DD, Enter for today): ");
            if (input.isEmpty()) {
                return LocalDate.now();
            }
            try {
                LocalDate date = LocalDate.parse(input);
                if (date.isBefore(FinanceService.EXPENSE_EARLIEST_DATE) || date.isAfter(LocalDate.now())) {
                    System.out.println("Date must be between " + FinanceService.EXPENSE_EARLIEST_DATE +
                            " and " + LocalDate.now());
                    continue;
                }

                return date;
            } catch (DateTimeException e) {
                System.out.println("Use the format YYYY-MM-DD.");
            }
        }
    }
}