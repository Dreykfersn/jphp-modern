package php.runtime.loader.dump;

import org.junit.Assert;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.junit.runners.MethodSorters;
import php.runtime.common.HintType;
import php.runtime.common.Modifier;
import php.runtime.env.Context;
import php.runtime.env.Environment;
import php.runtime.reflection.MethodEntity;
import php.runtime.reflection.ParameterEntity;
import php.runtime.reflection.support.TypeDescriptor;
import php.runtime.reflection.support.AttributeEntity;
import php.runtime.Memory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;

@RunWith(JUnit4.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class MethodDumperTest {
    private final Context context = new Context(new File("unknown"));
    private final Environment environment = new Environment();
    private final MethodDumper dumper = new MethodDumper(context, environment, true);

    @Test
    public void testBasic() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        MethodEntity entity = new MethodEntity(context);
        entity.setName("foobar");
        entity.setAbstract(true);
        entity.setFinal(true);
        entity.setModifier(Modifier.PROTECTED);
        entity.setAbstractable(true);
        entity.setImmutable(true);
        entity.setReturnReference(true);

        dumper.save(entity, output);

        MethodEntity copyEntity = dumper.load(new ByteArrayInputStream(output.toByteArray()));

        Assert.assertEquals("foobar", copyEntity.getName());
        Assert.assertEquals(Modifier.PROTECTED, copyEntity.getModifier());
        Assert.assertTrue(copyEntity.isAbstract());
        Assert.assertTrue(copyEntity.isFinal());
        Assert.assertTrue(copyEntity.isAbstractable());
        Assert.assertTrue(copyEntity.isImmutable());
        Assert.assertTrue(copyEntity.isReturnReference());
    }

    @Test
    public void testWithArgs() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        MethodEntity entity = new MethodEntity(context);
        entity.setName("foobar");
        entity.setModifier(Modifier.PUBLIC);
        entity.setParameters(new ParameterEntity[]{
                new ParameterEntity(context){{
                    setName("param1");
                    setType(HintType.ARRAY);
                }},
                new ParameterEntity(context){{
                    setName("param2");
                }}
        });


        dumper.save(entity, output);
        MethodEntity copyEntity = dumper.load(new ByteArrayInputStream(output.toByteArray()));
        Assert.assertEquals("foobar", copyEntity.getName());
        Assert.assertEquals(2, copyEntity.getParameters().length);
        Assert.assertEquals("param1", copyEntity.getParameters()[0].getName());
        Assert.assertEquals(HintType.ARRAY, copyEntity.getParameters()[0].getType());
        Assert.assertEquals("param2", copyEntity.getParameters()[1].getName());
    }

    @Test
    public void testStructuralTypesRoundTrip() throws IOException {
        TypeDescriptor intersection = TypeDescriptor.intersection(Arrays.asList(
                TypeDescriptor.className("LeftType"),
                TypeDescriptor.className("RightType")
        ));
        TypeDescriptor dnf = TypeDescriptor.union(Arrays.asList(
                intersection,
                TypeDescriptor.className("FallbackType")
        ));

        ParameterEntity parameter = new ParameterEntity(context);
        parameter.setName("value");
        parameter.setTypeDescriptor(TypeDescriptor.union(Arrays.asList(
                TypeDescriptor.builtin(HintType.INT),
                TypeDescriptor.builtin(HintType.STRING)
        )));

        MethodEntity entity = new MethodEntity(context);
        entity.setName("typed");
        entity.setModifier(Modifier.PUBLIC);
        entity.setReturnTypeDescriptor(dnf);
        entity.setParameters(new ParameterEntity[]{parameter});
        entity.setAttributes(Arrays.asList(new AttributeEntity(
                "MethodMarker", Arrays.asList(Memory.TRUE), Arrays.asList((String) null)
        )));
        parameter.setAttributes(Arrays.asList(new AttributeEntity(
                "ParameterMarker", Arrays.asList(Memory.CONST_INT_5), Arrays.asList("level")
        )));

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        dumper.save(entity, output);
        MethodEntity copy = dumper.load(new ByteArrayInputStream(output.toByteArray()));

        Assert.assertEquals(dnf, copy.getReturnTypeDescriptor());
        Assert.assertEquals("(LeftType&RightType)|FallbackType", copy.getReturnTypeDescriptor().toString());
        Assert.assertEquals(parameter.getTypeDescriptor(), copy.getParameters()[0].getTypeDescriptor());
        Assert.assertEquals("string|int", copy.getParameters()[0].getTypeDescriptor().toString());
        Assert.assertEquals("MethodMarker", copy.getAttributes().get(0).getName());
        Assert.assertEquals("ParameterMarker", copy.getParameters()[0].getAttributes().get(0).getName());
    }
}
