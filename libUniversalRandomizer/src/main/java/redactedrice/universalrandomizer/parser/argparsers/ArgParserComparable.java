package redactedrice.universalrandomizer.parser.argparsers;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgParserSingleType;

public class ArgParserComparable extends ArgParserSingleType {

    public ArgParserComparable() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        return Response.notHandled();
    }

    @Override
    public Class<?> expectedType() {
        return Comparable.class;
    }
}
