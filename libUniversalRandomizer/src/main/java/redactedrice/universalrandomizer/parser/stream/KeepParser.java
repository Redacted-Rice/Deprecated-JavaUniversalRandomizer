package redactedrice.universalrandomizer.parser.stream;


import java.util.Map;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgParserStream;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserCondition;
import redactedrice.universalrandomizer.userobjectapis.Condition;

public class KeepParser extends BaseArgumentedChainableLiteral {
    private static final String[] ARGS_NAMES = new String[] {"from", "where"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0], ARGS_NAMES[1]}, new String[] {}, new Object[] {},
            new ArgumentParser[] {new ArgParserStream(false), new ArgParserCondition()});

    public KeepParser() {
        this(null);
    }

    public KeepParser(Grouper grouper) {
        super(KeepParser.class.getSimpleName(), "keep", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        @SuppressWarnings("unchecked")
        Stream<Object> stream = (Stream<Object>) args.get(ARGS_NAMES[0]);
        @SuppressWarnings("unchecked")
        Condition<Object> condition = (Condition<Object>) args.get(ARGS_NAMES[1]);
        return Response.is(stream.filter(condition::evaluate));
    }
}
