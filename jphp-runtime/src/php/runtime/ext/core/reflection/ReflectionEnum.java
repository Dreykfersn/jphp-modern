package php.runtime.ext.core.reflection;

import php.runtime.Memory;
import php.runtime.annotation.Reflection.Arg;
import php.runtime.annotation.Reflection.Name;
import php.runtime.annotation.Reflection.Signature;
import php.runtime.env.Environment;
import php.runtime.memory.ArrayMemory;
import php.runtime.memory.ObjectMemory;
import php.runtime.reflection.ClassEntity;
import php.runtime.reflection.ConstantEntity;
import php.runtime.reflection.support.TypeDescriptor;

@Name("ReflectionEnum")
public class ReflectionEnum extends ReflectionClass {
    protected ReflectionEnum(Environment env) {
        super(env);
    }

    public ReflectionEnum(Environment env, ClassEntity clazz) {
        super(env, clazz);
    }

    @Override
    public ReflectionClass setEntity(ClassEntity entity) {
        if (!entity.isEnum()) {
            exception(__env__, "%s is not an enum", entity.getName());
        }
        return super.setEntity(entity);
    }

    @Signature
    public Memory isBacked(Environment env, Memory... args) {
        return entity.isBackedEnum() ? Memory.TRUE : Memory.FALSE;
    }

    @Signature
    public Memory getBackingType(Environment env, Memory... args) {
        return entity.isBackedEnum()
                ? ObjectMemory.valueOf(ReflectionType.valueOf(env,
                    TypeDescriptor.builtin(entity.getEnumBackingType())))
                : Memory.NULL;
    }

    @Signature
    public Memory getCases(Environment env, Memory... args) {
        ArrayMemory result = new ArrayMemory();
        for (ConstantEntity enumCase : entity.getEnumCases()) {
            result.add(ObjectMemory.valueOf(entity.isBackedEnum()
                    ? new ReflectionEnumBackedCase(env, enumCase)
                    : new ReflectionEnumUnitCase(env, enumCase)));
        }
        return result.toConstant();
    }

    @Signature(@Arg("name"))
    public Memory hasCase(Environment env, Memory... args) {
        ConstantEntity enumCase = entity.findConstant(args[0].toString());
        return enumCase != null && enumCase.isEnumCase() ? Memory.TRUE : Memory.FALSE;
    }

    @Signature(@Arg("name"))
    public Memory getCase(Environment env, Memory... args) {
        ConstantEntity enumCase = entity.findConstant(args[0].toString());
        if (enumCase == null || !enumCase.isEnumCase()) {
            env.exception(ReflectionException.class, "Case %s::%s does not exist",
                    entity.getName(), args[0].toString());
        }
        return ObjectMemory.valueOf(entity.isBackedEnum()
                ? new ReflectionEnumBackedCase(env, enumCase)
                : new ReflectionEnumUnitCase(env, enumCase));
    }
}
