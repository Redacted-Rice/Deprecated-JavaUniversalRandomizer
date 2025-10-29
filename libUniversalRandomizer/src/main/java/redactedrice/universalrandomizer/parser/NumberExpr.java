package redactedrice.universalrandomizer.parser;


public class NumberExpr implements Expr {
    private final int value;

    public NumberExpr(int v) {
        this.value = v;
    }

    public Object eval(Context ctx) {
        return value;
    }
}