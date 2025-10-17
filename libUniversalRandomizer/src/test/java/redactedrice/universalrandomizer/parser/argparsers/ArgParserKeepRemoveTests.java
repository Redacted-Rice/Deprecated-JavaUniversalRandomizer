package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;

class ArgParserKeepRemoveTests {

    @Test
    void tryParseArgument() {
        ArgParserKeepRemove testee = new ArgParserKeepRemove();

        // Native types not allowed
        assertFalse(
                testee.tryParseArgument(Response.is(true), "doesn't matter").wasValueReturned());
        assertFalse(
                testee.tryParseArgument(Response.is(false), "doesn't matter").wasValueReturned());

        assertTrue((Boolean) testee.tryParseArgument(Response.is("keep"), "keep").getValue());
        assertFalse(
                (Boolean) testee.tryParseArgument(Response.notHandled(), "\"remove\"").getValue());
    }

    @Test
    void expectedType() {
        ArgParserKeepRemove testee = new ArgParserKeepRemove();
        assertNull(testee.nativeTypeOrNull());
    }
}
