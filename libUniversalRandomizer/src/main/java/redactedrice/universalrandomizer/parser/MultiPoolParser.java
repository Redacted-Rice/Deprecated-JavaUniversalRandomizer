package redactedrice.universalrandomizer.parser;


import java.util.Map;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentUtils;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedLiteral;
import redactedrice.universalrandomizer.userobjectapis.MultiGetter;

public class MultiPoolParser extends BaseArgumentedLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"type", "basedon", "by",
            "duplicates", "depth"};
    protected static final Object[] ARGS_DEFAULTS = new Object[] {"reuse", "times", "not supplied",
            "allow", 1};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
    		new String[] {ARGS_NAMES[0], ARGS_NAMES[1]}, new String[] {ARGS_NAMES[2]},
            new Object[] {ARGS_DEFAULTS[2]}, null);

    public MultiPoolParser() {
        this(null);
    }

    public MultiPoolParser(Grouper grouper) {
        super(PoolParser.class.getSimpleName(), "Pool", grouper, ARGS_DEF);
    }

    // Not sure if this is different than pool parser or will be part of it
    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        Response<Boolean> reuse = ArgumentUtils.argDichotomyToBool(ARGS_NAMES[0], args, "reuse",
                "eliminate");
        Response<Stream<Object>> values = ArgumentUtils.argToStream(ARGS_NAMES[1], args);
        Response<MultiGetter<Object, Object>> getter = WrapperArgumentUtils
                .argToMutliGetter(ARGS_NAMES[2], args);
        Response<Boolean> removeDupes = ArgumentUtils.argDichotomyToBool(ARGS_NAMES[3], args,
                "remove", "allow");

        Response<Integer> depth = Response.is((Integer) ARGS_DEFAULTS[4]);
        if (reuse.wasValueReturned() && Boolean.FALSE.equals(reuse.getValue())) {
            depth = ArgumentUtils.argToType(ARGS_NAMES[3], args, Integer.class);
        }

        Response<Object> allErrors = Response.combineErrors(reuse, values, getter, removeDupes,
                depth);
        if (allErrors.wasError()) {
            return allErrors;
        }

        // if (Boolean.TRUE.equals(reuse.getValue())) {
        // Map<Object, RandomizerPool<Object>> poolMap = new HashMap<>();
        // return Response.is(MultiPool.create(poolMap, getter.getValue()));
        // } else {
        // return Response.is(EliminatePoolSet.create(
        // EliminatePool.create(removeDupes.getValue(), values.getValue().toList()),
        // depth.getValue()));
        // }
        return Response.notHandled();
    }
}