# PHP attributes

PHP attributes are independent from the Java annotations used to register JPHP
extensions. The lexer preserves historical `#` comments while recognizing
`#[...]`; attribute groups are represented by PHP-specific AST and runtime
metadata rather than Java annotation objects.

The tested subset supports unqualified and qualified names, multiple
attributes and groups, positional and named scalar arguments, and attributes
on classes, functions, methods, properties and parameters. Promoted-parameter
attributes are retained on both the parameter and generated property.
`ReflectionAttribute` exposes name, arguments, target, repeated state,
exact/`IS_INSTANCEOF` filtering and `newInstance()`. Instantiation validates
the `#[Attribute]` marker, target mask and repeatability.

The `JMET` dump envelope stores immutable `AttributeEntity` values alongside
type and promotion metadata. Token/compiler classes never enter reflection or
serialized public metadata. PHP 8.5 flag values are used, including
`Attribute::TARGET_CONSTANT = 64`, `TARGET_ALL = 127` and
`IS_REPEATABLE = 128`.

Status is `PARTIAL`: scalar `null`/boolean/integer/float/string arguments are
safe; arrays and general constant/class-constant expressions are not complete.
Class-constant declarations and PHP 8.5 non-class constant attributes/
`ReflectionConstant::getAttributes()` are not implemented and attributed class
constants are rejected rather than attached to a later declaration.

Semantic references: the official
[Attributes v2 RFC](https://wiki.php.net/rfc/attributes_v2) and
[PHP 8.5 attributes on constants RFC](https://wiki.php.net/rfc/attributes-on-constants).
