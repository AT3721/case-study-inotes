package org.example.service;

import org.example.dao.UserDAO;
import org.example.exception.ServiceException;
import org.example.model.User;

public class UserService {
    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public User authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return null;
        }
        return userDAO.authenticate(username.trim(), password);
    }

    public boolean register(String username, String password, String confirm) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new ServiceException("Username and password are required.");
        }
        if (!password.equals(confirm)) {
            throw new ServiceException("Passwords do not match.");
        }
        return userDAO.createUser(new User(0, username.trim(), password));
    }
}