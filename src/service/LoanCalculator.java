package service;

import java.util.ArrayList;

public class LoanCalculator {

    // ежемесячный платёж (аннуитетный)
    public static double monthlyPayment(double amount, double yearRate, int months) {
        double monthRate = yearRate / 100 / 12;
        if (monthRate == 0) {
            return amount / months;
        }
        double k = Math.pow(1 + monthRate, months);
        return amount * monthRate * k / (k - 1);
    }

    // сколько всего придётся отдать
    public static double totalPayment(double amount, double yearRate, int months) {
        return monthlyPayment(amount, yearRate, months) * months;
    }

    // переплата
    public static double overpayment(double amount, double yearRate, int months) {
        return totalPayment(amount, yearRate, months) - amount;
    }

    // график платежей
    // каждая строка: {номер месяца, платёж, проценты, основной долг, остаток долга}
    public static ArrayList<double[]> schedule(double amount, double yearRate, int months) {
        ArrayList<double[]> rows = new ArrayList<>();
        double payment = monthlyPayment(amount, yearRate, months);
        double monthRate = yearRate / 100 / 12;
        double balance = amount;

        for (int i = 1; i <= months; i++) {
            double interest = balance * monthRate;
            double principal = payment - interest;
            balance = balance - principal;
            if (i == months) {
                balance = 0; // убираем копейки, которые набежали от округления
            }
            rows.add(new double[]{i, payment, interest, principal, balance});
        }
        return rows;
    }
}