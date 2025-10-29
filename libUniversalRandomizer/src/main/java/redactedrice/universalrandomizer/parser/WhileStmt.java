package redactedrice.universalrandomizer.parser;


import java.util.List;

public class WhileStmt implements Statement {
    private final Expr cond;
    private final List<Statement> body;

    public WhileStmt(Expr c, List<Statement> b) {
        cond = c;
        body = b;
    }

    public void execute(Context ctx) {
        while ((Integer) cond.eval(ctx) != 0) {
            for (Statement s : body)
                s.execute(ctx);
        }
    }
}