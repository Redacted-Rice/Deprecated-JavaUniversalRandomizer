package redactedrice.universalrandomizer.parser.argument;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.universalrandomizer.parser.SetterParser;
import redactedrice.universalrandomizer.userobjectapis.Setter;

public class SetterEnforcer implements ArgumentParser {

    @Override
    public Response<Object> parseArgument(String argument) {
        return SetterParser.parsePath(argument).convert(Object.class);
    }

    @Override
    public boolean isExpectedType(Object argument) {
        return argument instanceof Setter<?, ?> || argument instanceof String;
    }

    @Override
    public String getExpectedTypeName() {
        return Setter.class.getSimpleName();
    }
}
