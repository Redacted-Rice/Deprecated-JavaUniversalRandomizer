package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;

class ArgParserNaturalReverseTests {

    @Test
    void tryParseArgument() {
        ArgParserNaturalReverse testee = new ArgParserNaturalReverse();

        // Native types not allowed
        assertFalse(
                testee.tryParseArgument(Response.is(true), "doesn't matter").wasValueReturned());
        assertFalse(
                testee.tryParseArgument(Response.is(false), "doesn't matter").wasValueReturned());

        assertTrue((Boolean) testee.tryParseArgument(Response.is("natural"), "natural").getValue());
        assertFalse(
                (Boolean) testee.tryParseArgument(Response.notHandled(), "\"reverse\"").getValue());
    }

    @Test
    void expectedType() {
        ArgParserNaturalReverse testee = new ArgParserNaturalReverse();
        assertNull(testee.nativeTypeOrNull());
    }
}
