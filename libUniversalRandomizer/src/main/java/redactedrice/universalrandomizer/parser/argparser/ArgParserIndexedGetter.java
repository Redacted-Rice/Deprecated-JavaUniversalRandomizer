package redactedrice.universalrandomizer.parser.argparser;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParserSingleType;
import redactedrice.universalrandomizer.parser.objects.IndexedGetterParser;
import redactedrice.universalrandomizer.userobjectapis.Getter;
import redactedrice.universalrandomizer.userobjectapis.MultiGetter;

public class ArgParserIndexedGetter extends ArgumentParserSingleType {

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
