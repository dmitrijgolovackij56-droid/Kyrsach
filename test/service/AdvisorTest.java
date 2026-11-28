package service;

import model.Client;
import model.Offer;
import model.Result;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class AdvisorTest {

    // предложение с широкими рамками, чтобы в тестах менять только нужное
    private Offer makeOffer(String bank, double rate, boolean insurance, boolean early) {
        return new Offer(bank, "Тест", 1000, 1000000, 3, 84, rate, 18, 70, 10000,
                insurance, early, 0);
    }

    // обычный клиент: 30 лет, доход 90000, согласен на страховку
    private Client makeClient() {
        return new Client(30, 90000, false, true, false, 2);
    }

    @Test
    public void offerWithRequiredInsuranceIsRemovedIfClientRefuses() {
        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(makeOffer("Со страховкой", 10, true, false));
        offers.add(makeOffer("Без страховки", 15, false, false));

        Client client = new Client(30, 90000, false, false, false, 2);
        ArrayList<Result> results = Advisor.find(offers, client, 100000, 24);

        assertEquals(1, results.size());
        assertEquals("Без страховки", results.get(0).getOffer().getBankName());
    }

    @Test
    public void tooYoungClientGetsNothing() {
        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(makeOffer("Банк", 10, false, false));

        Client client = new Client(17, 90000, false, true, false, 2);
        ArrayList<Result> results = Advisor.find(offers, client, 100000, 24);

        assertTrue(results.isEmpty());
    }

    @Test
    public void lowIncomeClientGetsNothing() {
        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(makeOffer("Банк", 10, false, false)); // нужен доход от 10000

        Client client = new Client(30, 5000, false, true, false, 2);
        ArrayList<Result> results = Advisor.find(offers, client, 1000, 12);

        assertTrue(results.isEmpty());
    }

    @Test
    public void paymentBiggerThanHalfOfIncomeIsRejected() {
        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(makeOffer("Банк", 12, false, false));

        // платёж по 100000 на 12 месяцев около 8885, а половина дохода всего 5500
        Client client = new Client(30, 11000, false, true, false, 2);
        ArrayList<Result> results = Advisor.find(offers, client, 100000, 12);

        assertTrue(results.isEmpty());
    }

    @Test
    public void amountOutsideOfferLimitsGetsNothing() {
        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(makeOffer("Банк", 10, false, false)); // максимум 1000000

        ArrayList<Result> results = Advisor.find(offers, makeClient(), 5000000, 24);

        assertTrue(results.isEmpty());
    }

    @Test
    public void cheaperOfferComesFirst() {
        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(makeOffer("Дорогой", 20, false, false));
        offers.add(makeOffer("Дешёвый", 10, false, false));

        ArrayList<Result> results = Advisor.find(offers, makeClient(), 100000, 24);

        assertEquals(2, results.size());
        assertEquals("Дешёвый", results.get(0).getOffer().getBankName());
    }

    @Test
    public void bestOfferGetsFullScoreWithoutBonus() {
        // веса переплаты и платежа всегда дают в сумме 90 баллов
        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(makeOffer("Дорогой", 20, false, false));
        offers.add(makeOffer("Дешёвый", 10, false, false));

        ArrayList<Result> results = Advisor.find(offers, makeClient(), 100000, 24);

        assertEquals(90.0, results.get(0).getScore(), 0.001);
    }

    @Test
    public void earlyRepaymentGivesBonusIfClientWantsIt() {
        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(makeOffer("Без досрочного", 12, false, false));
        offers.add(makeOffer("С досрочным", 12, false, true));

        Client client = new Client(30, 90000, false, true, true, 2);
        ArrayList<Result> results = Advisor.find(offers, client, 100000, 24);

        assertEquals("С досрочным", results.get(0).getOffer().getBankName());
        assertEquals(100.0, results.get(0).getScore(), 0.001);
    }

    @Test
    public void salaryCardLowersRate() {
        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(new Offer("Банк", "Тест", 1000, 1000000, 3, 84, 14.0, 18, 70, 10000,
                false, false, 2.0));

        Client withCard = new Client(30, 90000, true, true, false, 2);
        ArrayList<Result> results = Advisor.find(offers, withCard, 100000, 24);

        assertEquals(12.0, results.get(0).getRate(), 0.001);
    }

    @Test
    public void resultsAreSortedByScoreDescending() {
        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(makeOffer("А", 18, false, false));
        offers.add(makeOffer("Б", 11, false, false));
        offers.add(makeOffer("В", 15, false, false));

        ArrayList<Result> results = Advisor.find(offers, makeClient(), 100000, 24);

        for (int i = 0; i < results.size() - 1; i++) {
            assertTrue(results.get(i).getScore() >= results.get(i + 1).getScore());
        }
    }
}