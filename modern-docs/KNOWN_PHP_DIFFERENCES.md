# Known PHP differences

This file summarizes high-impact differences. The CSV matrix is authoritative.

- Union, intersection, and DNF declarations now have a structural descriptor
  and additive dump metadata. The historical `HintType`/class accessors remain
  adapters for simple declarations.
- Nullable scalar identity is fixed and differential-tested. Public instance
  typed properties cover the tested scalar/nullable/union paths and explicit
  uninitialized state; static, inheritance, and reference edge parity remains
  partial.
- Named arguments, attributes, nullsafe access, constructor promotion, enums,
  readonly semantics, first-class callable syntax, and property hooks remain
  unsupported. Match expressions are supported in the differential-tested
  scope.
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

Phase 9.1 adds structural composite types, typed-property foundations, match,
and nullable identity correctness without changing extension ABI artifact
coordinates or the global dynamic-property policy.
