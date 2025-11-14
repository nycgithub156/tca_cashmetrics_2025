package com.nycollas.models;

public class Account {
    private int id;
    private String name;
    private float currentBalance;
    private boolean isDefault;
    private int userId;

    public Account(int id, String name, float currentBalance, boolean isDefault, int userId) {
        this.id = id;
        this.name = name;
        this.currentBalance = currentBalance;
        this.isDefault = isDefault;
        this.userId = userId;
    }

    public Account(int id, String name, float currentBalance, int userId) {
        this.id = id;
        this.name = name;
        this.currentBalance = currentBalance;
        this.userId = userId;
    }

    public Account(String name, float currentBalance, boolean isDefault, int userId){
        this.name = name;
        this.currentBalance = currentBalance;
        this.isDefault = isDefault;
        this.userId = userId;
    }

    public Account(String name, float currentBalance, int userId) {
        this.name = name;
        this.currentBalance = currentBalance;
        this.userId = userId;
    }

    public Account(String name, int userId) {
        this.name = name;
        this.userId = userId;
    }

    public Account() {
        
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getCurrentBalance() {
        return currentBalance;
    }

    public void setCurrentBalance(float currentBalance) {
        this.currentBalance = currentBalance;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
