package org.develnext.jphp.core.syntax;

import org.develnext.jphp.core.tokenizer.token.Token;
import org.develnext.jphp.core.tokenizer.token.stmt.ClassStmtToken;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class AttributeSyntaxTest extends AbstractSyntaxTestCase {
    @Test
    public void attachesGroupsToCommonDeclarationSites() {
        List<Token> tree = getSyntaxTree(
                "#[Top('class')] class Example { #[Field] public string $value; " +
                "#[Action(level: 2)] function run(#[Input] string $input) {} }"
        );
        ClassStmtToken clazz = (ClassStmtToken) tree.get(0);

        Assert.assertEquals("Top", clazz.getAttributes().get(0).getItems().get(0).getName().getName());
        Assert.assertEquals(1, clazz.getProperties().get(0).getAttributes().size());
        Assert.assertEquals("Action", clazz.getMethods().get(0).getAttributes().get(0).getItems().get(0).getName().getName());
        Assert.assertEquals("level", clazz.getMethods().get(0).getAttributes().get(0)
                .getItems().get(0).getArgumentNames().get(0));
        Assert.assertEquals(1, clazz.getMethods().get(0).getArguments().get(0).getAttributes().size());
    }

    @Test
    public void supportsQualifiedNamesMultipleItemsAndGroups() {
        List<Token> tree = getSyntaxTree("#[Vendor\\One, Two] #[Three] class Example {}");
        ClassStmtToken clazz = (ClassStmtToken) tree.get(0);
        Assert.assertEquals(2, clazz.getAttributes().size());
        Assert.assertEquals(2, clazz.getAttributes().get(0).getItems().size());
        Assert.assertEquals("Vendor\\One", clazz.getAttributes().get(0).getItems().get(0).getName().getName());
        Assert.assertEquals("Two", clazz.getAttributes().get(0).getItems().get(1).getName().getName());
        Assert.assertEquals("Three", clazz.getAttributes().get(1).getItems().get(0).getName().getName());
    }
}
