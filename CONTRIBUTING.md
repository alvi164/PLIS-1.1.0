# Contributing

PLIS is proprietary software owned by **Syad Mehedi Hasan Alvi** (`alvi164`);
see `LICENSE.txt`. Nothing in this file grants a license to use, copy,
modify, or redistribute the software. Contributions are accepted only from
people the owner has explicitly invited, and submitting a contribution does
not transfer or license any rights in PLIS itself.

## Ground rules for invited contributors

- Work on a branch and open a pull request against `main`; do not push
  directly to `main`. The owner reviews and merges.
- Keep changes scoped: one concern per pull request, with the reason in the
  PR description.
- Do not commit secrets, real student data, database files, logs, or build
  output. Test fixtures must use obviously fake accounts and data.
- Do not weaken the security posture described in `SECURITY.md` (device
  approval, password handling, monitoring/privacy boundary) without calling
  it out explicitly in the PR.
- Preserve existing attribution and license notices.

## Building and testing

Requirements: JDK 17 or newer. Maven is provided by the checked-in wrapper
(`./mvnw` on Linux/macOS, `.\mvnw.cmd` on Windows), which downloads and
checksum-verifies the pinned Maven version.

```bash
./mvnw -B verify   # compile all modules and run the full test suite
```

Modules: `shared` (DTOs + API client), `server` (Spring Boot API),
`teacher-client` and `student-client` (JavaFX), `desktop-app` (embedded
teacher server + launcher). CI runs the same `verify` on JDK 17 for every
pull request; a green CI run is required before merge.

Windows installer packaging is separate and documented in the README
(`package-windows.ps1`).

## Reporting bugs and security issues

- Functional bugs (invited contributors): open an issue with the PLIS
  version, steps to reproduce, and expected vs. actual behaviour. Redact any
  real student names, IDs, code, or tokens.
- Security issues: follow `SECURITY.md` — report privately, never with
  exploit details in a public issue.
