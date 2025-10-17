package redactedrice.universalrandomizer.parser.argparsers;


import java.util.Map;

import redactedrice.modularparser.literal.argumented.ArgParserStringEnum;

public class ArgParserKeepRemove extends ArgParserStringEnum<Boolean> {
    public static final String TRUE_NAME = "keep";
    public static final String FALSE_NAME = "remove";

    public ArgParserKeepRemove() {
        super(Map.of(TRUE_NAME, true, FALSE_NAME, false));
    }

    @Override
    public Class<?> expectedType() {
        return Boolean.class;
    }
}
