package org.develnext.jphp.core.compiler.jvm.statement.expr.value;

import org.develnext.jphp.core.compiler.jvm.statement.ExpressionStmtCompiler;
import org.develnext.jphp.core.compiler.jvm.statement.expr.BaseExprCompiler;
import org.develnext.jphp.core.tokenizer.token.expr.value.ThrowExprToken;
import php.runtime.Memory;
import php.runtime.env.Environment;
import php.runtime.env.TraceInfo;

public class ThrowExprCompiler extends BaseExprCompiler<ThrowExprToken> {
    public ThrowExprCompiler(ExpressionStmtCompiler exprCompiler) {
        super(exprCompiler);
    }

    @Override
    public void write(ThrowExprToken token, boolean returnValue) {
        expr.writePushEnv();
        expr.writePushTraceInfo(token.getException());
        expr.writeExpression(token.getException(), true, false, true);
        expr.writePopBoxing();
        expr.writeSysDynamicCall(Environment.class, "__throwException", void.class,
                TraceInfo.class, Memory.class);
        if (returnValue) expr.writePushNull();
    }
}
