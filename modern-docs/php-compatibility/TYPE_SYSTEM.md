# Structural type system

`php.runtime.reflection.support.TypeDescriptor` is the canonical semantic
representation for PHP source declarations. It is immutable and supports:

| PHP declaration | Descriptor shape |
| --- | --- |
| `T` | built-in or class leaf |
| `?T` | nullable node containing `T` |
| `A|B` | union node |
| `A&B` | intersection node |
| `(A&B)|C` | union with an intersection member |
| `mixed` | dedicated mixed leaf, not a synthetic union |

`TypeHintGenerator` parses and validates declarations once. Function, method,
parameter and property AST tokens retain the descriptor and propagate it to
entities, runtime validation and reflection. `TypeChecker.Structural` applies
any-member union and all-member intersection semantics. `mixed` accepts every
value including `null`, reflects as `mixed`, and is rejected in nullable or
union combinations where PHP forbids redundancy.

Typed instance properties omit uninitialized entries from object storage.
Reads before initialization raise `Error`; writes validate the descriptor.
Promoted parameters create the same real property metadata and are initialized
before the user constructor body. Static, inheritance and reference edge parity
remains `PARTIAL` in the compatibility matrix.

`ReflectionNamedType`, `ReflectionUnionType` and
`ReflectionIntersectionType` expose the retained tree. The bounded versioned
`JMET` envelope now carries the descriptor alongside promotion and PHP
attribute metadata in each dumper's existing raw-data section. Readers remain
backward-compatible with the earlier raw `JTYP` payload. Round-trip tests cover
parameters, returns, properties, composite descriptors, promoted flags and
attributes.

This is additive runtime metadata. Historical `HintType`/class-name accessors,
extension annotations, Maven coordinates, non-GUI Java 8 targets and generated
PHP ASM `V1_6` output remain compatible.
