package redactedrice.universalrandomizer.parser.types;


import java.util.Map;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgParserUnquotedString;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedLiteral;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserSetter;

public class SetterParser extends BaseArgumentedLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"field"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0]}, new String[] {}, new Object[] {},
            new ArgumentParser[] {new ArgParserUnquotedString()});

    public SetterParser() {
        this(null);
    }

    public SetterParser(Grouper grouper) {
        super(SetterParser.class.getSimpleName(), "setter", grouper, ARGS_DEF);
    }

    @Override
    public Response<Object> tryEvaluateObject(Map<String, Object> args) {
        // We use type enforcers so the cast is safe
        String path = (String) args.get(ARGS_NAMES[0]);
        return ArgParserSetter.parsePath(path).convert(Object.class);
    }
}
