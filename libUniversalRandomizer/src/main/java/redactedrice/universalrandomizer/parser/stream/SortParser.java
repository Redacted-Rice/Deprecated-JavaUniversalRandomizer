package redactedrice.universalrandomizer.parser.stream;


import java.util.Map;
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
import redactedrice.universalrandomizer.utils.GroupUtils;
import redactedrice.universalrandomizer.utils.StreamUtils;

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

    @SuppressWarnings("unchecked")
    public Response<Object> evaluateStream(Stream<Object> stream, Object getterOrSelf,
            boolean increasing) {
        try {
            if (ArgParserGetterOrSelf.SELF_VALUE.equals(getterOrSelf)) {
                return Response.is(StreamUtils.sort(stream, Comparable.class::cast, !increasing));
            } else {
                return Response.is(StreamUtils.sort(stream,
                        (Getter<Object, Comparable<Object>>) getterOrSelf, !increasing));
            }
        } catch (ClassCastException e) {
            // TODO: Error
            return Response.notHandled();
        }
    }

    @SuppressWarnings("unchecked")
    public Response<Object> evaluateMap(Map<Object, Object> map, Object getterOrSelf,
            boolean increasing) {
        try {
            if (ArgParserGetterOrSelf.SELF_VALUE.equals(getterOrSelf)) {
                return Response.is(GroupUtils.sort(map, Comparable.class::cast, !increasing));
            } else {
                return Response.is(GroupUtils.sort(map,
                        (Getter<Object, Comparable<Object>>) getterOrSelf, !increasing));
            }
        } catch (ClassCastException e) {
            // TODO: Error
            return Response.notHandled();
        }
    }
}
