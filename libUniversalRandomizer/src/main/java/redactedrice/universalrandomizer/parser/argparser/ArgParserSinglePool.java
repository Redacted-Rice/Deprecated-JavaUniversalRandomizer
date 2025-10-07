package redactedrice.universalrandomizer.parser.argparser;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParserSingleType;
import redactedrice.universalrandomizer.pool.RandomizerSinglePool;

public class ArgParserSinglePool extends ArgumentParserSingleType {

    public ArgParserSinglePool() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        return Response.notHandled();
    }

    @Override
    protected Class<?> expectedType() {
        return RandomizerSinglePool.class;
    }
}
