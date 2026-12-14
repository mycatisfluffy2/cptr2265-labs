# ConvertHub — STRIDE Threat Model

## 1. Scope and system overview

ConvertHub is a Java 17 Swing desktop application that performs measurement conversions, displays international clocks, and supports local user accounts and persistent conversion history. This threat model covers the initial source release, including `Main.java`, `Store.java`, and `Conversion.java`, as well as the executable JAR distribution. The application uses local text files rather than a database or network service.

Protected assets include account credentials, password hashes, conversion history, application integrity, and availability. Potential threat actors include unauthorized local users, malicious software running under the same operating-system account, and providers of untrusted files or JARs. Application accounts are not equivalent to operating-system security boundaries.

## 2. Data-flow diagram (DFD)

```mermaid
flowchart TD
    U[Desktop user]
    subgraph APP[ConvertHub application process]
        UI((Swing interface - Main.java))
        AUTH((Authentication - Store.java))
        CONV((Conversion engine - Conversion.java))
        CLOCK((World clock - Java Time API))
        HIST((History management - Main.java and Store.java))
    end
    subgraph FS[Local filesystem - user home]
        ACC[(Account files)]
        DATA[(History files)]
    end
    EXT[(External text files)]
    OS[Operating system clock]
    U -->|Credentials and commands| UI
    UI -->|Results and messages| U
    UI -->|Username and password| AUTH
    AUTH -->|Authentication result| UI
    AUTH -->|Salt and password hash| ACC
    ACC -->|Stored credential record| AUTH
    UI -->|Value and direction| CONV
    CONV -->|Converted value| UI
    UI -->|Clock request| CLOCK
    OS -->|System time| CLOCK
    CLOCK -->|Formatted times| UI
    UI -->|Active username and history operations| HIST
    HIST -->|History entries| UI
    HIST -->|Save or replace history| DATA
    DATA -->|Read history| HIST
    EXT -->|Imported text| HIST
    HIST -->|Exported text| EXT
```

**Trust boundaries:** User input enters the application process; the application reads and writes files across the filesystem boundary; imported files are untrusted; the OS clock and Java runtime are external dependencies. The authenticated username determines which history file is used, but the OS account ultimately controls filesystem access.

## 3. STRIDE categories and severity scale

STRIDE stands for Spoofing (identity), Tampering (integrity), Repudiation (accountability), Information Disclosure (confidentiality), Denial of Service (availability), and Elevation of Privilege (authorization).

- **High:** Potential account compromise, unauthorized access to protected data, or execution with the user's privileges.
- **Medium:** Meaningful data loss, misleading results, or disruption of application operation.
- **Low:** Limited consequences, such as uncertainty about a noncritical action.

Severity is a qualitative estimate for this local desktop application, not a measured CVSS score. Threats below are potential scenarios identified by source review, not confirmed exploitation results.

## 4. Threat register

