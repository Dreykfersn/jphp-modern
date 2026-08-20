package php.runtime.memory.helper;

import php.runtime.Memory;
import php.runtime.memory.ReferenceMemory;

/**
 * Internal call-site carrier for a PHP named argument.
 *
 * <p>The wrapper is removed by {@code InvokeArgumentHelper} before the value is
 * passed to user code. Keeping the source name next to the evaluated value lets
 * the runtime bind against real callable metadata without reordering source
 * expressions in the compiler.</p>
 */
public final class NamedArgumentMemory extends ReferenceMemory {
    private final String name;

    public NamedArgumentMemory(String name, Memory value) {
        super(value);
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Named argument name is required");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Memory getArgument() {
        return getValue();
    }

    public static Memory valueOf(String name, Memory value) {
        return new NamedArgumentMemory(name, value);
    }
}
