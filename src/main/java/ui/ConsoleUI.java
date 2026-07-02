package ui;

import model.Expense;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.FinanceService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleUI.class);
    private final Scanner sc;
    private User currentUser;
    private FinanceService financeService;

    public ConsoleUI(Scanner sc, User user, FinanceService financeService) {
        this.sc = sc;
        this.financeService = financeService;
        this.currentUser = user;
    }

    public void start() {
        logger.info("Start of program. Currently logged in user - Username: {}, ID: {}.",currentUser.getUsername(), currentUser.getId());
        boolean EXIT_PROGRAM = false;
        while (!EXIT_PROGRAM) {
            System.out.println("Choose option:\n1 - Show expenses\n2 - Show max expense\n3 - Show sum of expenses\n" +
                    "4 - Add new expense\n5 - Delete an expense\n0 - Close");
            int input = sc.nextInt();
            sc.nextLine();
            switch (input) {
                case 0 -> {
                    EXIT_PROGRAM = true;
                    logger.info("User ends the program.");

                }
                case 1 -> {
                    logger.info("User chose option 1");
                    showExpenses();
                }
                case 2 -> {
                    logger.info("User chose option 2");
                    showMaxExpense();
                }
                case 3 -> {
                    logger.info("User chose option 3");
                    showSumOfExpenses();
                }
                case 4 -> {
                    logger.info("User chose option 4");
                    addExpenseUI();
                }
                case 5 -> {
                    logger.info("User chose option 5");
                    deleteExpenseUI();
                }
                default -> System.out.println("Invalid option");
            }
        }
    }
    private void showExpenses() {
        List<Expense> expenses = financeService.getExpenses(currentUser);
        if (expenses == null || expenses.isEmpty()) {
            System.out.println("\n--- No expenses to show ---\n");
            return;
        }
        String format = " %-4s | %-12s | %10s | %-15s | %-20s | %-36s \n";

        System.out.println("\n" + "=".repeat(110));

        System.out.printf(format, "Nr", "Date", "Value", "Category", "Description", "User ID");
        System.out.println("-".repeat(110));

        int i = 1;
        for (Expense expense : expenses) {
            System.out.printf(format,
                    i + ".",
                    expense.getTransactionDate(),
                    expense.getValue() + " zł",
                    expense.getCategory(),
                    expense.getDescription(),
                    expense.getUserId()
            );
            i++;
        }
        System.out.println("=".repeat(110) + "\n");
    }

    private void showMaxExpense() {
        Expense maxExpense = financeService.getMaxExpense(currentUser);

        if (maxExpense == null) {
            System.out.println("There are no max expense - list of expenses is empty");
            return;
        }

        System.out.println("Max expense for user " + currentUser.getUsername() + ": " + maxExpense.getValue() + " zł, category: "
                + maxExpense.getCategory());
    }
    private void showSumOfExpenses() {
        double sum = financeService.getSumOfExpenses(currentUser);

        System.out.println("Sum of expenses for user " + currentUser.getUsername() + ": " + sum);
    }

    private void deleteExpenseUI() {
        List<Expense> expenses = financeService.getExpenses(currentUser);
        if (expenses.isEmpty()) {
            System.out.println("There are no saved expenses.");
            return;
        }

        System.out.println("\n--- Enter the number of expense to delete ---\n");
        showExpenses();
        int index = sc.nextInt();
        sc.nextLine();

        if (index < 1 || index > expenses.size()) {
            System.out.println("Incorrect position. Try again");
            return;
        }

        financeService.removeExpenses(List.of(expenses.get(index-1).getId()),currentUser);

    }

    private void addExpenseUI() {
        while (true) {
            System.out.println("Enter the value: ");
            double value = sc.nextDouble();
            sc.nextLine();
            if (value <= 0.0 || value >= Double.MAX_VALUE) {
                System.out.println("You entered incorret value. Try again.");
                continue;
            }
            System.out.println("Enter the category: ");
            String category = sc.nextLine();
            System.out.println("Enter the description: ");
            String description = sc.nextLine();
            financeService.addExpense(LocalDate.now(), value, category, description, currentUser);
            break;
        }
    }
}
