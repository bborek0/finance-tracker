package model;
import java.util.UUID;

public class User {
    private final UUID id;
    private final String username;
    private final String passwordHash;

    private User(UUID id, String username, String passwordHash) {
        this.username = username;
        this.id = id;
        this.passwordHash = passwordHash;
    }

    public static User create(String username, String passwordHash) {
        return new User(UUID.randomUUID(), username, passwordHash);
    }

    public static User fromDatabase(UUID id, String username, String passwordHash) {
        return new User(id, username, passwordHash);
    }

    public String getUsername() {
        return username;
    }
    public UUID getId() {
        return id;
    }
    public String getPasswordHash() {
        return passwordHash;
    }
}
