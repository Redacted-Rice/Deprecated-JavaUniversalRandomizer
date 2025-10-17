package redactedrice.universalrandomizer.parser.argparsers;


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
            map.put(c.name().toLowerCase(), c);  // "not_equal" -> NOT_EQUAL
            if (c.name().contains("_")) {
                map.put(c.name().replace("_", " ").toLowerCase(), c); // "not equal" -> NOT_EQUAL
                map.put(c.name().replace("_", "").toLowerCase(), c); // "notequal" -> NOT_EQUAL
            }
            map.put(c.getSymbol(), c);      // "!=" -> NOT_EQUAL
        }
        return map;
    }

    @Override
    public Class<?> nativeTypeOrNull() {
        return Comparison.class;
    }
}
