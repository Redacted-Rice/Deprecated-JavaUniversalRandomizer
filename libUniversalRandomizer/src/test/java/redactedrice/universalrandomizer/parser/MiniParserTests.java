package redactedrice.universalrandomizer.parser;


import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.Test;

class MiniScriptTest {

    @Test
    void testSimpleMath() throws Exception {
        Context ctx = new Context();

        // capture output
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(out));

        MiniScriptRunner.run("var x = 2; print(x * 21);", ctx);

        System.setOut(original);

        assertEquals("42\n", out.toString());
    }

    @Test
    void testLoop() throws Exception {
        Context ctx = new Context();

        String code = "var x = 0; while (x < 3) { print(x); x = x + 1; }";

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(out));

        MiniScriptRunner.run(code, ctx);

        System.setOut(original);

        assertEquals("0\n1\n2\n", out.toString());
    }
}