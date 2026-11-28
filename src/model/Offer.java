package model;

public class Offer {
    private String bankName;
    private String productName;
    private double minAmount;
    private double maxAmount;
    private int minMonths;
    private int maxMonths;
    private double yearRate;
    private int minAge;
    private int maxAge;
    private double minIncome;
    private boolean insuranceRequired;
    private boolean earlyRepayment;
    private double salaryCardDiscount; // на сколько процентов снижается ставка
    private int id;

    public Offer(String bankName, String productName, double minAmount, double maxAmount,
                 int minMonths, int maxMonths, double yearRate, int minAge, int maxAge,
                 double minIncome, boolean insuranceRequired, boolean earlyRepayment,
                 double salaryCardDiscount) {
        this.bankName = bankName;
        this.productName = productName;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.minMonths = minMonths;
        this.maxMonths = maxMonths;
        this.yearRate = yearRate;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.minIncome = minIncome;
        this.insuranceRequired = insuranceRequired;
        this.earlyRepayment = earlyRepayment;
        this.salaryCardDiscount = salaryCardDiscount;
    }

    public String getBankName() { return bankName; }
    public String getProductName() { return productName; }
    public double getYearRate() { return yearRate; }
    public int getMinAge() { return minAge; }
    public int getMaxAge() { return maxAge; }
    public double getMinIncome() { return minIncome; }
    public boolean isInsuranceRequired() { return insuranceRequired; }
    public boolean isEarlyRepayment() { return earlyRepayment; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // подходит ли предложение под нужную сумму и срок
    public boolean fits(double amount, int months) {
        return amount >= minAmount && amount <= maxAmount
                && months >= minMonths && months <= maxMonths;
    }

    // ставка для конкретного клиента (со скидкой, если есть зарплатная карта)
    public double getRateFor(Client client) {
        if (client.isHasSalaryCard()) {
            return yearRate - salaryCardDiscount;
        }
        return yearRate;
    }
}