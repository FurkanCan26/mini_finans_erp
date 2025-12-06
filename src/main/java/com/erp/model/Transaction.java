package com.erp.model;

public class Transaction {

    private int id;
    private int cariId;
    private String type;
    private double amount;
    private String description;
    private String date;

    public Transaction(int id, int cariId, String type, double amount, String description, String date) {
        this.id = id;
        this.cariId = cariId;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }

    public int getId() { return id; }
    public int getCariId() { return cariId; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
}
