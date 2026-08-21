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
| `never` | return-only bottom-type leaf |
| `static` | late-bound class return leaf |

`TypeHintGenerator` parses and validates declarations once. Function, method,
parameter and property AST tokens retain the descriptor and propagate it to
entities, runtime validation and reflection. `TypeChecker.Structural` applies
any-member union and all-member intersection semantics. `mixed` accepts every
value including `null`, reflects as `mixed`, and is rejected in nullable or
union combinations where PHP forbids redundancy.

Typed instance and static properties preserve an uninitialized state. Reads
before initialization raise `Error`; direct, reflective and reference writes
validate the descriptor. Promoted parameters create the same real property
metadata and are initialized before the user constructor body. Property
inheritance is invariant, defaults use declaration-time strict validation and
unset restores the uninitialized state.

`never` is accepted only as a non-nullable standalone return type. Explicit
returns are compile errors, fall-through raises `TypeError`, and exception or
process-exit paths do not successfully return. `static` remains distinct from
`self`: its runtime check uses the call stack's late-static class, including
inherited methods and `parent::` calls from overrides. `parent` descriptors
resolve to the actual declared parent class.

`ReflectionNamedType`, `ReflectionUnionType` and
`ReflectionIntersectionType` expose the retained tree. The bounded versioned
version-2 `JMET` envelope now carries the descriptor alongside promotion,
readonly, enum and PHP attribute metadata in each dumper's existing raw-data
section. Readers remain backward-compatible with version-1 envelopes and the
earlier raw `JTYP` payload. Round-trip tests cover parameters, returns,
properties, composite descriptors, promoted/readonly flags, enum backing data
and nested attribute arrays.

This is additive runtime metadata. Historical `HintType`/class-name accessors,
extension annotations, Maven coordinates, non-GUI Java 8 targets and generated
PHP ASM `V1_6` output remain compatible.
