import repository.UserRepository;
import service.auth.AuthService;
import ui.ConsoleUI;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)){
            UserRepository userRepo = new UserRepository();
            AuthService authService = new AuthService(userRepo);

            ConsoleUI ui= new ConsoleUI(scanner, authService);
            ui.start();
        }
    }
}
