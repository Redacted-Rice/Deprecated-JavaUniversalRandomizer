package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;

class ArgParserStreamOrGroupTests {

    @Test
    void preparseEvaluate() {
        ArgParserStreamOrGroup testee = new ArgParserStreamOrGroup();
        assertTrue(testee.preparseEvaluate("anything").wasNotHandled());
    }

    @Test
    void tryParseArgument() {
        ArgParserStreamOrGroup testee = new ArgParserStreamOrGroup();
        Stream<?> stream = Stream.of("some", "stuff");
        Map<?, Stream<?>> group = Map.of(1, stream, 2, Stream.of("other", "things"));

        assertEquals(stream,
                testee.tryParseArgument(Response.is(stream), "doesn't matter").getValue());
        assertEquals(group,
                testee.tryParseArgument(Response.is(group), "doesn't matter").getValue());

        // Not a stream
        assertFalse(testee.tryParseArgument(Response.is("some value"), "doesn't matter")
                .wasValueReturned());
        assertFalse(testee.tryParseArgument(Response.is(List.of(1, 2, 3)), "doesn't matter")
                .wasValueReturned());
        // Not a group
        assertFalse(
                testee.tryParseArgument(Response.is(Map.of(1, "val", 2, "val2")), "doesn't matter")
                        .wasValueReturned());

        assertFalse(testee.tryParseArgument(Response.notHandled(), "doesn't matter")
                .wasValueReturned());
    }
}
