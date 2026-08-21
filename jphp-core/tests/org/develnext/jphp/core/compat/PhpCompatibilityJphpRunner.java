package org.develnext.jphp.core.compat;

import org.develnext.jphp.core.compiler.jvm.JvmCompiler;
import org.develnext.jphp.core.syntax.SyntaxAnalyzer;
import org.develnext.jphp.core.tokenizer.Tokenizer;
import org.develnext.jphp.zend.ext.standard.StandardExtension;
import php.runtime.common.LangMode;
import php.runtime.env.CompileScope;
import php.runtime.env.Context;
import php.runtime.env.DieException;
import php.runtime.env.Environment;
import php.runtime.ext.CoreExtension;
import php.runtime.ext.SPLExtension;
import php.runtime.reflection.ModuleEntity;

import java.io.File;

/** Executes one compatibility fixture in an isolated JPHP process. */
public final class PhpCompatibilityJphpRunner {
    private PhpCompatibilityJphpRunner() {
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: PhpCompatibilityJphpRunner <fixture.php>");
            System.exit(2);
        }

        Environment environment = null;
        try {
            File fixture = new File(args[0]).getCanonicalFile();
            CompileScope scope = new CompileScope();
            scope.setDebugMode(true);
            scope.setLangMode(LangMode.DEFAULT);
            scope.registerExtension(new CoreExtension());
            scope.registerExtension(new SPLExtension());
            scope.registerExtension(new StandardExtension());

            environment = new Environment(scope, System.out);
            Context context = new Context(fixture);
            SyntaxAnalyzer syntax = new SyntaxAnalyzer(environment, new Tokenizer(context));
            ModuleEntity module = new JvmCompiler(environment, context, syntax).compile(false);

            scope.loadModule(module);
            scope.addUserModule(module);
            environment.registerModule(module);
            environment.getModuleManager().addModule(context.getFileName(), module);
            module.include(environment, environment.getGlobals());
            environment.doFinal();
        } catch (DieException exit) {
            System.exit(exit.getExitCode());
        } catch (Throwable throwable) {
            throwable.printStackTrace(System.err);
            System.exit(255);
        }
    }
}
