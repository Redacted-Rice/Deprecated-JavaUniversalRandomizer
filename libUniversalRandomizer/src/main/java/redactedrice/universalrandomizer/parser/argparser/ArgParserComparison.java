package redactedrice.universalrandomizer.parser.argparser;


import java.util.HashMap;
import java.util.Map;

import redactedrice.modularparser.literal.argumented.ArgParserStringEnum;
import redactedrice.universalrandomizer.condition.Comparison;

public class ArgParserComparison extends ArgParserStringEnum<Comparison> {
    public ArgParserComparison() {
        super(makeValuesMap());
    }

    protected static Map<String, Comparison> makeValuesMap() {
        Map<String, Comparison> map = new HashMap<>();
        for (Comparison c : Comparison.values()) {
            map.put(c.name(), c);           // "EQUAL" → EQUAL
            map.put(c.getSymbol(), c);      // "==" → EQUAL
        }
        return map;
    }

    @Override
    protected Class<?> expectedType() {
        return Comparison.class;
    }
}
