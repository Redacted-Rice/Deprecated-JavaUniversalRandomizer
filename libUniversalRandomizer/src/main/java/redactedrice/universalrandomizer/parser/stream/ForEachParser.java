package redactedrice.universalrandomizer.parser.stream;


import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgUnparsed;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.universalrandomizer.parser.argparser.ArgParserStreamOrGroup;

public class ForEachParser extends BaseArgumentedChainableLiteral {
    private static final String[] ARGS_NAMES = new String[] {"from", "do"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0], ARGS_NAMES[1]}, new String[] {}, new Object[] {},
            new ArgumentParser[] {new ArgParserStreamOrGroup(), new ArgUnparsed(false)});

    public ForEachParser() {
        this(null);
    }

    public ForEachParser(Grouper grouper) {
        super(ForEachParser.class.getSimpleName(), "foreach", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        String doArg = (String) args.get(ARGS_NAMES[1]);

        if (args.get(ARGS_NAMES[0]) instanceof Collection<?> collection) {
            List<Object> results = new ArrayList<>(collection.size());
            for (Object o : collection) {
                // TODO check return
                results.add(literalSupporter.evaluateChainedLiteral(o, doArg).getValue());
            }
            // Todo copy as a list and restream
            // also make a parser that will directly use collection if available

            return Response.is(results);
        }
        @SuppressWarnings("unchecked")
        Map<Object, Object> sourceMap = (Map<Object, Object>) args.get(ARGS_NAMES[0]);
        Map<Object, Object> results = new LinkedHashMap<>();
        for (Entry<Object, Object> entry : sourceMap.entrySet()) {
            // TODO check return
            // TODO Have a way to return a different key/value or dropping the key
            results.put(entry.getKey(),
                    literalSupporter.evaluateChainedLiteral(entry, doArg).getValue());
        }
        return Response.is(results);
    }
}
