package redactedrice.universalrandomizer.parser;


import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.codehaus.groovy.ast.ClassNode;
import org.codehaus.groovy.ast.CodeVisitorSupport;
import org.codehaus.groovy.ast.FieldNode;
import org.codehaus.groovy.ast.MethodNode;
import org.codehaus.groovy.ast.expr.ConstructorCallExpression;
import org.codehaus.groovy.ast.expr.Expression;
import org.codehaus.groovy.ast.expr.MethodCallExpression;
import org.codehaus.groovy.ast.expr.PropertyExpression;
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

    // Compilation customizer that blocks any call to execute()
    public static class ExecuteCallBlocker extends CompilationCustomizer {
        public ExecuteCallBlocker() {
            super(CompilePhase.SEMANTIC_ANALYSIS);
        }

        @Override
        public void call(SourceUnit source, GeneratorContext context, ClassNode classNode) {
            CodeVisitorSupport visitor = new CodeVisitorSupport() {
                @Override
                public void visitMethodCallExpression(MethodCallExpression call) {
                    String name = call.getMethodAsString();
                    if ("execute".equals(name)) {
                        // Fail compilation immediately
                        throw new SecurityException("execute() is disabled in this sandbox");
                    }
                    super.visitMethodCallExpression(call);
                }

                @Override
                public void visitPropertyExpression(PropertyExpression expr) {
                    String prop = expr.getPropertyAsString();

                    // Block instance-level metaClass
                    if ("metaClass".equals(prop)) {
                        throw new SecurityException("metaClass access is disabled");
                    }

                    // Block GroovySystem.metaClassRegistry
                    if ("metaClassRegistry".equals(prop)) {
                        throw new SecurityException("metaClassRegistry is disabled");
                    }

                    super.visitPropertyExpression(expr);
                }

                @Override
                public void visitConstructorCallExpression(ConstructorCallExpression call) {
                    ClassNode type = call.getType();
                    if (type != null) {
                        String fqcn = type.getName();
                        if ("java.lang.ProcessBuilder".equals(fqcn)) {
                            throw new SecurityException(
                                    "ProcessBuilder is disabled in this sandbox");
                        }
                    }
                    super.visitConstructorCallExpression(call);
                }
            };

            // Visit all methods
            for (MethodNode mn : classNode.getMethods()) {
                Statement code = mn.getCode();
                if (code != null) {
                    code.visit(visitor);
                }
            }

            // Visit field initializers
            for (FieldNode fn : classNode.getFields()) {
                Expression init = fn.getInitialExpression();
                if (init != null) {
                    init.visit(visitor);
                }
            }

            // Visit object initializer statements (instance init blocks)
            for (Statement s : classNode.getObjectInitializerStatements()) {
                s.visit(visitor);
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

        CompilerConfiguration config = new CompilerConfiguration();
        config.addCompilationCustomizers(secure, new ExecuteCallBlocker());

        this.shell = new GroovyShell(new RestrictedClassLoader(), binding, config);
    }

    public Object runScript(String script) {
        return shell.evaluate(script);
    }
}
