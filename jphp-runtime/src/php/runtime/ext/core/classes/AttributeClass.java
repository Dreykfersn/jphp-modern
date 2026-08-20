package php.runtime.ext.core.classes;

import php.runtime.Memory;
import php.runtime.annotation.Reflection.Arg;
import php.runtime.annotation.Reflection.Name;
import php.runtime.annotation.Reflection.Optional;
import php.runtime.annotation.Reflection.Signature;
import php.runtime.common.HintType;
import php.runtime.env.Environment;
import php.runtime.lang.BaseObject;
import php.runtime.memory.LongMemory;
import php.runtime.reflection.ClassEntity;

@Name("Attribute")
public final class AttributeClass extends BaseObject {
    public static final int TARGET_CLASS = 1;
    public static final int TARGET_FUNCTION = 2;
    public static final int TARGET_METHOD = 4;
    public static final int TARGET_PROPERTY = 8;
    public static final int TARGET_CLASS_CONSTANT = 16;
    public static final int TARGET_PARAMETER = 32;
    public static final int TARGET_CONSTANT = 64;
    public static final int TARGET_ALL = 127;
    public static final int IS_REPEATABLE = 128;

    public AttributeClass(Environment env, ClassEntity clazz) {
        super(env, clazz);
    }

    @Signature(@Arg(value = "flags", type = HintType.INT,
            optional = @Optional(value = "127", type = HintType.INT)))
    public Memory __construct(Environment env, Memory... args) {
        getProperties().put("flags", LongMemory.valueOf(args[0].toLong()));
        return Memory.NULL;
    }
}
