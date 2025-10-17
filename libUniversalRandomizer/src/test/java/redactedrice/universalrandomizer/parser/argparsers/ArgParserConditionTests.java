package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;
import redactedrice.universalrandomizer.condition.Comparison;
import redactedrice.universalrandomizer.condition.SimpleCondition;
import redactedrice.universalrandomizer.testsupport.SimpleObject;
import redactedrice.universalrandomizer.userobjectapis.Condition;

class ArgParserConditionTests {

    @Test
    void tryParseArgument() {
        ArgParserCondition testee = new ArgParserCondition();
        Condition<SimpleObject> condition = SimpleCondition.create(o -> o.intField,
                Comparison.EQUAL, 42);

        assertEquals(condition,
                testee.tryParseArgument(Response.is(condition), "doesn't matter").getValue());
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
