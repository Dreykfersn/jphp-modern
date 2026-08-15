# Known PHP differences

This file summarizes high-impact differences. The CSV matrix is authoritative.

- Modern composite types are not representable by the current single
  `HintType`/class fields. Union intersection and DNF types are blocked pending
  a structural descriptor and serialized-module compatibility design.
- Nullable class types have historical coverage. A differential probe found
  that a null returned through a nullable scalar declaration is displayed like
  null but does not pass strict null identity; that scalar edge remains partial.
- Named arguments attributes match expressions nullsafe access constructor
  promotion typed properties enums readonly semantics first-class callable
  syntax and property hooks are unsupported.
- PHP 8.5 pipe execution is supported for tested callable strings closures
  chains precedence and evaluation order. Exact invalid-callable and
  pass-by-reference diagnostics remain partial.
- JPHP's error hierarchy and messages predate PHP 8. They require category-level
  differential work before broad error-semantic claims.
- Dynamic properties remain a deliberate legacy behavior because historical
  DevelNext projects use them. PHP 8.2 deprecation behavior is not enabled
  globally.
- Standard-library and optional-extension coverage is independent of core
  syntax. The PHP 8.5 URI extension and most new extension APIs are currently
  unsupported.

Phase 9 adds the PHP 8.0 string predicate family and the tested PHP 8.5 pipe
core without changing extension ABI artifact coordinates or global language
mode.
