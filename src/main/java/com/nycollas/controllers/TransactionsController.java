package com.nycollas.controllers;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.javalin.http.Handler;

import com.nycollas.models.Category;
import com.nycollas.models.Transaction;

import com.nycollas.models.interfaces.CategoryDAO;
import com.nycollas.models.interfaces.TransactionDAO;

import com.nycollas.DAOs.CategoryDAOImpl;
import com.nycollas.DAOs.TransactionDAOImpl;

public class TransactionsController {
    private CategoryDAO categoryDAO = new CategoryDAOImpl();
    private TransactionDAO transactionDAO = new TransactionDAOImpl();

    public Handler get = ctx -> {
        Integer userId = ctx.sessionAttribute("userId");
        Integer accountId = ctx.sessionAttribute("accountId");

        String monthsParam = ctx.queryParam("months");
        int months = 0;

        try {
            if (monthsParam != null) {
                months = Integer.parseInt(monthsParam);
            }
        } catch (Exception e) {
            months = 0;
        }

        List<Category> categories = categoryDAO.findCategoriesByAccountId(accountId);

        List<Transaction> transactions = months == 0
                ? transactionDAO.findTransactionsFromTheLastNMonths(userId, accountId, 5000)
                : transactionDAO.findTransactionsFromTheLastNMonths(userId, accountId, months);

        Map<String, Object> model = new HashMap<>();
        model.put("categories", categories);
        model.put("transactions", transactions);
        model.put("months", months);
        model.put("today", LocalDate.now().toString());

        ctx.render("transactions.html", model);
    };

    public Handler transactionForm = ctx -> {
        Integer userId = ctx.sessionAttribute("userId");
        Integer accountId = ctx.sessionAttribute("accountId");

        String description = ctx.formParam("description");
        LocalDate date = LocalDate.parse(ctx.formParam("date"));
        float value = Float.parseFloat(ctx.formParam("value"));
        int categoryId = Integer.parseInt(ctx.formParam("categoryId"));

        Transaction transaction = new Transaction(
                description,
                date,
                value,
                categoryId,
                accountId,
                userId);

        transactionDAO.registerTransaction(transaction);

        ctx.redirect("/dashboard");
    };

    public Handler transactionsList = ctx -> {
        String monthsParam = ctx.formParam("months");

        if (monthsParam == null) {
            monthsParam = "0";
        }

        ctx.redirect("/transactions?months=" + monthsParam);
    };
}