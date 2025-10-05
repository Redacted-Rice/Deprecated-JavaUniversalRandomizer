package redactedrice.universalrandomizer.parser;


import java.util.Map;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedLiteral;
import redactedrice.universalrandomizer.condition.Comparison;
import redactedrice.universalrandomizer.condition.SimpleCondition;
import redactedrice.universalrandomizer.parser.argument.ArgParserComparable;
import redactedrice.universalrandomizer.parser.argument.ArgParserComparison;
import redactedrice.universalrandomizer.parser.argument.ArgParserGetter;
import redactedrice.universalrandomizer.userobjectapis.Getter;

public class ConditionParser extends BaseArgumentedLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"where", "is", "to"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0]}, new String[] {}, new Object[] {}, new ArgumentParser[] {
                    new ArgParserGetter(), new ArgParserComparison(), new ArgParserComparable()});

    public ConditionParser() {
        this(null);
    }

    public ConditionParser(Grouper grouper) {
        super(ConditionParser.class.getSimpleName(), "Condition", grouper, ARGS_DEF);
    }

    @SuppressWarnings("unchecked")
	public static int safeCompare(Object a, Object b) {
        if (a == null && b == null) return 0;
        if (a == null) return -1;
        if (b == null) return 1;

        try {
            return ((Comparable<Object>)a).compareTo(b);
        } catch (NullPointerException | ClassCastException e) {
            throw new IllegalArgumentException("Cannot compare " + a + " to " + b, e);
        }
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        Getter<Object, Object> getter = (Getter<Object, Object>) args
                .get(ARGS_NAMES[0]);
        Comparison comp = (Comparison) args.get(ARGS_NAMES[1]);
        Object arg = args.get(ARGS_NAMES[2]);
        return Response.is(SimpleCondition.create(getter, comp, arg, ConditionParser::safeCompare));
    }
}
