package com.nycollas.controllers;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.nycollas.DAOs.CategoryDAOImpl;
import com.nycollas.DAOs.TransactionDAOImpl;
import com.nycollas.models.Category;
import com.nycollas.models.interfaces.CategoryDAO;
import com.nycollas.models.interfaces.TransactionDAO;


import io.javalin.http.Handler;

public class ReportsController {
    private CategoryDAOImpl categoryDAO = new CategoryDAOImpl();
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

        int monthsForQuery = (months == 0) ? 5000 : months;

        List<Map<String, Object>> distribution = transactionDAO.getDistribution(userId, accountId, monthsForQuery);
        List<Category> categories = categoryDAO.findCategoriesByAccountId(accountId);

        Map<String, Object> model = new HashMap<>();
        model.put("distribution", distribution);
        model.put("categories", categories);
        model.put("months", months); 
        model.put("accountId", accountId);

        ctx.render("reports.html", model);
    };

    public Handler periodSelect = ctx -> {
        String monthsParam = ctx.formParam("months");
        
        if (monthsParam == null) monthsParam = "0";
        
        ctx.redirect("/reports?months=" + monthsParam);
    };
}