package redactedrice.universalrandomizer.parser;


public class VarExpr implements Expr {
    private final String name;

    public VarExpr(String n) {
        this.name = n;
    }

    public Object eval(Context ctx) {
        return ctx.get(name);
    }
}