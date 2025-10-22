package redactedrice.universalrandomizer.parser.stream;


import java.util.Map;
import java.util.Random;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedChainableLiteral;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserStreamOrGroup;
import redactedrice.universalrandomizer.utils.GroupUtils;
import redactedrice.universalrandomizer.utils.StreamUtils;

public class ShuffleParser extends BaseArgumentedChainableLiteral {
    private static final String[] ARGS_NAMES = new String[] {"from"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0]}, new String[] {}, new Object[] {},
            new ArgumentParser[] {new ArgParserStreamOrGroup()});
    protected Random rand;

    public ShuffleParser() {
        this(null);
    }

    public ShuffleParser(Grouper grouper) {
        super(ShuffleParser.class.getSimpleName(), "shuffle", grouper, ARGS_NAMES[0], ARGS_DEF);
    }

    public void setRandom(Random rand) {
        this.rand = rand;
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        if (args.get(ARGS_NAMES[0]) instanceof Stream<?> stream) {
            return Response.is(StreamUtils.shuffle(stream, rand));
        }
        return Response.is(GroupUtils.shuffle((Map<?, ?>) args.get(ARGS_NAMES[0]), rand));
    }
}
