package model;

public class Result {
    private Offer offer;
    private double rate;
    private double monthly;
    private double overpayment;
    private double score;

    public Result(Offer offer, double rate, double monthly, double overpayment) {
        this.offer = offer;
        this.rate = rate;
        this.monthly = monthly;
        this.overpayment = overpayment;
    }

    public Offer getOffer() { return offer; }
    public double getRate() { return rate; }
    public double getMonthly() { return monthly; }
    public double getOverpayment() { return overpayment; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}