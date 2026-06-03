package ui;

import model.IUser;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.FinanceService;

import java.util.Scanner;

public class ConsoleUI {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleUI.class);
    private final Scanner sc;
    private IUser user;
    private FinanceService financeService;

    public ConsoleUI(IUser user, Scanner sc, FinanceService financeService) {
        this.sc = sc;
    }

    public void start() {
        boolean EXIT_PROGRAM = false;
        while (!EXIT_PROGRAM) {
            System.out.println("Choose option: 1 - Show expenses\n2 - Show max expense\n3 - Show sum of expenses\n" +
                    "4 - Add new Expense\n0 - Close");
            int input = sc.nextInt();
            switch (input) {
                case 0 -> {
                    logger.info("Użytkownik kończy działanie programu");
                }
                default -> System.out.println("Invalid option");
            }
        }
    }

}
