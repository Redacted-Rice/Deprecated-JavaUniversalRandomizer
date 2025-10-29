package redactedrice.universalrandomizer.parser;


public class PrintStmt implements Statement {
    private final Expr expr;

    public PrintStmt(Expr e) {
        expr = e;
    }

    public void execute(Context ctx) {
        System.out.println(expr.eval(ctx));
    }
}