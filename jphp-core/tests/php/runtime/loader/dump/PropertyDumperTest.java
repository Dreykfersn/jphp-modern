package php.runtime.loader.dump;

import org.junit.Assert;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.junit.runners.MethodSorters;
import php.runtime.common.Modifier;
import php.runtime.env.Context;
import php.runtime.env.Environment;
import php.runtime.Memory;
import php.runtime.reflection.PropertyEntity;
import php.runtime.reflection.support.TypeDescriptor;
import php.runtime.reflection.support.AttributeEntity;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;

@RunWith(JUnit4.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class PropertyDumperTest {

    private final Context context = new Context(new File("unknown"));
    private final Environment environment = new Environment();
    private final PropertyDumper propertyDumper = new PropertyDumper(context, environment, true);

    @Test
    public void testBasic() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        PropertyEntity propertyEntity = new PropertyEntity(context);
        propertyEntity.setModifier(Modifier.PROTECTED);
        propertyEntity.setName("foobar");
        propertyEntity.setStatic(true);
        propertyEntity.setDefaultValue(Memory.CONST_INT_5);
        propertyEntity.setClazz(null);
        propertyDumper.save(propertyEntity, output);

        PropertyEntity copyEntity = propertyDumper.load(new ByteArrayInputStream(output.toByteArray()));

        Assert.assertEquals("foobar", copyEntity.getName());
        Assert.assertEquals(Memory.CONST_INT_5, copyEntity.getDefaultValue(null));
        Assert.assertTrue(copyEntity.isStatic());
        Assert.assertEquals(Modifier.PROTECTED, copyEntity.getModifier());
    }

    @Test
    public void testTypedPropertyRoundTrip() throws IOException {
        PropertyEntity property = new PropertyEntity(context);
        property.setModifier(Modifier.PUBLIC);
        property.setName("typed");
        property.setPromoted(true);
        property.setAttributes(Arrays.asList(new AttributeEntity(
                "Marker", Arrays.asList(Memory.CONST_INT_5), Arrays.asList("level")
        )));
        property.setTypeDescriptor(TypeDescriptor.intersection(Arrays.asList(
                TypeDescriptor.className("LeftType"),
                TypeDescriptor.className("RightType")
        )));

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        propertyDumper.save(property, output);
        PropertyEntity copy = propertyDumper.load(new ByteArrayInputStream(output.toByteArray()));

        Assert.assertTrue(copy.isTyped());
        Assert.assertTrue(copy.isPromoted());
        Assert.assertEquals("Marker", copy.getAttributes().get(0).getName());
        Assert.assertEquals(Memory.CONST_INT_5, copy.getAttributes().get(0).getArguments().get(0));
        Assert.assertEquals("level", copy.getAttributes().get(0).getArgumentNames().get(0));
        Assert.assertTrue(copy.isUninitializedByDefault());
        Assert.assertEquals(property.getTypeDescriptor(), copy.getTypeDescriptor());
        Assert.assertEquals("LeftType&RightType", copy.getTypeDescriptor().toString());
    }
}
