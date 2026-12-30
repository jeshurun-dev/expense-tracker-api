package com.ExpenseTracker.dto;

import java.util.List;

public class UserDetailsResponse {

    private int userId;
    private String name;
    private String email;
    private List<ExpenseResponse> expenses;

    public UserDetailsResponse(
            int userId,
            String name,
            String email,
            List<ExpenseResponse> expenses) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.expenses = expenses;
    }

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public List<ExpenseResponse> getExpenses() {
        return expenses;
    }
}