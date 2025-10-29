package redactedrice.universalrandomizer.parser;


import java.io.StringReader;
import java.util.List;

public class MiniScriptRunner {
    public static void run(String code, Context ctx) throws Exception {
        MiniScript parser = new MiniScript(new StringReader(code));
        List<Statement> stmts = parser.Program();
        for (Statement s : stmts) {
            s.execute(ctx);
        }
    }
}
