package redactedrice.universalrandomizer.parser.objects;


import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgParserIntSpecialVal;
import redactedrice.modularparser.literal.argumented.ArgParserMapOfCollection;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.universalrandomizer.parser.argparser.ArgParserIndexedGetter;
import redactedrice.universalrandomizer.parser.argparser.ArgParserKeepRemove;
import redactedrice.universalrandomizer.pool.MultiPool;
import redactedrice.universalrandomizer.pool.RandomizerPool;
import redactedrice.universalrandomizer.userobjectapis.MultiGetter;

public class KeyedPoolParser extends BaseArgumentedChainableLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"from", "by", "onuse", "duplicates",
            "depth"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0], ARGS_NAMES[1]},
            new String[] {ARGS_NAMES[2], ARGS_NAMES[3], ARGS_NAMES[4]},
            new Object[] {ArgParserKeepRemove.TRUE_NAME, ArgParserKeepRemove.TRUE_NAME, 1},
            new ArgumentParser[] {new ArgParserMapOfCollection(false), new ArgParserIndexedGetter(),
                    new ArgParserKeepRemove(), new ArgParserKeepRemove(),
                    new ArgParserIntSpecialVal("unlimited", -1)});

    public KeyedPoolParser() {
        this(null);
    }

    public KeyedPoolParser(Grouper grouper) {
        super(KeyedPoolParser.class.getSimpleName(), "KeyedPool", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        boolean reuse = (boolean) args.get(ARGS_NAMES[1]);
        boolean removeDupes = !(boolean) args.get(ARGS_NAMES[2]);
        int depth = (int) args.get(ARGS_NAMES[3]);

        @SuppressWarnings("unchecked")
        Map<Object, Stream<Object>> groups = (Map<Object, Stream<Object>>) args.get(ARGS_NAMES[0]);
        Map<Object, RandomizerPool<Object>> pools = groups.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> SinglePoolParser
                        .makePool(entry.getValue(), reuse, removeDupes, depth)));

        @SuppressWarnings("unchecked")
        MultiGetter<Object, Object> getter = (MultiGetter<Object, Object>) args.get(ARGS_NAMES[1]);
        return Response.is(MultiPool.create(pools, getter));
    }
}