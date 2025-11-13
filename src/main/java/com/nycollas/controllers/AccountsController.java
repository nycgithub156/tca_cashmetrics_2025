package com.nycollas.controllers;

import io.javalin.http.Handler;
import java.util.*;

import com.nycollas.models.Account;
import com.nycollas.models.interfaces.AccountDAO;
import com.nycollas.DAOs.AccountDAOImpl;

public class AccountsController {
    private AccountDAO accountDAO = new AccountDAOImpl();

    public Handler get = ctx -> {
        Integer userId = ctx.sessionAttribute("userId");
        if (userId == null) {
            ctx.redirect("/");
            return;
        }

        List<Account> accounts = accountDAO.findAccountsByUser(userId);

        Map<String, Object> model = new HashMap<>();
        model.put("accounts", accounts);

        ctx.render("accounts.html", model);
    };

    public Handler post = ctx -> {
        Integer userId = ctx.sessionAttribute("userId");
        if (userId == null) {
            ctx.redirect("/");
            return;
        }

        String name = ctx.formParam("name");
        String balanceStr = ctx.formParam("current_balance");

        if (name == null || name.trim().isEmpty()) {
            ctx.redirect("/accounts");
            return;
        }

        float currentBalance = 0f;
        try {
            if (balanceStr != null && !balanceStr.trim().isEmpty()) {
                currentBalance = Float.parseFloat(balanceStr.replace(",", "."));
            }
        } catch (NumberFormatException e) {
            ctx.redirect("/accounts");
            return;
        }

        Account account = new Account(name, currentBalance, false, userId);
        accountDAO.createAccount(account);

        ctx.redirect("/accounts");
    };

    public Handler select = ctx -> {
        Integer userId = ctx.sessionAttribute("userId");
        if (userId == null) {
            ctx.redirect("/");
            return;
        }

        int accountId;
        try {
            accountId = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.redirect("/accounts");
            return;
        }

        Account acc = accountDAO.findAccountById(accountId);
        if (acc == null || acc.getUserId() != userId) {
            ctx.redirect("/accounts");
            return;
        }

        ctx.sessionAttribute("accountId", acc.getId());
        ctx.redirect("/dashboard");
    };

    public Handler delete = ctx -> {
        Integer userId = ctx.sessionAttribute("userId");
        if (userId == null) {
            ctx.redirect("/");
            return;
        }

        int accountId;
        try {
            accountId = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.redirect("/accounts");
            return;
        }

        accountDAO.softDeleteAccount(accountId, userId);
        ctx.redirect("/accounts");
    };
}
