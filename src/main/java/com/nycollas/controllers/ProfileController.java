package com.nycollas.controllers;

import io.javalin.http.Handler;

import java.util.HashMap;
import java.util.Map;

import com.nycollas.DAOs.UserDAOImpl;
import com.nycollas.models.interfaces.CategoryDAO;
import com.nycollas.models.interfaces.UserDAO;
import com.nycollas.models.Category;
import com.nycollas.models.User;
import com.nycollas.DAOs.CategoryDAOImpl;
import com.nycollas.models.enums.TransactionType;

public class ProfileController {
    private UserDAO userDAO = new UserDAOImpl();
    private CategoryDAO categoryDAO = new CategoryDAOImpl();

    public Handler get = ctx -> {
        Integer userId = ctx.sessionAttribute("userId");
        User user = userDAO.findUserById(userId);

        Map<String, Object> model = new HashMap<>();
        model.put("user", user);

        ctx.render("profile.html", model);
    };

    public Handler updateProfile = ctx -> {
        Integer userId = ctx.sessionAttribute("userId");
        User user = userDAO.findUserById(userId);

        String name = ctx.formParam("name");
        String email = ctx.formParam("email");
        String password = ctx.formParam("password");

        if (name != null && !name.isEmpty())
            user.setName(name);
        if (email != null && !email.isEmpty())
            user.setEmail(email);
        if (password != null && !password.isEmpty())
            user.setPassword(password);

        userDAO.updateUser(user);

        ctx.redirect("/dashboard");
    };

    public Handler createCategory = ctx -> {
        Integer accountId = ctx.sessionAttribute("accountId");
        String name = ctx.formParam("name");
        String type = ctx.formParam("type");

        Category category = new Category(name, false, TransactionType.valueOf(type.toUpperCase()), accountId);

        categoryDAO.createCategory(category);

        ctx.redirect("/dashboard");
    };
}
