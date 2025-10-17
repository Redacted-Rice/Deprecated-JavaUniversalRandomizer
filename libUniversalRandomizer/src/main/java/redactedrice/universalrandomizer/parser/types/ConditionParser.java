package redactedrice.universalrandomizer.parser.types;


import java.util.Map;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedLiteral;
import redactedrice.reflectionhelpers.utils.ComparisonUtils;
import redactedrice.universalrandomizer.condition.Comparison;
import redactedrice.universalrandomizer.condition.SimpleCondition;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserComparable;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserComparison;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserGetter;
import redactedrice.universalrandomizer.userobjectapis.Getter;

public class ConditionParser extends BaseArgumentedLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"where", "is", "to"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0]}, new String[] {ARGS_NAMES[1], ARGS_NAMES[2]},
            new Object[] {Comparison.EQUAL, true}, new ArgumentParser[] {new ArgParserGetter(),
                    new ArgParserComparison(), new ArgParserComparable()});

    public ConditionParser() {
        this(null);
    }

    public ConditionParser(Grouper grouper) {
        super(ConditionParser.class.getSimpleName(), "Condition", grouper, ARGS_DEF);
    }

    @SuppressWarnings("unchecked")
    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        Getter<Object, Object> getter = (Getter<Object, Object>) args.get(ARGS_NAMES[0]);
        Comparison comp = (Comparison) args.get(ARGS_NAMES[1]);
        Object arg = args.get(ARGS_NAMES[2]);
        return Response.is(SimpleCondition.create(getter, comp, arg, ComparisonUtils::safeCompare));
    }
}
