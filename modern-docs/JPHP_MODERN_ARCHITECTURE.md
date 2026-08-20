# JPHP Modern architecture baseline

JPHP Modern remains a PHP-to-JVM compiler and runtime. Phases 9 through 9.2
extend the existing pipeline without renaming Maven artifacts, replacing
extension annotations, raising bytecode targets or adding a global language
profile.

## Current pipeline

1. `Tokenizer` and `TokenFinder` create typed lexical tokens.
2. `SyntaxAnalyzer` delegates declaration and expression parsing to syntax
   generators.
3. AST token objects retain call names, attributes, promoted-property flags and
   structural type descriptors.
4. `JvmCompiler` statement compilers emit ASM bytecode.
5. Reflection entities, `Memory`, invoke helpers and object helpers enforce
   runtime behavior.
6. Versioned dump metadata reconnects compiler output to cached modules.
7. Core and optional extensions register native JVM functions and classes.

The modern feature paths are deliberately explicit:

- declarations -> `TypeHintGenerator` -> `TypeDescriptor` -> entity metadata ->
  structural validation -> reflection/dumps;
- call arguments -> `CallExprToken` name/value pairs -> bytecode in source
  evaluation order -> `InvokeArgumentHelper` binding against
  `ParameterEntity.name`;
- `?->` -> nullsafe access token -> pre-argument receiver guard -> internal
  short-circuit sentinel -> the final PHP `null` value;
- promoted constructor parameter -> real `PropertyEntity` plus parameter
  metadata -> initialization before the user constructor body;
- PHP attribute token groups -> scalar constant evaluator ->
  `AttributeEntity` -> versioned dump data -> PHP reflection;
- callable `...` marker -> call AST flag distinct from unpack -> runtime
  `Closure` creation with access checks.

## Compatibility boundaries

`TypeDescriptor`, PHP attribute metadata and PHP reflection are runtime
implementation details. They do not cross into DevelNext editor, Designer,
project-system or platform APIs. Historical Java annotations remain the native
extension registration mechanism and are not aliases for PHP attributes.

Named arguments make parameter names observable. User functions, methods,
constructors and explicitly described native wrappers use stable
`ParameterEntity` names. A plain `CompileFunction` path that only exposes
synthetic Java `argN` metadata rejects named arguments; those names are not
silently promoted into public extension ABI.

Metadata is additive. Existing fixed dump fields remain readable and the
`JMET` envelope accepts the earlier raw `JTYP` structural-type payload.
Artifact coordinates remain `org.develnext.jphp:*:0.9.3-SNAPSHOT`, non-GUI
Java artifacts retain their Java 8 target, and generated PHP classes retain
the historical ASM class version.

Legacy dynamic properties remain intentionally different for existing
DevelNext projects. Enum and readonly object layouts are deferred rather than
approximated as ordinary classes or UI-only modifiers.
