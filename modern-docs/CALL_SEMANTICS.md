# PHP 8 call semantics

## Named arguments

The canonical public parameter name is `ParameterEntity.name`. The parser
retains argument names beside their expressions, the compiler evaluates every
value once in source order, and `InvokeArgumentHelper` binds the resulting
values to the callee metadata. Reordering therefore never rewrites source
evaluation order.

Binding covers positional-before-named calls, skipped defaults, exact
case-sensitive names, variadics with string keys and by-reference parameters.
Duplicate names, unknown non-variadic names and positional arguments after a
named argument fail as PHP errors. The same binder is used for user functions,
closures, instance/static methods, constructors and dynamic invocation paths.

Named parameters are source and extension ABI. Explicit JPHP metadata is
stable; synthetic Java `argN` names produced for a native `CompileFunction`
are marked unstable and rejected. This preserves historical extensions rather
than accidentally publishing compiler-generated names. See the official
[Named Arguments RFC](https://wiki.php.net/rfc/named_params).

## Nullsafe calls

The compiler guards a nullsafe receiver before evaluating a property name,
method name or call arguments. A short-circuited chain propagates through later
`?->` and ordinary `->` hops and observes as PHP `null`; suppressed arguments
and nested side effects are not evaluated. Nullsafe write contexts are rejected.
See the official [Nullsafe Operator RFC](https://wiki.php.net/rfc/nullsafe_operator).

## First-class callable syntax

A sole `...` argument marker sets a dedicated call-AST flag and is never
treated as variadic unpacking. Functions, dynamic function variables, object
methods and static methods produce a `Closure` for later invocation. Creation
performs the applicable existence and access checks, including private and
missing-method error paths. See the official
[First-class Callable Syntax RFC](https://wiki.php.net/rfc/first_class_callable_syntax).
