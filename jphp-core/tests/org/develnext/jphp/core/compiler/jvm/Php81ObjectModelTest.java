package org.develnext.jphp.core.compiler.jvm;

import org.junit.Test;
import org.junit.Assert;

public class Php81ObjectModelTest extends JvmCompilerCase {
    @Test
    public void testEnumsBasic() {
        check("php81/enums_basic.php");
    }

    @Test
    public void testReadonlyBasic() {
        check("php81/readonly_basic.php");
    }

    @Test
    public void testReturnTypes() {
        check("php81/return_types.php");
    }

    @Test
    public void testAttributeCompletion() {
        check("php81/attributes_completion.php");
    }

    @Test
    public void testTypedPropertyEdges() {
        check("php81/typed_property_edges.php");
    }

    @Test
    public void testInvalidDeclarations() {
        assertCompileFails("enum Bad: float { case A = 1.0; }");
        assertCompileFails("enum Duplicate: string { case A = 'x'; case B = 'x'; }");
        assertCompileFails("enum Bad { public int $value; case A; }");
        assertCompileFails("enum Bad { public function __construct() {} case A; }");
        assertCompileFails("enum Bad { case A = 1; }");
        assertCompileFails("enum Bad: int { case A; }");
        assertCompileFails("class Bad implements UnitEnum {}");
        assertCompileFails("class Bad { public readonly $value; }");
        assertCompileFails("class Bad { public static readonly int $value; }");
        assertCompileFails("class Bad { public readonly int $value = 1; }");
        assertCompileFails("readonly class Bad { public static int $value; }");
        assertCompileFails("function bad(never $value) {}");
        assertCompileFails("class Bad { public never $value; }");
        assertCompileFails("function bad(): ?never {}");
        assertCompileFails("function bad(): never { return; }");
        assertCompileFails("function bad(static $value) {}");
        assertCompileFails("class Bad { public int $value = 'wrong'; }");
        assertCompileFails("class A { public int $value; } class B extends A { public string $value; }");
        assertCompileFails("class A { public readonly int $value; } class B extends A { public int $value; }");
        assertCompileFails("readonly class A {} class B extends A {}");
        assertCompileFails("class A {} readonly class B extends A {}");
        assertCompileFails("trait T { public int $value; } readonly class Bad { use T; }");
    }

    private void assertCompileFails(String code) {
        try {
            runDynamic(code, false);
            Assert.fail("Expected compilation to fail: " + code);
        } catch (RuntimeException expected) {
            // Expected compile/fatal error.
        }
    }
}
