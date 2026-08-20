# Known PHP differences

The machine-readable compatibility matrix is authoritative. The principal
boundaries after Phase 9.2 are:

- Named arguments are supported for metadata-backed callables. Native
  `CompileFunction` bindings that expose only synthetic Java `argN` names
  reject named arguments instead of treating unstable implementation names as
  public ABI.
- PHP attributes are a tested partial implementation. Scalar constant
  arguments, qualified/multiple groups, class/function/method/property/
  parameter targets, filters, repeatability and instantiation are supported.
  Arrays, general constant/class-constant expressions, class-constant
  declarations and PHP 8.5 non-class constant attributes are not complete.
- Constructor promotion, nullsafe access, first-class callable syntax,
  `mixed`, throw expressions, structural union/intersection/DNF types and
  `match` are supported in their differential-tested scopes.
- Typed instance properties retain a distinct uninitialized state. Static,
  inheritance and reference edge parity is still `PARTIAL`.
- Enums, readonly properties/classes, `never` and `static` return types remain
  unsupported. They are not emulated through weaker constructs.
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

The Phase 9.2 work does not change extension artifact coordinates, native Java
annotation registration, or the global dynamic-property policy.
