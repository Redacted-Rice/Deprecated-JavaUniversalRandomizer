package redactedrice.universalrandomizer.parser.stream;


import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserGetterOrSelf;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserNaturalReverse;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserStreamOrGroup;
import redactedrice.universalrandomizer.userobjectapis.Getter;

public class SortParser extends BaseArgumentedChainableLiteral {
    private static final String[] ARGS_NAMES = new String[] {"from", "by", "order"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0], ARGS_NAMES[1]}, new String[] {ARGS_NAMES[2]},
            new Object[] {ArgParserNaturalReverse.TRUE_NAME},
            new ArgumentParser[] {new ArgParserStreamOrGroup(), new ArgParserGetterOrSelf(),
                    new ArgParserNaturalReverse()});

    public SortParser() {
        this(null);
    }

    public SortParser(Grouper grouper) {
        super(SortParser.class.getSimpleName(), "sort", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    protected static Comparator<Object> handleOrder(Comparator<Object> comparator,
            boolean reverse) {
        return reverse ? comparator : comparator.reversed();
    }

    @SuppressWarnings("unchecked")
    public static Comparator<Object> comparatorForSelf(boolean reverse) {
        return handleOrder(Comparator.comparing(o -> {
            try {
                return (Comparable<Object>) o;
            } catch (ClassCastException e) {
                throw new IllegalArgumentException("Object (" + o + ") is not comparable");
            }
        }), reverse);
    }

    @SuppressWarnings("unchecked")
    public static Comparator<Object> comparatorForGetter(Getter<Object, ?> getter,
            boolean reverse) {
        return handleOrder(Comparator.comparing(o -> {
            try {
                return (Comparable<Object>) getter.get(o);
            } catch (ClassCastException e) {
                throw new IllegalArgumentException(
                        "Getter (" + getter + ") failed to retrieve value for object (" + o
                                + ") or value of object is not comparable");
            }
        }), reverse);
    }

    @SuppressWarnings("unchecked")
    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        boolean increasing = (boolean) args.get(ARGS_NAMES[2]);
        if (args.get(ARGS_NAMES[0]) instanceof Stream<?> stream) {
            return evaluateStream((Stream<Object>) stream, args.get(ARGS_NAMES[1]), increasing);
        }
        return evaluateMap((Map<Object, Object>) args.get(ARGS_NAMES[0]), args.get(ARGS_NAMES[1]),
                increasing);
    }

    public Response<Object> evaluateStream(Stream<Object> stream, Object getterOrSelf,
            boolean increasing) {
        if (ArgParserGetterOrSelf.SELF_VALUE.equals(getterOrSelf)) {
            return Response.is(stream.sorted(comparatorForSelf(increasing)));
        } else {
            @SuppressWarnings("unchecked")
            Getter<Object, Object> getter = (Getter<Object, Object>) getterOrSelf;
            return Response.is(stream.sorted(comparatorForGetter(getter, increasing)));
        }
    }

    public Response<Object> evaluateMap(Map<Object, Object> map, Object getterOrSelf,
            boolean increasing) {
        Map<Object, Object> sorted;
        if (ArgParserGetterOrSelf.SELF_VALUE.equals(getterOrSelf)) {
            sorted = new TreeMap<>(comparatorForSelf(increasing));
        } else {
            @SuppressWarnings("unchecked")
            Getter<Object, Object> getter = (Getter<Object, Object>) getterOrSelf;
            sorted = new TreeMap<>(comparatorForGetter(getter, increasing));
        }
        sorted.putAll(map);
        return Response.is(sorted);
    }
}
