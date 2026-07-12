package exception;

public class InvalidExpenseException extends ServiceException {
    public InvalidExpenseException(String message) {
        super(message);
    }
}
