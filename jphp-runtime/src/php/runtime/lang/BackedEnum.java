package php.runtime.lang;

import php.runtime.annotation.Reflection;

/** Marker interface implemented structurally by int/string backed PHP enums. */
@Reflection.Name("BackedEnum")
public interface BackedEnum extends UnitEnum {
}
