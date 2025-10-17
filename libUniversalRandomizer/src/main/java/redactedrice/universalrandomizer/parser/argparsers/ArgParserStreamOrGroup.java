package redactedrice.universalrandomizer.parser.argparsers;


import java.util.Map;
import java.util.stream.Stream;

import redactedrice.modularparser.core.Response;
import redactedrice.modularparser.literal.argumented.ArgumentParser;

public class ArgParserStreamOrGroup implements ArgumentParser {

    @Override
    public Response<Object> preparseEvaluate(String argument) {
        return Response.notHandled();
    }

    @Override
    public Response<Object> tryParseArgument(Response<Object> parsed, String argument) {
        if (parsed.wasValueReturned()) {
            if (parsed.getValue() instanceof Stream<?>) {
                return parsed;
            } else if (parsed.getValue() instanceof Map<?, ?> map) {
                if (!map.values().stream().allMatch(v -> v instanceof Stream<?>)) {
                    return Response.error("Was not a map of stream");
                }
                return parsed;
            }
        }
        return Response.error("Passed arguement was of the wrong type");
    }
}
