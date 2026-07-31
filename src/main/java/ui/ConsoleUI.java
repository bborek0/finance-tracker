package ui;

import exception.*;
import model.Expense;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.AuthenticationService;
import service.FinanceService;

import java.sql.Date;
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
        if (loginProcess()) {
            mainMenu();
        }
    }

    private boolean loginProcess() {
        while (currentUser == null) {
            System.out.println("\n1 - Login | 2 - Register | 0 - Exit");
            String choice = sc.nextLine();
            if (choice.equals("0")) return false;
            if (!choice.equals("1") && !choice.equals("2")) {
                continue;
            }

            System.out.print("Enter username: ");
            String username = sc.nextLine();

            try {
                if (choice.equals("1")) {
                    currentUser = authService.login(username);
                    System.out.println("Welcome, " + currentUser.getUsername() + "!");
                    logger.info("{} logged in",username);
                } else {
                    authService.register(username);
                    System.out.println("Registered! Please log in.");
                    logger.info("New user registered, username: {}", username);
                }
            } catch (ServiceException e) {
                System.out.println("Auth Error: " + e.getMessage());
            } catch (RepositoryException e) {
                System.out.println("System Error: Database connection failed.");
            }
        }
        return true;
    }

    private void mainMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Session: " + currentUser.getUsername() + "---");
            System.out.println("1 - Show expenses\n2 - Add a new expense\n3 - Delete an expense\n4 - Generate report\n0 - Exit");
            String op = sc.nextLine();

            try {
                switch (op) {
                    case "1" -> showExpenses();
                    case "2" -> addExpense();
                    case "3" -> deleteExpense();
                    case "4" -> generateReport();
                    case "0" -> running = false;
                }
            } catch (RepositoryException | ServiceException e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private void showExpenses() {
        List<Expense> list = financeService.getExpenses(currentUser);
        if (list.isEmpty()) {
            System.out.println("List of expenses is empty. Add a new one!");
            return;
        }

        System.out.printf("%-4s | %-10s | %-8s | %-12s | %s%n", "nr", "date", "value", "category", "description");
        System.out.println("----------------------------------------------------------------------");

        for (int i = 0; i < list.size(); i++) {
            Expense expense = list.get(i);

            System.out.printf("%-4d | %-10s | %-8.2f | %-12s | %s%n",
                    (i + 1),
                    expense.getTransactionDate(),
                    expense.getValue(),
                    expense.getCategory(),
                    expense.getDescription()
            );
        }
    }

    private void deleteExpense() {
        showExpenses();
        List<Expense> list = financeService.getExpenses(currentUser);
        System.out.println("Enter the number of an expense, you want to delete: ");
        int toDeleteIndex = sc.nextInt()-1;
        sc.nextLine();

        if (toDeleteIndex < 0 || toDeleteIndex >= list.size()) {
            System.out.println("Invalid input.");
            return;
        }
        financeService.removeExpense(UUID.fromString(list.get(toDeleteIndex).getId().toString()), currentUser);
        System.out.println("Deleted successfully.");
    }

    private void addExpense() {
        while(true) {
            System.out.println("Enter the transaction day: ");
            int day = sc.nextInt();
            System.out.println("Enter the transaction month: ");
            int month = sc.nextInt();
            System.out.println("Enter the transaction year: ");
            int year = sc.nextInt();

            sc.nextLine();

            LocalDate transactionDate;
            try {
                transactionDate = LocalDate.of(year, month, day);
            } catch (DateTimeException e) {
                System.out.println("Invalid date input. Try again.");
                continue;
            }

            System.out.println("Enter the value: ");
            double value = sc.nextDouble();
            sc.nextLine();
            System.out.println("Enter the category (max 20 letters): ");
            String category = sc.nextLine();
            System.out.println("Enter the description of expense (max 100 letters): ");
            String description = sc.nextLine();

            financeService.addExpense(transactionDate, value, category, description, currentUser);
            break;
        }
    }

    private void generateReport() {
        System.out.println("Enter the year: ");
        int year = sc.nextInt();
        System.out.println("Enter the month number: ");
        int month = sc.nextInt();
        sc.nextLine();

        System.out.println("--- Monthly financial report for user " + currentUser.getUsername() + " in " + Month.of(month).name() + " " + year + " ---");
        System.out.println("--------------------------------------------------");
        System.out.println("Total expenses value: " + financeService.getMonthlyTotalValue(currentUser, year, month));

        Map<String, Double> valuesByCategory = financeService.getMonthlyReportByCategory(currentUser, year, month);
        System.out.println("-------------------------");
        System.out.printf("%-12s | %s%n", "Category", "Value");
        System.out.println("-------------------------");

        for (Map.Entry<String, Double> entrySet: valuesByCategory.entrySet()) {
            System.out.printf("%-12s | %-8.2f%n",
                    entrySet.getKey(),
                    entrySet.getValue()
            );
        }
    }
}