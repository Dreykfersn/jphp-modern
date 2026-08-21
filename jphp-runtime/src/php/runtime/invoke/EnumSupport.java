package php.runtime.invoke;

import php.runtime.Memory;
import php.runtime.env.Environment;
import php.runtime.lang.exception.BaseError;
import php.runtime.lang.exception.BaseTypeError;
import php.runtime.lang.exception.BaseValueError;
import php.runtime.memory.ArrayMemory;
import php.runtime.memory.LongMemory;
import php.runtime.memory.StringMemory;
import php.runtime.reflection.ClassEntity;
import php.runtime.reflection.ConstantEntity;
import php.runtime.reflection.ModuleEntity;

public final class EnumSupport {
    private EnumSupport() {
    }

    public static Memory cases(Environment env, String className, Memory[] args) {
        ClassEntity enumClass = requireEnum(env, className);
        ArrayMemory result = new ArrayMemory();
        for (ConstantEntity enumCase : enumClass.getEnumCases()) {
            result.add(enumCase.getValue(env));
        }
        return result.toConstant();
    }

    public static Memory from(Environment env, String className, Memory[] args, boolean tryFrom) {
        ClassEntity enumClass = requireEnum(env, className);
        if (!enumClass.isBackedEnum()) {
            env.exception(BaseError.class, "Enum %s is not backed", enumClass.getName());
        }

        Memory value = args.length == 0 ? Memory.NULL : args[0].toValue();
        boolean expectsInt = enumClass.getEnumBackingType() == php.runtime.common.HintType.INT;
        boolean exactType = expectsInt
                ? value.getRealType() == Memory.Type.INT
                : value.getRealType() == Memory.Type.STRING;
        if (!exactType) {
            ModuleEntity caller = env.getModuleManager().findModule(
                    env.peekCall(0) == null ? env.trace() : env.peekCall(0).trace
            );
            if (caller != null && caller.isStrictTypes()) {
                env.exception(BaseTypeError.class, "%s::%s(): Argument #1 ($value) must be of type %s, %s given",
                        enumClass.getName(), tryFrom ? "tryFrom" : "from",
                        enumClass.getEnumBackingType().toString(), value.getRealType().toString());
            }
            value = expectsInt
                    ? LongMemory.valueOf(value.toLong())
                    : StringMemory.valueOf(value.toString());
        }
        for (ConstantEntity enumCase : enumClass.getEnumCases()) {
            Memory backingValue = enumCase.getEnumBackingValue();
            if (backingValue != null && backingValue.identical(value)) {
                return enumCase.getValue(env);
            }
        }

        if (tryFrom) {
            return Memory.NULL;
        }

        env.exception(BaseValueError.class, "%s is not a valid backing value for enum %s",
                value.isString() ? "\"" + value.toString() + "\"" : value.toString(), enumClass.getName());
        return Memory.NULL;
    }

    private static ClassEntity requireEnum(Environment env, String className) {
        ClassEntity enumClass = env.fetchClass(className, true);
        if (enumClass == null || !enumClass.isEnum()) {
            env.exception(BaseTypeError.class, "%s is not an enum", className);
        }
        return enumClass;
    }
}
