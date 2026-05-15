package repository;

import model.User;

import java.util.Map;

public interface IUserRepo {
    User getUser(String username);
    void addUser(User user);
}
