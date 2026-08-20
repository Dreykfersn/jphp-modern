package org.develnext.jphp.core.syntax;

import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.token.expr.operator.NullsafeAccessExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.value.CallExprToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ExprStmtToken;
import org.junit.Assert;
import org.junit.Test;
import php.runtime.exceptions.support.ErrorException;

import java.util.List;

public class NullsafeSyntaxTest extends AbstractSyntaxTestCase {
    @Test
    public void retainsNullsafeAccessInAst() {
        List<Token> tree = getSyntaxTree("$value = $object?->method();");
        ExprStmtToken expression = (ExprStmtToken) tree.get(0);
        boolean found = false;
        for (Token token : expression.getTokens()) {
            if (token instanceof NullsafeAccessExprToken) {
                found = true;
            } else if (token instanceof CallExprToken
                    && ((CallExprToken) token).getName() instanceof NullsafeAccessExprToken) {
                found = true;
            }
        }
        Assert.assertTrue(found);
    }

    @Test(expected = ErrorException.class)
    public void rejectsNullsafeWrite() {
        getSyntaxTree("$object?->property = 1;");
    }
}
