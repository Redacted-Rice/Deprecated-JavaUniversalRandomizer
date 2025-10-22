package redactedrice.universalrandomizer.parser.stream;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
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

class ShuffleParserTests {
    private ModularParser parser;
    private LiteralSupporter literalSupporter;
    private Grouper grouper;
    private ShuffleParser testee;

    static final String NAME = ShuffleParser.class.getSimpleName();
    static final String KEYWORD = "shuffle";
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
        testee = new ShuffleParser(grouper);
        testee.setParser(parser);
        testee.setModuleRefs();
    }

    @Test
    void defaultGrouper() {
        BaseArgumentedChainableLiteral.setDefaultGrouper(grouper);
        assertEquals(grouper, BaseArgumentedChainableLiteral.getDefaultGrouper());
        ShuffleParser defaultGrouper = new ShuffleParser();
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
        Random mockRand = mock(Random.class);
        List<Object> expectedList = new ArrayList<>(soList);
        // For this return such that it will be reversed
        // Collections.rand use int, streamUtils.shuffle using nextLong
        // Due to how collection shuffles, we need this order to get reverse
        when(mockRand.nextInt(anyInt())).thenReturn(0, 1, 2, 1, 0);
        when(mockRand.nextLong()).thenReturn(5l, 4l, 3l, 2l, 1l);
        Collections.reverse(expectedList);

        // Set the random for the testee
        testee.setRandom(mockRand);

        Map<String, Object> args = Map.of("from", soList.stream());
        Response<Object> result = testee.tryEvaluateObject(args);
        assertTrue(result.wasValueReturned());
        List<?> asList = ((Stream<?>) result.getValue()).toList();
        assertIterableEquals(expectedList, asList);

        Map<Integer, Object> soMap = new HashMap<>();
        for (Object so : soList) {
            soMap.put(((SimpleObject) so).intField, so);
        }
        args = Map.of("from", soMap);
        result = testee.tryEvaluateObject(args);
        assertTrue(result.wasValueReturned());
        Set<?> asSet = ((Map<?, ?>) result.getValue()).keySet();
        assertIterableEquals(intListRev, asSet);

        // Bad args are not allowed and don't need graceful handling
    }
}