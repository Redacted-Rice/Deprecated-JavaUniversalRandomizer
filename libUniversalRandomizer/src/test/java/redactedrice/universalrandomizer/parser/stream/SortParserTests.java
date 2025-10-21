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

class SortParserTest {
    private ModularParser parser;
    private LiteralSupporter literalSupporter;
    private Grouper grouper;
    private SortParser testee;

    static final String NAME = SortParser.class.getSimpleName();
    static final String KEYWORD = "sort";
    static final String CHAINED_ARG = "from";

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
        List<Object> intList = List.of(1, 2, 3);
        List<Object> intListRev = List.of(3, 2, 1);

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
        List<SimpleObject> intList = SimpleObjectUtils.soList(3);
        List<SimpleObject> intListRev = new ArrayList<>(intList);
        Collections.reverse(intListRev);

        Getter<Object, Object> getInt = o -> ((SimpleObject) o).intField;
        Comparator<Object> revComparator = SortParser.comparatorForGetter(getInt, false);
        List<Object> resList = new ArrayList<>(intList);
        Collections.sort(resList, revComparator);
        assertIterableEquals(intListRev, resList);

        Comparator<Object> comparator = SortParser.comparatorForGetter(getInt, true);
        Collections.sort(resList, comparator);
        assertIterableEquals(intList, resList);

        // Bad arg should throw
        List<Object> badList = new ArrayList<>(List.of(new SimpleObject("bad", 1), 1));
        assertThrows(IllegalArgumentException.class, () -> {
            Collections.sort(badList, comparator);
        });
    }

    @Test
    void tryEvaluateObject() {
        List<SimpleObject> soList = SimpleObjectUtils.soList(5);
        List<SimpleObject> expectedList = new ArrayList<>(soList);
        Collections.reverse(expectedList);

        Getter<SimpleObject, Integer> intGetter = o -> o.intField;
        Map<String, Object> args = Map.of("from", soList.stream(), "by", intGetter, "order", false);
        Response<Object> result = testee.tryEvaluateObject(args);
        assertTrue(result.wasValueReturned());
        assertIterableEquals(expectedList, ((Stream<?>) result.getValue()).toList());

        Map<Integer, SimpleObject> soMap = new HashMap<>();
        for (SimpleObject so : soList) {
            soMap.put(so.intField, so);
        }
        List<Integer> expectedOrder = expectedList.stream().map(o -> o.intField).toList();

        args = Map.of("from", soMap, "by", "self", "order", false);
        result = testee.tryEvaluateObject(args);
        assertTrue(result.wasValueReturned());
        assertIterableEquals(expectedOrder, ((Map<?, ?>) result.getValue()).keySet());

        // Bad args are not allowed and don't need graceful handling
    }
}