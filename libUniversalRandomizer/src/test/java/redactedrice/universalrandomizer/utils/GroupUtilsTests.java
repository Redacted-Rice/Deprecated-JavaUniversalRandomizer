package redactedrice.universalrandomizer.utils;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import redactedrice.universalrandomizer.testsupport.SimpleObject;
import redactedrice.universalrandomizer.testsupport.SimpleObjectUtils;

class GroupUtilsTests {

    private static final String[] KEYS = new String[] {"a", "z", "k"};
    private static final int ENTRIES_PER_KEY = 3;

    @Test
    void shuffle() {
        Random rand = mock(Random.class);
        when(rand.nextLong()).thenReturn(3L, 2L, 1L, 0L);

        // pass rand, null, and seed
        List<Integer> list = Arrays.asList(7, 2, -3, 5);
        List<Integer> expected = new LinkedList<>(list);
        Collections.reverse(expected);

        Stream<Integer> rss = StreamUtils.shuffle(list.stream(), rand);
        assertIterableEquals(expected, rss.toList());

        try (MockedConstruction<Random> mocked = mockConstruction(Random.class, (mock, context) -> {
            assertEquals(0, context.arguments().size());
            when(mock.nextLong()).thenReturn(3L, 2L, 1L, 0L);
        })) {
            rss = StreamUtils.shuffle(list.stream());
            assertIterableEquals(expected, rss.toList());

            rss = StreamUtils.shuffle(list.stream(), null);
            assertIterableEquals(expected, rss.toList());

            assertEquals(2, mocked.constructed().size());
        }

        try (MockedConstruction<Random> mocked = mockConstruction(Random.class, (mock, context) -> {
            assertEquals(1, context.arguments().size());
            assertEquals(42L, context.arguments().get(0));
            when(mock.nextLong()).thenReturn(3L, 2L, 1L, 0L);
        })) {
            rss = StreamUtils.shuffle(list.stream(), 42);
            assertIterableEquals(expected, rss.toList());
            assertEquals(1, mocked.constructed().size());
        }

        assertEquals(0, StreamUtils.shuffle(null).count());
    }

    @Test
    void sort() {
        Random rand = mock(Random.class);
        when(rand.nextLong()).thenReturn(3L, 2L, 1L, 0L);

        // pass rand, null, and seed
        List<Integer> list = Arrays.asList(7, 2, -3, 5);
        List<Integer> expected = new LinkedList<>(list);
        Collections.reverse(expected);

        Stream<Integer> rss = StreamUtils.shuffle(list.stream(), rand);
        assertIterableEquals(expected, rss.toList());

        try (MockedConstruction<Random> mocked = mockConstruction(Random.class, (mock, context) -> {
            assertEquals(0, context.arguments().size());
            when(mock.nextLong()).thenReturn(3L, 2L, 1L, 0L);
        })) {
            rss = StreamUtils.shuffle(list.stream());
            assertIterableEquals(expected, rss.toList());

            rss = StreamUtils.shuffle(list.stream(), null);
            assertIterableEquals(expected, rss.toList());

            assertEquals(2, mocked.constructed().size());
        }

        try (MockedConstruction<Random> mocked = mockConstruction(Random.class, (mock, context) -> {
            assertEquals(1, context.arguments().size());
            assertEquals(42L, context.arguments().get(0));
            when(mock.nextLong()).thenReturn(3L, 2L, 1L, 0L);
        })) {
            rss = StreamUtils.shuffle(list.stream(), 42);
            assertIterableEquals(expected, rss.toList());
            assertEquals(1, mocked.constructed().size());
        }

        assertEquals(0, StreamUtils.shuffle(null).count());
    }

    @Test
    void flatten() {
        Map<String, Collection<SimpleObject>> soMap = SimpleObjectUtils.soGroups(ENTRIES_PER_KEY,
                KEYS);
        for (int i = 0; i < ENTRIES_PER_KEY * KEYS.length; i++) {

        }
        // convert to integer just so its easier to compare
        List<Integer> result = GroupUtils.flatten(soMap).map(SimpleObject::getIntField).toList();
        assertIterableEquals(result);
    }
}
