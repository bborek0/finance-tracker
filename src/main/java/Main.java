import model.User;
import repository.ExpenseRepository;
import service.FinanceService;
import ui.ConsoleUI;

import java.util.Scanner;
//bborek, test-id-bborek-0407
public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)){
            User currentUser = new User("bborek", "test-id-bborek-0407");
            ExpenseRepository expenseRepository = new ExpenseRepository();
            FinanceService financeService = new FinanceService(expenseRepository);
            ConsoleUI ui= new ConsoleUI(scanner, currentUser, financeService);
            ui.start();
        }
    }
}

// przyszlosciowo expense repository trzyma cala tabele wydatkow (service musi sprawdzac czy ktos nie chce czyjegos wydaktu usunac)
// expense repository polaczyc z baza danych
// console ui na swing / http
