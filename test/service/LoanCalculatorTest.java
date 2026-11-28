package service;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class LoanCalculatorTest {

    @Test
    public void monthlyPaymentKnownValue() {
        // 100000 под 12% годовых на 12 месяцев: платёж около 8884,88
        double payment = LoanCalculator.monthlyPayment(100000, 12, 12);
        assertEquals(8884.88, payment, 0.01);
    }

    @Test
    public void monthlyPaymentZeroRate() {
        // без процентов просто делим сумму на месяцы
        double payment = LoanCalculator.monthlyPayment(12000, 0, 12);
        assertEquals(1000.0, payment, 0.001);
    }

    @Test
    public void overpaymentKnownValue() {
        double over = LoanCalculator.overpayment(100000, 12, 12);
        assertEquals(6618.55, over, 0.01);
    }

    @Test
    public void higherRateMeansBiggerOverpayment() {
        double cheap = LoanCalculator.overpayment(100000, 10, 24);
        double expensive = LoanCalculator.overpayment(100000, 20, 24);
        assertTrue(expensive > cheap);
    }

    @Test
    public void scheduleHasRowForEachMonth() {
        ArrayList<double[]> rows = LoanCalculator.schedule(100000, 12, 24);
        assertEquals(24, rows.size());
    }

    @Test
    public void scheduleFirstMonthInterest() {
        // в первый месяц проценты считаются от всей суммы: 100000 * 1% = 1000
        ArrayList<double[]> rows = LoanCalculator.schedule(100000, 12, 12);
        assertEquals(1000.0, rows.get(0)[2], 0.001);
    }

    @Test
    public void scheduleEndsWithZeroBalance() {
        ArrayList<double[]> rows = LoanCalculator.schedule(100000, 12, 12);
        double lastBalance = rows.get(rows.size() - 1)[4];
        assertEquals(0.0, lastBalance, 0.001);
    }

    @Test
    public void scheduleRepaysWholeAmount() {
        // сумма основного долга по всем месяцам должна равняться сумме кредита
        ArrayList<double[]> rows = LoanCalculator.schedule(100000, 12, 12);
        double sum = 0;
        for (double[] row : rows) {
            sum = sum + row[3];
        }
        assertEquals(100000.0, sum, 0.01);
    }
}