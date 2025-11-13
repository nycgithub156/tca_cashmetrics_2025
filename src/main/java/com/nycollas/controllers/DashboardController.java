package com.nycollas.controllers;

import io.javalin.http.Handler;
import com.nycollas.models.*;
import com.nycollas.DAOs.*;
import com.nycollas.models.interfaces.*;
import java.util.*;

public class DashboardController {
    private UserDAO userDAO = new UserDAOImpl();
    private AccountDAO accountDAO = new AccountDAOImpl();
    private TransactionDAO transactionDAO = new TransactionDAOImpl();

    public Handler get = ctx -> {
        Integer userId = ctx.sessionAttribute("userId");
        Integer accountId = ctx.sessionAttribute("accountId");

        User user = userDAO.findUserById(userId);
        Account account = accountDAO.findAccountById(accountId);

        float currentBalance = account.getCurrentBalance();
        float totalIncome = transactionDAO.sumByType(user.getId(), account.getId(), "income");
        float totalExpense = transactionDAO.sumByType(user.getId(), account.getId(), "expense");
        List<Transaction> lastTransactions = transactionDAO.findLastTransactionsByUserAndAccount(user.getId(), account.getId(), 6);

        List<Map<String, Object>> transactionsForTemplate = new ArrayList<>();
        for (Transaction t : lastTransactions) {
            Map<String, Object> map = new HashMap<>();
            map.put("description", t.getDescription());
            map.put("value", t.getValue());
            map.put("date", t.getDate());
            map.put("categoryName", t.getCategoryName());
            map.put("categoryType", t.getType()); 
            transactionsForTemplate.add(map);
        }

        Map<String, Object> model = new HashMap<>();
        model.put("user", user);
        model.put("currentBalance", currentBalance);
        model.put("totalIncome", totalIncome);
        model.put("totalExpense", totalExpense);
        model.put("lastTransactions", transactionsForTemplate);

        ctx.render("dashboard.html", model);
    };
}
