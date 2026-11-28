package model;

public class Client {
    private int age;
    private double income;
    private boolean hasSalaryCard;
    private boolean agreeInsurance;
    private boolean wantsEarlyRepayment;
    private int priority; // 0 - маленький платёж, 1 - маленькая переплата, 2 - баланс

    public Client(int age, double income, boolean hasSalaryCard, boolean agreeInsurance,
                  boolean wantsEarlyRepayment, int priority) {
        this.age = age;
        this.income = income;
        this.hasSalaryCard = hasSalaryCard;
        this.agreeInsurance = agreeInsurance;
        this.wantsEarlyRepayment = wantsEarlyRepayment;
        this.priority = priority;
    }

    public int getAge() { return age; }
    public double getIncome() { return income; }
    public boolean isHasSalaryCard() { return hasSalaryCard; }
    public boolean isAgreeInsurance() { return agreeInsurance; }
    public boolean isWantsEarlyRepayment() { return wantsEarlyRepayment; }
    public int getPriority() { return priority; }
}