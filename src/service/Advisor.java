package service;

import model.Client;
import model.Offer;
import model.Result;

import java.util.ArrayList;

public class Advisor {

    public static ArrayList<Result> find(ArrayList<Offer> offers, Client client,
                                         double amount, int months) {
        ArrayList<Result> list = new ArrayList<>();

        // 1. отбрасываем неподходящие
        for (Offer o : offers) {
            if (!o.fits(amount, months)) {
                continue;
            }
            if (client.getAge() < o.getMinAge() || client.getAge() > o.getMaxAge()) {
                continue;
            }
            if (client.getIncome() < o.getMinIncome()) {
                continue;
            }
            if (o.isInsuranceRequired() && !client.isAgreeInsurance()) {
                continue;
            }
            double rate = o.getRateFor(client);
            double monthly = LoanCalculator.monthlyPayment(amount, rate, months);
            // платёж не должен быть больше половины дохода
            if (monthly > client.getIncome() * 0.5) {
                continue;
            }
            double over = LoanCalculator.overpayment(amount, rate, months);
            list.add(new Result(o, rate, monthly, over));
        }

        if (list.isEmpty()) {
            return list;
        }

        // 2. ищем лучшие значения среди оставшихся
        double minOver = list.get(0).getOverpayment();
        double minPay = list.get(0).getMonthly();
        for (Result r : list) {
            if (r.getOverpayment() < minOver) {
                minOver = r.getOverpayment();
            }
            if (r.getMonthly() < minPay) {
                minPay = r.getMonthly();
            }
        }

        // 3. веса зависят от того, что важнее клиенту
        double weightOver = 45;
        double weightPay = 45;
        if (client.getPriority() == 0) {
            weightOver = 30;
            weightPay = 60;
        } else if (client.getPriority() == 1) {
            weightOver = 60;
            weightPay = 30;
        }

        // 4. считаем баллы (максимум 100)
        for (Result r : list) {
            double score = 0;
            if (r.getOverpayment() > 0) {
                score += weightOver * minOver / r.getOverpayment();
            } else {
                score += weightOver;
            }
            score += weightPay * minPay / r.getMonthly();
            if (client.isWantsEarlyRepayment() && r.getOffer().isEarlyRepayment()) {
                score += 10;
            }
            r.setScore(score);
        }

        // 5. сортировка по убыванию баллов (пузырьком)
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - 1 - i; j++) {
                if (list.get(j).getScore() < list.get(j + 1).getScore()) {
                    Result tmp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, tmp);
                }
            }
        }
        return list;
    }
}