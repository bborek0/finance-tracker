package model;
import java.util.UUID;

public class User {
    private final UUID id;
    private String username;

    public User(String login) {
        this.username = login;
        id = UUID.randomUUID();
    }

    public User(String login, UUID id) {
        this.username = login;
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public UUID getId() {
        return id;
    }
}
