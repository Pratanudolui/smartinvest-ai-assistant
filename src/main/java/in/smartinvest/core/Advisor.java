package in.smartinvest.core;

import java.util.*;
import java.util.regex.*;

/** Deterministic grounded answers, plus the guard for LLM answers. */
public final class Advisor {
    private static final Pattern UNITS = Pattern.compile("(?<!opp[-\\d]{0,4})(-?\\d[\\d,.]*)\\s*units?\\b");
    private static final Pattern NUMBER = Pattern.compile("\\d+(?:\\.\\d+)?");

    public static List<Opportunity> mentioned(String q, List<Opportunity> all) {
        String s = q.toLowerCase(Locale.ROOT);
        Map<String, String> words = Map.of("OPP-101", "101|cold|storage|bengaluru",
                "OPP-102", "102|whisky|whiskey|cask", "OPP-103", "103|film|movie|indie");
        var hits = all.stream()
                .filter(o -> Pattern.compile("\\b(" + words.getOrDefault(o.id(), o.id()) + ")").matcher(s).find())
                .toList();
        return hits.isEmpty() ? all : hits;
    }

    public static boolean asksForQuote(String q) {
        return UNITS.matcher(q.toLowerCase(Locale.ROOT)).find();
    }

    public static String facts(List<Opportunity> list) {
        var b = new StringBuilder();
        for (var o : list)
            b.append("%s %s: Rs %d a unit, %d units left, %d-%d%% expected return (period not specified), %s risk, %d-month lock-in. Exit: %s Warning: %s%n"
                    .formatted(o.id(), o.name(), o.unitPrice(), o.unitsLeft(), o.minReturn(), o.maxReturn(),
                            o.risk(), o.lockInMonths(), o.exitRule(), o.riskWarning()));
        return b.toString();
    }

    public static String warnings(List<Opportunity> list) {
        var b = new StringBuilder("\nRisks to know:\n");
        list.forEach(o -> b.append("- ").append(o.id()).append(": ").append(o.riskWarning()).append('\n'));
        return b.toString();
    }

    public static String answer(String q, List<Opportunity> all) {
        String s = q.toLowerCase(Locale.ROOT);
        var list = mentioned(q, all);
        var out = new StringBuilder();
        Matcher m = UNITS.matcher(s);
        if (m.find()) {
            String raw = m.group(1).replace(",", "");
            for (var o : list) {
                try {
                    var c = Calculator.quote(o, Integer.parseInt(raw));
                    out.append("%s: %d units cost Rs %d. Illustrative gain Rs %d to Rs %d. %s%n"
                            .formatted(o.id(), c.units(), c.totalCost(), c.returnLow(), c.returnHigh(), c.note()));
                } catch (NumberFormatException e) {
                    out.append(o.id()).append(": units must be a whole number.\n");
                } catch (IllegalArgumentException e) {
                    out.append(o.id()).append(": ").append(e.getMessage()).append('\n');
                }
            }
        } else if (s.matches("(?s).*\\b(exit|sell|withdraw|liquid|illiquid|lock|money back).*")) {
            list.forEach(o -> out.append("%s: %d-month lock-in. %s%n".formatted(o.id(), o.lockInMonths(), o.exitRule())));
        } else if (s.matches("(?s).*\\b(should i|best|recommend|better|compare|difference|risk|safe|lose|loss|return|guarantee|price|cost|available|left|tell|about|invest)\\w*.*")
                || list.size() < all.size()) {
            if (s.matches("(?s).*\\b(should i|best|recommend|better)\\b.*"))
                out.append("I can't give personal advice or pick for you. Here is a side-by-side view.\n");
            if (s.contains("guarantee")) out.append("No return here is guaranteed.\n");
            out.append(facts(list));
        } else {
            return "I don't have that information. I can only answer about the 3 listed opportunities: price, units, returns, risk, lock-in and exit.";
        }
        return out + warnings(list);
    }

    /** Accepts LLM text only if every number in it also appears in the facts. */
    public static boolean isGrounded(String llm, String facts) {
        if (llm == null || llm.isBlank()) return false;
        var allowed = numbers(facts);
        String lower = llm.toLowerCase(Locale.ROOT);
        return allowed.containsAll(numbers(llm))
                && !lower.matches("(?s).*(risk-free|no risk|guaranteed return|you should invest).*");
    }

    private static Set<String> numbers(String s) {
        var set = new HashSet<String>();
        var m = NUMBER.matcher(s.replaceAll("(?<=\\d),(?=\\d)", ""));
        while (m.find()) set.add(m.group());
        return set;
    }
}
