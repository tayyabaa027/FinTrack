package com.example.personalexpensetracker;

public class Expense {

    public static final String TYPE_EXPENSE = "Expense";
    public static final String TYPE_INCOME = "Income";

    // Unique ID, used to edit or delete the correct record
    private final String id;
    private String title;
    private String category;
    private double amount;
    private String date;
    private String type;

    public Expense(String id, String title, String category,
                   double amount, String date, String type) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.type = type;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
    public String getType() { return type; }

    public boolean isIncome() {
        return TYPE_INCOME.equals(type);
    }

    public void setTitle(String title) { this.title = title; }
    public void setCategory(String category) { this.category = category; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setDate(String date) { this.date = date; }
    public void setType(String type) { this.type = type; }
}