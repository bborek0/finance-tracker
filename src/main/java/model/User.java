package model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class User implements Serializable {
    @Serial
    private static final long serialVersionUID = 42L;

    private static final Logger logger = LoggerFactory.getLogger(User.class);
    private String email;
    private String username;
    private String password;
    private List<Expense> expenses;

    public User(String email, String username, String password) {
        this.email = email;
        this.username = username;
        this.password = password;
        expenses = new ArrayList<>();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public List<Expense> getExpenses() {
        return expenses;
    }

    public void addExpense (Expense exp) {
        this.expenses.add(exp);
    }

    public void setExpenses(List<Expense> expenses) {
        this.expenses = expenses;
    }
}
