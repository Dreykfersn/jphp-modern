package php.runtime.ext.core.reflection;

import php.runtime.annotation.Reflection.Name;
import php.runtime.annotation.Reflection.Signature;
import php.runtime.env.Environment;
import php.runtime.reflection.ClassEntity;
import php.runtime.reflection.ConstantEntity;

@Name("ReflectionEnumUnitCase")
public class ReflectionEnumUnitCase extends ReflectionClassConstant {
    public ReflectionEnumUnitCase(Environment env, ConstantEntity constantEntity) {
        super(env, constantEntity);
    }

    public ReflectionEnumUnitCase(Environment env, ClassEntity clazz) {
        super(env, clazz);
    }

    @Signature
    public ReflectionEnum getEnum(Environment env) {
        ReflectionEnum result = new ReflectionEnum(env);
        result.setEntity(entity.getClazz());
        return result;
    }
}
