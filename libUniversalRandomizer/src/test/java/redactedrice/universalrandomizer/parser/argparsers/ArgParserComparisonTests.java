package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;
import redactedrice.universalrandomizer.condition.Comparison;

class ArgParserComparisonTests {

    @Test
    void makeValuesMap() {
        Map<String, Comparison> vals = ArgParserComparison.makeValuesMap();
        assertTrue(vals.containsKey("equal"));
        assertTrue(vals.containsKey("=="));
        assertTrue(vals.containsKey("not_equal"));
        assertTrue(vals.containsKey("not equal"));
        assertTrue(vals.containsKey("notequal"));
        assertTrue(vals.containsKey("!="));
    }

    @Test
    void tryParseArgument() {
        ArgParserComparison testee = new ArgParserComparison();

        assertEquals(Comparison.EQUAL, testee
                .tryParseArgument(Response.is(Comparison.EQUAL), "doesn't matter").getValue());

        assertEquals(Comparison.GREATER_THAN,
                testee.tryParseArgument(Response.notHandled(), "greater than").getValue());
        assertEquals(Comparison.GREATER_THAN,
                testee.tryParseArgument(Response.is(Comparison.GREATER_THAN), "doesn't matter")
                        .getValue());
    }

    @Test
    void tryParseNonNullArgument() {
        ArgParserComparison testee = new ArgParserComparison();

        assertFalse(testee.tryParseNonNullArgument(Response.notHandled(), "doesn't matter")
                .wasValueReturned());

        assertEquals(Comparison.EQUAL,
                testee.tryParseNonNullArgument(Response.notHandled(), "equal").getValue());
        assertEquals(Comparison.EQUAL,
                testee.tryParseNonNullArgument(Response.notHandled(), "==").getValue());
    }

    @Test
    void expectedType() {
        ArgParserComparison testee = new ArgParserComparison();
        assertEquals(Comparison.class, testee.nativeTypeOrNull());
    }
}
