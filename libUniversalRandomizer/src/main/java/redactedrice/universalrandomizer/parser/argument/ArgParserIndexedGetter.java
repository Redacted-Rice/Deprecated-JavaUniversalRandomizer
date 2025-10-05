package redactedrice.universalrandomizer.parser.argument;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParserBase;
import redactedrice.universalrandomizer.parser.IndexedGetterParser;
import redactedrice.universalrandomizer.userobjectapis.Getter;
import redactedrice.universalrandomizer.userobjectapis.MultiGetter;

public class ArgParserIndexedGetter extends ArgumentParserBase {

    public ArgParserIndexedGetter() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
    	if (parsed.wasHandled() && parsed.getValue() instanceof Getter<?,?> getter) {
    		return Response.is(Getter.asMultiGetter(getter));
    	}
        return IndexedGetterParser.parsePath(argument).convert(Object.class);
    }

    @Override
    protected Class<?> expectedType() {
        return MultiGetter.class;
    }
}
