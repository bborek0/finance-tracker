import config.DatabaseConfig;
import repository.DbExpenseRepository;
import repository.DbUserRepository;
import repository.ExpenseRepository;
import repository.UserRepository;
import service.AuthenticationService;
import service.FinanceService;
import ui.ConsoleUI;

import javax.sql.DataSource;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)){
            DataSource dataSource = DatabaseConfig.createDataSource();
            ExpenseRepository expenseRepository = new DbExpenseRepository(dataSource);
            UserRepository userRepository = new DbUserRepository(dataSource);
            FinanceService financeService = new FinanceService(expenseRepository);
            AuthenticationService authService = new AuthenticationService(userRepository);
            ConsoleUI ui= new ConsoleUI(scanner, authService, financeService);
            ui.start();
        }
    }
}
