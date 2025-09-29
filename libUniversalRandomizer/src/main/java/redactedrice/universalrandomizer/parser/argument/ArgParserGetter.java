package redactedrice.universalrandomizer.parser.argument;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParserBase;
import redactedrice.universalrandomizer.parser.GetterParser;
import redactedrice.universalrandomizer.userobjectapis.Getter;

public class ArgParserGetter extends ArgumentParserBase {

    public ArgParserGetter() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        if (parsed.wasValueReturned() && parsed.getValue() instanceof Getter<?, ?>) {
            return parsed;
        }
        return GetterParser.parsePath(argument).convert(Object.class);
    }

    @Override
    protected Class<?> expectedType() {
        return Getter.class;
    }
}
