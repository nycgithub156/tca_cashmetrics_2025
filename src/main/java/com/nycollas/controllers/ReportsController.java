package com.nycollas.controllers;

import io.javalin.http.Handler;

public class ReportsController {
    public Handler get = ctx -> {
        ctx.render("reports.html");
    };
}