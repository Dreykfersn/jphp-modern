package php.runtime.reflection.support;

import php.runtime.Memory;
import php.runtime.common.HintType;
import php.runtime.common.StringUtils;
import php.runtime.env.Environment;
import php.runtime.invoke.Invoker;
import php.runtime.lang.BaseWrapper;
import php.runtime.lang.IObject;
import php.runtime.memory.*;
import php.runtime.reflection.ClassEntity;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

abstract public class TypeChecker {
    abstract public String getSignature();
    abstract public String getHumanString();

    abstract public boolean check(Environment env, Memory value, boolean nullable, String staticClassName);
    abstract public Memory apply(Environment env, Memory value, boolean nullable, boolean strict);
    public boolean isBuiltin() {
        return false;
    }

    public TypeDescriptor getTypeDescriptor() {
        return TypeDescriptor.fromLegacy(this, false);
    }

    public static TypeChecker of(HintType type) {
        return new Simple(type);
    }

    public static TypeChecker of(String className) {
        return new ClassName(className);
    }

    public static TypeChecker of(Class<?> typeNativeClass) {
        return new NativeClass(typeNativeClass);
    }

    public static TypeChecker ofEnum(Class<? extends Enum> enumClass) {
        return new EnumClass(enumClass);
    }

    public static TypeChecker of(TypeDescriptor descriptor) {
        if (descriptor == null) {
            return null;
        }
        switch (descriptor.getKind()) {
            case BUILTIN:
                return of(descriptor.getBuiltinType());
            case CLASS:
                return of(descriptor.getClassName());
            default:
                return new Structural(descriptor);
        }
    }

    public static class Simple extends TypeChecker {
        protected HintType type;

        public Simple(HintType type) {
            this.type = type;
        }

        public HintType getType() {
            return type;
        }

        @Override
        public String getSignature() {
            return type.toString();
        }

        @Override
        public String getHumanString() {
            return "the type " + type.toString();
        }

        @Override
        public boolean isBuiltin() {
            return type != HintType.SELF && type != HintType.STATIC;
        }

        @Override
        public Memory apply(Environment env, Memory value, boolean nullable, boolean strict) {
            if (nullable && value.isNull()) {
                return value;
            }

            if (strict) {
                switch (type) {
                    case DOUBLE:
                        if (value.isNumber()) {
                            return DoubleMemory.valueOf(value.toDouble());
                        }
                    default:
                        return null;
                }
            }

            switch (value.getRealType()) {
                case BOOL:
                case INT:
                case DOUBLE:
                case STRING:
                    break;
                default:
                    return null;
            }

            switch (type) {
                case INT:
                    return LongMemory.valueOf(value.toLong());
                case STRING:
                    return StringMemory.valueOf(value.toString());
                case BOOLEAN:
                    return TrueMemory.valueOf(value.toBoolean());
                case DOUBLE:
                    return DoubleMemory.valueOf(value.toDouble());
            }

            return null;
        }

        @Override
        public boolean check(Environment env, Memory value, boolean nullable, String staticClassName) {
            if (type == HintType.VOID) {
                // VOID must check compiler!
                return true;
            }

            if (nullable && value.isNull())
                return true;

            switch (type){
                /*case VOID:
                    return value.isUndefined();*/
                case OBJECT: return value.isObject();
                case NUMBER: return value.isNumber();
                case DOUBLE: return value.getRealType() == Memory.Type.DOUBLE;
                case INT: return value.getRealType() == Memory.Type.INT;
                case STRING: return value.isString();
                case BOOLEAN: return value.getRealType() == Memory.Type.BOOL;
                case ARRAY:
                    return value.isArray();
                case TRAVERSABLE:
                    return value.isTraversable();
                case ITERABLE:
                    return value.isTraversable();
                case CALLABLE:
                    Invoker invoker = Invoker.valueOf(env, null, value);
                    return invoker != null && invoker.canAccess(env) == 0;
                case SELF:
                    if (!value.isObject()) {
                        return false;
                    }

                    if (staticClassName == null) {
                        Memory memory = env.__getMacroClass();
                        staticClassName = memory.isNull() ? null : memory.toString();
                    }

                    if (staticClassName != null) {
                        return value.toValue(ObjectMemory.class)
                                .getReflection()
                                .isInstanceOf(staticClassName);
                    }

                    return true;
                case STATIC:
                    if (!value.isObject()) {
                        return false;
                    }
                    if (staticClassName == null && env.getLateStaticClass() != null) {
                        staticClassName = env.getLateStaticClass().getName();
                    }
                    return staticClassName != null && value.toValue(ObjectMemory.class)
                            .getReflection().isInstanceOf(staticClassName);
                case NEVER:
                    return false;
                case NULL:
                    return value.isNull();
                default:
                    return true;
            }
        }
    }

    public static class Structural extends TypeChecker {
        private final TypeDescriptor descriptor;

        public Structural(TypeDescriptor descriptor) {
            this.descriptor = descriptor;
        }

        public TypeDescriptor getDescriptor() {
            return descriptor;
        }

        @Override
        public TypeDescriptor getTypeDescriptor() {
            return descriptor;
        }

        @Override
        public String getSignature() {
            return descriptor.toString();
        }

        @Override
        public String getHumanString() {
            return "the type " + descriptor.toString();
        }

        @Override
        public boolean isBuiltin() {
            return descriptor.isBuiltin();
        }

        @Override
        public boolean check(Environment env, Memory value, boolean nullable, String staticClassName) {
            if (nullable && value.isNull()) {
                return true;
            }
            return checkDescriptor(descriptor, env, value, staticClassName);
        }