| ID | STRIDE category | Threat description | Affected component | Severity | Mitigation strategy |
|---|---|---|---|---|---|
| S1 | Spoofing | Repeated password guesses could allow an attacker to impersonate a local account. | Authentication (`Main.authenticate`, `Store.login`) | High | Retain salted PBKDF2 hashing and add bounded retry delays and temporary rate limiting. |
| S2 | Spoofing | A counterfeit or modified JAR could impersonate ConvertHub and capture credentials. | JAR distribution | High | Publish signed releases and trusted checksums; instruct users to verify the release before launching. |
| T1 | Tampering | A process with filesystem access could edit or replace saved conversion history. | `.history` files, `Store.read` and `Store.save` | Medium | Retain atomic replacement and restrictive permissions; validate structured history records and use authenticated integrity protection if a separately protected key is available. |
| T2 | Tampering | A crafted imported text file could contain misleading conversion records that replace legitimate history. | `Store.readImport`, `Main.historyPanel` | Medium | Retain size limits and replacement confirmation; validate record structure and preview imports before accepting them. |
| R1 | Repudiation | A user could deny clearing or replacing history because no audit record is maintained. | History import and clear operations | Low | Record timestamped import and deletion events without logging sensitive conversion values; protect logs against modification where feasible. |
| R2 | Repudiation | Failed login attempts are not recorded, making suspicious activity difficult to investigate. | Authentication | Medium | Add bounded security event logging for login outcomes; never log passwords or hashes. |
| I1 | Information Disclosure | Plaintext history files or exported files may be read by someone with access to the storage location. | Local history and export files | Medium | Apply restrictive permissions on supported operating systems, warn users about exports, and consider encryption for sensitive history. |
| I2 | Information Disclosure | Stolen account files expose salts and password hashes to offline password guessing. | `.account` files | High | Retain random salts, PBKDF2-HMAC-SHA256 with 600,000 iterations, and password length checks; enforce appropriate OS permissions and encourage unique strong passwords. |
| D1 | Denial of Service | A locally modified, excessively large account file could consume memory during login because `Files.readAllLines` has no explicit size limit. | `Store.login` | Medium | Bound account-file reads and validate the expected two-line record and decoded field sizes before hashing. |
| D2 | Denial of Service | Slow filesystem operations during import, export, or history saving could freeze the Swing interface. | `Main.historyPanel`, conversion save handler | Medium | Move file operations into background workers, retain import limits, and provide progress and cancellation where practical. |
| E1 | Elevation of Privilege | A local user with access to another application account's files could bypass the application login boundary and read or modify that account's data. | Local storage and account isolation | High | Enforce OS-level access restrictions, avoid shared OS accounts for mutually untrusted users, and centralize session authorization. Document that application login alone cannot isolate users sharing the same OS identity. |
| E2 | Elevation of Privilege | If the application is launched with administrator privileges, filesystem operations could run with more authority than required, increasing the consequences of malicious file redirection. | Application runtime, import/export and storage paths | High | Run without administrator privileges; validate storage paths, reject unexpected symbolic links, and restrict file operations to intended locations where possible. |

## 5. Existing security controls

Source review identified the following implemented controls:

- `Store.register` enforces a 12–128 character password length, generates a random 16-byte salt, and stores a PBKDF2-HMAC-SHA256 password hash rather than a plaintext password.
- `Store.login` compares hashes using `MessageDigest.isEqual`.
- Usernames are restricted to 3–32 letters, digits, underscores, or hyphens, reducing path traversal risk.
- Account and history files are separated by normalized username. POSIX permissions are restricted where supported; equivalent Windows ACL enforcement is not implemented explicitly.
- `Conversion.convert` rejects overly long, nonfinite, out-of-range, and inappropriate negative numeric inputs.
- `Store.readImport` limits imports to 256 KiB, 1,000 rows, and 300 characters per row, and rejects control characters.
- History replacement and deletion require user confirmation. Export uses `CREATE_NEW` to avoid overwriting an existing file.
- History saves use atomic replacement where supported.

These controls reduce risk but do not eliminate threats from malicious processes running with the same OS permissions.

## 6. Prioritized mitigation and verification plan

Address High-rated threats first. Add login rate limiting, bounded credential-file reads, stronger filesystem protections, and release verification. Then improve audit logging, history validation, and background file processing.

Suggested verification includes testing repeated failed logins, checking file permissions on the target operating system, rejecting malformed and oversized files, confirming that imports require approval, checking that exports do not overwrite existing files, and verifying release signatures or checksums. These are proposed tests, not claims that the tests have already been performed.

## 7. Conclusion

The review identifies twelve potential threats across all six STRIDE categories. ConvertHub already includes password hashing, input validation, import limits, and some filesystem protections. Remaining concerns include local account isolation, release authenticity, audit logging, and application availability. The threat register should be revisited whenever the application architecture or dependencies change.
