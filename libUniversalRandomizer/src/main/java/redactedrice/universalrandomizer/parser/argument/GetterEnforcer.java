package redactedrice.universalrandomizer.parser.argument;


import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParser;
import redactedrice.universalrandomizer.parser.GetterParser;
import redactedrice.universalrandomizer.userobjectapis.Getter;

public class GetterEnforcer implements ArgumentParser {

    @Override
    public Response<Object> parseArgument(String argument) {
        return GetterParser.parsePath(argument).convert(Object.class);
    }

    @Override
    public boolean isExpectedType(Object argument) {
        return argument instanceof Getter<?, ?> || argument instanceof String;
    }

    @Override
    public String getExpectedTypeName() {
        return Getter.class.getSimpleName();
    }
}
