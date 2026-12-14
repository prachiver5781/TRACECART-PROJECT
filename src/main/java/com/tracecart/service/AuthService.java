package com.tracecart.service;

import java.sql.SQLException;
import com.tracecart.dao.UserDao;
import com.tracecart.model.User;
import com.tracecart.util.Validator;

public class AuthService {
    private final UserDao dao = new UserDao();

    public User login(String email, String password) throws SQLException {
        String validEmail = Validator.normalizeEmail(email);
        Validator.roleForEmail(validEmail);
        Validator.notBlank(password);
        return dao.login(validEmail, password);
    }

    public void register(String name, String email, String password) throws SQLException {
        Validator.notBlank(name);
        String validEmail = Validator.normalizeEmail(email);
        Validator.roleForEmail(validEmail);
        Validator.notBlank(password);
        dao.register(name.trim(), validEmail, password);
    }
}
