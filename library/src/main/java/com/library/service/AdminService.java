package com.library.service;

import java.util.List;

import com.library.dao.UserDao;
import com.library.model.Role;
import com.library.model.User;

public class AdminService {

    private final UserDao userDao = new UserDao();

    /** Keyword boleh null/kosong, artinya tampilkan semua. */
    public List<User> getUsers(String keyword) throws Exception {
        return userDao.findUsers(keyword);
    }

    public List<Role> getRoles() throws Exception {
        return userDao.findRoles();
    }

    public void addUser(User u) throws Exception {
        validate(u);
        requireFilled(u.getPasswordHash(), "Password");
        userDao.insertUser(u);
    }

    /** Password boleh kosong saat edit, artinya tidak diganti. */
    public void updateUser(User u) throws Exception {
        validate(u);
        userDao.updateUser(u);
    }

    public void deleteUser(int userId) throws Exception {
        userDao.deleteUser(userId);
    }

    private static void validate(User u) {
        requireFilled(u.getUsername(), "Username");
        requireFilled(u.getFullName(), "Nama lengkap");
        if (u.getRoleId() <= 0) throw new IllegalArgumentException("Role wajib dipilih.");
    }

    private static void requireFilled(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " wajib diisi.");
    }
}
