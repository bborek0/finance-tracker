package repository;

import model.User;

import java.util.Map;

public interface IUserRepo {
    User getUserByLogin(String login);
    User getUserById(String userId);
    void addUser(User user);
}
