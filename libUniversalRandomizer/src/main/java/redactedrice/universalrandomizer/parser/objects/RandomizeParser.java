package redactedrice.universalrandomizer.parser.objects;


import java.util.Map;
import java.util.Random;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgParserStream;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedLiteral;
import redactedrice.universalrandomizer.parser.argparser.ArgParserSetter;
import redactedrice.universalrandomizer.parser.argparser.ArgParserSinglePool;
import redactedrice.universalrandomizer.pool.RandomizerSinglePool;
import redactedrice.universalrandomizer.randomize.Randomizer;
import redactedrice.universalrandomizer.randomize.SingleRandomizer;
import redactedrice.universalrandomizer.userobjectapis.Setter;


public class RandomizeParser extends BaseArgumentedLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"from", "set", "using"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0], ARGS_NAMES[1], ARGS_NAMES[2]}, new String[] {},
            new String[] {},
            new ArgumentParser[] {new ArgParserStream(false), new ArgParserSetter(), new ArgParserSinglePool()});

    protected Random rand;

    public RandomizeParser(Random rand) {
        this(rand, null);
    }

    public RandomizeParser(Random rand, Grouper grouper) {
        super(RandomizeParser.class.getSimpleName(), "randomize", grouper, ARGS_DEF);
        this.rand = rand;
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        @SuppressWarnings("unchecked")
		Stream<Object> stream = (Stream<Object>) args.get(ARGS_NAMES[0]);
        @SuppressWarnings("unchecked")
		Setter<Object, Object> setter = (Setter<Object, Object>) args.get(ARGS_NAMES[1]);
        @SuppressWarnings("unchecked")
		RandomizerSinglePool<Object> pool = (RandomizerSinglePool<Object>) args.get(ARGS_NAMES[2]);

        Randomizer<Object, Object> randomizer = SingleRandomizer.create(setter);
        return Response.is(randomizer.perform(stream, pool, rand));
    }
}