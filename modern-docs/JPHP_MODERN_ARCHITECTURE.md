# JPHP Modern architecture baseline

JPHP Modern remains a PHP-to-JVM compiler and runtime. Phase 9 does not rename
the Maven artifacts or replace the compiler. It establishes explicit ownership
for PHP compatibility work and adds one modern expression through every layer.

## Current pipeline

1. `Tokenizer` and `TokenFinder` create typed lexical tokens.
2. `SyntaxAnalyzer` delegates to syntax generators such as
   `SimpleExprGenerator` and `FunctionGenerator`.
3. Statements and values are typed token objects. Expressions are converted by
   `ASMExpression` from infix tokens to a postfix expression form.
4. `JvmCompiler` and statement compilers emit ASM bytecode.
5. `Memory`, reflection entities and invoke helpers provide runtime semantics.
6. Core and optional extensions register native JVM functions and classes.

The Phase 9 pipe path is:

`|>` -> `PipeExprToken` -> postfix expression -> `PipeCompiler` ->
`InvokeHelper.callAny(value as sole argument)`.

`PipeCompiler` stores the left value in a compiler temporary before evaluating
the right callable. This preserves PHP's left-to-right observable evaluation.

Phase 9.1 adds two structural paths:

- declarations -> `TypeHintGenerator` -> `TypeDescriptor` -> entity metadata ->
  `TypeChecker.Structural` -> reflection and versioned dump raw-data;
- `match` -> `MatchExprToken` with explicit arms -> `MatchValueCompiler` ->
  strict `Memory.identical` branches and `UnhandledMatchError`.

## Audit findings by layer

- **Lexer:** deterministic hand-written scanner; operators up to three
  characters; modern keywords/operators are largely absent.
- **Parser:** generator-based and extensible for bounded syntax families. A
  total rewrite is not justified for the pipe operator.
- **Expression model:** ordinary prefix/binary operators remain postfix tokens;
  `match` demonstrates the structured-node route required by non-binary modern
  expressions. Named arguments and property hooks still need dedicated models.
- **Type model:** `TypeDescriptor` represents built-in, class, nullable, union,
  intersection, and DNF trees. Legacy `HintType` and class-name accessors remain
  available for simple declarations.
- **Compiler:** typed statement compilers emit JVM bytecode. Pipe is lowered at
  compile time and adds no general runtime mode.
- **Runtime:** dynamic `Memory` values and `InvokeHelper` already support
  callable strings closures arrays and invokable objects.
- **Reflection:** composite declarations retain structure through
  `ReflectionNamedType`, `ReflectionUnionType`, and
  `ReflectionIntersectionType`. PHP attributes remain unsupported.
- **Extensions:** Java annotation metadata is an internal extension mechanism;
  it is not PHP 8 attribute syntax.

## Compatibility boundaries

Core language, standard library and optional extensions are tracked separately.
An unsupported C extension does not block parser progress. Conversely a parser
feature is not supported until its runtime and reflection behavior required by
PHP are wired and tested.

The existing extension API, Maven coordinates (`org.develnext.jphp`,
`0.9.3-SNAPSHOT`) and bytecode strategy remain stable. Java compilation stays
at `--release 8` for non-GUI projects; JavaFX modules retain their justified
newer target. Generated PHP classes still use the historical JVM class version
until a separately designed migration proves a need to change it.

## Work groups

Future work is grouped by architecture rather than release chronology:

1. lexical and syntax-only changes;
2. expression model changes;
3. structural type system;
4. class and property semantics;
5. function and call semantics;
6. attributes and reflection;
7. errors and exceptions;
8. constants and constant expressions;
9. standard library;
10. optional extensions.

Legacy dynamic-property behavior remains an explicit design gate and is not
switched globally. Structural types coexist with legacy extension metadata via
adapters; no language profile was needed for the implemented semantics.
