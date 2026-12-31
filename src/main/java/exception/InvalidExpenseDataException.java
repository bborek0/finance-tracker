package exception;

public class InvalidExpenseDataException extends ServiceException {
    public InvalidExpenseDataException(String message) {
        super(message);
    }
}
