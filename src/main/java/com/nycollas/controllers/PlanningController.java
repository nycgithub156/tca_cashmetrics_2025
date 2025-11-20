package com.nycollas.controllers;

import io.javalin.http.Handler;

import java.time.LocalDate;

import com.nycollas.DAOs.GoalDAOImpl;
import com.nycollas.models.interfaces.GoalDAO;
import com.nycollas.models.Goal;

public class PlanningController {
    private GoalDAO goalDAO = new GoalDAOImpl();

    public Handler get = ctx -> {
        ctx.render("planning.html");
    };

    public Handler goalForm = ctx -> {
        Integer userId = ctx.sessionAttribute("userId");
        Integer accountId = ctx.sessionAttribute("accountId");

        String description = ctx.formParam("description");
        float targetValue = Float.parseFloat(ctx.formParam("target_value"));
        
        String dueDateParam = ctx.formParam("due_date");

        LocalDate dueDate = (dueDateParam == null || dueDateParam.isEmpty())
                ? null
                : LocalDate.parse(dueDateParam);

        Goal goal = new Goal(description, targetValue, dueDate, accountId, userId);
        goalDAO.createGoal(goal);

        ctx.redirect("/dashboard");
    };
}