import config.DatabaseConfig;
import repository.DbExpenseRepository;
import repository.DbUserRepository;
import service.AuthenticationService;
import service.FinanceService;
import ui.ConsoleUI;

import javax.sql.DataSource;
import java.util.Scanner;

//bborek, 42f43c65-1af9-4291-bcac-ddf0673f1c2e
public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)){
//            User currentUser = new User("bborek", UUID.fromString("42f43c65-1af9-4291-bcac-ddf0673f1c2e"));
            DataSource dataSource = DatabaseConfig.createDataSource();
            DbExpenseRepository expenseRepository = new DbExpenseRepository(dataSource);
            DbUserRepository userRepository = new DbUserRepository(dataSource);
            FinanceService financeService = new FinanceService(expenseRepository);
            AuthenticationService authService = new AuthenticationService(userRepository);
            ConsoleUI ui= new ConsoleUI(scanner, authService, financeService);
            ui.start();
        }
    }
}
