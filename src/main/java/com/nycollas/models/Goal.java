package com.nycollas.models;

import java.time.LocalDate;

import com.nycollas.models.enums.GoalStatus;

public class Goal {
    private int id;
    private String description;
    private float targetValue;
    private float currentValue;
    private LocalDate dueDate;
    private GoalStatus status;
    private LocalDate createdAt;
    
    private int accountId;
    private int userId;

    public Goal(int id, String description, float targetValue, float currentValue, LocalDate dueDate, GoalStatus status, LocalDate createdAt, int accountId, int userId) {
        this.id = id;
        this.description = description;
        this.targetValue = targetValue;
        this.currentValue = currentValue;
        this.dueDate = dueDate;
        this.status = status;
        this.createdAt = createdAt;
        this.accountId = accountId;
        this.userId = userId;
    }

    public Goal(String description, float targetValue, LocalDate dueDate, int accountId, int userId) {
        this.description = description;
        this.targetValue = targetValue;
        this.dueDate = dueDate;
        this.accountId = accountId;
        this.userId = userId;
    }

    public Goal(String description, float targetValue, GoalStatus status, int accountId, int userId) {
        this.description = description;
        this.targetValue = targetValue;
        this.status = status;
        this.accountId = accountId;
        this.userId = userId;
    }

    public Goal(String description, float targetValue, float currentValue, LocalDate dueDate, GoalStatus status, LocalDate createdAt, int accountId, int userId) {
        this.description = description;
        this.targetValue = targetValue;
        this.currentValue = currentValue;
        this.dueDate = dueDate;
        this.status = status;
        this.createdAt = createdAt;
        this.accountId = accountId;
        this.userId = userId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public float getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(float targetValue) {
        this.targetValue = targetValue;
    }

    public float getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(float currentValue) {
        this.currentValue = currentValue;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public GoalStatus getStatus() {
        return status;
    }

    public void setStatus(GoalStatus status) {
        this.status = status;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

}