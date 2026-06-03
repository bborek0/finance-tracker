package service;

public class UnauthorizedExpenseAccessException extends RuntimeException {
    public UnauthorizedExpenseAccessException(String message) {
        super(message);
    }
}
