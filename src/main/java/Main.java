import model.User;
import repository.PostgresExpenseRepository;
import repository.MySQLExpenseRepository;
import service.FinanceService;
import ui.ConsoleUI;

import java.util.Scanner;
import java.util.UUID;

//bborek, 42f43c65-1af9-4291-bcac-ddf0673f1c2e
public class Main {
    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)){
            User currentUser = new User("bborek", UUID.fromString("42f43c65-1af9-4291-bcac-ddf0673f1c2e"));
            PostgresExpenseRepository postgresExpenseRepository = new PostgresExpenseRepository();
            MySQLExpenseRepository mySQLExpenseRepository = new MySQLExpenseRepository();
            FinanceService financeService = new FinanceService(mySQLExpenseRepository);
            ConsoleUI ui= new ConsoleUI(scanner, currentUser, financeService);
            ui.start();
        }
    }
}

// przyszlosciowo expense repository trzyma cala tabele wydatkow (service musi sprawdzac czy ktos nie chce czyjegos wydaktu usunac)
// console ui na swing / http
