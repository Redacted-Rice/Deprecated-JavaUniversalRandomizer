package redactedrice.universalrandomizer.parser.types;


import java.util.Map;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.literal.argumented.ArgParserUnquotedString;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.modularparser.literal.argumented.ArgumentsDefinition;
import redactedrice.modularparser.literal.argumented.BaseArgumentedLiteral;
import redactedrice.universalrandomizer.parser.argparsers.ArgParserGetter;

public class GetterParser extends BaseArgumentedLiteral {
    protected static final String[] ARGS_NAMES = new String[] {"field"};
    protected static final ArgumentsDefinition ARGS_DEF = new ArgumentsDefinition(
            new String[] {ARGS_NAMES[0]}, new String[] {}, new Object[] {},
            new ArgumentParser[] {new ArgParserUnquotedString()});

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
        return ArgParserGetter.parsePath(path).convert(Object.class);
    }
}
