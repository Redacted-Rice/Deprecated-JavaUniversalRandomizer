package redactedrice.universalrandomizer.parser.stream;


import java.util.Map;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.modularparser.literal.argumented.ArgParserAny;
import redactedrice.universalrandomizer.parser.argparser.ArgParserSetter;
import redactedrice.universalrandomizer.userobjectapis.Setter;

public class SetParser extends BaseArgumentedChainableLiteral {
    private static final String[] ARGS_NAMES = new String[] {"for", "field", "to"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0], ARGS_NAMES[1]}, new String[] {}, new Object[] {},
            new ArgumentParser[] {new ArgParserAny(false), new ArgParserSetter(), new ArgParserAny(true)});

    public SetParser() {
        this(null);
    }

    public SetParser(Grouper grouper) {
        super(SetParser.class.getSimpleName(), "set", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        @SuppressWarnings("unchecked")
        Setter<Object, Object> setter = (Setter<Object, Object>) args.get(ARGS_NAMES[1]);
        return Response.is(setter.setReturn(ARGS_NAMES[0], ARGS_NAMES[2]));
    }
}
