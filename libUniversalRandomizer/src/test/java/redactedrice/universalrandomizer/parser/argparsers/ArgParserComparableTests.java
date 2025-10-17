package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;

class ArgParserComparableTests {

    @Test
    void tryParseArgument() {
        ArgParserComparable testee = new ArgParserComparable();
        Comparable<?> comparable = 5;

        assertEquals(comparable,
                testee.tryParseArgument(Response.is(comparable), "doesn't matter").getValue());
    }

    @Test
    void tryParseNonNullArgument() {
        ArgParserComparable testee = new ArgParserComparable();

        assertFalse(testee.tryParseNonNullArgument(Response.is(5), "doesn't matter")
                .wasValueReturned());
        assertFalse(testee.tryParseNonNullArgument(Response.notHandled(), "doesn't matter")
                .wasValueReturned());
        assertFalse(testee.tryParseNonNullArgument(Response.is("some string"), "doesn't matter")
                .wasValueReturned());
    }

    @Test
    void expectedType() {
        ArgParserComparable testee = new ArgParserComparable();
        assertEquals(Comparable.class, testee.expectedType());
    }
}
