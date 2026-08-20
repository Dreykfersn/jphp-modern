package php.runtime.ext.core.reflection;

import php.runtime.Memory;
import php.runtime.annotation.Reflection.Arg;
import php.runtime.annotation.Reflection.Name;
import php.runtime.annotation.Reflection.Optional;
import php.runtime.annotation.Reflection.Signature;
import php.runtime.common.HintType;
import php.runtime.env.Environment;
import php.runtime.lang.IObject;
import php.runtime.lang.exception.BaseError;
import php.runtime.memory.ArrayMemory;
import php.runtime.memory.LongMemory;
import php.runtime.memory.ObjectMemory;
import php.runtime.memory.StringMemory;
import php.runtime.memory.helper.NamedArgumentMemory;
import php.runtime.reflection.ClassEntity;
import php.runtime.reflection.support.AttributeEntity;
import php.runtime.reflection.support.Entity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Name("ReflectionAttribute")
public final class ReflectionAttribute extends Reflection {
    public static final int IS_INSTANCEOF = 2;

    private AttributeEntity attribute;
    private int target;
    private boolean repeated;

    private void attributeError(Environment env, String message, Object... values) {
        BaseError error = new BaseError(env);
        error.__construct(env, StringMemory.valueOf(String.format(message, values)));
        env.__throwException(error, false);
    }

    public ReflectionAttribute(Environment env, ClassEntity clazz) {
        super(env, clazz);
    }

    private ReflectionAttribute(Environment env, AttributeEntity attribute, int target, boolean repeated) {
        super(env);
        this.attribute = attribute;
        this.target = target;
        this.repeated = repeated;
    }

    public static Memory attributes(Environment env, Entity entity, int target, Memory... args) {
        String filter = args.length == 0 || args[0].isNull() ? null : args[0].toString();
        int flags = args.length < 2 ? 0 : args[1].toInteger();
        ArrayMemory result = new ArrayMemory();
        List<AttributeEntity> attributes = entity.getAttributes();
        Map<String, Integer> counts = new HashMap<String, Integer>();
        for (AttributeEntity item : attributes) {
            String key = item.getName().toLowerCase();
            counts.put(key, counts.containsKey(key) ? counts.get(key) + 1 : 1);
        }
        for (AttributeEntity item : attributes) {
            if (filter != null && !matches(env, item, filter, flags)) continue;
            result.add(ObjectMemory.valueOf(new ReflectionAttribute(
                    env, item, target, counts.get(item.getName().toLowerCase()) > 1
            )));
        }
        return result.toConstant();
    }

    private static boolean matches(Environment env, AttributeEntity item, String filter, int flags) {
        if ((flags & IS_INSTANCEOF) == 0) return item.getName().equalsIgnoreCase(filter);
        ClassEntity attributeClass = env.fetchClass(item.getName(), true);
        ClassEntity filterClass = env.fetchClass(filter, true);
        return attributeClass != null && filterClass != null && attributeClass.isInstanceOf(filterClass);
    }

    @Signature
    public Memory getName(Environment env, Memory... args) {
        return StringMemory.valueOf(attribute.getName());
    }

    @Signature
    public Memory getArguments(Environment env, Memory... args) {
        ArrayMemory result = new ArrayMemory();
        for (int i = 0; i < attribute.getArguments().size(); i++) {
            String name = attribute.getArgumentNames().get(i);
            Memory value = attribute.getArguments().get(i);
            if (name == null) result.add(value);
            else result.put(name, value);
        }
        return result.toConstant();
    }

    @Signature
    public Memory getTarget(Environment env, Memory... args) {
        return LongMemory.valueOf(target);
    }

    @Signature
    public Memory isRepeated(Environment env, Memory... args) {
        return repeated ? Memory.TRUE : Memory.FALSE;
    }

    @Signature
    public Memory newInstance(Environment env, Memory... args) throws Throwable {
        ClassEntity clazz = env.fetchClass(attribute.getName(), true);
        if (clazz == null) {
            attributeError(env, "Attribute class %s not found", attribute.getName());
            return Memory.NULL;
        }
        AttributeEntity declaration = null;
        for (AttributeEntity marker : clazz.getAttributes()) {
            if ("Attribute".equalsIgnoreCase(marker.getName())) {
                declaration = marker;
                break;
            }
        }
        if (declaration == null) {
            attributeError(env, "Attempting to use non-attribute class %s as attribute", attribute.getName());
            return Memory.NULL;
        }
        int allowedTargets = 127;
        if (!declaration.getArguments().isEmpty()) {
            allowedTargets = declaration.getArguments().get(0).toInteger();
        }
        if ((allowedTargets & target) == 0) {
            attributeError(env, "Attribute %s cannot target this declaration", attribute.getName());
            return Memory.NULL;
        }
        if (repeated && (allowedTargets & 128) == 0) {
            attributeError(env, "Attribute %s must not be repeated", attribute.getName());
            return Memory.NULL;
        }

        Memory[] constructorArguments = new Memory[attribute.getArguments().size()];
        for (int i = 0; i < constructorArguments.length; i++) {
            Memory value = attribute.getArguments().get(i);
            String name = attribute.getArgumentNames().get(i);
            constructorArguments[i] = name == null ? value : NamedArgumentMemory.valueOf(name, value);
        }
        IObject object = clazz.newObject(env, env.trace(), true, constructorArguments);
        return ObjectMemory.valueOf(object);
    }
}
