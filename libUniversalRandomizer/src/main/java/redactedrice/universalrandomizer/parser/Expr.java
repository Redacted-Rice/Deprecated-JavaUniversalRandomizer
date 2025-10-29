package redactedrice.universalrandomizer.parser;


public interface Expr {
    Object eval(Context ctx);
}