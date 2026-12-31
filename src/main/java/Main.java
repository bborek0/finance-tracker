import config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)){
            try {
                DataSource dataSource = DatabaseConfig.createDataSource();
                ExpenseRepository expenseRepository = new DbExpenseRepository(dataSource);
                UserRepository userRepository = new DbUserRepository(dataSource);
                FinanceService financeService = new FinanceService(expenseRepository);
                AuthenticationService authService = new AuthenticationService(userRepository);
                ConsoleUI ui = new ConsoleUI(scanner, authService, financeService);
                ui.start();
            }
            catch (RuntimeException e) {
                logger.error("Unexpected error", e);
                System.out.println("Application failed to run, check logs/app.log for more information.");
                System.exit(1);
            }
        }
    }
}
