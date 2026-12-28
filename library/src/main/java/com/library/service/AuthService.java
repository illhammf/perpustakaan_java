package com.library.service;

import com.library.dao.UserDao;
import com.library.model.User;

public class AuthService {

    private final UserDao userDao = new UserDao();

    public User login(String username, String password) throws Exception {
        // Catatan: password masih disimpan dan dibandingkan sebagai teks biasa
        return userDao.findByUsernameAndPassword(username, password);
    }
}
