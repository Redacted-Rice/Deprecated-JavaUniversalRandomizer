package redactedrice.universalrandomizer.parser.argparsers;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgParserSingleType;
import redactedrice.universalrandomizer.parser.types.SetterParser;
import redactedrice.universalrandomizer.userobjectapis.Setter;

public class ArgParserSetter extends ArgParserSingleType {

    public ArgParserSetter() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        return SetterParser.parsePath(argument).convert(Object.class);
    }

    @Override
    public Class<?> expectedType() {
        return Setter.class;
    }
}
