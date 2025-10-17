package redactedrice.universalrandomizer.parser.stream;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.ModularParser;
import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.LiteralSupporter;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.universalrandomizer.testsupport.SimpleObject;
import redactedrice.universalrandomizer.testsupport.SimpleObjectUtils;

class ForEachParserTest {
    private ModularParser parser;
    private LiteralSupporter literalSupporter;
    private Grouper grouper;
    private ForEachParser testee;

    static final String NAME = ForEachParser.class.getSimpleName();
    static final String KEYWORD = "foreach";
    static final String CHAINED_ARG = "from";

    @BeforeEach
    void setup() {
        parser = mock(ModularParser.class);
        literalSupporter = mock(LiteralSupporter.class);
        grouper = mock(Grouper.class);

        when(parser.getSupporterOfType(LiteralSupporter.class)).thenReturn(literalSupporter);
        testee = new ForEachParser(grouper);
        testee.setParser(parser);
        testee.setModuleRefs();
    }

    @Test
    void defaultGrouper() {
        BaseArgumentedChainableLiteral.setDefaultGrouper(grouper);
        assertEquals(grouper, BaseArgumentedChainableLiteral.getDefaultGrouper());
        ForEachParser defaultGrouper = new ForEachParser();
        assertEquals(grouper, defaultGrouper.getGrouper());

        // Set it back to null for other tests and test that constructor ensures not null
        BaseArgumentedChainableLiteral.setDefaultGrouper(null);
    }

    @Test
    void constructorSetModuleRefs() {
        assertEquals(NAME, testee.getName());
        assertEquals(KEYWORD, testee.getKeyword().toLowerCase());
        assertEquals(CHAINED_ARG, testee.getChainedArg());
        assertEquals(2, testee.getArgsDef().getNumRequiredArgs());
        assertEquals(CHAINED_ARG, testee.getArgsDef().getRequiredArg(0));
        assertEquals("do", testee.getArgsDef().getRequiredArg(1));
        assertEquals(0, testee.getArgsDef().getNumOptionalArgs());
        assertEquals(literalSupporter, testee.getLiteralSupporter());
    }

    @SuppressWarnings("unchecked")
    @Test
    void tryEvaluateObject_collection() {
        List<SimpleObject> soList = SimpleObjectUtils.soList(3);
        List<Integer> expectedInts = new LinkedList<>();
        String doArg = "Set (field intVal, to revCounter--)";

        for (int i = 0; i < soList.size(); i++) {
            int revCount = soList.size() - 1 - i;
            expectedInts.add(revCount);
            when(literalSupporter.evaluateChainedLiteral(soList.get(i), doArg))
                    .thenReturn(Response.is(revCount));
        }

        Map<String, Object> args = Map.of("from", soList, "do", doArg);
        Response<Object> result = testee.tryEvaluateObject(args);
        assertTrue(result.wasValueReturned());
        assertIterableEquals(expectedInts, (Collection<Object>) result.getValue());
    }

    @SuppressWarnings("unchecked")
    @Test
    void tryEvaluateObject_map() {
        List<SimpleObject> soList = SimpleObjectUtils.soList(3);
        Map<Integer, SimpleObject> soMap = new HashMap<>();
        List<Integer> expectedInts = new LinkedList<>();
        String doArg = "Selelct(where getValue) -> Set (field intVal, to revCounter--)";

        for (int i = 0; i < soList.size(); i++) {
            soMap.put(i, soList.get(i));
            int revCount = soList.size() - 1 - i;
            expectedInts.add(revCount);
        }
        for (Entry<Integer, SimpleObject> entry : soMap.entrySet()) {
            when(literalSupporter.evaluateChainedLiteral(entry, doArg))
                    .thenReturn(Response.is(soList.size() - 1 - entry.getKey()));
        }

        Map<String, Object> args = Map.of("from", soMap, "do", doArg);
        Response<Object> result = testee.tryEvaluateObject(args);
        assertTrue(result.wasValueReturned());
        assertIterableEquals(expectedInts, ((Map<String, Object>) result.getValue()).values());
    }
}