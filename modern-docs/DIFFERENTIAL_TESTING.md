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

The Phase 9.3 inventory contains 31 fixtures. The 19 Phase 9.2 fixtures remain
unchanged. Twelve focused fixtures add:

- unit enums, typing, identity, construction/clone guards and serialization;
- weak and strict backed-enum lookup and invalid-value behavior;
- enum reflection, case attributes and backing metadata;
- readonly property initialization, mutation/reference guards and attributes;
- readonly classes, promotion, inheritance, dynamic-property guards and clone;
- `never` throw, fall-through, reflection and process exit;
- late-static return validation across inherited and overridden factories;
- nested array/class-constant attribute arguments on class constants;
- typed static, reflection, reference and unset property edges;
- missing reflection doc comments returning `false` rather than `null`.

The complete inventory passes 31/31 against the project-local PHP 8.5.9
oracle (44.351 seconds in the final Phase 9.3 run). Known semantic differences
remain in `known-differences.tsv` and the
compatibility matrix rather than being transformed into passing cases.

Reference metadata and the archive checksum are recorded in
`modern-docs/php-compatibility/reference-runtime.json`. The runtime and Gradle
cache live below the root ignored `.develnext/` directory.
