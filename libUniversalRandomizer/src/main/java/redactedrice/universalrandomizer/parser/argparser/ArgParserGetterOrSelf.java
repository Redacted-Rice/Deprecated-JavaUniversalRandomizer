package redactedrice.universalrandomizer.parser.argparser;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParserSingleType;
import redactedrice.modularparser.literal.argumented.ArgumentUtils;
import redactedrice.universalrandomizer.parser.objects.GetterParser;
import redactedrice.universalrandomizer.userobjectapis.Getter;
import redactedrice.universalrandomizer.userobjectapis.MultiGetter;

public class ArgParserGetterOrSelf extends ArgumentParserSingleType {

    public static final String SELF_VALUE = "self";

    public ArgParserGetterOrSelf() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        if (parsed.wasHandled() && parsed.getValue() instanceof MultiGetter<?, ?> multiGetter) {
            return Response.is(MultiGetter.asGetter(multiGetter));
        }
        if (ArgumentUtils.getUnquotedString(parsed, argument).equalsIgnoreCase(SELF_VALUE)) {
            return Response.is(SELF_VALUE);
        }
        return GetterParser.parsePath(argument).convert(Object.class);
    }

    @Override
    protected Class<?> expectedType() {
        return Getter.class;
    }
}
