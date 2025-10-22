package redactedrice.universalrandomizer.parser.stream;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import redactedrice.universalrandomizer.userobjectapis.Getter;

class SortParserTests {
    private ModularParser parser;
    private LiteralSupporter literalSupporter;
    private Grouper grouper;
    private SortParser testee;

    static final String NAME = SortParser.class.getSimpleName();
    static final String KEYWORD = "sort";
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
        testee = new SortParser(grouper);
        testee.setParser(parser);
        testee.setModuleRefs();
    }

    @Test
    void defaultGrouper() {
        BaseArgumentedChainableLiteral.setDefaultGrouper(grouper);
        assertEquals(grouper, BaseArgumentedChainableLiteral.getDefaultGrouper());
        SortParser defaultGrouper = new SortParser();
        assertEquals(grouper, defaultGrouper.getGrouper());

        // Set it back to null for other tests and test that constructor ensures not null
        BaseArgumentedChainableLiteral.setDefaultGrouper(null);
    }

    @Test
    void constructorSetModuleRefs() {
        assertEquals(NAME, testee.getName());
        assertEquals(KEYWORD, testee.getKeyword());
        assertEquals(CHAINED_ARG, testee.getChainedArg());
        assertEquals(2, testee.getArgsDef().getNumRequiredArgs());
        assertEquals(CHAINED_ARG, testee.getArgsDef().getRequiredArg(0));
        assertEquals("by", testee.getArgsDef().getRequiredArg(1));
        assertEquals(1, testee.getArgsDef().getNumOptionalArgs());
        assertEquals("order", testee.getArgsDef().getOptionalArg(0));
        assertEquals(literalSupporter, testee.getLiteralSupporter());
    }

    @Test
    void comparatorForSelf_handleOrder() {
        Comparator<Object> revComparator = SortParser.comparatorForSelf(false);
        List<Object> resList = new ArrayList<>(intList);
        Collections.sort(resList, revComparator);
        assertIterableEquals(intListRev, resList);

        Comparator<Object> comparator = SortParser.comparatorForSelf(true);
        Collections.sort(resList, comparator);
        assertIterableEquals(intList, resList);

        // Bad arg should throw
        List<Object> badList = new ArrayList<>(List.of(new SimpleObject("bad", 1), 1));
        assertThrows(IllegalArgumentException.class, () -> {
            Collections.sort(badList, comparator);
        });
    }

    @Test
    void comparatorForGetter() {
        List<Object> expectedList = new ArrayList<>(soList);
        Collections.reverse(expectedList);

        Getter<Object, Object> getInt = o -> ((SimpleObject) o).intField;
        Comparator<Object> revComparator = SortParser.comparatorForGetter(getInt, false);
        List<Object> resList = new ArrayList<>(soList);
        Collections.sort(resList, revComparator);
        assertIterableEquals(expectedList, resList);

        Comparator<Object> comparator = SortParser.comparatorForGetter(getInt, true);
        Collections.sort(resList, comparator);
        assertIterableEquals(soList, resList);

        // Bad arg should throw
        List<Object> badList = new ArrayList<>(List.of(new SimpleObject("bad", 1), 1));
        assertThrows(IllegalArgumentException.class, () -> {
            Collections.sort(badList, comparator);
        });
    }

    @Test
    void tryEvaluateObject() {
        List<Object> expectedList = new ArrayList<>(soList);
        Collections.reverse(expectedList);

        Getter<SimpleObject, Integer> intGetter = o -> o.intField;
        Map<String, Object> args = Map.of("from", soList.stream(), "by", intGetter, "order", false);
        Response<Object> result = testee.tryEvaluateObject(args);
        assertTrue(result.wasValueReturned());
        assertIterableEquals(expectedList, ((Stream<?>) result.getValue()).toList());

        Map<Integer, Object> soMap = new HashMap<>();
        for (Object so : soList) {
            soMap.put(((SimpleObject) so).intField, so);
        }
        List<Integer> expectedOrder = expectedList.stream().map(o -> ((SimpleObject) o).intField)
                .toList();

        args = Map.of("from", soMap, "by", "self", "order", false);
        result = testee.tryEvaluateObject(args);
        assertTrue(result.wasValueReturned());
        assertIterableEquals(expectedOrder, ((Map<?, ?>) result.getValue()).keySet());

        // Bad args are not allowed and don't need graceful handling
    }

    @Test
    void evaluateStream() {
        Response<Object> result = testee.evaluateStream(intList.stream(), "self", false);
        assertIterableEquals(intListRev, ((Stream<?>) result.getValue()).toList());

        List<Object> expectedList = new ArrayList<>(soList);
        Collections.reverse(expectedList);
        Getter<Object, Object> getInt = o -> ((SimpleObject) o).intField;
        result = testee.evaluateStream(soList.stream(), getInt, false);
        assertIterableEquals(expectedList, ((Stream<?>) result.getValue()).toList());
    }

    @Test
    void evaluateMap() {
        Map<Object, Object> soMap = new HashMap<>();
        Map<Object, Object> doubleSoMap = new HashMap<>();
        for (Object so : soList) {
            soMap.put(((SimpleObject) so).intField, so);
            doubleSoMap.put(so, so);
        }

        Response<Object> result = testee.evaluateMap(soMap, "self", false);
        assertIterableEquals(intListRev, ((Map<?, ?>) result.getValue()).keySet());

        List<Object> expectedList = new ArrayList<>(soList);
        Collections.reverse(expectedList);
        Getter<Object, Object> getInt = o -> ((SimpleObject) o).intField;
        result = testee.evaluateMap(doubleSoMap, getInt, false);
        assertIterableEquals(expectedList, ((Map<?, ?>) result.getValue()).keySet());
    }
}