# Lab 16 – Part C: OWASP Top 10 Review

**Application:** ConvertHub v1.0  
**Framework:** OWASP Top 10:2021 (web application risks adapted to a local desktop application)  
**Scope:** `lab16/ConvertHub/`  
**Method:** Static review of the original application source. Findings are not penetration-test results. Proposed tests and controls are not represented as completed.

## Application overview

ConvertHub is a Java 17 Swing desktop application providing unit conversions, world clocks, local registration and authentication, and persistent conversion history with text import/export. It stores account and history files under the operating system user's home directory (`.converthub`). It has no web server, SQL database, or third-party runtime dependencies declared in its original Maven POM.

Reviewed files: `src/main/java/converthub/Main.java`, `Store.java`, `Conversion.java`, `src/test/java/converthub/SelfTest.java`, and `pom.xml`.

## OWASP risk assessment

| OWASP category (2021) | Currently vulnerable? / evidence | Existing or planned control | How to test the control |
|---|---|---|---|
| A01 – Broken Access Control | **Partially exposed.** `Main.authenticate()` loads history after successful authentication and `Store.history()` derives separate filenames from validated usernames. However, `Store.read()` and `save()` accept arbitrary usernames without independently checking an authenticated session. A process with the same OS user's file access can bypass application login. | Existing: separate history files, username allowlist, POSIX owner-only permissions where supported. Planned: bind storage operations to authenticated identity; document the OS trust boundary; reject symbolic links where appropriate. | Register Alice and Bob; save distinct records, switch accounts and verify isolation. Attempt cross-account access through the storage API and verify rejection after the change. Test traversal usernames and symbolic links in a temporary directory. |
| A02 – Cryptographic Failures | **Partially vulnerable.** `Store.hash()` uses PBKDF2-HMAC-SHA256 with 600,000 iterations, 16-byte random salts and 256-bit output; `login()` uses `MessageDigest.isEqual`. History and exported records remain plaintext. Export permissions are not explicitly restricted. | Existing: salted password hashing, password clearing, POSIX permissions on internal files. Planned: authenticated encryption for sensitive history with separately protected keys; warn users about plaintext exports and restrict export permissions where supported. | Register two users with identical passwords and verify different salts/hashes and no plaintext passwords in account files. After encryption is implemented, verify history is unreadable without the key and modified ciphertext is rejected. Check export permissions. |
| A03 – Injection | **Partially exposed; no SQL or command injection path identified.** `Conversion.convert()` validates numeric input; `Store.account()` restricts usernames; history list rendering disables HTML. `Store.readImport()` limits size and characters but accepts arbitrary text as history records. This is a data-validation/integrity weakness, not proof of executable injection. | Existing: numeric length/range checks, username allowlist, plain-text history rendering. Planned: validate imported record structure, timestamp, units and numeric values before saving. | Try `NaN`, infinity, negative weights, traversal usernames, HTML-like text and malformed history records. Verify invalid values are rejected, HTML is displayed literally if accepted, and malformed records are rejected after schema validation. |
| A04 – Insecure Design | **Partially vulnerable.** Login has no persistent retry limit; expensive password verification can be repeated. History import and save operations run synchronously on the Swing event thread and may reduce responsiveness. | Existing: authentication uses `SwingWorker`; import is bounded to 256 KiB and 1,000 rows. Planned: progressive login delay, background file operations, bounded account-file reads and a consistent storage validation policy. | Repeatedly submit incorrect passwords and verify delays after implementation. Import a maximum-size valid file and confirm the UI remains responsive. Test oversized account files in an isolated test directory. |
| A05 – Security Misconfiguration | **Partially exposed.** `Store.restrict()` applies permissions only on POSIX-supporting filesystems. No equivalent explicit Windows ACL configuration is present. Application runs with the launching OS user's privileges. | Existing: POSIX directory mode 700 and file mode 600. Planned: verify Windows ACLs, document least-privilege execution, and warn about insecure storage permissions. | On Linux inspect directory/file permissions; on Windows inspect effective ACLs. With a separate non-admin OS account, verify access is denied. Run without administrator privileges. |
| A06 – Vulnerable and Outdated Components | **No confirmed vulnerable ConvertHub component identified in this static review.** Original `pom.xml` declares compiler 3.13.0, JAR 3.4.2 and exec 3.5.0 plugins, but no runtime dependencies. Java runtime and build/plugin dependencies still require maintenance. | Existing: explicit plugin versions and Java 17 compilation target. Planned/ongoing: Dependabot monitoring, CI dependency review, supported patched JDK and periodic build dependency review. | Check the actual JDK version, inspect Maven dependency/plugin resolution and Dependabot alerts for this project, and verify CI dependency review on a PR. Record actual scanner results rather than assuming a clean scan. |
| A07 – Identification and Authentication Failures | **Partially vulnerable.** Registration requires 12–128 characters; authentication uses salted hashes and constant-time comparison. No login throttling or inactivity lock is implemented. | Existing: password length limits, password clearing, sign-out clears user/history state. Planned: progressive retry delay and inactivity lock; consider breached-password screening without transmitting passwords. | Verify correct/incorrect passwords, duplicate registration, short password rejection and sign-out. After changes, verify repeated failures trigger delays and idle sessions lock. |
| A08 – Software and Data Integrity Failures | **Partially vulnerable.** No JAR signature or release checksum verification is implemented in the reviewed build. Imported history has no authenticity check; atomic file replacement reduces partial writes but does not establish authenticity. | Existing: import bounds, confirmation before replacement, atomic move where supported, export uses `CREATE_NEW`. Planned: signed releases or trusted published checksums, authenticated history format where authenticity is required. | Verify release checksum against a trusted published value; modify a copy and confirm verification fails. Test malformed and modified imports and interrupted saves in a temporary directory. |
| A09 – Security Logging and Monitoring Failures | **Vulnerable.** `Main.error()` displays dialogs, but failed logins, history replacement/deletion and other security events are not persistently audited. | Planned: local structured audit log with timestamps, event type and outcome; avoid passwords, hashes and sensitive conversion values; restrict permissions and rotate logs. | Perform successful/failed login, import and deletion; verify expected audit records, no secrets, and bounded log size. |
| A10 – Server-Side Request Forgery (SSRF) | **Not applicable to reviewed functionality.** No server or user-controlled outbound URL fetching exists. World clocks use local Java time APIs. | Preserve offline design; reassess if remote APIs are added. | Inspect network-related code and verify normal application use does not require outbound requests. |

## Existing automated tests

`SelfTest.java` checks conversion round trips, Celsius-to-Fahrenheit conversion, rejection of NaN, valid and invalid login, history persistence, empty history for a different username, and rejection of a traversal username. These are useful baseline tests, but do not establish complete security coverage. The additional tests above are proposed, not executed as part of this review.

## Prioritized improvements

1. Bind history access to authenticated identity and harden local file access (A01).
2. Add login throttling and bounded account-file reads (A04, A07).
3. Protect sensitive stored history and exports (A02, A05).
4. Validate imported history records and verify release integrity (A03, A08).
5. Add privacy-conscious audit logging and maintain dependency monitoring (A06, A09).

## Conclusion

Nine OWASP Top 10:2021 categories are relevant to this desktop application; SSRF is not applicable to its current offline architecture. Existing controls provide a useful baseline, but local filesystem access, authentication abuse, data integrity and logging remain areas for improvement. Repository-wide Dependabot remediation in Lab 12 is separate from the ConvertHub-specific findings and does not prove ConvertHub is free of vulnerable components.

## Reference

OWASP Top 10:2021: https://owasp.org/Top10/2021/
