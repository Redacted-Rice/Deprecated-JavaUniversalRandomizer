package redactedrice.universalrandomizer.utils;


import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.stream.Stream;

import redactedrice.universalrandomizer.userobjectapis.Getter;

public class GroupUtils {
    private static final Random RANDOM = new Random();

    private GroupUtils() {
        throw new IllegalStateException("Utility class");
    }

    public static <K, V> Map<K, V> shuffle(Map<K, V> map) {
        return shuffle(map, RANDOM);
    }

    public static <K, V> Map<K, V> shuffle(Map<K, V> map, Random rand) {
        List<Map.Entry<K, V>> entries = new ArrayList<>(map.entrySet());
        Collections.shuffle(entries, rand); // Randomize order

        Map<K, V> shuffled = new LinkedHashMap<>();
        for (Map.Entry<K, V> entry : entries) {
            shuffled.put(entry.getKey(), entry.getValue());
        }
        return shuffled;
    }

    public static <R extends Comparable<? super R>, K, V> Map<K, V> sort(Map<K, V> map,
            Getter<K, R> sortBy, boolean reverse) {
        Comparator<K> comparator = Comparator.comparing(sortBy::get);
        if (reverse) {
            comparator = comparator.reversed();
        }
        Map<K, V> sorted = new TreeMap<>(comparator);
        sorted.putAll(map);
        return sorted;
    }

    public static <K extends Comparable<? super K>, V> Map<K, V> sort(Map<K, V> map,
            boolean reverse) {
        if (!reverse) {
            return new TreeMap<>(map);
        } else {
            Map<K, V> sorted = new TreeMap<>(Comparator.reverseOrder());
            sorted.putAll(map);
            return sorted;
        }
    }

    // Operates on Map of stream
    public static <T, K, V extends Collection<T>> Stream<T> flatten(Map<K, V> map) {
        return map.values().stream().flatMap(Collection::stream);
    }
}
