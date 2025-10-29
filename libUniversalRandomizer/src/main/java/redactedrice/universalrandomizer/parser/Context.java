package redactedrice.universalrandomizer.parser;


import java.util.HashMap;
import java.util.Map;

public class Context {
    private final Map<String, Object> vars = new HashMap<>();

    public void set(String name, Object val) {
        vars.put(name, val);
    }

    public Object get(String name) {
        return vars.get(name);
    }
}