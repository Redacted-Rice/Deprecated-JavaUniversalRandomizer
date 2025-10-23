package redactedrice.universalrandomizer.parser.stream;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import redactedrice.modularparser.core.ModularParser;
import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.LiteralSupporter;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.universalrandomizer.testsupport.SimpleObject;
import redactedrice.universalrandomizer.testsupport.SimpleObjectUtils;

class FlattenParserTests {
    private ModularParser parser;
    private LiteralSupporter literalSupporter;
    private Grouper grouper;
    private FlattenParser testee;

    static final String NAME = FlattenParser.class.getSimpleName();
    static final String KEYWORD = "flatten";
    static final String CHAINED_ARG = "from";

    static final List<Object> intList = List.of(0, 1, 2, 3, 4);
    static final List<Object> intListRev = List.of(4, 3, 2, 1, 0);
    static final List<Object> soList = new ArrayList<>(SimpleObjectUtils.soList(5));

    @BeforeEach
    void setup() {
        parser = mock(ModularParser.class);
        literalSupporter = mock(LiteralSupporter.class);
        grouper = mock(Grouper.class);

        when(parser.getSupporterOfType(LiteralSupporter.class)).thenReturn(literalSupporter);
        testee = new FlattenParser(grouper);
        testee.setParser(parser);
        testee.setModuleRefs();
    }

    @Test
    void defaultGrouper() {
        BaseArgumentedChainableLiteral.setDefaultGrouper(grouper);
        assertEquals(grouper, BaseArgumentedChainableLiteral.getDefaultGrouper());
        FlattenParser defaultGrouper = new FlattenParser();
        assertEquals(grouper, defaultGrouper.getGrouper());

        // Set it back to null for other tests and test that constructor ensures not null
        BaseArgumentedChainableLiteral.setDefaultGrouper(null);
    }

    @Test
    void constructorSetModuleRefs() {
        assertEquals(NAME, testee.getName());
        assertEquals(KEYWORD, testee.getKeyword());
        assertEquals(CHAINED_ARG, testee.getChainedArg());
        assertEquals(1, testee.getArgsDef().getNumRequiredArgs());
        assertEquals(CHAINED_ARG, testee.getArgsDef().getRequiredArg(0));
        assertEquals(0, testee.getArgsDef().getNumOptionalArgs());
        assertEquals(literalSupporter, testee.getLiteralSupporter());
    }

    @Test
    void tryEvaluateObject() {
        // Make the map ordered so we have a predictable order
        // after flattening
        Map<Integer, Object> soMap = new TreeMap<>();
        for (Object so : soList) {
            soMap.put(((SimpleObject) so).intField, so);
        }
        Map<String, Object> args = Map.of("from", soMap);
        Response<Object> result = testee.tryEvaluateObject(args);
        assertTrue(result.wasValueReturned());
        // TODO error. Here or in utils?
        List<?> asList = ((Stream<?>) result.getValue()).toList();
        assertIterableEquals(intList, asList);

        // Bad args are not allowed and don't need graceful handling
    }
}