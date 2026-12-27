package in.smartinvest.core;

/** All money maths lives here. Whole rupees only; the LLM never calculates. */
public final class Calculator {
    public record Quote(String id, int units, long totalCost, long returnLow, long returnHigh, String note) {}

    public static Quote quote(Opportunity o, int units) {
        if (units < 1) throw new IllegalArgumentException("Units must be at least 1.");
        if (units > o.unitsLeft())
            throw new IllegalArgumentException("Only " + o.unitsLeft() + " units of " + o.id() + " are left.");
        long cost = Math.multiplyExact(o.unitPrice(), units);
        return new Quote(o.id(), units, cost, cost * o.minReturn() / 100, cost * o.maxReturn() / 100,
                "Illustrative gain at the stated rate. The period of the rate (yearly or total) is not specified. Not guaranteed.");
    }
}
