package redactedrice.universalrandomizer.parser.argparsers;


import java.lang.reflect.InvocationTargetException;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgParserSingleType;
import redactedrice.modularparser.literal.argumented.ArgumentUtils;
import redactedrice.reflectionhelpers.utils.FunctionUtils;
import redactedrice.universalrandomizer.userobjectapis.MultiSetter;
import redactedrice.universalrandomizer.userobjectapis.MultiSetterNoReturn;
import redactedrice.universalrandomizer.userobjectapis.Setter;
import redactedrice.universalrandomizer.userobjectapis.SetterNoReturn;

public class ArgParserSetter extends ArgParserSingleType {

    public ArgParserSetter() {
        super(false); // non null
    }

    @Override
    protected Response<Object> tryParseNonNullArgument(Response<Object> parsed, String argument) {
        if (parsed.wasHandled()) {
            if (parsed.getValue() instanceof MultiSetter<?, ?> setter) {
                return Response.is(MultiSetter.asSetter(setter));
            } else if (parsed.getValue() instanceof MultiSetterNoReturn<?, ?> setter) {
                return Response.is(MultiSetterNoReturn.asSetter(setter));
            } else if (parsed.getValue() instanceof SetterNoReturn<?, ?> setter) {
                return Response.is(SetterNoReturn.asSetter(setter));
            }
        }
        return parsePath(argument).convert(Object.class);
    }

    @Override
    public Class<?> expectedType() {
        return Setter.class;
    }

    public static Response<Setter<Object, Object>> parsePath(String path) {
        Setter<Object, Object> setter = (o, v) -> {
            try {
                Object ret = FunctionUtils.setVariable(o, ArgumentUtils.unquoteString(path), v);
                return !Boolean.FALSE.equals(ret);
            } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException
                    | NoSuchMethodException | SecurityException | NoSuchFieldException e) {
                return false;
            }
        };
        return Response.is(setter);
    }
}
