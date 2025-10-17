package redactedrice.universalrandomizer.parser.argparsers;


import java.lang.reflect.InvocationTargetException;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgParserSingleType;
import redactedrice.modularparser.literal.argumented.ArgumentUtils;
import redactedrice.reflectionhelpers.utils.FunctionUtils;
import redactedrice.universalrandomizer.userobjectapis.Getter;
import redactedrice.universalrandomizer.userobjectapis.MultiGetter;

public class ArgParserGetter extends ArgParserSingleType {

    public ArgParserGetter() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        if (parsed.wasHandled() && parsed.getValue() instanceof MultiGetter<?, ?> multiGetter) {
            return Response.is(MultiGetter.asGetter(multiGetter));
        }
        return parsePath(argument).convert(Object.class);
    }

    @Override
    public Class<?> expectedType() {
        return Getter.class;
    }

    public static Response<Getter<Object, Object>> parsePath(String path) {
        Getter<Object, Object> getter = o -> {
            try {
                return FunctionUtils.getVariable(o, ArgumentUtils.unquoteString(path));
            } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException
                    | NoSuchMethodException | SecurityException | NoSuchFieldException e) {
                return null;
            }
        };
        return Response.is(getter);
    }
}
