package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;
import redactedrice.universalrandomizer.testsupport.SimpleObject;
import redactedrice.universalrandomizer.userobjectapis.Getter;
import redactedrice.universalrandomizer.userobjectapis.MultiGetter;

class ArgParserIndexedGetterTests {

    @SuppressWarnings("unchecked")
    @Test
    void tryParseArgument() {
        ArgParserIndexedGetter testee = new ArgParserIndexedGetter();
        int testVal = 42;
        int testValIdx = 1;
        SimpleObject testObj = new SimpleObject("so1", testVal);
        testObj.list.add(5);
        testObj.list.add(testVal);

        MultiGetter<SimpleObject, Object> testGetter = SimpleObject::getListAtIdx;
        assertEquals(testVal,
                ((MultiGetter<Object, Object>) testee
                        .tryParseArgument(Response.is(testGetter), "anything").getValue())
                        .get(testObj, testValIdx));
        assertEquals(testVal,
                ((MultiGetter<Object, Object>) testee
                        .tryParseArgument(Response.is(testGetter.asGetter()), "anything")
                        .getValue()).get(testObj, testValIdx));
    }

    @SuppressWarnings("unchecked")
    @Test
    void tryParseNonNullArgument() {
        ArgParserIndexedGetter testee = new ArgParserIndexedGetter();
        String testPath = "getListAtIdx()";
        int testVal = 42;
        int testValIdx = 1;
        SimpleObject testObj = new SimpleObject("so1", testVal);
        testObj.list.add(5);
        testObj.list.add(testVal);

        assertEquals(testVal,
                ((MultiGetter<Object, Object>) testee
                        .tryParseNonNullArgument(Response.is(5), testPath).getValue())
                        .get(testObj, testValIdx));
        assertEquals(testVal,
                ((MultiGetter<Object, Object>) testee
                        .tryParseNonNullArgument(Response.notHandled(), testPath).getValue())
                        .get(testObj, testValIdx));

        Getter<SimpleObject, Object> testGetter = o -> o.intField;
        assertEquals(testVal,
                ((MultiGetter<Object, Object>) testee
                        .tryParseNonNullArgument(Response.is(testGetter), "anything").getValue())
                        .get(testObj, testValIdx));
    }

    @Test
    void expectedType() {
        ArgParserIndexedGetter testee = new ArgParserIndexedGetter();
        assertEquals(MultiGetter.class, testee.expectedType());
    }
}
