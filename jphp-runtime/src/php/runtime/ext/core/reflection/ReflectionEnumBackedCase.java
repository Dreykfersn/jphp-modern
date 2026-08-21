package php.runtime.ext.core.reflection;

import php.runtime.Memory;
import php.runtime.annotation.Reflection.Name;
import php.runtime.annotation.Reflection.Signature;
import php.runtime.env.Environment;
import php.runtime.reflection.ClassEntity;
import php.runtime.reflection.ConstantEntity;

@Name("ReflectionEnumBackedCase")
public class ReflectionEnumBackedCase extends ReflectionEnumUnitCase {
    public ReflectionEnumBackedCase(Environment env, ConstantEntity constantEntity) {
        super(env, constantEntity);
    }

    public ReflectionEnumBackedCase(Environment env, ClassEntity clazz) {
        super(env, clazz);
    }

    @Signature
    public Memory getBackingValue(Environment env) {
        return entity.getEnumBackingValue();
    }
}
