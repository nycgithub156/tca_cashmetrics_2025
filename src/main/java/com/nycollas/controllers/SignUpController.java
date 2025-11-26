package com.nycollas.controllers;

import io.javalin.http.Handler;

import com.nycollas.models.User;
import com.nycollas.models.Account;
import com.nycollas.models.interfaces.UserDAO;
import com.nycollas.models.interfaces.AccountDAO;
import com.nycollas.DAOs.UserDAOImpl;
import com.nycollas.DAOs.AccountDAOImpl;

public class SignUpController {
    private UserDAO userDAO = new UserDAOImpl();
    private AccountDAO accountDAO = new AccountDAOImpl();

    public Handler get = ctx -> {
        ctx.render("signup.html");
    };

    public Handler post = ctx -> {
        String name = ctx.formParam("name");
        String email = ctx.formParam("email");
        String password = ctx.formParam("password");

        if (userDAO.emailExists(email)) {
            System.out.println("This email already exists!!!");
            ctx.redirect("/");
            return;
        }

        User user = new User(name, email, password);
        userDAO.createUser(user);

        int idUser = userDAO.findUserByEmail(email).getId();

        Account account = new Account(name, 0, true, idUser);
        accountDAO.createAccount(account);

        ctx.redirect("/");
    };
}