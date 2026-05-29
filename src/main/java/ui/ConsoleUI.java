package ui;

import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

public class ConsoleUI {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleUI.class);
    private final Scanner sc;

    public ConsoleUI(Scanner sc) {
        this.sc = sc;
    }

    public void start() {
        System.out.println("Choose option: 0 - Close");
        int input = sc.nextInt();
        boolean EXIT_PROGRAM = false;
        while (!EXIT_PROGRAM) {
            boolean end = false;
            while (!end) {
                switch (input) {
                    case 0 -> {
                        logger.info("Użytkownik kończy działanie programu");
                    }
                    default -> System.out.println("Invalid option");
                }
            }
        }
    }

}
