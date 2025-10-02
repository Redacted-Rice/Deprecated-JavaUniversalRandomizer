package redactedrice.universalrandomizer.parser;


import java.util.Map;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentUtils;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.modularparser.literal.argumented.TypeAny;
import redactedrice.universalrandomizer.parser.argument.ArgParserGetter;
import redactedrice.universalrandomizer.userobjectapis.Getter;
import redactedrice.universalrandomizer.utils.StreamUtils;

public class SelectParser extends BaseArgumentedChainableLiteral {
    private static final String[] ARGS_NAMES = new String[] {"from", "by"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0], ARGS_NAMES[1]}, new String[] {}, new Object[] {},
            new ArgumentParser[] {new TypeAny(false), new ArgParserGetter()});

    public SelectParser() {
        this(null);
    }

    public SelectParser(Grouper grouper) {
        super(SelectParser.class.getSimpleName(), "Select", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    @SuppressWarnings("unchecked")
    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        Response<Stream<Object>> stream = ArgumentUtils.argToStream(ARGS_NAMES[0], args);
        if (stream.wasError()) {
            return stream.convert(Object.class);
        }
        Getter<Object, Object> getter = (Getter<Object, Object>) args.get(ARGS_NAMES[1]);
        return Response.is(StreamUtils.field(stream.getValue(), getter));
    }
}
