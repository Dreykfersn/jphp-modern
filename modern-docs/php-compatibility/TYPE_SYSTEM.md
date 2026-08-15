# Structural type system

Phase 9.1 introduces `php.runtime.reflection.support.TypeDescriptor` as the
canonical semantic representation for PHP source declarations. It is immutable
and supports these shapes:

| PHP declaration | Descriptor shape |
| --- | --- |
| `T` | built-in or class leaf |
| `?T` | nullable node containing `T` |
| `A|B` | union node |
| `A&B` | intersection node |
| `(A&B)|C` | union with an intersection member |

## Data flow

`TypeHintGenerator` parses a type once and validates union, intersection, DNF,
nullable, and property restrictions. AST declaration tokens retain the tree.
Function, method, parameter, and property entities then carry the descriptor to
runtime validation and reflection.

`TypeChecker.Structural` evaluates union members with any-member semantics and
intersection members with all-member semantics. It limits weak scalar coercion
to scalar source values; arrays and objects are not silently converted for a
scalar union. The historical single-type checkers remain in place and are used
by adapters and Java-extension annotation metadata.

Typed instance properties omit uninitialized entries from object property
storage. This is observably distinct from a property initialized to `null`.
Reads before initialization raise `Error`; assignments validate through the
declared descriptor. Static, inheritance, and reference edge parity is still
tracked as partial in the compatibility matrix.

## Reflection and serialized modules

`ReflectionNamedType`, `ReflectionUnionType`, and
`ReflectionIntersectionType` expose the retained tree. Existing fixed dump
fields are unchanged. A bounded, versioned `JTYP` codec is stored in each
dumper's pre-existing raw-data section, so old simple metadata readers and
extension-facing `HintType`/class accessors remain compatible. Round-trip tests
cover parameter, return, property, intersection, union, and DNF descriptors.

## Compatibility boundary

This design is additive. Maven coordinates, extension annotation metadata,
non-GUI Java 8 targets, and generated PHP ASM `V1_6` output are unchanged.
The descriptor is runtime metadata and is not exposed as a DevelNext editor or
platform API type.
