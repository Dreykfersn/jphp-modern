package php.runtime.ext.core.reflection;

import php.runtime.annotation.Reflection.Name;
import php.runtime.env.Environment;
import php.runtime.reflection.ClassEntity;
import php.runtime.reflection.support.TypeDescriptor;

@Name("ReflectionNamedType")
public class ReflectionNamedType extends ReflectionType {
    public ReflectionNamedType(Environment env, ClassEntity clazz) {
        super(env, clazz);
    }

    public ReflectionNamedType(Environment env, TypeDescriptor descriptor, boolean allowsNull) {
        super(env, descriptor, allowsNull);
    }
}
