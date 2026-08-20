package php.runtime.reflection.support;

import php.runtime.Memory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Runtime-only PHP attribute metadata, independent from JPHP Java annotations. */
public final class AttributeEntity {
    private final String name;
    private final List<Memory> arguments;
    private final List<String> argumentNames;

    public AttributeEntity(String name, List<Memory> arguments, List<String> argumentNames) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Attribute name is required");
        }
        this.name = name;
        this.arguments = immutableArguments(arguments);
        this.argumentNames = argumentNames == null
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<String>(argumentNames));
        if (this.arguments.size() != this.argumentNames.size()) {
            throw new IllegalArgumentException("Attribute argument names must align with values");
        }
    }

    private static List<Memory> immutableArguments(List<Memory> source) {
        if (source == null) {
            return Collections.emptyList();
        }
        List<Memory> result = new ArrayList<Memory>(source.size());
        for (Memory value : source) {
            result.add(value == null ? Memory.NULL : value.toImmutable());
        }
        return Collections.unmodifiableList(result);
    }

    public String getName() {
        return name;
    }

    public List<Memory> getArguments() {
        return arguments;
    }

    public List<String> getArgumentNames() {
        return argumentNames;
    }
}
