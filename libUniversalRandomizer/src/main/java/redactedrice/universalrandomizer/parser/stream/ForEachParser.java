package redactedrice.universalrandomizer.parser.stream;


import java.util.Map;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.modularparser.literal.argumented.TypeAny;
import redactedrice.universalrandomizer.parser.argparser.ArgParserStreamOrGroup;

public class ForEachParser extends BaseArgumentedChainableLiteral {
    private static final String[] ARGS_NAMES = new String[] {"from", "do"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0], ARGS_NAMES[1]}, new String[] {}, new Object[] {},
            new ArgumentParser[] {new ArgParserStreamOrGroup(), new TypeAny()});

    public ForEachParser() {
        this(null);
    }

    public ForEachParser(Grouper grouper) {
        super(ForEachParser.class.getSimpleName(), "foreach", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        // Options - have a do
        // DO Object that is an set of actions? Probably don't even need parens encaping the do
        // Have a different object and actually handle in other parsers
        if (args.get(ARGS_NAMES[0]) instanceof Stream<?> stream) {
            // Todo copy as a list and restream
            // also make a parser that will directly use collection if available
            stream.forEach(null);
            return Response.is(null); // TODO return collection instead
        }
        // TODO use ?
        // TODO specify for each pair, value or key?
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) args.get(ARGS_NAMES[0]);
        map.entrySet().forEach(null);
        return Response.is(map);
    }
}
