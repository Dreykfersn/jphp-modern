package org.develnext.jphp.core.compiler.jvm.statement;

import org.develnext.jphp.core.compiler.jvm.JvmCompiler;
import org.develnext.jphp.core.tokenizer.token.stmt.AttributeStmtToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ExprStmtToken;
import php.runtime.Memory;
import php.runtime.exceptions.support.ErrorType;
import php.runtime.reflection.support.AttributeEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class AttributeCompiler {
    private AttributeCompiler() {
    }

    static List<AttributeEntity> compile(JvmCompiler compiler, List<AttributeStmtToken> groups) {
        if (groups == null || groups.isEmpty()) return Collections.emptyList();

        ExpressionStmtCompiler expressions = new ExpressionStmtCompiler(compiler);
        List<AttributeEntity> result = new ArrayList<AttributeEntity>();
        for (AttributeStmtToken group : groups) {
            for (AttributeStmtToken.Item item : group.getItems()) {
                List<Memory> arguments = new ArrayList<Memory>();
                for (ExprStmtToken expression : item.getArguments()) {
                    Memory value = expressions.writeExpression(expression, true, true, false);
                    if (value == null || value.isArray() || value.isObject() || value.isResource()) {
                        compiler.getEnvironment().error(
                                expression.toTraceInfo(compiler.getContext()), ErrorType.E_COMPILE_ERROR,
                                "Attribute argument must be a constant scalar expression"
                        );
                    }
                    arguments.add(value.toImmutable());
                }
                result.add(new AttributeEntity(item.getName().getName(), arguments, item.getArgumentNames()));
            }
        }
        return result;
    }
}
