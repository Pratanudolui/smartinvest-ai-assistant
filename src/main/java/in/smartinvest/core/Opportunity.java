package in.smartinvest.core;

public record Opportunity(String id, String name, long unitPrice, int unitsLeft, int minReturn,
        int maxReturn, String risk, int lockInMonths, String exitRule, String riskWarning) {}
