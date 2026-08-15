package php.runtime.ext.core.reflection;

import php.runtime.annotation.Reflection.Name;
import php.runtime.env.Environment;
import php.runtime.reflection.ClassEntity;
import php.runtime.reflection.support.TypeDescriptor;

@Name("ReflectionUnionType")
public class ReflectionUnionType extends ReflectionType {
    public ReflectionUnionType(Environment env, ClassEntity clazz) {
        super(env, clazz);
    }

    public ReflectionUnionType(Environment env, TypeDescriptor descriptor) {
        super(env, descriptor, descriptor.allowsNull());
        this.name = php.runtime.memory.StringMemory.valueOf(descriptor.toString());
        this.isBuiltin = false;
    }
}
