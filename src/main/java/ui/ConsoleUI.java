package ui;

import model.Expense;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.auth.AuthService;
import service.auth.IncorrectLoginException;
import service.auth.IncorrectPasswordException;
import service.auth.LoginAlreadyTakenException;

import java.util.Scanner;

public class ConsoleUI {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleUI.class);
    private final Scanner sc;
    private final AuthService authService;

    private User currentUser;

    public ConsoleUI(Scanner sc, AuthService authService) {
        this.sc = sc;
        this.authService = authService;
    }

    public void start() {
        System.out.println("Choose option:\n1 - Login\n2 - Register\n0 - Close");
        int input = sc.nextInt();
        boolean EXIT_PROGRAM = false;
        while (!EXIT_PROGRAM) {
            boolean end = false;
            while (!end) {
                switch (input) {
                    case 0 -> {
                        logger.info("Użytkownik kończy działanie programu");
                        end = true;
                        EXIT_PROGRAM = true;
                    }
                    case 1 -> {
                        logger.info("Użytkownik rozpoczyna logowanie");
                        login();
                        end = true;
                    }
                    case 2 -> {
                        logger.info("Użytkownik rozpoczyna rejestracje");
                        register();
                        end = true;
                    }
                    default -> System.out.println("Invalid option");
                }
            }
        }
    }





    private void login() {
        System.out.println("Enter your login: ");
        String login = sc.nextLine();
        System.out.println("Enter your password: ");
        String password = sc.nextLine();

        try {
            currentUser = authService.login(login, password);
        }
        catch (IncorrectLoginException | IncorrectPasswordException e) {
            logger.error("Błąd przy logowaniu - {}", e.getMessage());
            System.out.println(e.getMessage());
        }
    }
    private void register() {
        System.out.println("Enter your email: ");
        String email = sc.nextLine();
        System.out.println("Enter your login: ");
        String login = sc.nextLine();
        System.out.println("Enter your password: ");
        String password = sc.nextLine();

        try {
            authService.register(email, login, password);
        }
        catch (IncorrectLoginException | LoginAlreadyTakenException e) {
            logger.error("Błąd przy rejestracji - {}", e.getMessage());
            System.out.println(e.getMessage());
        }
    }

}
