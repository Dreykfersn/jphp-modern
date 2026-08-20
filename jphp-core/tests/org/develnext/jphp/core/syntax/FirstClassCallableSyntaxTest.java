package org.develnext.jphp.core.syntax;

import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.token.expr.value.CallExprToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ExprStmtToken;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class FirstClassCallableSyntaxTest extends AbstractSyntaxTestCase {
    @Test
    public void distinguishesCallableCreationFromArgumentUnpacking() {
        List<Token> tree = getSyntaxTree("$callable = target(...);");
        ExprStmtToken expression = (ExprStmtToken) tree.get(0);
        CallExprToken call = null;
        for (Token token : expression.getTokens()) {
            if (token instanceof CallExprToken) call = (CallExprToken) token;
        }
        Assert.assertNotNull(call);
        Assert.assertTrue(call.isFirstClassCallable());
        Assert.assertTrue(call.getParameters().isEmpty());
    }
}
