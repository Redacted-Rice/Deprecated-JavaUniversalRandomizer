package redactedrice.universalrandomizer.parser.argument;


import java.util.HashMap;
import java.util.Map;

import redactedrice.modularparser.literal.argumented.ArgParserStringEnum;
import redactedrice.universalrandomizer.condition.Comparison;

public class ArgParserComparable extends ArgParserStringEnum<Comparison> {
    public static final String TRUE_NAME = "keep";
    public static final String FALSE_NAME = "remove";

    public ArgParserComparable() {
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
