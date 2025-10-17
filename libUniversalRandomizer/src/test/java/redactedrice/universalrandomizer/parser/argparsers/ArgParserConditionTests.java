package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;
import redactedrice.universalrandomizer.userobjectapis.Condition;

class ArgParserConditionTests {

    @Test
    void tryParseArgument() {
        ArgParserCondition testee = new ArgParserCondition();
        Comparable<?> comparable = 5;

        assertEquals(comparable,
                testee.tryParseArgument(Response.is(comparable), "doesn't matter").getValue());
    }

    @Test
    void tryParseNonNullArgument() {
        ArgParserCondition testee = new ArgParserCondition();

        assertFalse(testee.tryParseNonNullArgument(Response.is(5), "doesn't matter")
                .wasValueReturned());
        assertFalse(testee.tryParseNonNullArgument(Response.notHandled(), "doesn't matter")
                .wasValueReturned());
        assertFalse(testee.tryParseNonNullArgument(Response.is("some string"), "doesn't matter")
                .wasValueReturned());
    }

    @Test
    void expectedType() {
        ArgParserCondition testee = new ArgParserCondition();
        assertEquals(Condition.class, testee.expectedType());
    }
}
