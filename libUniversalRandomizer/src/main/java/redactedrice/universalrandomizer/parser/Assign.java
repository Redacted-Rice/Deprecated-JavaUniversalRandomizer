package redactedrice.universalrandomizer.parser;


public class Assign implements Statement {
    private final String name;
    private final Expr expr;

    public Assign(String n, Expr e) {
        name = n;
        expr = e;
    }

    public void execute(Context ctx) {
        ctx.set(name, expr.eval(ctx));
    }
}