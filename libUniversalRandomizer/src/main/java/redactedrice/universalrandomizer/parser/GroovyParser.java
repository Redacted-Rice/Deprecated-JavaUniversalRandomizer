package redactedrice.universalrandomizer.parser;


import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.codehaus.groovy.ast.ClassNode;
import org.codehaus.groovy.ast.CodeVisitorSupport;
import org.codehaus.groovy.ast.FieldNode;
import org.codehaus.groovy.ast.MethodNode;
import org.codehaus.groovy.ast.ModuleNode;
import org.codehaus.groovy.ast.expr.Expression;
import org.codehaus.groovy.ast.expr.MethodCallExpression;
import org.codehaus.groovy.ast.expr.PropertyExpression;
import org.codehaus.groovy.ast.expr.StaticMethodCallExpression;
import org.codehaus.groovy.ast.stmt.Statement;
import org.codehaus.groovy.classgen.GeneratorContext;
import org.codehaus.groovy.control.CompilePhase;
import org.codehaus.groovy.control.CompilerConfiguration;
import org.codehaus.groovy.control.SourceUnit;
import org.codehaus.groovy.control.customizers.CompilationCustomizer;
import org.codehaus.groovy.control.customizers.SecureASTCustomizer;

import groovy.lang.Binding;
import groovy.lang.GroovyShell;

public class GroovyParser {

    // Custom ClassLoader that blocks dangerous packages/classes
    static class RestrictedClassLoader extends ClassLoader {
        private static final List<String> BLOCKED_PREFIXES = Arrays.asList("java.io", "java.net",
                "java.lang.reflect", "sun.reflect");
        private static final List<String> BLOCKED_EXACT = Arrays.asList("java.lang.Runtime",
                "java.lang.ProcessBuilder", "java.lang.Process", "java.lang.ProcessHandle",
                "org.codehaus.groovy.runtime.ProcessGroovyMethods", "java.lang.Class",
                "javax.script.ScriptEngineManager");

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            for (String prefix : BLOCKED_PREFIXES) {
                if (name.startsWith(prefix)) {
                    throw new ClassNotFoundException("Access denied: " + name);
                }
            }
            if (BLOCKED_EXACT.contains(name)) {
                throw new ClassNotFoundException("Access denied: " + name);
            }
            return super.loadClass(name, resolve);
        }
    }

    // Compilation customizer that blocks dangerous method/property/constructor usage
    public static class ExecuteCallBlocker extends CompilationCustomizer {
        public ExecuteCallBlocker() {
            super(CompilePhase.SEMANTIC_ANALYSIS);
        }

        @Override
        public void call(SourceUnit source, GeneratorContext context, ClassNode classNode) {
            if (source != null && source.getAST() != null) {
                ModuleNode module = source.getAST();

                // Block all static imports (e.g. import static java.lang.System.setSecurityManager)
                if (!module.getStaticImports().isEmpty()) {
                    throw new SecurityException("Static imports are disabled in this sandbox");
                }

                // Block all static star imports (e.g. import static java.lang.System.*)
                if (!module.getStaticStarImports().isEmpty()) {
                    throw new SecurityException("Static star imports are disabled in this sandbox");
                }
            }

            CodeVisitorSupport visitor = new CodeVisitorSupport() {
                @Override
                public void visitMethodCallExpression(MethodCallExpression call) {
                    String name = call.getMethodAsString();
                    if (isDangerousSystemMethod(name)) {
                        throw new SecurityException(name + " is disabled in this sandbox");
                    }
                    super.visitMethodCallExpression(call);
                }

                @Override
                public void visitStaticMethodCallExpression(StaticMethodCallExpression call) {
                    String method = call.getMethod();
                    if (isDangerousSystemMethod(method)) {
                        throw new SecurityException(method + " is disabled in this sandbox");
                    }
                    super.visitStaticMethodCallExpression(call);
                }

                @Override
                public void visitPropertyExpression(PropertyExpression expr) {
                    String prop = expr.getPropertyAsString();
                    if (isDangerousSystemMethod(prop)) {
                        throw new SecurityException(prop + " is disabled in this sandbox");
                    }
                    super.visitPropertyExpression(expr);
                }
            };

            for (MethodNode mn : classNode.getMethods()) {
                Statement code = mn.getCode();
                if (code != null) {
                    code.visit(visitor);
                }
            }

            for (FieldNode fn : classNode.getFields()) {
                Expression init = fn.getInitialExpression();
                if (init != null) {
                    init.visit(visitor);
                }
            }

            for (Statement s : classNode.getObjectInitializerStatements()) {
                s.visit(visitor);
            }
        }

        // Helper: list of dangerous System methods
        private static boolean isDangerousSystemMethod(String method) {
            if (method == null)
                return false;
            switch (method) {
            case "exit":
            case "setSecurityManager":
            case "load":
            case "loadLibrary":
            case "getenv":
            case "getProperties":
            case "setProperties":
            case "setOut":
            case "setErr":
            case "setIn":
            case "metaClassRegistry":
            case "metaClass":
            case "execute":
                return true;
            default:
                return false;
            }
        }
    }

    private final GroovyShell shell;

    public GroovyParser(Map<String, Object> safeBindings) {
        Binding binding = new Binding();
        safeBindings.forEach(binding::setVariable);

        SecureASTCustomizer secure = new SecureASTCustomizer();
        secure.setImportsWhitelist(Arrays.asList("groovy.lang.Closure", "groovy.lang.GString"));
        secure.setStarImportsWhitelist(Collections.emptyList());
        secure.setPackageAllowed(false);
        secure.setMethodDefinitionAllowed(false);

        // Expression checker: block static calls by method name only
        secure.addExpressionCheckers(expr -> {
            if (expr instanceof StaticMethodCallExpression smc) {
                String method = smc.getMethod();
                if ("setSecurityManager".equals(method)) {
                    throw new SecurityException("Static call to setSecurityManager is disabled");
                }
            }
            return true;
        });

        CompilerConfiguration config = new CompilerConfiguration();
        config.addCompilationCustomizers(secure, new ExecuteCallBlocker());

        this.shell = new GroovyShell(new RestrictedClassLoader(), binding, config);
    }

    public Object runScript(String script) {
        return shell.evaluate(script);
    }
}
