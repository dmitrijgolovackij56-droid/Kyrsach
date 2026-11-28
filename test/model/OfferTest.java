package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OfferTest {

    // сумма 10000-500000, срок 6-60 месяцев, ставка 14.5, скидка за карту 1.0
    private Offer makeOffer() {
        return new Offer("Банк", "Продукт", 10000, 500000, 6, 60, 14.5,
                21, 65, 20000, false, true, 1.0);
    }

    @Test
    public void fitsInsideLimits() {
        assertTrue(makeOffer().fits(20000, 24));
    }

    @Test
    public void fitsOnBoundaries() {
        Offer offer = makeOffer();
        assertTrue(offer.fits(10000, 6));
        assertTrue(offer.fits(500000, 60));
    }

    @Test
    public void doesNotFitTooSmallAmount() {
        assertFalse(makeOffer().fits(5000, 24));
    }

    @Test
    public void doesNotFitTooBigAmount() {
        assertFalse(makeOffer().fits(500001, 60));
    }

    @Test
    public void doesNotFitTooShortTerm() {
        assertFalse(makeOffer().fits(20000, 3));
    }

    @Test
    public void doesNotFitTooLongTerm() {
        assertFalse(makeOffer().fits(20000, 61));
    }

    @Test
    public void rateWithSalaryCardIsLower() {
        Client withCard = new Client(30, 90000, true, true, false, 2);
        assertEquals(13.5, makeOffer().getRateFor(withCard), 0.001);
    }

    @Test
    public void rateWithoutSalaryCardIsNormal() {
        Client withoutCard = new Client(30, 90000, false, true, false, 2);
        assertEquals(14.5, makeOffer().getRateFor(withoutCard), 0.001);
    }
}