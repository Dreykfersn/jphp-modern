package php.runtime.reflection.support;

import org.junit.Assert;
import org.junit.Test;
import php.runtime.Memory;
import php.runtime.common.HintType;
import php.runtime.memory.ArrayMemory;
import php.runtime.memory.StringMemory;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Arrays;

public class EntityMetadataCodecTest {
    @Test
    public void decodesVersionOneEnvelope() throws Exception {
        TypeDescriptor descriptor = TypeDescriptor.union(Arrays.asList(
                TypeDescriptor.builtin(HintType.INT),
                TypeDescriptor.builtin(HintType.STRING)
        ));
        byte[] typeBytes = TypeDescriptorCodec.encode(descriptor);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream output = new DataOutputStream(bytes);
        output.writeInt(0x4A4D4554); // JMET
        output.writeByte(1);
        output.writeInt(1); // promoted
        output.writeInt(typeBytes.length);
        output.write(typeBytes);
        output.writeShort(0);
        output.flush();

        EntityMetadataCodec.Decoded decoded = EntityMetadataCodec.decode(bytes.toByteArray());
        Assert.assertEquals(descriptor, decoded.getTypeDescriptor());
        Assert.assertTrue(decoded.isPromoted());
        Assert.assertFalse(decoded.isReadOnly());
        Assert.assertFalse(decoded.isReadOnlyClass());
        Assert.assertFalse(decoded.isEnumCase());
        Assert.assertNull(decoded.getEnumBackingType());
        Assert.assertNull(decoded.getEnumBackingValue());
    }

    @Test
    public void decodesLegacyRawTypeDescriptor() throws Exception {
        TypeDescriptor descriptor = TypeDescriptor.nullable(TypeDescriptor.className("Example"));
        EntityMetadataCodec.Decoded decoded = EntityMetadataCodec.decode(TypeDescriptorCodec.encode(descriptor));

        Assert.assertEquals(descriptor, decoded.getTypeDescriptor());
        Assert.assertFalse(decoded.isPromoted());
        Assert.assertTrue(decoded.getAttributes().isEmpty());
    }

    @Test
    public void roundTripsVersionTwoObjectModelMetadata() throws Exception {
        ArrayMemory nested = new ArrayMemory();
        nested.refOfIndex("rank").assign(3);
        ArrayMemory payload = new ArrayMemory();
        payload.add(1);
        payload.add(nested);
        AttributeEntity attribute = new AttributeEntity(
                "Meta",
                Arrays.<Memory>asList(payload),
                Arrays.asList((String) null)
        );

        EntityMetadataCodec.Decoded property = EntityMetadataCodec.decode(
                EntityMetadataCodec.encodeProperty(
                        TypeDescriptor.builtin(HintType.INT), true,
                        Arrays.asList(attribute), true
                )
        );
        Assert.assertTrue(property.isPromoted());
        Assert.assertTrue(property.isReadOnly());
        ArrayMemory decodedPayload = property.getAttributes().get(0).getArguments().get(0)
                .toValue(ArrayMemory.class);
        Assert.assertEquals(1, decodedPayload.valueOfIndex(0).toLong());
        Assert.assertEquals(3, decodedPayload.valueOfIndex(1)
                .toValue(ArrayMemory.class).valueOfIndex("rank").toLong());

        EntityMetadataCodec.Decoded clazz = EntityMetadataCodec.decode(
                EntityMetadataCodec.encodeClass(Arrays.asList(attribute), true, HintType.STRING)
        );
        Assert.assertTrue(clazz.isReadOnlyClass());
        Assert.assertEquals(HintType.STRING, clazz.getEnumBackingType());

        EntityMetadataCodec.Decoded enumCase = EntityMetadataCodec.decode(
                EntityMetadataCodec.encodeConstant(
                        Arrays.asList(attribute), true, StringMemory.valueOf("ready")
                )
        );
        Assert.assertTrue(enumCase.isEnumCase());
        Assert.assertEquals("ready", enumCase.getEnumBackingValue().toString());
    }
}
