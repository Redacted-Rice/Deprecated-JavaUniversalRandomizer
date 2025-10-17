package redactedrice.universalrandomizer.parser.argparsers;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.Response;
import redactedrice.universalrandomizer.testsupport.SimpleObject;
import redactedrice.universalrandomizer.userobjectapis.MultiSetterNoReturn;
import redactedrice.universalrandomizer.userobjectapis.Setter;
import redactedrice.universalrandomizer.userobjectapis.SetterNoReturn;

class ArgParserSetterTests {

    @SuppressWarnings("unchecked")
    @Test
    void tryParseArgument() {
        ArgParserSetter testee = new ArgParserSetter();
        int startVal = 3;
        int testVal = 42;
        SimpleObject testObj = new SimpleObject("so1", startVal);

        SetterNoReturn<SimpleObject, Integer> testSetter = (o, v) -> o.intField = v;

        testObj.intField = startVal;
        assertTrue(((Setter<Object, Object>) testee
                .tryParseArgument(Response.is(testSetter), "anything").getValue())
                .setReturn(testObj, testVal));
        assertEquals(testVal, testObj.intField);

        testObj.intField = startVal;
        assertTrue(((Setter<Object, Object>) testee
                .tryParseArgument(Response.is(testSetter.asSetter()), "anything").getValue())
                .setReturn(testObj, testVal));
        assertEquals(testVal, testObj.intField);
    }

    @SuppressWarnings("unchecked")
    @Test
    void tryParseNonNullArgument() {
        ArgParserSetter testee = new ArgParserSetter();
        String testPath = "intField";
        int startVal = 3;
        int testVal = 42;
        SimpleObject testObj = new SimpleObject("so1", startVal);

        testObj.intField = startVal;
        assertTrue(
                ((Setter<Object, Object>) testee.tryParseNonNullArgument(Response.is(5), testPath)
                        .getValue()).setReturn(testObj, testVal));
        assertEquals(testVal, testObj.intField);

        testObj.intField = startVal;
        assertTrue(((Setter<Object, Object>) testee
                .tryParseNonNullArgument(Response.notHandled(), testPath).getValue())
                .setReturn(testObj, testVal));
        assertEquals(testVal, testObj.intField);

        // Try all 3 other types (Plain Setter already handled in tyParseArg
        testObj.intField = startVal;
        MultiSetterNoReturn<SimpleObject, Integer> testSetter = (o, v, i) -> o.intField = v;
        assertTrue(((Setter<Object, Object>) testee
                .tryParseNonNullArgument(Response.is(testSetter), "anything").getValue())
                .setReturn(testObj, testVal));
        assertEquals(testVal, testObj.intField);

        testObj.intField = startVal;
        assertTrue(((Setter<Object, Object>) testee
                .tryParseNonNullArgument(Response.is(testSetter.asMultiSetter()), "anything")
                .getValue()).setReturn(testObj, testVal));
        assertEquals(testVal, testObj.intField);

        testObj.intField = startVal;
        assertTrue(((Setter<Object, Object>) testee
                .tryParseNonNullArgument(Response.is(testSetter.asSetterNoReturn()), "anything")
                .getValue()).setReturn(testObj, testVal));
        assertEquals(testVal, testObj.intField);
    }

    @Test
    void expectedType() {
        ArgParserSetter testee = new ArgParserSetter();
        assertEquals(Setter.class, testee.expectedType());
    }

    @Test
    void parsePath() {
        String testPath = "intField";
        int startVal = 3;
        int testVal = 42;
        SimpleObject testObj = new SimpleObject("so1", testVal);
        assertTrue(ArgParserSetter.parsePath(testPath).getValue().setReturn(testObj, testVal));
        assertEquals(testVal, testObj.intField);

        testObj.intField = startVal;
        assertFalse(ArgParserSetter.parsePath("badPath").getValue().setReturn(testObj, testVal));
        assertEquals(startVal, testObj.intField);

        // Try a return false function
        testObj.intField = startVal;
        Setter<Object, Object> setter = ArgParserSetter.parsePath("setIntFieldReturn()").getValue();
        assertFalse(setter.setReturn(testObj, -42));
        assertEquals(startVal, testObj.intField);
        assertTrue(setter.setReturn(testObj, testVal));
        assertEquals(testVal, testObj.intField);
    }
}