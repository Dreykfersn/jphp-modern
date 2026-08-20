package org.develnext.jphp.core.syntax;

import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.token.expr.value.ThrowExprToken;
import org.develnext.jphp.core.tokenizer.token.expr.operator.ValueNullCoalesceIfElseToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ClassStmtToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ExprStmtToken;
import org.develnext.jphp.core.tokenizer.token.stmt.FunctionStmtToken;
import org.junit.Assert;
import org.junit.Test;
import php.runtime.exceptions.support.ErrorException;

import java.util.List;

public class MixedAndThrowSyntaxTest extends AbstractSyntaxTestCase {
    @Test
    public void retainsStandaloneMixedType() {
        List<Token> tree = getSyntaxTree("function identity(mixed $value): mixed { return $value; }");
        FunctionStmtToken function = (FunctionStmtToken) tree.get(0);
        Assert.assertEquals("mixed", function.getArguments().get(0).getTypeDescriptor().toString());
        Assert.assertTrue(function.getArguments().get(0).getTypeDescriptor().allowsNull());
        Assert.assertEquals("mixed", function.getReturnTypeDescriptor().toString());
    }

    @Test(expected = ErrorException.class)
    public void rejectsMixedUnion() {
        getSyntaxTree("function invalid(mixed|string $value) {}");
    }

    @Test
    public void createsThrowExpressionNode() {
        List<Token> tree = getSyntaxTree("$result = $value ?? throw new Exception('missing');");
        ExprStmtToken expression = (ExprStmtToken) tree.get(0);
        boolean found = false;
        for (Token token : expression.getTokens()) {
            if (token instanceof ThrowExprToken) found = true;
            if (token instanceof ValueNullCoalesceIfElseToken) {
                for (Token alternative : ((ValueNullCoalesceIfElseToken) token).getAlternative().getTokens()) {
                    if (alternative instanceof ThrowExprToken) found = true;
                }
            }
        }
        Assert.assertTrue(found);
    }
}
