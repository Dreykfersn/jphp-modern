# Differential PHP testing

The compatibility suite is separate from the historical regression task so a
machine without the official PHP oracle cannot report a fake pass or skip.

Run from the JPHP repository:

```powershell
$env:GRADLE_USER_HOME='<project>\.develnext\gradle-user-home'
.\gradlew.bat :jphp-core:phpCompatibilityTest `
  -Pphp85Bin='<project>\.develnext\toolchains\php\8.5.9\php.exe' `
  -Pphp85Version=8.5.9 --no-daemon
```

The task fails when `php85Bin` is absent or is not the requested PHP 8.5
version. It launches official PHP and JPHP in isolated child processes for
each row in `jphp-core/tests/php-compat/compatibility-cases.tsv`, with a
30-second timeout, and compares exit code, stdout and stderr. Normalization is
limited to line endings and the exact fixture path; semantic errors are not
normalized away.

The Phase 9.2 inventory contains 19 fixtures. The 12 Phase 9.1 fixtures remain
unchanged and cover baseline calls, PHP 8 string predicates, pipe, composite
types, typed properties, nullable scalar identity and `match`. Seven focused
fixtures add:

- named argument binding and error paths;
- nullsafe evaluation and side-effect suppression;
- constructor property promotion;
- PHP attribute reflection and instantiation;
- first-class callable creation and access errors;
- the dedicated `mixed` type;
- throw expressions.

The complete inventory passes 19/19 against the project-local PHP 8.5.9
oracle. Known semantic differences remain in `known-differences.tsv` and the
compatibility matrix rather than being transformed into passing cases.

Reference metadata and the archive checksum are recorded in
`modern-docs/php-compatibility/reference-runtime.json`. The runtime and Gradle
cache live below the root ignored `.develnext/` directory.
