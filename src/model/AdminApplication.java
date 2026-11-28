package model;

public class AdminApplication {
    private int id;
    private String createdAt;
    private String bankName;
    private String productName;
    private String clientName;
    private String clientPhone;
    private double amount;
    private int months;
    private double rate;
    private double monthly;
    private String status;
    private String comment;

    public AdminApplication(int id, String createdAt, String bankName, String productName,
                            String clientName, String clientPhone, double amount, int months,
                            double rate, double monthly, String status, String comment) {
        this.id = id;
        this.createdAt = createdAt;
        this.bankName = bankName;
        this.productName = productName;
        this.clientName = clientName;
        this.clientPhone = clientPhone;
        this.amount = amount;
        this.months = months;
        this.rate = rate;
        this.monthly = monthly;
        this.status = status;
        this.comment = comment;
    }

    public int getId() { return id; }
    public String getCreatedAt() { return createdAt; }
    public String getBankName() { return bankName; }
    public String getProductName() { return productName; }
    public String getClientName() { return clientName; }
    public String getClientPhone() { return clientPhone; }
    public double getAmount() { return amount; }
    public int getMonths() { return months; }
    public double getRate() { return rate; }
    public double getMonthly() { return monthly; }
    public String getStatus() { return status; }
    public String getComment() { return comment; }
}