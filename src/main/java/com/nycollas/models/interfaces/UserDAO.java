package com.nycollas.models.interfaces;

import com.nycollas.models.User;

public interface UserDAO {
    void createUser(User user);
    boolean emailExists(String email);
    User findUserByEmail(String email);
    User findUserById(int id);
    void updateUser(User user);
}