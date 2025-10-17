package redactedrice.universalrandomizer.parser.argparsers;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgParserSingleType;
import redactedrice.universalrandomizer.pool.RandomizerSinglePool;

public class ArgParserSinglePool extends ArgParserSingleType {

    public ArgParserSinglePool() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        return Response.notHandled();
    }

    @Override
    public Class<?> expectedType() {
        return RandomizerSinglePool.class;
    }
}
