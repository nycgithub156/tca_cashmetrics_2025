package com.nycollas.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import io.github.cdimascio.dotenv.Dotenv;

public class ConnectionFactory {
    Dotenv dotenv = Dotenv.load();

    private static ConnectionFactory instancia;
    private String nomeBanco = dotenv.get("DB_NAME");
    private String usuario = dotenv.get("DB_USER");
    private String senha = dotenv.get("DB_PASSWORD");
    private String destino = dotenv.get("DB_HOST");
    private Integer porta = Integer.valueOf(dotenv.get("DB_PORT"));

    // Garante que ninguém mais consiga chamar o new
    private ConnectionFactory() {
    }

    public static ConnectionFactory getInstancia() {
        if (instancia == null) {
            instancia = new ConnectionFactory();
        }
        return instancia;
    }

    public Connection getConexao() {
        try {
            String url = "jdbc:mysql://" + destino + ":" + porta + "/" + nomeBanco + "?user=" + usuario + "&password="
                    + senha;
            return DriverManager.getConnection(url);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao tentar conectar com o banco de dados", e);
        }
    }
}