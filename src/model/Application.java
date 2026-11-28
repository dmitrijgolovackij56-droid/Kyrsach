package model;

public class Application {
    private int id;
    private String bankName;
    private String productName;
    private double amount;
    private int months;
    private double rate;
    private double monthly;
    private String status;
    private String createdAt;
    private String comment;

    public Application(int id, String bankName, String productName, double amount, int months,
                       double rate, double monthly, String status, String createdAt,
                       String comment) {
        this.id = id;
        this.bankName = bankName;
        this.productName = productName;
        this.amount = amount;
        this.months = months;
        this.rate = rate;
        this.monthly = monthly;
        this.status = status;
        this.createdAt = createdAt;
        this.comment = comment;
    }

    public int getId() { return id; }
    public String getBankName() { return bankName; }
    public String getProductName() { return productName; }
    public double getAmount() { return amount; }
    public int getMonths() { return months; }
    public double getRate() { return rate; }
    public double getMonthly() { return monthly; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
    public String getComment() { return comment; }
}