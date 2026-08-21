# PHP attributes

PHP attributes are independent from the Java annotations used to register JPHP
extensions. The lexer preserves historical `#` comments while recognizing
`#[...]`; attribute groups are represented by PHP-specific AST and runtime
metadata rather than Java annotation objects.

The tested subset supports unqualified and qualified names, multiple
attributes and groups, positional and named scalar arguments, nested arrays
and class-constant arguments, and attributes on classes, functions, methods,
properties, class constants and parameters. Enum cases use the class-constant
target. Promoted-parameter attributes are retained on both the parameter and
generated property.
`ReflectionAttribute` exposes name, arguments, target, repeated state,
exact/`IS_INSTANCEOF` filtering and `newInstance()`. Instantiation validates
the `#[Attribute]` marker, target mask and repeatability.

The version-2 `JMET` dump envelope stores recursively bounded immutable
`AttributeEntity` values alongside type, promotion, readonly and enum
metadata. Its decoder accepts version 1 and the earlier raw type-descriptor
payload. Token/compiler classes never enter reflection or serialized public
metadata. PHP 8.5 flag values are used, including
`Attribute::TARGET_CONSTANT = 64`, `TARGET_ALL = 127` and
`IS_REPEATABLE = 128`.

Status remains `PARTIAL`: the existing constant evaluator now handles the
differential-tested scalar, nested-array and class-constant families without a
second evaluator. Full parity for every PHP-allowed constant-expression form
is not yet claimed. PHP 8.5 non-class constant attributes and
`ReflectionConstant::getAttributes()` are also outside this phase.

Semantic references: the official
[Attributes v2 RFC](https://wiki.php.net/rfc/attributes_v2) and
[PHP 8.5 attributes on constants RFC](https://wiki.php.net/rfc/attributes-on-constants).
