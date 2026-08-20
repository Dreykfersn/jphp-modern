package org.develnext.jphp.core.syntax;

import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.token.stmt.ClassStmtToken;
import org.develnext.jphp.core.tokenizer.token.stmt.ClassVarStmtToken;
import org.develnext.jphp.core.tokenizer.token.stmt.MethodStmtToken;
import org.junit.Assert;
import org.junit.Test;
import php.runtime.common.Modifier;
import php.runtime.exceptions.support.ErrorException;

import java.util.List;

public class ConstructorPromotionSyntaxTest extends AbstractSyntaxTestCase {
    @Test
    public void createsPropertyAndRetainsParameterMetadata() {
        List<Token> tree = getSyntaxTree(
                "class Example { function __construct(public int|string $id, protected ?string $note = null) {} }"
        );
        ClassStmtToken clazz = (ClassStmtToken) tree.get(0);
        MethodStmtToken constructor = clazz.getMethods().get(0);
        ClassVarStmtToken id = clazz.getProperties().get(0);

        Assert.assertTrue(constructor.getArguments().get(0).isPromoted());
        Assert.assertEquals(Modifier.PUBLIC, constructor.getArguments().get(0).getPromotedModifier());
        Assert.assertTrue(id.isPromoted());
        Assert.assertEquals("id", id.getVariable().getName());
        Assert.assertEquals("string|int", id.getTypeDescriptor().toString());
    }

    @Test(expected = ErrorException.class)
    public void rejectsPromotionOutsideConstructor() {
        getSyntaxTree("class Example { function method(public int $id) {} }");
    }

    @Test(expected = ErrorException.class)
    public void rejectsDuplicateDeclaredProperty() {
        getSyntaxTree("class Example { public int $id; function __construct(public int $id) {} }");
    }
}
