package redactedrice.universalrandomizer.parser;


public class BinaryExpr implements Expr {
    private final Expr left, right;
    private final String op;

    public BinaryExpr(Expr l, Expr r, String o) {
        left = l;
        right = r;
        op = o;
    }

    public Object eval(Context ctx) {
        int x = (Integer) left.eval(ctx);
        int y = (Integer) right.eval(ctx);
        switch (op) {
        case "+":
            return x + y;
        case "-":
            return x - y;
        case "*":
            return x * y;
        case "/":
            return x / y;
        }
        throw new RuntimeException("Unknown op " + op);
    }
}