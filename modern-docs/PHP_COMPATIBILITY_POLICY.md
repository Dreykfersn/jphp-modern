# PHP compatibility policy

JPHP Modern targets observable PHP 8.5 behavior feature by feature. It does not
claim general PHP 8.5 compatibility.

The machine-readable source of status is
`modern-docs/php-compatibility/matrix.csv`. Allowed states are:

- `SUPPORTED`: a positive test exists; behavior in the claimed scope passes.
- `PARTIAL`: some paths exist but the feature is incomplete or has a recorded
  semantic difference.
- `UNSUPPORTED`: no maintained implementation exists.
- `NOT_APPLICABLE`: the feature is specific to an implementation detail that
  has no observable JVM equivalent.
- `INTENTIONALLY_DIFFERENT`: JPHP deliberately retains another behavior and
  documents the compatibility impact.
- `BLOCKED`: an explicit architecture or compatibility decision is required.

`SUPPORTED` is forbidden without a test. Differential tests use the latest
verified stable PHP 8.5 CLI from official PHP infrastructure. They compare the
same fixture's stdout stderr and exit status. Normalization is limited to line
endings and the fixture's absolute path.

Semantic output errors warnings exception categories and exit behavior must not
be normalized away. Full error text is compared only when stable; future error
fixtures may use explicit category expectations while keeping differing
messages visible in test reports.

When modern PHP behavior conflicts with historical JPHP/DevelNext behavior the
matrix must first record both behaviors and affected consumers. A language
profile is introduced only after concrete conflicts justify it; Phase 9 does
not duplicate the runtime or make a global PHP 8.5 semantic switch.

Official sources:

- <https://www.php.net/manual/en/migration85.php>
- <https://www.php.net/releases/8.5/en.php>
- <https://wiki.php.net/rfc/pipe-operator-v3>
- official PHP source tests when the manual and RFC do not resolve behavior
