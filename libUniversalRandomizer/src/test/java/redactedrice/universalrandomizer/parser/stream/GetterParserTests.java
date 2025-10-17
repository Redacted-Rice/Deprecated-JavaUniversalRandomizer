package redactedrice.universalrandomizer.parser.stream;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.ModularParser;
import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.modularparser.literal.LiteralSupporter;
import redactedrice.universalrandomizer.parser.types.GetterParser;
import redactedrice.universalrandomizer.testsupport.SimpleObject;
import redactedrice.universalrandomizer.userobjectapis.Getter;

class GetterParserTests {
    private ModularParser parser;
    private LiteralSupporter literalSupporter;
    private Grouper grouper;
    private GetterParser testee;

    static final String NAME = GetterParser.class.getSimpleName();
    static final String KEYWORD = "getter";

    @BeforeEach
    void setup() {
        parser = mock(ModularParser.class);
        literalSupporter = mock(LiteralSupporter.class);
        grouper = mock(Grouper.class);

        when(parser.getSupporterOfType(LiteralSupporter.class)).thenReturn(literalSupporter);
        testee = new GetterParser(grouper);
        testee.setParser(parser);
        testee.setModuleRefs();
    }

    @Test
    void defaultGrouper() {
        BaseArgumentedChainableLiteral.setDefaultGrouper(grouper);
        assertEquals(grouper, BaseArgumentedChainableLiteral.getDefaultGrouper());
        GetterParser defaultGrouper = new GetterParser();
        assertEquals(grouper, defaultGrouper.getGrouper());

        // Set it back to null for other tests and test that constructor ensures not null
        BaseArgumentedChainableLiteral.setDefaultGrouper(null);
    }

    @Test
    void constructorSetModuleRefs() {
        assertEquals(NAME, testee.getName());
        assertEquals(KEYWORD, testee.getKeyword());
        assertEquals(1, testee.getArgsDef().getNumRequiredArgs());
        assertEquals("field", testee.getArgsDef().getRequiredArg(0));
        assertEquals(0, testee.getArgsDef().getNumOptionalArgs());
        assertEquals(literalSupporter, testee.getLiteralSupporter());
    }

    @SuppressWarnings("unchecked")
    @Test
    void tryEvaluateObject() {
        Map<String, Object> args = Map.of("field", "intField");
        Response<Object> result = testee.tryEvaluateObject(args);
        assertTrue(result.wasValueReturned());

        SimpleObject testObj = new SimpleObject("so1", 1);
        assertEquals(testObj.intField, ((Getter<Object, Object>) result.getValue()).get(testObj));
        assertNull(((Getter<Object, Object>) result.getValue()).get("some bad object"));
    }
}
