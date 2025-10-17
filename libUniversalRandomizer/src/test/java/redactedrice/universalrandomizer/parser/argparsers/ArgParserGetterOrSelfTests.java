package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;
import redactedrice.universalrandomizer.testsupport.SimpleObject;
import redactedrice.universalrandomizer.userobjectapis.Getter;
import redactedrice.universalrandomizer.userobjectapis.MultiGetter;

class ArgParserGetterOrSelfTests {

    @SuppressWarnings("unchecked")
    @Test
    void tryParseArgument() {
        ArgParserGetterOrSelf testee = new ArgParserGetterOrSelf();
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
        assertEquals(testObj, ((Getter<Object, Object>) testee
                .tryParseArgument(Response.is("self"), "self").getValue()).get(testObj));
    }

    @SuppressWarnings("unchecked")
    @Test
    void tryParseNonNullArgument() {
        ArgParserGetterOrSelf testee = new ArgParserGetterOrSelf();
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

        assertEquals(testObj, ((Getter<Object, Object>) testee
                .tryParseArgument(Response.is("self"), "self").getValue()).get(testObj));
        assertEquals(testObj, ((Getter<Object, Object>) testee
                .tryParseArgument(Response.is("\"self\""), "self").getValue()).get(testObj));
        assertEquals(testObj, ((Getter<Object, Object>) testee
                .tryParseArgument(Response.notHandled(), "self").getValue()).get(testObj));
        assertEquals(testObj, ((Getter<Object, Object>) testee
                .tryParseArgument(Response.notHandled(), "self").getValue()).get(testObj));
    }

    @Test
    void expectedType() {
        ArgParserGetterOrSelf testee = new ArgParserGetterOrSelf();
        assertEquals(Getter.class, testee.expectedType());
    }
}
