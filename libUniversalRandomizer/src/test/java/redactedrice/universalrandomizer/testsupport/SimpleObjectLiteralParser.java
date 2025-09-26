package redactedrice.universalrandomizer.testsupport;


import java.util.Map;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedLiteral;

public class SimpleObjectLiteralParser extends BaseArgumentedLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"str", "int"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
    		new String[] {ARGS_NAMES[0]}, new String[] {ARGS_NAMES[1]}, new Object[] {1}, null);

    public SimpleObjectLiteralParser() {
        this(null);
    }

    public SimpleObjectLiteralParser(Grouper grouper) {
        super(SimpleObjectLiteralParser.class.getSimpleName(), "SimpleObject", grouper, ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        try {
            return Response.is(new SimpleObject((String) args.get(ARGS_NAMES[0]),
                    (int) args.get(ARGS_NAMES[1])));
        } catch (ClassCastException e) {
            // This should have been handled if this was called
            return Response.error("failed to cast value: " + e.getMessage());
        }
    }
}
