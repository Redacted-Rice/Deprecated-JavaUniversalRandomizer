package redactedrice.universalrandomizer.parser.argparsers;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentUtils;
import redactedrice.universalrandomizer.userobjectapis.Getter;
import redactedrice.universalrandomizer.userobjectapis.MultiGetter;

public class ArgParserGetterOrSelf extends ArgParserGetter {

    public static final String SELF_VALUE = "self";

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        if (parsed.wasHandled() && parsed.getValue() instanceof MultiGetter<?, ?> multiGetter) {
            return Response.is(MultiGetter.asGetter(multiGetter));
        }
        if (ArgumentUtils.getUnquotedString(parsed, argument).equalsIgnoreCase(SELF_VALUE)) {
            final Getter<Object, Object> selfGetter = o -> o;
            return Response.is(selfGetter);
        }
        return ArgParserGetter.parsePath(argument).convert(Object.class);
    }
}
