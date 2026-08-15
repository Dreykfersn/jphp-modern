package php.runtime.reflection.support;

import php.runtime.common.HintType;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Versioned binary codec used inside the existing entity raw-data sections. */
public final class TypeDescriptorCodec {
    private static final int MAGIC = 0x4A545950; // JTYP
    private static final int VERSION = 1;
    private static final int MAX_DEPTH = 32;
    private static final int MAX_MEMBERS = 256;

    private TypeDescriptorCodec() {
    }

    public static byte[] encode(TypeDescriptor descriptor) throws IOException {
        if (descriptor == null) {
            return null;
        }

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream output = new DataOutputStream(bytes);
        output.writeInt(MAGIC);
        output.writeByte(VERSION);
        write(output, descriptor, 0);
        output.flush();
        return bytes.toByteArray();
    }

    public static TypeDescriptor decode(byte[] bytes) throws IOException {
        if (bytes == null || bytes.length == 0) {
            return null;
        }

        DataInputStream input = new DataInputStream(new ByteArrayInputStream(bytes));
        if (input.readInt() != MAGIC) {
            return null;
        }
        int version = input.readUnsignedByte();
        if (version != VERSION) {
            throw new IOException("Unsupported type descriptor version: " + version);
        }
        TypeDescriptor result = read(input, 0);
        if (input.available() != 0) {
            throw new IOException("Trailing type descriptor data");
        }
        return result;
    }

    private static void write(DataOutputStream output, TypeDescriptor descriptor, int depth) throws IOException {
        checkDepth(depth);
        output.writeByte(descriptor.getKind().ordinal());
        switch (descriptor.getKind()) {
            case BUILTIN:
                output.writeUTF(descriptor.getBuiltinType().name());
                break;
            case CLASS:
                output.writeUTF(descriptor.getClassName());
                break;
            case NULLABLE:
                write(output, descriptor.getNestedType(), depth + 1);
                break;
            case UNION:
            case INTERSECTION:
                output.writeShort(descriptor.getTypes().size());
                for (TypeDescriptor type : descriptor.getTypes()) {
                    write(output, type, depth + 1);
                }
                break;
            default:
                throw new IOException("Unknown type descriptor kind: " + descriptor.getKind());
        }
    }

    private static TypeDescriptor read(DataInputStream input, int depth) throws IOException {
        checkDepth(depth);
        int ordinal = input.readUnsignedByte();
        TypeDescriptor.Kind[] kinds = TypeDescriptor.Kind.values();
        if (ordinal >= kinds.length) {
            throw new IOException("Unknown type descriptor kind: " + ordinal);
        }

        TypeDescriptor.Kind kind = kinds[ordinal];
        switch (kind) {
            case BUILTIN:
                try {
                    return TypeDescriptor.builtin(HintType.valueOf(input.readUTF()));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Unknown built-in type", e);
                }
            case CLASS:
                return TypeDescriptor.className(input.readUTF());
            case NULLABLE:
                return TypeDescriptor.nullable(read(input, depth + 1));
            case UNION:
                return TypeDescriptor.union(readMembers(input, depth));
            case INTERSECTION:
                return TypeDescriptor.intersection(readMembers(input, depth));
            default:
                throw new IOException("Unknown type descriptor kind: " + kind);
        }
    }

    private static java.util.List<TypeDescriptor> readMembers(DataInputStream input, int depth) throws IOException {
        int count = input.readUnsignedShort();
        if (count < 2 || count > MAX_MEMBERS) {
            throw new IOException("Invalid composite type member count: " + count);
        }
        java.util.List<TypeDescriptor> result = new java.util.ArrayList<TypeDescriptor>(count);
        for (int i = 0; i < count; i++) {
            result.add(read(input, depth + 1));
        }
        return result;
    }

    private static void checkDepth(int depth) throws IOException {
        if (depth > MAX_DEPTH) {
            throw new IOException("Type descriptor nesting is too deep");
        }
    }
}
