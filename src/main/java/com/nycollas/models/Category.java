package com.nycollas.models;

import com.nycollas.models.enums.TransactionType;

public class Category {
    private int id;
    private String name;
    private boolean isDefault;
    private TransactionType type;
    private int accountId;

    public Category(String name, boolean isDefault, TransactionType type, int accountId) {
        this.name = name;
        this.isDefault = isDefault;
        this.type = type;
        this.accountId = accountId;
    }

    public Category(int id, String name, boolean isDefault, TransactionType type, int accountId) {
        this.id = id;
        this.name = name;
        this.isDefault = isDefault;
        this.type = type;
        this.accountId = accountId;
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

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }
}
