package redactedrice.universalrandomizer.parser.argparser;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParserSingleType;
import redactedrice.universalrandomizer.parser.objects.SetterParser;
import redactedrice.universalrandomizer.userobjectapis.Setter;

public class ArgParserSetter extends ArgumentParserSingleType {

    public ArgParserSetter() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        return SetterParser.parsePath(argument).convert(Object.class);
    }

    @Override
    protected Class<?> expectedType() {
        return Setter.class;
    }
}
