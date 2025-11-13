package com.nycollas;

import com.nycollas.config.AppConfig;
import com.nycollas.routes.Routes;

public class Main 
{
    public static void main( String[] args )
    {
        Routes routes = new Routes();
        AppConfig appConfig = new AppConfig();
        
        routes.registerRoutes(appConfig.iniciaApp());
    }
}