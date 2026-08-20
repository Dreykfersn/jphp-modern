package php.runtime.reflection.support;

import php.runtime.Memory;
import php.runtime.memory.DoubleMemory;
import php.runtime.memory.LongMemory;
import php.runtime.memory.StringMemory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Bounded versioned envelope for declaration type, promotion, and PHP attributes. */
public final class EntityMetadataCodec {
    private static final int MAGIC = 0x4A4D4554; // JMET
    private static final int VERSION = 1;
    private static final int FLAG_PROMOTED = 1;
    private static final int MAX_ATTRIBUTES = 256;
    private static final int MAX_ARGUMENTS = 256;
    private static final int MAX_TYPE_BYTES = 1024 * 1024;

    private EntityMetadataCodec() {
    }

    public static final class Decoded {
        private final TypeDescriptor typeDescriptor;
        private final boolean promoted;
        private final List<AttributeEntity> attributes;

        private Decoded(TypeDescriptor typeDescriptor, boolean promoted, List<AttributeEntity> attributes) {
            this.typeDescriptor = typeDescriptor;
            this.promoted = promoted;
            this.attributes = attributes;
        }

        public TypeDescriptor getTypeDescriptor() { return typeDescriptor; }
        public boolean isPromoted() { return promoted; }
        public List<AttributeEntity> getAttributes() { return attributes; }
    }

    public static byte[] encode(TypeDescriptor type, boolean promoted, List<AttributeEntity> attributes)
            throws IOException {
        boolean hasAttributes = attributes != null && !attributes.isEmpty();
        if (type == null && !promoted && !hasAttributes) {
            return null;
        }

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream output = new DataOutputStream(bytes);
        output.writeInt(MAGIC);
        output.writeByte(VERSION);
        output.writeInt(promoted ? FLAG_PROMOTED : 0);

        byte[] typeBytes = TypeDescriptorCodec.encode(type);
        output.writeInt(typeBytes == null ? 0 : typeBytes.length);
        if (typeBytes != null) output.write(typeBytes);

        int count = hasAttributes ? attributes.size() : 0;
        if (count > MAX_ATTRIBUTES) throw new IOException("Too many PHP attributes");
        output.writeShort(count);
        if (hasAttributes) {
            for (AttributeEntity attribute : attributes) {
                output.writeUTF(attribute.getName());
                int argumentCount = attribute.getArguments().size();
                if (argumentCount > MAX_ARGUMENTS) throw new IOException("Too many attribute arguments");
                output.writeShort(argumentCount);
                for (int i = 0; i < argumentCount; i++) {
                    String name = attribute.getArgumentNames().get(i);
                    output.writeBoolean(name != null);
                    if (name != null) output.writeUTF(name);
                    writeMemory(output, attribute.getArguments().get(i));
                }
            }
        }
        output.flush();
        return bytes.toByteArray();
    }

    public static Decoded decode(byte[] bytes) throws IOException {
        if (bytes == null || bytes.length == 0) {
            return new Decoded(null, false, Collections.<AttributeEntity>emptyList());
        }

        DataInputStream input = new DataInputStream(new ByteArrayInputStream(bytes));
        int magic = input.readInt();
        if (magic != MAGIC) {
            return new Decoded(TypeDescriptorCodec.decode(bytes), false,
                    Collections.<AttributeEntity>emptyList());
        }
        int version = input.readUnsignedByte();
        if (version != VERSION) throw new IOException("Unsupported entity metadata version: " + version);
        int flags = input.readInt();

        int typeLength = input.readInt();
        if (typeLength < 0 || typeLength > MAX_TYPE_BYTES || typeLength > input.available()) {
            throw new IOException("Invalid entity type metadata length");
        }
        byte[] typeBytes = new byte[typeLength];
        input.readFully(typeBytes);
        TypeDescriptor type = typeLength == 0 ? null : TypeDescriptorCodec.decode(typeBytes);

        int attributeCount = input.readUnsignedShort();
        if (attributeCount > MAX_ATTRIBUTES) throw new IOException("Too many PHP attributes");
        List<AttributeEntity> attributes = new ArrayList<AttributeEntity>(attributeCount);
        for (int i = 0; i < attributeCount; i++) {
            String name = input.readUTF();
            int argumentCount = input.readUnsignedShort();
            if (argumentCount > MAX_ARGUMENTS) throw new IOException("Too many attribute arguments");
            List<Memory> arguments = new ArrayList<Memory>(argumentCount);
            List<String> names = new ArrayList<String>(argumentCount);
            for (int j = 0; j < argumentCount; j++) {
                names.add(input.readBoolean() ? input.readUTF() : null);
                arguments.add(readMemory(input));
            }
            attributes.add(new AttributeEntity(name, arguments, names));
        }
        if (input.available() != 0) throw new IOException("Trailing entity metadata data");
        return new Decoded(type, (flags & FLAG_PROMOTED) != 0,
                Collections.unmodifiableList(attributes));
    }

    private static void writeMemory(DataOutputStream output, Memory value) throws IOException {
        Memory scalar = value == null ? Memory.NULL : value.toValue();
        if (scalar.isNull()) {
            output.writeByte(0);
        } else {
            switch (scalar.getRealType()) {
                case BOOL:
                    output.writeByte(1); output.writeBoolean(scalar.toBoolean()); break;
                case INT:
                    output.writeByte(2); output.writeLong(scalar.toLong()); break;
                case DOUBLE:
                    output.writeByte(3); output.writeDouble(scalar.toDouble()); break;
                case STRING:
                    output.writeByte(4); output.writeUTF(scalar.toString()); break;
                default:
                    throw new IOException("Unsupported attribute argument memory type: " + scalar.getRealType());
            }
        }
    }

    private static Memory readMemory(DataInputStream input) throws IOException {
        switch (input.readUnsignedByte()) {
            case 0: return Memory.NULL;
            case 1: return input.readBoolean() ? Memory.TRUE : Memory.FALSE;
            case 2: return LongMemory.valueOf(input.readLong());
            case 3: return DoubleMemory.valueOf(input.readDouble());
            case 4: return StringMemory.valueOf(input.readUTF());
            default: throw new IOException("Unsupported attribute argument memory tag");
        }
    }
}
