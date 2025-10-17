package redactedrice.universalrandomizer.parser.objects;


import java.lang.reflect.InvocationTargetException;
import java.util.Map;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentUtils;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedLiteral;
import redactedrice.reflectionhelpers.utils.FunctionUtils;
import redactedrice.universalrandomizer.userobjectapis.MultiGetter;

public class IndexedGetterParser extends BaseArgumentedLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"path"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
    		new String[] {ARGS_NAMES[0]}, new String[] {}, new Object[] {}, null);
    
    public IndexedGetterParser() {
        this(null);
    }

    public IndexedGetterParser(Grouper grouper) {
        super(IndexedGetterParser.class.getSimpleName(), "IndexedGetter", grouper, ARGS_DEF);
    }
    
    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        // We use type enforcers so the cast is safe
        String path = (String) args.get(ARGS_NAMES[0]);
        return parsePath(path).convert(Object.class);
    }

    public static Response<MultiGetter<Object, Object>> parsePath(String path) {
        MultiGetter<Object, Object> multiGetter = (o, cnt) -> {
            try {
                return FunctionUtils.invoke(o, ArgumentUtils.unquoteString(path), cnt);
            } catch (IllegalAccessException | IllegalArgumentException
                    | InvocationTargetException | NoSuchMethodException | SecurityException
                    | NoSuchFieldException e) {
                return null;
            }
        };
        return Response.is(multiGetter);
    }
}
