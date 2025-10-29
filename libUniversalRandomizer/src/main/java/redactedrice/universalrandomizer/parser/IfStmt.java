package redactedrice.universalrandomizer.parser;


import java.util.List;

public class IfStmt implements Statement {
    private final Expr cond;
    private final List<Statement> thenBlock, elseBlock;

    public IfStmt(Expr c, List<Statement> t, List<Statement> e) {
        cond = c;
        thenBlock = t;
        elseBlock = e;
    }

    public void execute(Context ctx) {
        boolean b = (Integer) cond.eval(ctx) != 0;
        List<Statement> block = b ? thenBlock : elseBlock;
        if (block != null)
            for (Statement s : block)
                s.execute(ctx);
    }
}