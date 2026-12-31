package exception;

public class InvalidUserDataException extends ServiceException {
    public InvalidUserDataException(String message) {
        super(message);
    }
}
