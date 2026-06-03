package model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

public class User implements IUser {
    private final String id;
    private String username;

    public User(String login) {
        this.username = login;
        id = UUID.randomUUID().toString();
    }

    public User(String login, String id) {
        this.username = login;
        this.id = id;
    }

    @Override
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String getId() {
        return id;
    }
}
