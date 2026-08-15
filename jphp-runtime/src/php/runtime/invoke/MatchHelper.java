package php.runtime.invoke;

import php.runtime.Memory;
import php.runtime.env.Environment;
import php.runtime.env.TraceInfo;
import php.runtime.lang.exception.BaseUnhandledMatchError;

public final class MatchHelper {
    private MatchHelper() {
    }

    public static Memory unhandled(Environment env, TraceInfo trace, Memory subject) {
        env.exception(trace, BaseUnhandledMatchError.class, "Unhandled match case %s", subject.toString());
        return Memory.NULL;
    }
}
