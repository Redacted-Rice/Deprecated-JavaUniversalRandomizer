package redactedrice.universalrandomizer.parser;


import java.util.Collection;
import java.util.Map;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgParserIntSpecialVal;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentUtils;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.modularparser.literal.argumented.TypeAny;
import redactedrice.reflectionhelpers.utils.ConversionUtils;
import redactedrice.universalrandomizer.parser.argument.ArgParserKeepRemove;
import redactedrice.universalrandomizer.pool.EliminatePool;
import redactedrice.universalrandomizer.pool.EliminatePoolSet;
import redactedrice.universalrandomizer.pool.RandomizerSinglePool;
import redactedrice.universalrandomizer.pool.ReusePool;

// TODO: Type for streamable
public class PoolParser extends BaseArgumentedChainableLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"from", "onuse", "duplicates",
            "depth"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0]},
            new String[] {ARGS_NAMES[1], ARGS_NAMES[2], ARGS_NAMES[3]},
            new Object[] {ArgParserKeepRemove.TRUE_NAME, ArgParserKeepRemove.TRUE_NAME, 1},
            new ArgumentParser[] {new TypeAny(false), new ArgParserKeepRemove(),
                    new ArgParserKeepRemove(), new ArgParserIntSpecialVal("unlimited", -1)});

    public PoolParser() {
        this(null);
    }

    public PoolParser(Grouper grouper) {
        super(PoolParser.class.getSimpleName(), "Pool", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        Response<Stream<Object>> values = ArgumentUtils.argToStream(ARGS_NAMES[0], args);
        if (values.wasError()) {
            return values.convert(Object.class);
        }

        // Boolean parsing already handled
        boolean reuse = (boolean) args.get(ARGS_NAMES[1]);
        boolean removeDupes = !(boolean) args.get(ARGS_NAMES[2]);

        // Type/special value/non null already checked
        int depth = (int) args.get(ARGS_NAMES[3]);

        if (reuse) {
            return Response.is(ReusePool.create(removeDupes, values.getValue().toList()));
        } else {
            return Response.is(EliminatePoolSet
                    .create(EliminatePool.create(removeDupes, values.getValue().toList()), depth));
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