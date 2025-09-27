package redactedrice.universalrandomizer.parser;


import java.lang.reflect.InvocationTargetException;
import java.util.Map;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentUtils;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedLiteral;
import redactedrice.modularparser.literal.argumented.TypeEnforcer;
import redactedrice.reflectionhelpers.utils.ReflectionUtils;
import redactedrice.universalrandomizer.userobjectapis.Getter;

public class GetterParser extends BaseArgumentedLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"field"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
    		new String[] {ARGS_NAMES[0]},
            new String[] {}, new Object[] {}, 
            new ArgumentParser[] {new TypeEnforcer<>(false, String.class)}); // non null
    
    public GetterParser() {
        this(null);
    }

    public GetterParser(Grouper grouper) {
        super(GetterParser.class.getSimpleName(), "Getter", grouper, ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
    	// We use type enforcers so the cast is safe
        String path = (String) args.get(ARGS_NAMES[0]);
        return parsePath(path).convert(Object.class);
    }

    public static Response<Getter<Object, Object>> parsePath(String path) {
        Getter<Object, Object> getter = o -> {
            try {
                return ReflectionUtils.getVariable(o, ArgumentUtils.unquoteString(path));
            } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException
                    | NoSuchMethodException | SecurityException | NoSuchFieldException e) {
                return null;
            }
        };
        return Response.is(getter);
    }

    @SuppressWarnings("unchecked")
    public static Response<Getter<Object, Object>> parse(Object getter) {
        if (getter instanceof Getter<?, ?> asGetter) {
            return Response.is((Getter<Object, Object>) asGetter);
        } else if (getter instanceof String asString) {
            return parsePath(asString);
        }
        return Response.error("Failed to parse Getter object or path string: " + getter);
    }
}
