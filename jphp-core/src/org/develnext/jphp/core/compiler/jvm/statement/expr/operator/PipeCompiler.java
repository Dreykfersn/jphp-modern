package org.develnext.jphp.core.compiler.jvm.statement.expr.operator;

import org.develnext.jphp.core.compiler.common.misc.StackItem;
import org.develnext.jphp.core.compiler.jvm.misc.LocalVariable;
import org.develnext.jphp.core.compiler.jvm.statement.ExpressionStmtCompiler;
import org.develnext.jphp.core.compiler.jvm.statement.expr.BaseExprCompiler;
import org.develnext.jphp.core.tokenizer.token.expr.operator.PipeExprToken;
import php.runtime.Memory;
import php.runtime.env.Environment;
import php.runtime.env.TraceInfo;
import php.runtime.invoke.InvokeHelper;

/** Lowers {@code value |> callable} to a one-argument callable invocation. */
public class PipeCompiler extends BaseExprCompiler<PipeExprToken> {
    public PipeCompiler(ExpressionStmtCompiler exprCompiler) {
        super(exprCompiler);
    }

    @Override
    public void write(PipeExprToken pipe, boolean returnValue) {
        if (expr.stackEmpty(true)) {
            expr.unexpectedToken(pipe);
        }
        StackItem callable = expr.stackPop();

        if (expr.stackEmpty(true)) {
            expr.unexpectedToken(pipe);
        }
        StackItem value = expr.stackPop();

        // PHP guarantees that the left expression is evaluated before the
        // right callable expression. Keep the value in a compiler temporary.
        LocalVariable pipedValue = method.addLocalVariable(
                "~pipe~" + method.nextStatementIndex(PipeExprToken.class),
                null,
                Memory.class
        );
        expr.writePush(value);
        expr.writePopBoxing();
        expr.writeVarStore(pipedValue, false, true);

        expr.writePush(callable);
        expr.writePopBoxing();
        expr.writePushSingleParameter(pipedValue);
        expr.writePushEnv();
        expr.writePushTraceInfo(pipe);
        expr.writeSysStaticCall(
                InvokeHelper.class,
                "callAny",
                Memory.class,
                Memory.class,
                Memory[].class,
                Environment.class,
                TraceInfo.class
        );

        if (!returnValue) {
            expr.writePopAll(1);
        }
    }
}
