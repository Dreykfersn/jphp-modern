# Differential PHP testing

The compatibility suite is separate from the historical regression task so a
machine without an official PHP oracle does not report fake passes or skips.

Run from the JPHP repository:

```powershell
$env:GRADLE_USER_HOME='<project>\.develnext\gradle-user-home'
.\gradlew.bat :jphp-core:phpCompatibilityTest `
  -Pphp85Bin='<project>\.develnext\toolchains\php\8.5.9\php.exe' `
  -Pphp85Version=8.5.9 --no-daemon
```

The task fails immediately when `php85Bin` is absent or is not the requested
PHP 8.5 version. It launches both runtimes as child processes for every entry
in `jphp-core/tests/php-compat/compatibility-cases.tsv` and compares:

- process exit code;
- stdout;
- stderr;
- normalized path/line-ending representation.

The Phase 9.1 suite contains 12 fixtures: the original eight baseline/stdlib/
pipe cases plus composite types, typed properties, nullable scalar identity,
and match expressions. Fixtures are organized by semantic area (`types`,
`properties`, `match`) or PHP version. Known semantic differences
are excluded from the passing list and recorded in `known-differences.tsv` plus
the compatibility matrix; they are not normalized into success.

Reference metadata and checksum are recorded in
`modern-docs/php-compatibility/reference-runtime.json`. The project-local runtime and
Gradle cache live under the root `.develnext/` directory and remain untracked.
