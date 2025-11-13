package com.nycollas.controllers;

import io.javalin.http.Handler;

import com.nycollas.models.Account;
import com.nycollas.DAOs.AccountDAOImpl;
import com.nycollas.models.User;
import com.nycollas.DAOs.UserDAOImpl;
import com.nycollas.models.interfaces.AccountDAO;
import com.nycollas.models.interfaces.UserDAO;

public class LoginController {
    private UserDAO userDAO = new UserDAOImpl();
    private AccountDAO accountDAO = new AccountDAOImpl();

    public Handler get = ctx -> {
        ctx.render("login.html");
    };

    public Handler post = ctx -> {
        String email = ctx.formParam("email");
        String password = ctx.formParam("password");

        User user = userDAO.findUserByEmail(email);

        if (user == null || !user.getPassword().equals(password)) {
            System.out.println("Inexistent user or incorrect password");
            ctx.redirect("/");
            
            return;
        }

        ctx.sessionAttribute("userId", user.getId());

        Account account = accountDAO.findDefaultAccountByUser(user.getId());

        if (account == null) {
            System.out.println("");
            ctx.redirect("/");
            
            return;
        }

        ctx.sessionAttribute("accountId",account.getId());

        ctx.redirect("/dashboard");
    };

    public Handler logout = ctx -> {
        ctx.redirect("/");
    };
}