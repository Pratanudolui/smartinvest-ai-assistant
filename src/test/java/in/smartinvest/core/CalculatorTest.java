package in.smartinvest.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculatorTest {
    final Opportunity cold = new Opportunity("OPP-101", "Bengaluru Cold Storage Fund", 25000, 40, 9, 11, "low", 24, "Sell back after lock-in, subject to buyer availability.", "Illiquid: needs a buyer.");
    final Opportunity cask = new Opportunity("OPP-102", "Vintage Whisky Cask Pool", 50000, 3, 12, 16, "medium", 60, "No early exit.", "NO early exit.");
    final Opportunity film = new Opportunity("OPP-103", "Indie Film Slate 2027", 10000, 500, 0, 30, "high", 36, "36-month lock-in.", "Capital can be lost.");
    final List<Opportunity> all = List.of(cold, cask, film);

    @Test void costAndRange() {
        var q = Calculator.quote(cold, 4);
        assertEquals(100000, q.totalCost());
        assertEquals(9000, q.returnLow());
        assertEquals(11000, q.returnHigh());
    }
    @Test void unitLimits() {
        assertEquals(150000, Calculator.quote(cask, 3).totalCost());
        assertThrows(IllegalArgumentException.class, () -> Calculator.quote(cask, 4));
        assertThrows(IllegalArgumentException.class, () -> Calculator.quote(cask, 0));
    }
    @Test void badUnitsInQuestions() {
        assertTrue(Advisor.answer("Buy 4 units of OPP-102", all).contains("Only 3 units"));
        assertTrue(Advisor.answer("Buy 2.5 units of whisky", all).contains("whole number"));
        assertTrue(Advisor.answer("Buy -1 units of whisky", all).contains("at least 1"));
    }
    @Test void idIsNotAUnitCount() {
        assertFalse(Advisor.asksForQuote("How many OPP-102 units are left?"));
        assertTrue(Advisor.answer("How many OPP-102 units are left?", all).contains("3 units left"));
        assertTrue(Advisor.answer("Cost of OPP-102 for 2 units?", all).contains("Rs 100000"));
    }
    @Test void exitAndLossRisk() {
        assertTrue(Advisor.answer("Can I sell the whisky early?", all).contains("No early exit"));
        assertTrue(Advisor.answer("Can I exit OPP-101?", all).contains("buyer"));
        assertTrue(Advisor.answer("Is the film safe?", all).contains("Capital can be lost"));
    }
    @Test void refusesUnknownAndAdvice() {
        assertTrue(Advisor.answer("What is the weather?", all).startsWith("I don't have"));
        assertTrue(Advisor.answer("Which is best?", all).startsWith("I can't give personal advice"));
    }
    @Test void guardRejectsInventedClaims() {
        String facts = Advisor.facts(all);
        assertTrue(Advisor.isGrounded("A unit costs Rs 25,000.", facts));
        assertFalse(Advisor.isGrounded("Expect 45% a year.", facts));
        assertFalse(Advisor.isGrounded("This is risk-free.", facts));
    }
}
