package php.runtime.ext.core.reflection;

import php.runtime.annotation.Reflection.Name;
import php.runtime.env.Environment;
import php.runtime.reflection.ClassEntity;
import php.runtime.reflection.support.TypeDescriptor;

@Name("ReflectionIntersectionType")
public class ReflectionIntersectionType extends ReflectionType {
    public ReflectionIntersectionType(Environment env, ClassEntity clazz) {
        super(env, clazz);
    }

    public ReflectionIntersectionType(Environment env, TypeDescriptor descriptor) {
        super(env, descriptor, false);
        this.name = php.runtime.memory.StringMemory.valueOf(descriptor.toString());
        this.isBuiltin = false;
    }
}
