# PHP 8 object-model status

## Constructor property promotion

A promoted constructor parameter creates a real class property with the same
visibility, structural type and name. Argument binding happens normally and
the runtime initializes promoted properties before entering the user-written
constructor body. Defaults, nullable/composite types, named construction and
reflection through `ReflectionParameter::isPromoted()` and
`ReflectionProperty::isPromoted()` are covered. Duplicate declarations and
invalid non-constructor, static, abstract, variadic or forbidden-type forms are
rejected. Promotion and property metadata survive dump/cache round trips.

See the official
[Constructor Property Promotion RFC](https://wiki.php.net/rfc/constructor_promotion).

## Enums

`ClassEntity.Type.ENUM` is appended to the historical entity-kind ordering, so
old ordinals do not move. An enum is final and non-constructible, but otherwise
uses the normal class loader, interface/type checker and object-memory model.
Each declared case is a `ConstantEntity` carrying an enum marker and optional
`int`/`string` backing value. Case objects are initialized once in each
`Environment` static store, which gives constant access, `cases()`, `from()`,
`tryFrom()` and unserialization the same canonical object identity.

Unit enums implement the runtime `UnitEnum` marker; backed enums also implement
`BackedEnum`. Synthetic public readonly `name` and `value` properties and the
enum methods are represented by ordinary runtime entities, so type checks and
reflection do not depend on compiler tokens. Construction and clone are
rejected. Duplicate values, invalid backing types, declared/trait properties
and reserved enum methods are compile errors.

`ReflectionEnum`, `ReflectionEnumUnitCase` and
`ReflectionEnumBackedCase` expose the supported PHP API. The `JMET` v2 envelope
persists the enum marker, backing type, cases, values and attributes. The
decoder continues to accept v1 envelopes and legacy raw type descriptors.
Observable serialization uses PHP's `E:<length>:"Class:Case";` form and resolves
back to the canonical case.

## Readonly properties and classes

Readonly is structural metadata on `PropertyEntity` and `ClassEntity`. A
readonly property must be typed and non-static, starts uninitialized, may be
initialized once from its declaring scope, and rejects later direct, compound,
increment/decrement, reference and unset mutation. Constructor promotion,
attributes, inheritance compatibility, reflection modifiers and dump/cache
round trips use the same property flag.

A readonly class makes each declared/promoted property readonly, rejects
untyped/static properties, enforces readonly inheritance/trait constraints and
forbids dynamic properties. Ordinary clone still copies initialized values.
These guards are deliberately scoped to readonly classes and enums: the global
dynamic-property policy remains `INTENTIONALLY_DIFFERENT` for historical JPHP
and DevelNext code.

## Typed-property completion

Typed properties retain an explicit uninitialized state for instance and
static storage. Direct and reflective access raises `Error` before
initialization; reflection reports the live state. Strict default validation,
static compound writes, instance/static reference writes, unset state,
inheritance invariance and readonly interaction share `TypeDescriptor` and
`TypeChecker` validation. The differential suite covers scalar, nullable,
union and reference edges, while the existing structural suite covers
intersection and DNF descriptors.
