package redactedrice.universalrandomizer.parser.argparser;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgParserSingleType;
import redactedrice.universalrandomizer.userobjectapis.Condition;

public class ArgParserCondition extends ArgParserSingleType {

    public ArgParserCondition() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        return Response.notHandled();
    }

    @Override
    protected Class<?> expectedType() {
        return Condition.class;
    }
}
