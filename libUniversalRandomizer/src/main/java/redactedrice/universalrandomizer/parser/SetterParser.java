package redactedrice.universalrandomizer.parser;


import java.lang.reflect.InvocationTargetException;
import java.util.Map;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedLiteral;
import redactedrice.modularparser.utils.ArgumentUtils;
import redactedrice.reflectionhelpers.utils.ReflectionUtils;
import redactedrice.universalrandomizer.userobjectapis.Setter;

public class SetterParser extends BaseArgumentedLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"field"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
    		new String[] {ARGS_NAMES[0]},
            new String[] {}, new Object[] {}, null);

    public SetterParser() {
        this(null);
    }

    public SetterParser(Grouper grouper) {
        super(SetterParser.class.getSimpleName(), "setter", grouper, ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        Response<String> path = ArgumentUtils.argToType(ARGS_NAMES[0], args, String.class);
        if (path.wasError()) {
            return path.convert(Object.class);
        }
        return parsePath(path.getValue()).convert(Object.class);
    }

    protected static Response<Setter<Object, Object>> parsePath(String path) {
        Setter<Object, Object> setter = (o, v) -> {
            try {
                Object ret = ReflectionUtils.setVariable(o, path, v);
                return !Boolean.FALSE.equals(ret);
            } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException
                    | NoSuchMethodException | SecurityException | NoSuchFieldException e) {
                return false;
            }
        };
        return Response.is(setter);
    }

    @SuppressWarnings("unchecked")
    public static Response<Setter<Object, Object>> parse(Object setter) {
        if (setter instanceof Setter<?, ?> asSetter) {
            return Response.is((Setter<Object, Object>) asSetter);
        } else if (setter instanceof String asString) {
            return parsePath(asString);
        }
        return Response.error("Failed to parse Setter object or path string: " + setter);
    }
}
