package php.runtime.memory.helper;

import php.runtime.Memory;
import php.runtime.memory.ReferenceMemory;

/** Internal sentinel that propagates a short-circuited PHP nullsafe chain. */
public final class NullsafeMemory extends ReferenceMemory {
    public static final NullsafeMemory INSTANCE = new NullsafeMemory();

    private NullsafeMemory() {
        super(Memory.NULL);
    }

    public static boolean shouldShortCircuit(Memory receiver, boolean nullsafeOperator) {
        if (receiver instanceof NullsafeMemory) {
            return true;
        }
        return nullsafeOperator && receiver.toValue().isNull();
    }

    public static Memory propagate(Memory receiver) {
        return INSTANCE;
    }
}
