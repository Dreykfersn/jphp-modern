package php.runtime.reflection.support;

import php.runtime.Memory;
import php.runtime.memory.DoubleMemory;
import php.runtime.memory.LongMemory;
import php.runtime.memory.StringMemory;
import php.runtime.memory.ArrayMemory;
import php.runtime.lang.ForeachIterator;
import php.runtime.common.HintType;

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
    private static final int VERSION = 2;
    private static final int FLAG_PROMOTED = 1;
    private static final int FLAG_READONLY = 2;
    private static final int FLAG_READONLY_CLASS = 4;
    private static final int FLAG_ENUM_CASE = 8;
    private static final int MAX_ATTRIBUTES = 256;
    private static final int MAX_ARGUMENTS = 256;
    private static final int MAX_TYPE_BYTES = 1024 * 1024;
    private static final int MAX_ARRAY_ITEMS = 4096;
    private static final int MAX_MEMORY_DEPTH = 32;

    private EntityMetadataCodec() {
    }

    public static final class Decoded {
        private final TypeDescriptor typeDescriptor;
        private final boolean promoted;
        private final List<AttributeEntity> attributes;
        private final boolean readOnly;
        private final boolean readOnlyClass;
        private final boolean enumCase;
        private final HintType enumBackingType;
        private final Memory enumBackingValue;

        private Decoded(TypeDescriptor typeDescriptor, boolean promoted, List<AttributeEntity> attributes,
                        boolean readOnly, boolean readOnlyClass, boolean enumCase,
                        HintType enumBackingType, Memory enumBackingValue) {
            this.typeDescriptor = typeDescriptor;
            this.promoted = promoted;
            this.attributes = attributes;
            this.readOnly = readOnly;
            this.readOnlyClass = readOnlyClass;
            this.enumCase = enumCase;
            this.enumBackingType = enumBackingType;
            this.enumBackingValue = enumBackingValue;
        }

        public TypeDescriptor getTypeDescriptor() { return typeDescriptor; }
        public boolean isPromoted() { return promoted; }
        public List<AttributeEntity> getAttributes() { return attributes; }
        public boolean isReadOnly() { return readOnly; }
        public boolean isReadOnlyClass() { return readOnlyClass; }
        public boolean isEnumCase() { return enumCase; }
        public HintType getEnumBackingType() { return enumBackingType; }
        public Memory getEnumBackingValue() { return enumBackingValue; }
    }

    public static byte[] encode(TypeDescriptor type, boolean promoted, List<AttributeEntity> attributes)
            throws IOException {
        return encode(type, promoted, attributes, false, false, false, null, null);
    }

    public static byte[] encodeProperty(TypeDescriptor type, boolean promoted,
                                        List<AttributeEntity> attributes, boolean readOnly) throws IOException {
        return encode(type, promoted, attributes, readOnly, false, false, null, null);
    }

    public static byte[] encodeClass(List<AttributeEntity> attributes, boolean readOnlyClass,
                                     HintType enumBackingType) throws IOException {
        return encode(null, false, attributes, false, readOnlyClass, false, enumBackingType, null);
    }

    public static byte[] encodeConstant(List<AttributeEntity> attributes, boolean enumCase,
                                        Memory enumBackingValue) throws IOException {
        return encode(null, false, attributes, false, false, enumCase, null, enumBackingValue);
    }

    private static byte[] encode(TypeDescriptor type, boolean promoted, List<AttributeEntity> attributes,
                                 boolean readOnly, boolean readOnlyClass, boolean enumCase,
                                 HintType enumBackingType, Memory enumBackingValue) throws IOException {
        boolean hasAttributes = attributes != null && !attributes.isEmpty();
        if (type == null && !promoted && !hasAttributes && !readOnly && !readOnlyClass
                && !enumCase && enumBackingType == null && enumBackingValue == null) {
            return null;
        }

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream output = new DataOutputStream(bytes);
        output.writeInt(MAGIC);
        output.writeByte(VERSION);
        int flags = (promoted ? FLAG_PROMOTED : 0)
                | (readOnly ? FLAG_READONLY : 0)
                | (readOnlyClass ? FLAG_READONLY_CLASS : 0)
                | (enumCase ? FLAG_ENUM_CASE : 0);
        output.writeInt(flags);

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
                    writeMemory(output, attribute.getArguments().get(i), 0);
                }
            }
        }
        output.writeByte(enumBackingType == HintType.INT ? 1 : enumBackingType == HintType.STRING ? 2 : 0);
        output.writeBoolean(enumBackingValue != null);
        if (enumBackingValue != null) writeMemory(output, enumBackingValue, 0);
        output.flush();
        return bytes.toByteArray();
    }

    public static Decoded decode(byte[] bytes) throws IOException {
        if (bytes == null || bytes.length == 0) {
            return emptyDecoded();
        }

        DataInputStream input = new DataInputStream(new ByteArrayInputStream(bytes));
        int magic = input.readInt();
        if (magic != MAGIC) {
            return new Decoded(TypeDescriptorCodec.decode(bytes), false,
                    Collections.<AttributeEntity>emptyList(), false, false, false, null, null);
        }
        int version = input.readUnsignedByte();
        if (version != 1 && version != VERSION) throw new IOException("Unsupported entity metadata version: " + version);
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
                arguments.add(readMemory(input, 0));
            }
            attributes.add(new AttributeEntity(name, arguments, names));
        }
        HintType enumBackingType = null;
        Memory enumBackingValue = null;
        if (version >= 2) {
            int backingTag = input.readUnsignedByte();
            if (backingTag == 1) enumBackingType = HintType.INT;
            else if (backingTag == 2) enumBackingType = HintType.STRING;
            else if (backingTag != 0) throw new IOException("Invalid enum backing type tag");
            if (input.readBoolean()) enumBackingValue = readMemory(input, 0);
        }
        if (input.available() != 0) throw new IOException("Trailing entity metadata data");
        return new Decoded(type, (flags & FLAG_PROMOTED) != 0,
                Collections.unmodifiableList(attributes),
                (flags & FLAG_READONLY) != 0,
                (flags & FLAG_READONLY_CLASS) != 0,
                (flags & FLAG_ENUM_CASE) != 0,
                enumBackingType, enumBackingValue);
    }

    private static Decoded emptyDecoded() {
        return new Decoded(null, false, Collections.<AttributeEntity>emptyList(),
                false, false, false, null, null);
    }

    private static void writeMemory(DataOutputStream output, Memory value, int depth) throws IOException {
        if (depth > MAX_MEMORY_DEPTH) throw new IOException("Attribute argument nesting is too deep");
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
                case ARRAY:
                    ArrayMemory array = scalar.toValue(ArrayMemory.class);
                    if (array.size() > MAX_ARRAY_ITEMS) throw new IOException("Attribute array is too large");
                    output.writeByte(5);
                    output.writeInt(array.size());
                    ForeachIterator iterator = array.foreachIterator(false, false);
                    while (iterator.next()) {
                        writeMemory(output, iterator.getMemoryKey(), depth + 1);
                        writeMemory(output, iterator.getValue(), depth + 1);
                    }
                    break;
                default:
                    throw new IOException("Unsupported attribute argument memory type: " + scalar.getRealType());
            }
        }
    }

    private static Memory readMemory(DataInputStream input, int depth) throws IOException {
        if (depth > MAX_MEMORY_DEPTH) throw new IOException("Attribute argument nesting is too deep");
        switch (input.readUnsignedByte()) {
            case 0: return Memory.NULL;
            case 1: return input.readBoolean() ? Memory.TRUE : Memory.FALSE;
            case 2: return LongMemory.valueOf(input.readLong());
            case 3: return DoubleMemory.valueOf(input.readDouble());
            case 4: return StringMemory.valueOf(input.readUTF());
            case 5:
                int size = input.readInt();
                if (size < 0 || size > MAX_ARRAY_ITEMS) throw new IOException("Invalid attribute array size");
                ArrayMemory result = new ArrayMemory();
                for (int i = 0; i < size; i++) {
                    Memory key = readMemory(input, depth + 1);
                    Memory value = readMemory(input, depth + 1);
                    result.put(ArrayMemory.toKey(key), value);
                }
                return result.toConstant();
            default: throw new IOException("Unsupported attribute argument memory tag");
        }
    }
}
