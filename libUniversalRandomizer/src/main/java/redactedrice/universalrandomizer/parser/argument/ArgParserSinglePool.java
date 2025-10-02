package redactedrice.universalrandomizer.parser.argument;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParserBase;
import redactedrice.universalrandomizer.parser.SetterParser;
import redactedrice.universalrandomizer.pool.RandomizerSinglePool;

public class ArgParserSinglePool extends ArgumentParserBase {

    public ArgParserSinglePool() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        if (parsed.wasValueReturned() && parsed.getValue() instanceof RandomizerSinglePool<?>) {
            return parsed;
        }
        return SetterParser.parsePath(argument).convert(Object.class);
    }

    @Override
    protected Class<?> expectedType() {
        return RandomizerSinglePool.class;
    }
}
