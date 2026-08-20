package php.runtime.ext.core.reflection;

import php.runtime.Memory;
import php.runtime.annotation.Reflection;
import php.runtime.annotation.Reflection.Arg;
import php.runtime.annotation.Reflection.Name;
import php.runtime.annotation.Reflection.Signature;
import php.runtime.env.Environment;
import php.runtime.lang.BaseObject;
import php.runtime.memory.StringMemory;
import php.runtime.memory.ArrayMemory;
import php.runtime.memory.ObjectMemory;
import php.runtime.reflection.ClassEntity;
import php.runtime.reflection.support.TypeDescriptor;

@Name("ReflectionType")
public class ReflectionType extends BaseObject {
    protected Memory name;
    protected boolean allowsNull;
    protected boolean isBuiltin;
    protected TypeDescriptor descriptor;

    public ReflectionType(Environment env, String name, boolean allowsNull, boolean isBuiltin) {
        super(env);
        this.name = StringMemory.valueOf(name);
        this.allowsNull = allowsNull;
        this.isBuiltin = isBuiltin;
    }

    public ReflectionType(Environment env, ClassEntity clazz) {
        super(env, clazz);
    }

    protected ReflectionType(Environment env, TypeDescriptor descriptor, boolean allowsNull) {
        super(env);
        this.descriptor = descriptor;
        TypeDescriptor named = descriptor != null && descriptor.getKind() == TypeDescriptor.Kind.NULLABLE
                ? descriptor.getNestedType()
                : descriptor;
        this.name = StringMemory.valueOf(named == null ? ""
                : descriptor.getKind() == TypeDescriptor.Kind.NULLABLE
                ? "?" + named.toString()
                : named.toString());
        this.allowsNull = allowsNull || (descriptor != null && descriptor.allowsNull());
        this.isBuiltin = named != null && named.isBuiltin();
    }

    public static ReflectionType valueOf(Environment env, TypeDescriptor descriptor) {
        if (descriptor == null) {
            return null;
        }
        switch (descriptor.getKind()) {
            case UNION:
                return new ReflectionUnionType(env, descriptor);
            case INTERSECTION:
                return new ReflectionIntersectionType(env, descriptor);
            default:
                return new ReflectionNamedType(env, descriptor, descriptor.allowsNull());
        }
    }

    @Signature({
            @Arg("name"),
            @Arg("allowsNull"),
            @Arg("isBuiltin")
    })
    public Memory __construct(Environment env, Memory... args) {
        allowsNull = args[1].toBoolean();
        isBuiltin = args[2].toBoolean();
        name = StringMemory.valueOf(args[0].toString());

        return Memory.UNDEFINED;
    }

    @Signature
    public Memory getName() {
        return name;
    }

    @Signature
    public Memory __toString(Environment env, Memory... args) {
        return name;
    }

    @Signature
    public Memory allowsNull(Environment env, Memory... args) {
        return allowsNull ? Memory.TRUE : Memory.FALSE;
    }

    @Signature
    public Memory isBuiltin(Environment env, Memory... args) {
        return isBuiltin ? Memory.TRUE : Memory.FALSE;
    }

    @Signature
    public Memory getTypes(Environment env, Memory... args) {
        ArrayMemory result = new ArrayMemory();
        if (descriptor != null && descriptor.isComposite()) {
            for (TypeDescriptor member : descriptor.getTypes()) {
                result.add(new ObjectMemory(valueOf(env, member)));
            }
        }
        return result.toConstant();
    }
}
