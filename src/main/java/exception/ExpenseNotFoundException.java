package exception;

public class ExpenseNotFoundException extends ServiceException {
    public ExpenseNotFoundException(String message) {
        super(message);
    }
}
