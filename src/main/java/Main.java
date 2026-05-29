import model.User;
import repository.ExpenseRepository;
import ui.ConsoleUI;

import java.util.Scanner;
//bborek, test-id-bborek-0407
public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)){
            User currentUser = new User("bborek", "test-id-bborek-0407");
            ExpenseRepository expenseRepository = new ExpenseRepository();

            ConsoleUI ui= new ConsoleUI(scanner, currentUser, );
            ui.start();
        }
    }
}
