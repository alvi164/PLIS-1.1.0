# Security Policy

PLIS (Programming Lab Integrity Suite) is proprietary software; see
`LICENSE.txt`. This document describes the security model, the known risks of
the default classroom deployment, and how to harden it. It does not grant any
license to use, copy, or redistribute the software.

## Reporting a vulnerability

Please report suspected vulnerabilities privately to the owner,
**Syad Mehedi Hasan Alvi** (`alvi164`), via GitHub
(<https://github.com/alvi164>) rather than opening a public issue with exploit
details. Include the PLIS version, the deployment shape (embedded desktop
host or standalone server), and steps to reproduce. Please do not test against
a live classroom or other people's accounts or data.

## Threat model

PLIS is designed for a **single trusted classroom LAN**:

- The teacher computer hosts the embedded Spring Boot server and the H2
  database; student computers discover it (UDP multicast `45454`) and connect
  over the local network.
- Assets: student/teacher credentials (BCrypt hashes), live and submitted
  student code, integrity/activity telemetry, audit logs, and the JWT signing
  secret stored under `%LOCALAPPDATA%\PLIS` on the teacher machine.
- Trusted: the teacher machine and its OS account, the classroom network
  segment, and the teacher owner account.
- Not trusted: student devices and anyone else who can reach the teacher
  machine on the network. Student access tokens are bound to a
  teacher-approved device installation, and the teacher can terminate a
  device or account at any time.
- Out of scope by design: keylogging, screen capture, reading passwords, and
  inspecting encrypted HTTPS content (see "Monitoring and privacy boundary"
  in the README). Integrity flags are review signals, not proof of
  misconduct.

## Known risks in the default deployment

### 1. Plain HTTP / WebSocket on the LAN

The embedded server speaks plain `http://` (and `ws://` for realtime updates)
on a dynamic LAN port. Anyone able to observe classroom traffic (for example
on a shared/open Wi-Fi network or a compromised device) could read
credentials in transit, session tokens, and student code, or attempt to
impersonate the teacher host during discovery.

Mitigations, in order of preference:

1. Run PLIS only on a **private, access-controlled classroom network**
   (wired lab LAN or WPA2/WPA3 Wi-Fi with a non-shared passphrase), and allow
   it through Windows Defender Firewall on **Private networks only**.
2. For a standalone/managed server deployment, terminate TLS at a reverse
   proxy (for example Caddy or nginx) in front of the server and point
   clients at the `https://` URL (`PLIS_SERVER_URL`); the shared client
   automatically upgrades realtime traffic to `wss://` for `https://` base
   URLs. Keep the plain-HTTP port reachable only from the proxy host.
3. Never port-forward the classroom server to the internet.

### 2. Shared initial passwords

First-run setup pre-fills, and student creation defaults to, the shared
initial password `12345`. That value is public knowledge (it is in this
repository), so any account still using it must be treated as unprotected:
anyone on the LAN who knows a login ID could sign in as that person, subject
to the teacher's device-approval step for students.

Current behaviour:

- Student accounts are created (and teacher resets are issued) with
  `mustChangePassword` set. The login response carries the flag, the student
  client opens on the **My account** tab with a change-now prompt, and the
  server logs a warning on every sign-in that still uses an initial
  password.
- A teacher owner who accepts the pre-filled initial password gets the same
  flag and a warning banner in the teacher client.
- Self-service password change clears the flag and refuses to set the shared
  initial password as the new password.

Operational rules:

- Change the teacher password immediately after first sign-in; prefer typing
  a unique password at setup instead of accepting the pre-filled one.
- Issue each student a unique initial password where possible (bulk rows
  accept a per-student password), and require students to change it at first
  sign-in before class work begins.
- Treat a teacher password reset as a temporary credential: the student must
  change it at next sign-in, and the reset already terminates their devices.

Known limitation: the flag is enforced by the clients and surfaced in the
login response; the server does not yet reject other API calls from a flagged
account. Server-side enforcement is the recommended next hardening step.

### 3. Embedded H2 database credentials

The embedded flow uses H2 user `sa` with an empty password by default so the
one-click classroom install works, and the database file lives under
`%LOCALAPPDATA%\PLIS`. Anyone with access to the teacher's OS account or that
folder can read the whole database. The H2 web console is disabled by
default (`PLIS_H2_CONSOLE_ENABLED=false`); keep it that way outside local
debugging.

Hardening:

- Protect the teacher machine with a strong OS password, disk encryption, and
  up-to-date OS/antivirus; back up `%LOCALAPPDATA%\PLIS` to encrypted storage.
- To use non-default database credentials, set `PLIS_DATABASE_USERNAME` and
  `PLIS_DATABASE_PASSWORD` **before the first run** (an existing H2 file
  keeps the credentials it was created with). This applies to both the
  standalone server (`application.yml`) and the embedded desktop server.
- Schema management defaults to Hibernate `ddl-auto=update` for painless
  embedded upgrades. For a managed deployment, back up the database, then set
  `PLIS_DDL_AUTO=validate` so schema drift fails fast instead of being
  applied silently.

### 4. Student data: consent, retention, deletion

PLIS records code revisions, session events, device approvals, login history,
and visible browser/AI-application open/close telemetry during joined
sessions. Before classroom use:

- Tell students what is recorded and why, and get whatever consent your
  institution requires; monitoring is disclosed in the student interface, but
  that does not replace institutional policy.
- Decide a retention period (for example: delete exam code and telemetry
  after grades are final and the appeal window closes) and stick to it.
- To delete a student's data, disable/terminate the account, export anything
  the institution must retain, then remove the records from the teacher
  database (or retire the whole classroom database) and delete backups on
  the same schedule. There is no built-in one-click purge yet; treat manual
  deletion as an operator procedure and verify it on a copy first.
- Restrict who can access exports and the teacher machine; exports contain
  identifiable student work.

## Supported versions

Only the latest release line (1.1.x) receives security fixes. There is no
public support SLA; this is a single-maintainer proprietary product.
