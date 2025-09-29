package redactedrice.universalrandomizer.parser.argument;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParserBase;
import redactedrice.universalrandomizer.parser.SetterParser;
import redactedrice.universalrandomizer.userobjectapis.Setter;

public class ArgParserSetter extends ArgumentParserBase {

    public ArgParserSetter() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        if (parsed.wasValueReturned() && parsed.getValue() instanceof Setter<?, ?>) {
            return parsed;
        }
        return SetterParser.parsePath(argument).convert(Object.class);
    }

    @Override
    protected Class<?> expectedType() {
        return Setter.class;
    }
}
