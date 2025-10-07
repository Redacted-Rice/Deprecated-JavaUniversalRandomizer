package redactedrice.universalrandomizer.parser.argparser;


import java.util.concurrent.locks.Condition;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParserSingleType;

public class ArgParserCondition extends ArgumentParserSingleType {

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
