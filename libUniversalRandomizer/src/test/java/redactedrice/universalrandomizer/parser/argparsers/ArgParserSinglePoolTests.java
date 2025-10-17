package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;
import redactedrice.universalrandomizer.pool.RandomizerSinglePool;
import redactedrice.universalrandomizer.pool.ReusePool;

class ArgParserSinglePoolTests {

    @Test
    void tryParseArgument() {
        ArgParserSinglePool testee = new ArgParserSinglePool();
        RandomizerSinglePool<?> pool = ReusePool.create(List.of("test", "vals"));

        assertEquals(pool, testee.tryParseArgument(Response.is(pool), "doesn't matter").getValue());
    }

    @Test
    void tryParseNonNullArgument() {
        ArgParserSinglePool testee = new ArgParserSinglePool();

        assertFalse(testee.tryParseNonNullArgument(Response.is(5), "doesn't matter")
                .wasValueReturned());
        assertFalse(testee.tryParseNonNullArgument(Response.notHandled(), "doesn't matter")
                .wasValueReturned());
        assertFalse(testee.tryParseNonNullArgument(Response.is("some string"), "doesn't matter")
                .wasValueReturned());
    }

    @Test
    void expectedType() {
        ArgParserSinglePool testee = new ArgParserSinglePool();
        assertEquals(RandomizerSinglePool.class, testee.expectedType());
    }
}
