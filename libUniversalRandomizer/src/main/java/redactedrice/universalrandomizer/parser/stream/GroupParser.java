package redactedrice.universalrandomizer.parser.stream;


import java.util.Map;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgParserStream;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserGetter;
import redactedrice.universalrandomizer.userobjectapis.Getter;
import redactedrice.universalrandomizer.utils.StreamUtils;

public class GroupParser extends BaseArgumentedChainableLiteral {
    private static final String[] ARGS_NAMES = new String[] {"from", "by"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0], ARGS_NAMES[1]}, new String[] {}, new Object[] {},
            new ArgumentParser[] {new ArgParserStream(false), new ArgParserGetter()});

    // TODO: do for stream of colleciton/stream
    public GroupParser() {
        this(null);
    }

    public GroupParser(Grouper grouper) {
        super(GroupParser.class.getSimpleName(), "group", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        @SuppressWarnings("unchecked")
        Stream<Object> stream = (Stream<Object>) args.get(ARGS_NAMES[0]);
        @SuppressWarnings("unchecked")
        Getter<Object, Comparable<Object>> getter = (Getter<Object, Comparable<Object>>) args
                .get(ARGS_NAMES[1]);
        return Response.is(StreamUtils.group(stream, getter));
    }
}
