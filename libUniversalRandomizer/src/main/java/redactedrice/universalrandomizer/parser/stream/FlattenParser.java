package redactedrice.universalrandomizer.parser.stream;


import java.util.Collection;
import java.util.Map;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgParserMapOfCollection;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserGetter;
import redactedrice.universalrandomizer.utils.GroupUtils;

public class FlattenParser extends BaseArgumentedChainableLiteral {
    private static final String[] ARGS_NAMES = new String[] {"from"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0], ARGS_NAMES[1]}, new String[] {}, new Object[] {},
            new ArgumentParser[] {new ArgParserMapOfCollection(false), new ArgParserGetter()});

    // TODO: Do for stream of collection/streams
    public FlattenParser() {
        this(null);
    }

    public FlattenParser(Grouper grouper) {
        super(FlattenParser.class.getSimpleName(), "flatten", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        @SuppressWarnings("unchecked")
        Map<Object, Collection<Object>> map = (Map<Object, Collection<Object>>) args
                .get(ARGS_NAMES[0]);
        return Response.is(GroupUtils.flatten(map));
    }
}
