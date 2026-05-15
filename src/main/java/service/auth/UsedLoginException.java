package service.auth;

public class UsedLoginException extends RuntimeException {
    public UsedLoginException(String message) {
        super(message);
    }
}