        private boolean checkDescriptor(TypeDescriptor type, Environment env, Memory value, String staticClassName) {
            switch (type.getKind()) {
                case BUILTIN:
                    return TypeChecker.of(type.getBuiltinType()).check(env, value, false, staticClassName);
                case CLASS:
                    return TypeChecker.of(type.getClassName()).check(env, value, false, staticClassName);
                case NULLABLE:
                    return value.isNull() || checkDescriptor(type.getNestedType(), env, value, staticClassName);
                case UNION:
                    for (TypeDescriptor member : type.getTypes()) {
                        if (checkDescriptor(member, env, value, staticClassName)) {
                            return true;
                        }
                    }
                    return false;
                case INTERSECTION:
                    for (TypeDescriptor member : type.getTypes()) {
                        if (!checkDescriptor(member, env, value, staticClassName)) {
                            return false;
                        }
                    }
                    return true;
                default:
                    return false;
            }
        }

        @Override
        public Memory apply(Environment env, Memory value, boolean nullable, boolean strict) {
            if ((nullable || descriptor.allowsNull()) && value.isNull()) {
                return value;
            }

            List<TypeDescriptor> candidates = new ArrayList<TypeDescriptor>();
            collectCoercionCandidates(descriptor, candidates);
            for (TypeDescriptor candidate : candidates) {
                if (!isScalarCoercible(value)) {
                    continue;
                }
                TypeChecker checker = TypeChecker.of(candidate);
                Memory result = checker == null ? null : checker.apply(env, value, false, strict);
                if (result != null && checker.check(env, result, false, null)) {
                    return result;
                }
            }
            return null;
        }

        private boolean isScalarCoercible(Memory value) {
            switch (value.getRealType()) {
                case BOOL:
                case INT:
                case DOUBLE:
                case STRING:
                    return true;
                default:
                    return false;
            }
        }

        private void collectCoercionCandidates(TypeDescriptor type, List<TypeDescriptor> result) {
            if (type.getKind() == TypeDescriptor.Kind.UNION) {
                // PHP uses a stable scalar coercion preference rather than source order.
                HintType[] order = new HintType[]{HintType.INT, HintType.DOUBLE, HintType.STRING, HintType.BOOLEAN};
                for (HintType wanted : order) {
                    for (TypeDescriptor member : type.getTypes()) {
                        if (member.getKind() == TypeDescriptor.Kind.BUILTIN && member.getBuiltinType() == wanted) {
                            result.add(member);
                        }
                    }
                }
            } else if (type.getKind() == TypeDescriptor.Kind.NULLABLE) {
                collectCoercionCandidates(type.getNestedType(), result);
            } else if (type.getKind() == TypeDescriptor.Kind.BUILTIN) {
                result.add(type);
            }
        }
    }

    public static class ClassName extends TypeChecker {
        protected String typeClass;
        protected String typeClassLower;

        public ClassName(String typeClass) {
            this.typeClass = typeClass;
            this.typeClassLower = typeClass.toLowerCase();
        }

        public String getTypeClass() {
            return typeClass;
        }

        public String getTypeClassLower() {
            return typeClassLower;
        }

        @Override
        public String getSignature() {
            return typeClass;
        }

        @Override
        public String getHumanString() {
            return "an instance of " + getTypeClass();
        }

        @Override
        public boolean check(Environment env, Memory value, boolean nullable, String staticClassName) {
            if (nullable && value.isNull())
                return true;

            if (!value.isObject())
                return false;

            ObjectMemory object = value.toValue(ObjectMemory.class);
            ClassEntity oEntity = object.getReflection();

            return oEntity.isInstanceOfLower(typeClassLower);
        }

        @Override
        public Memory apply(Environment env, Memory value, boolean nullable, boolean strict) {
            return null;
        }
    }

    public static class NativeClass extends TypeChecker {
        protected Class<?> typeNativeClass;

        public NativeClass(Class<?> typeNativeClass) {
            this.typeNativeClass = typeNativeClass;
        }

        @Override
        public String getSignature() {
            return ReflectionUtils.getClassName(typeNativeClass);
        }

        @Override
        public String getHumanString() {
            return "an instance of " + ReflectionUtils.getClassName(typeNativeClass);
        }

        @Override
        public boolean check(Environment env, Memory value, boolean nullable, String staticClassName) {
            if (nullable && value.isNull()) {
                return true;
            }

            if (value.isObject()) {
                IObject object = value.toObject(IObject.class);

                if (object instanceof BaseWrapper) {
                    return typeNativeClass.isAssignableFrom(((BaseWrapper) object).getWrappedObject().getClass());
                }

                return false;
            } else {
                return false;
            }
        }

        @Override
        public Memory apply(Environment env, Memory value, boolean nullable, boolean strict) {
            return null;
        }
    }

    public static class EnumClass extends TypeChecker {
        protected Class<? extends Enum> typeEnum;

        public EnumClass(Class<? extends Enum> typeEnum) {
            this.typeEnum = typeEnum;
        }

        public Class<? extends Enum> getTypeEnum() {
            return typeEnum;
        }

        @Override
        public String getSignature() {
            return null;
        }

        @Override
        public String getHumanString() {
            Field[] fields = getTypeEnum().getFields();
            String[] names = new String[fields.length];

            for (int i = 0; i < names.length; i++) {
                names[i] = fields[i].getName();
            }

            return "one of range [" + StringUtils.join(names, ", ") + "] as string";
        }

        @Override
        public boolean check(Environment env, Memory value, boolean nullable, String staticClassName) {
            try {
                if (nullable && value.isNull()) {
                    return true;
                }

                Enum.valueOf(typeEnum, value.toString());
                return true;
            } catch (IllegalArgumentException e) {
                return false;
            }
        }

        @Override
        public Memory apply(Environment env, Memory value, boolean nullable, boolean strict) {
            return null;
        }
    }
}
