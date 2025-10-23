package redactedrice.universalrandomizer.parser;


import static org.junit.Assert.assertThrows;

import java.util.HashMap;
import java.util.Map;

import org.codehaus.groovy.control.CompilationFailedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import groovy.lang.MissingPropertyException;

class GroovyParserTests {
    GroovyParser runner;

    @BeforeEach
    void setup() {
        Map<String, Object> bindings = new HashMap<>();
        bindings.put("factory", new WeaponFactory());

        runner = new GroovyParser(bindings);
    }

    @Test
    void blocked_process() {
        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("\"cmd /c echo hi\".execute()");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("[\"cmd /c echo hi\"].execute()");
        });

        assertThrows(NoClassDefFoundError.class, () -> {
            runner.runScript("Runtime.runtime.exec(\"echo hi\")");
        });

        assertThrows(NoClassDefFoundError.class, () -> {
            runner.runScript("new ProcessBuilder(\"echo\", \"hi\").start()");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("""
                import org.codehaus.groovy.runtime.ProcessGroovyMethods
                "ls".with { ProcessGroovyMethods.execute(delegate) }
            """);
        });
    }

    @Test
    void blocked_system() {
        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("System.setSecurityManager(null)");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("System.load(\"/tmp/libhack.so\")");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("System.loadLibrary(\"/tmp/libhack.so\")");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("System.getenv(\"PATH\")");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("System.getProperties()");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("System.setProperties()");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("System.exit(0)");
        });
    }

    @Test
    void blocked_file() {
        assertThrows(NoClassDefFoundError.class, () -> {
            runner.runScript("def f = new File(\"test.txt\")");
        });
    }

    @Test
    void blocked_url() {
        assertThrows(NoClassDefFoundError.class, () -> {
            runner.runScript("def text = new URL(\"http://example.com\").text");
        });

        assertThrows(NoClassDefFoundError.class, () -> {
            runner.runScript("def sock = new Socket(\"host\", port)");
        });

        assertThrows(MissingPropertyException.class, () -> {
            runner.runScript("groovy.json.JsonSlurper().parse(new URL(\"http://...\"))");
        });

        assertThrows(NoClassDefFoundError.class, () -> {
            runner.runScript("def client = java.net.http.HttpClient.newHttpClient()");
        });
    }

    @Test
    void blocked_reflection() {
        assertThrows(NoClassDefFoundError.class, () -> {
            runner.runScript("def c = Class.forName(\"java.lang.String\")");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("""
                        def s = "hello"
                        def mm = s.metaClass.getMetaMethod("toUpperCase")
                        println mm.invoke(s)   // prints HELLO
                """);
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("""
                    s.metaClass.shout = { -> delegate.toUpperCase() + "!" }
                    println s.shout()  // HELLO!
                """);
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("def mc = groovy.lang.GroovySystem.metaClassRegistry");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("""
                import static groovy.lang.GroovySystem.metaClassRegistry
                println metaClassRegistry   
            """);
        });
    }

    @Test
    void blocked_imports() {
        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("import java.net.Socket");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("import java.net.*");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("import static java.net.Socket");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("import static java.net.*");
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("import java.net.Socket as Sock");
        });
    }

    @Test
    void blocked_aliasing() {
        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("""
                def setSM = System.&setSecurityManager
                setSM(null)
            """);
        });

        assertThrows(CompilationFailedException.class, () -> {
            runner.runScript("""
                this.metaClass.setSM = { System.setSecurityManager(it) }
                setSM(null)
            """);
        });
    }

}

// Example safe API
class WeaponFactory {
    public Weapon create(String name) {
        return new Weapon(name);
    }
}

class Weapon {
    private final String name;

    Weapon(String name) {
        this.name = name;
    }

    public String describe() {
        return "Weapon: " + name;
    }
}
