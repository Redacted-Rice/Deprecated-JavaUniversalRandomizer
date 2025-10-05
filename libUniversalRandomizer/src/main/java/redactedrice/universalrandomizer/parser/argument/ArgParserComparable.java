package redactedrice.universalrandomizer.parser.argument;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParserBase;

public class ArgParserComparable extends ArgumentParserBase {

    public ArgParserComparable() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        return Response.notHandled();
    }

    @Override
    protected Class<?> expectedType() {
        return Comparable.class;
    }
}
