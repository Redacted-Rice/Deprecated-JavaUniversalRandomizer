package redactedrice.universalrandomizer.testsupport;


import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class SimpleObjectUtils {
    public static List<SimpleObject> soList(int count) {
        List<SimpleObject> list = new LinkedList<>();
        for (int i = 0; i < count; i++) {
            list.add(new SimpleObject("so" + i, i));
        }
        return list;
    }

    public static List<Integer> toIntFieldList(List<SimpleObject> soList) {
        List<Integer> list = new ArrayList<>();
        for (SimpleObject so : soList) {
            list.add(so.getIntField());
        }
        return list;
    }

    public static Map<Integer, SimpleObject> soMap(int... vals) {
        Map<Integer, SimpleObject> map = new LinkedHashMap<>();
        for (int val : vals) {
            map.put(val, new SimpleObject("obj" + val, val));
        }
        return map;
    }

    public static Map<String, Collection<SimpleObject>> soGroups(int countPerGroup,
            String... keys) {
        Map<String, Collection<SimpleObject>> map = new LinkedHashMap<>();
        int totalCount = 0;
        for (String key : keys) {
            Collection<SimpleObject> working = new ArrayList<>();
            for (int i = 0; i < countPerGroup; i++) {
                working.add(new SimpleObject("obj" + totalCount, totalCount++));
            }
            map.put(key, working);
        }
        return map;
    }
}
