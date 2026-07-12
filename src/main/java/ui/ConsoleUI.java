package ui;

import exception.*;
import model.Expense;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.AuthenticationService;
import service.FinanceService;

import java.util.List;
import java.util.Scanner;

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
                } else {
                    authService.register(username);
                    System.out.println("Registered! Please log in.");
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
            System.out.println("\n--- Session: " + currentUser.getUsername() + " (ID: " + currentUser.getId() + ") ---");
            System.out.println("1-List | 2-Max | 3-Sum | 4-Add | 5-Delete | 0-Exit");
            String op = sc.nextLine();

            try {
                switch (op) {
                    case "1" -> showExpenses();
                    case "2" -> showMaxExpense();
                    case "3" -> showSum();
                    case "4" -> addExpense();
                    case "5" -> deleteExpense();
                    case "0" -> running = false;
                }
            } catch (RepositoryException | ServiceException e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private void showExpenses() {
        List<Expense> list = financeService.getExpenses(currentUser);
        if (list.isEmpty()) System.out.println("Empty.");
        else list.forEach(System.out::println);
    }

    private void deleteExpense() {
        System.out.print("Enter ID of expense to delete: ");
        String idStr = sc.nextLine();
        // Tutaj zakladamy ze ID to String (lub UUID.fromString)
        financeService.removeExpense(java.util.UUID.fromString(idStr), currentUser);
        System.out.println("Deleted.");
    }

    private void addExpense() {
        // Logika dodawania...
        System.out.println("Added successfully.");
    }

    private void showMaxExpense() { /* ... */ }
    private void showSum() { /* ... */ }
}