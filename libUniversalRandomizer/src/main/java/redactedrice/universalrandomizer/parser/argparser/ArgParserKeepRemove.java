package redactedrice.universalrandomizer.parser.argparser;


import java.util.Map;

import redactedrice.modularparser.literal.argumented.ArgParserStringEnum;

public class ArgParserKeepRemove extends ArgParserStringEnum<Boolean> {
    public static final String TRUE_NAME = "keep";
    public static final String FALSE_NAME = "remove";

    public ArgParserKeepRemove() {
        super(Map.of(TRUE_NAME, true, FALSE_NAME, false));
    }

    @Override
    protected Class<?> expectedType() {
        return Boolean.class;
    }
}
