# Known PHP differences

The machine-readable compatibility matrix is authoritative. The principal
boundaries after Phase 9.3 are:

- Named arguments are supported for metadata-backed callables. Native
  `CompileFunction` bindings that expose only synthetic Java `argN` names
  reject named arguments instead of treating unstable implementation names as
  public ABI.
- PHP attributes are a tested partial implementation. All PHP 8 declaration
  targets, including class constants, and nested array/class-constant
  arguments, qualified/multiple groups, filters, repeatability and
  instantiation are supported. The full allowed constant-expression grammar
  and PHP 8.5 non-class constant attributes are not complete.
- Constructor promotion, nullsafe access, first-class callable syntax,
  `mixed`, throw expressions, structural union/intersection/DNF types and
  `match` are supported in their differential-tested scopes.
- Typed properties now cover instance/static state, strict defaults,
  inheritance invariance, reference writes, unset/reinitialization,
  promotion, readonly interaction and structural type validation in the
  tested PHP 7.4+ scope.
- Enums are real class entities with canonical per-environment cases. Unit and
  backed lookup, typing, reflection, dump metadata and observable `E:`
  serialization are supported; they are not ordinary constructible classes.
- Readonly enforcement is local to readonly properties/classes. `never` and
  late-bound `static` return types are structural descriptors with runtime and
  reflection checks.
- PHP 8.5 pipe execution is supported for the tested callable, chaining,
  precedence and evaluation-order paths. Exact invalid-callable and
  pass-by-reference diagnostics remain partial.
- JPHP's historical error hierarchy and message text are not globally
  identical to PHP 8. Compatibility claims use tested error categories and
  observable process behavior.
- Dynamic properties retain deliberate legacy behavior. PHP 8.2 global
  dynamic-property deprecation is not enabled.
- Standard-library and optional-extension coverage remains independent from
  language syntax. The PHP 8.5 URI extension and most later library additions
  are unsupported.

The Phase 9.3 work does not change extension artifact coordinates, native Java
annotation registration, or the global dynamic-property policy.
