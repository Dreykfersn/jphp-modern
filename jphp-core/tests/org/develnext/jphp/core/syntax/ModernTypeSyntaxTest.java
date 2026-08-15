package org.develnext.jphp.core.syntax;

import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.token.stmt.FunctionStmtToken;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import php.runtime.exceptions.support.ErrorException;
import php.runtime.reflection.support.TypeDescriptor;

import java.util.List;

@RunWith(JUnit4.class)
public class ModernTypeSyntaxTest extends AbstractSyntaxTestCase {
    @Test
    public void parsesStructuralParameterAndDnfReturn() {
        List<Token> tree = getSyntaxTree(
                "function typed(int|string $value): (LeftType&RightType)|FallbackType { return $value; }"
        );
        FunctionStmtToken function = (FunctionStmtToken) tree.get(0);

        Assert.assertEquals(TypeDescriptor.Kind.UNION, function.getArguments().get(0).getTypeDescriptor().getKind());
        Assert.assertEquals("string|int", function.getArguments().get(0).getTypeDescriptor().toString());
        Assert.assertEquals(TypeDescriptor.Kind.UNION, function.getReturnTypeDescriptor().getKind());
        Assert.assertEquals("(LeftType&RightType)|FallbackType", function.getReturnTypeDescriptor().toString());
    }

    @Test(expected = ErrorException.class)
    public void rejectsUnparenthesizedDnf() {
        getSyntaxTree("function invalid(LeftType&RightType|FallbackType $value) {} ");
    }

    @Test(expected = ErrorException.class)
    public void rejectsDuplicateUnionMember() {
        getSyntaxTree("function invalid(int|int $value) {} ");
    }

    @Test(expected = ErrorException.class)
    public void rejectsBuiltinIntersectionMember() {
        getSyntaxTree("function invalid(int&RightType $value) {} ");
    }
}
