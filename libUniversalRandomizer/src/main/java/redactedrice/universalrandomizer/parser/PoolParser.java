package redactedrice.universalrandomizer.parser;


import java.util.Collection;
import java.util.Map;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.modularparser.literal.argumented.TypeEnforcer;
import redactedrice.modularparser.literal.argumented.TypeUnenforced;
import redactedrice.modularparser.utils.ArgumentUtils;
import redactedrice.reflectionhelpers.utils.ConversionUtils;
import redactedrice.universalrandomizer.pool.EliminatePool;
import redactedrice.universalrandomizer.pool.EliminatePoolSet;
import redactedrice.universalrandomizer.pool.RandomizerSinglePool;
import redactedrice.universalrandomizer.pool.ReusePool;

// TODO: Typed for int with special value
// TODO: Type for streamable
// TODO: UnquotedString type for keep/remove
public class PoolParser extends BaseArgumentedChainableLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"from", "onuse", "duplicates",
            "depth"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
    		new String[] {ARGS_NAMES[0]},
            new String[] {ARGS_NAMES[1], ARGS_NAMES[2], ARGS_NAMES[3]}, new Object[] {"keep", "keep", 1},
            new ArgumentParser[] {new TypeUnenforced(), new TypeEnforcer<>(String.class), new TypeEnforcer<>(String.class), new TypeUnenforced()});
    protected static final Map<Object, Integer> SPECIAL_VALUES = Map.of("unlimited", -1);
    
    public PoolParser() {
        this(null);
    }

    public PoolParser(Grouper grouper) {
        super(PoolParser.class.getSimpleName(), "Pool", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        Response<Stream<Object>> values = ArgumentUtils.argToStream(ARGS_NAMES[0], args);
        Response<Boolean> reuse = ArgumentUtils.argDichotomyToBool(ARGS_NAMES[1], args, "keep",
                "remove");
        Response<Boolean> removeDupes = ArgumentUtils.argDichotomyToBool(ARGS_NAMES[2], args,
                "remove", "keep");

        Response<Integer> depth = Response.is((Integer) ARGS_DEF.getOptionalDefault(2));
        if (reuse.wasValueReturned() && Boolean.FALSE.equals(reuse.getValue())) {
            depth = ArgumentUtils.argToType(ARGS_NAMES[3], args, Integer.class, SPECIAL_VALUES);
        }

        Response<Object> allErrors = Response.combineErrors(reuse, values, removeDupes, depth);
        if (allErrors.wasError()) {
            return allErrors;
        }

        if (Boolean.TRUE.equals(reuse.getValue())) {
            return Response
                    .is(ReusePool.create(removeDupes.getValue(), values.getValue().toList()));
        } else {
            return Response.is(EliminatePoolSet.create(
                    EliminatePool.create(removeDupes.getValue(), values.getValue().toList()),
                    depth.getValue()));
        }
    }

    @SuppressWarnings("unchecked")
    public static Response<RandomizerSinglePool<Object>> parse(Object pool) {
        if (pool instanceof RandomizerSinglePool<?> asPool) {
            return Response.is((RandomizerSinglePool<Object>) asPool);
        }
        Collection<Object> asCollection = ConversionUtils.convertToCollection(pool);
        if (asCollection.size() > 1) {
            return Response.is(ReusePool.create(asCollection));
        }
        return Response.error("Failed to parse Pool object or collection/stream: " + pool);
    }
}