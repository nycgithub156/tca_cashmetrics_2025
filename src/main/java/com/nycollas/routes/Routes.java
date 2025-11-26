package com.nycollas.routes;

import com.nycollas.controllers.*;

import io.javalin.Javalin;

public class Routes {
    private LoginController loginController;
    private SignUpController signUpController;
    private DashboardController dashboardController;
    private AccountsController accountsController;
    private ProfileController profileController;
    private TransactionsController transactionsController;
    private ReportsController reportsController;
    private PlanningController planningController; 

    public Routes() {
        this.loginController = new LoginController();
        this.signUpController = new SignUpController();
        this.dashboardController = new DashboardController();
        this.accountsController = new AccountsController();
        this.profileController = new ProfileController();
        this.transactionsController = new TransactionsController();
        this.reportsController = new ReportsController();
        this.planningController = new PlanningController();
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

        app.get("/transactions", transactionsController.get);
        app.post("/transactions/new", transactionsController.transactionForm);
        app.post("/transactions/list", transactionsController.transactionsList);

        app.post("/categories/create", profileController.createCategory);

        app.get("/reports", reportsController.get);
        app.post("/reports/select", reportsController.periodSelect);

        app.get("/planning", planningController.get);
        app.post("/planning/goals/create", planningController.goalForm);
    }
}