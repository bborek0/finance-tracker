import model.User;
import repository.ExpenseRepository;
import repository.UserRepository;
import service.AuthenticationService;
import service.FinanceService;
import ui.ConsoleUI;

import java.util.Scanner;
import java.util.UUID;

//bborek, 42f43c65-1af9-4291-bcac-ddf0673f1c2e
public class Main {
    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)){
//            User currentUser = new User("bborek", UUID.fromString("42f43c65-1af9-4291-bcac-ddf0673f1c2e"));
            ExpenseRepository expenseRepository= new ExpenseRepository();
            UserRepository userRepository = new UserRepository();
            FinanceService financeService = new FinanceService(expenseRepository);
            AuthenticationService authService = new AuthenticationService(userRepository);
            ConsoleUI ui= new ConsoleUI(scanner, authService, financeService);
            ui.start();
        }
    }
}
