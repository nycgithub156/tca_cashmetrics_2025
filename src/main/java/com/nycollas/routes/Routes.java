package com.nycollas.routes;

import com.nycollas.controllers.*;

import io.javalin.Javalin;

public class Routes {
    private LoginController loginController;
    private SignUpController signUpController;
    private DashboardController dashboardController;
    private AccountsController accountsController;
    private ProfileController profileController;

    public Routes() {
        this.loginController = new LoginController();
        this.signUpController = new SignUpController();
        this.dashboardController = new DashboardController();
        this.accountsController = new AccountsController();
        this.profileController = new ProfileController();
    }

    public void registerRoutes(Javalin app) {
        app.get("/", loginController.get);
        app.post("/login", loginController.post);
        app.get("/logout", loginController.logout);

        app.get("/signup", signUpController.get);
        app.post("/signup", signUpController.post);

        app.get("/dashboard", dashboardController.get);

        app.get("/accounts", accountsController.get);
        app.post("/accounts", accountsController.post);
        app.post("/accounts/{id}/select", accountsController.select);
        app.post("/accounts/{id}/delete", accountsController.delete);

        app.get("/profile", profileController.get);
        app.post("/profile/update", profileController.updateProfile);
    }
}