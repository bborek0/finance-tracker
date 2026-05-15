package ui;

import model.Expense;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

public class ConsoleUI {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleUI.class);

    public static void start(Scanner sc) {
        System.out.println("Choose option:\n1 - Login\n2 - Register\n0 - Close");
        int input = sc.nextInt();

        switch (input) {
            case 0 -> logger.info("Użytkownik kończy działanie programu");
            case 1 -> logger.info("Użytkownik rozpoczyna logowanie");
            case 2 -> logger.info("Użytkownik rozpoczyna rejestracje");
            default -> System.out.println("Invalid option");
        }
    }

}
