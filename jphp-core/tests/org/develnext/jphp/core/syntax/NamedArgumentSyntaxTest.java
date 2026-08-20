package org.develnext.jphp.core.syntax;

import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.token.expr.value.CallExprToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ExprStmtToken;
import org.junit.Assert;
import org.junit.Test;
import php.runtime.exceptions.support.ErrorException;

import java.util.List;

public class NamedArgumentSyntaxTest extends AbstractSyntaxTestCase {
    @Test
    public void retainsNamesInSourceOrder() {
        List<Token> tree = getSyntaxTree("target(second: side(2), first: side(1));");
        ExprStmtToken expression = (ExprStmtToken) tree.get(0);
        CallExprToken call = (CallExprToken) expression.getLast();

        Assert.assertEquals(2, call.getParameters().size());
        Assert.assertEquals("second", call.getParameterName(0));
        Assert.assertEquals("first", call.getParameterName(1));
    }

    @Test(expected = ErrorException.class)
    public void rejectsPositionalAfterNamed() {
        getSyntaxTree("target(first: 1, 2);");
    }

    @Test(expected = ErrorException.class)
    public void rejectsDuplicateName() {
        getSyntaxTree("target(first: 1, first: 2);");
    }
}
