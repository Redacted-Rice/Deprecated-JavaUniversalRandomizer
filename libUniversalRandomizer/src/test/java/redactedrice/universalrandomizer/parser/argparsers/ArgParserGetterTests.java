package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;
import redactedrice.universalrandomizer.testsupport.SimpleObject;
import redactedrice.universalrandomizer.userobjectapis.Getter;
import redactedrice.universalrandomizer.userobjectapis.MultiGetter;

class ArgParserGetterTests {

    @SuppressWarnings("unchecked")
    @Test
    void tryParseArgument() {
        ArgParserGetter testee = new ArgParserGetter();
        int testVal = 42;
        SimpleObject testObj = new SimpleObject("so1", testVal);

        Getter<SimpleObject, Object> testGetter = o -> o.intField;
        assertEquals(testVal,
                ((Getter<Object, Object>) testee
                        .tryParseArgument(Response.is(testGetter), "anything").getValue())
                        .get(testObj));
        assertEquals(testVal,
                ((Getter<Object, Object>) testee
                        .tryParseArgument(Response.is(testGetter.asMultiGetter()), "anything")
                        .getValue()).get(testObj));
    }

    @SuppressWarnings("unchecked")
    @Test
    void tryParseNonNullArgument() {
        ArgParserGetter testee = new ArgParserGetter();
        String testPath = "intField";
        int testVal = 42;
        SimpleObject testObj = new SimpleObject("so1", testVal);

        assertEquals(testVal, ((Getter<Object, Object>) testee
                .tryParseNonNullArgument(Response.is(5), testPath).getValue()).get(testObj));
        assertEquals(testVal,
                ((Getter<Object, Object>) testee
                        .tryParseNonNullArgument(Response.notHandled(), testPath).getValue())
                        .get(testObj));

        MultiGetter<SimpleObject, Object> testGetter = (o, i) -> o.intField;
        assertEquals(testVal,
                ((Getter<Object, Object>) testee
                        .tryParseNonNullArgument(Response.is(testGetter), "anything").getValue())
                        .get(testObj));
    }

    @Test
    void expectedType() {
        ArgParserGetter testee = new ArgParserGetter();
        assertEquals(Getter.class, testee.expectedType());
    }

    @Test
    void parsePath() {
        String testPath = "intField";
        int testVal = 42;
        SimpleObject testObj = new SimpleObject("so1", testVal);
        assertEquals(testVal, ArgParserGetter.parsePath(testPath).getValue().get(testObj));
        assertNull(ArgParserGetter.parsePath("badPath").getValue().get(testObj));
    }
}
