package php.runtime.reflection.support;

import php.runtime.common.HintType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.List;

/**
 * Immutable semantic representation of a PHP type declaration.
 *
 * <p>The historical JPHP API exposes a single {@link HintType} or class name.
 * This descriptor is additive: simple declarations still adapt to that API,
 * while composite declarations retain their tree for validation, reflection,
 * dumps, and language tooling.</p>
 */
public final class TypeDescriptor {
    public enum Kind {
        BUILTIN,
        CLASS,
        NULLABLE,
        UNION,
        INTERSECTION
    }

    private final Kind kind;
    private final HintType builtinType;
    private final String className;
    private final List<TypeDescriptor> types;

    private TypeDescriptor(Kind kind, HintType builtinType, String className, List<TypeDescriptor> types) {
        this.kind = kind;
        this.builtinType = builtinType;
        this.className = className;
        this.types = types == null
                ? Collections.<TypeDescriptor>emptyList()
                : Collections.unmodifiableList(new ArrayList<TypeDescriptor>(types));
    }

    public static TypeDescriptor builtin(HintType type) {
        if (type == null || type == HintType.ANY) {
            throw new IllegalArgumentException("A declared built-in type is required");
        }
        return new TypeDescriptor(Kind.BUILTIN, type, null, null);
    }

    public static TypeDescriptor className(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("A declared class name is required");
        }
        return new TypeDescriptor(Kind.CLASS, null, name, null);
    }

    public static TypeDescriptor nullable(TypeDescriptor type) {
        if (type == null) {
            throw new IllegalArgumentException("A nullable member type is required");
        }
        if (type.allowsNull()) {
            return type;
        }
        return new TypeDescriptor(Kind.NULLABLE, null, null, Collections.singletonList(type));
    }

    public static TypeDescriptor union(List<TypeDescriptor> types) {
        if (types == null) {
            return composite(Kind.UNION, null);
        }
        List<TypeDescriptor> ordered = new ArrayList<TypeDescriptor>(types);
        Collections.sort(ordered, new Comparator<TypeDescriptor>() {
            @Override
            public int compare(TypeDescriptor left, TypeDescriptor right) {
                return Integer.compare(unionRenderRank(left), unionRenderRank(right));
            }
        });
        return composite(Kind.UNION, ordered);
    }

    public static TypeDescriptor intersection(List<TypeDescriptor> types) {
        return composite(Kind.INTERSECTION, types);
    }

    private static TypeDescriptor composite(Kind kind, List<TypeDescriptor> types) {
        if (types == null || types.size() < 2) {
            throw new IllegalArgumentException(kind + " requires at least two members");
        }
        return new TypeDescriptor(kind, null, null, types);
    }

    public static TypeDescriptor fromLegacy(TypeChecker checker, boolean nullable) {
        if (checker == null) {
            return null;
        }

        TypeDescriptor descriptor;
        if (checker instanceof TypeChecker.Structural) {
            descriptor = ((TypeChecker.Structural) checker).getDescriptor();
        } else if (checker instanceof TypeChecker.Simple) {
            HintType type = ((TypeChecker.Simple) checker).getType();
            if (type == null || type == HintType.ANY) {
                return null;
            }
            descriptor = builtin(type);
        } else if (checker instanceof TypeChecker.ClassName) {
            descriptor = className(((TypeChecker.ClassName) checker).getTypeClass());
        } else {
            // Native wrapper and Java enum checkers are extension metadata,
            // not PHP source declarations. Keep their historical checker only.
            return null;
        }

        return nullable ? nullable(descriptor) : descriptor;
    }

    public Kind getKind() {
        return kind;
    }

    public HintType getBuiltinType() {
        return builtinType;
    }

    public String getClassName() {
        return className;
    }

    public List<TypeDescriptor> getTypes() {
        return types;
    }

    public TypeDescriptor getNestedType() {
        return kind == Kind.NULLABLE ? types.get(0) : null;
    }

    public boolean isComposite() {
        return kind == Kind.UNION || kind == Kind.INTERSECTION;
    }

    public boolean isBuiltin() {
        if (kind == Kind.BUILTIN) {
            return builtinType != HintType.SELF && builtinType != HintType.STATIC;
        }
        return kind == Kind.NULLABLE && getNestedType().isBuiltin();
    }

    public boolean allowsNull() {
        if (kind == Kind.NULLABLE) {
            return true;
        }
        if (kind == Kind.BUILTIN) {
            return builtinType == HintType.NULL || builtinType == HintType.MIXED;
        }
        if (kind == Kind.UNION) {
            for (TypeDescriptor type : types) {
                if (type.allowsNull()) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isLegacySimple() {
        return kind == Kind.BUILTIN || kind == Kind.CLASS
                || (kind == Kind.NULLABLE && getNestedType().isLegacySimple());
    }

    public String toString() {
        switch (kind) {
            case BUILTIN:
                return builtinType.toString();
            case CLASS:
                return className;
            case NULLABLE:
                return "?" + getNestedType().toString();
            case UNION:
                return join("|", true);
            case INTERSECTION:
                return join("&", false);
            default:
                throw new IllegalStateException("Unknown type descriptor kind: " + kind);
        }
    }

    private String join(String separator, boolean wrapIntersections) {
        StringBuilder result = new StringBuilder();
        for (TypeDescriptor type : types) {
            if (result.length() > 0) {
                result.append(separator);
            }
            boolean wrap = wrapIntersections && type.kind == Kind.INTERSECTION;
            if (wrap) {
                result.append('(');
            }
            result.append(type.toString());
            if (wrap) {
                result.append(')');
            }
        }
        return result.toString();
    }

    private static int unionRenderRank(TypeDescriptor type) {
        if (type.kind != Kind.BUILTIN) {
            return 0;
        }
        switch (type.builtinType) {
            case CALLABLE:
                return 20;
            case ARRAY:
                return 30;
            case STRING:
                return 40;
            case INT:
                return 50;
            case DOUBLE:
                return 60;
            case BOOLEAN:
                return 70;
            case NULL:
                return 100;
            default:
                return 80;
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TypeDescriptor)) {
            return false;
        }

        TypeDescriptor that = (TypeDescriptor) other;
        if (kind != that.kind || builtinType != that.builtinType) {
            return false;
        }
        if (className != null ? !className.equalsIgnoreCase(that.className) : that.className != null) {
            return false;
        }
        return types.equals(that.types);
    }

    @Override
    public int hashCode() {
        int result = kind.hashCode();
        result = 31 * result + (builtinType != null ? builtinType.hashCode() : 0);
        result = 31 * result + (className != null ? className.toLowerCase().hashCode() : 0);
        result = 31 * result + types.hashCode();
        return result;
    }
}
