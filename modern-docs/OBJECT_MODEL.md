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

## Deferred object-model families

Enums remain unsupported because unit/backed case identity, construction,
serialization and reflection require a coherent enum entity model; they are
not represented as public-instantiable classes. Readonly properties and
readonly classes remain unsupported until initialization scope, mutation,
inheritance, clone and reflection rules can be enforced without changing the
legacy dynamic-property policy globally.

Typed properties remain `PARTIAL` due to unproven static, inheritance and
reference edge cases. Dynamic-property deprecation remains
`INTENTIONALLY_DIFFERENT` for historical DevelNext compatibility.
