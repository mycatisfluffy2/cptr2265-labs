# ConvertHub
Java 17+ Swing desktop converter. Supports bidirectional temperature, weight, length, distance and US volume conversions, seven world clocks, local accounts and persistent history with UTF-8 text import/export.

## Run
`java -jar ConvertHub.jar` (Java 17 or later). Create a local account with a 12–128 character password. Data is stored in `~/.converthub`. Do not use real sensitive information. Accounts are local application profiles, not an OS security boundary.

## Build and test
With JDK 17+ and Maven: `mvn clean verify`, then `java -jar target/ConvertHub.jar`. The self-test runs in Maven's test phase. Alternatively compile without Maven: `javac --release 17 -d build/classes src/main/java/converthub/*.java` (create the output directory first), then `jar --create --file ConvertHub.jar --main-class converthub.Main -C build/classes .`.

## Repository setup
Merge these files into the existing ConvertHub repository, preserving lab13 and existing GitHub Project. Commit source and configuration, not account data or compiled output. GitHub Actions builds and tests on pushes and PRs. Enable dependency graph and Dependabot alerts in repository security settings. Dependabot configuration schedules version checks; it does not itself prove vulnerability scanning or remediation. No runtime third-party libraries are currently used; Maven build plugins and Actions are configured. For Lab 16 Part B, add a genuinely needed dependency if appropriate, and use an actual scanner finding and remediation PR; do not fabricate results or deliberately ship vulnerable code.

## Architecture and security review notes
Main.java: Swing UI, session state, clocks, import/export. Conversion.java: numeric validation and formulas. Store.java: account and history files, PBKDF2-HMAC-SHA256 with random salt and 600,000 iterations, username allowlist, constant-time hash comparison, bounded history import, atomic replacement where supported, POSIX permissions where supported. History is plaintext; local users with OS access can bypass app login or alter files. No lockout, audit trail, encryption at rest, or signed release. Concurrent instances are not coordinated. Review these limitations for STRIDE and OWASP, and distinguish planned controls from implemented ones. No network service, SQL database or web endpoints exist. OWASP web categories must be justified for this desktop architecture.

## Build environment note
The supplied standalone JAR was compiled with JDK 21 targeting Java 17. Maven and external downloads were unavailable in the generation environment, so the Maven workflow is not yet verified. SQLite, Gson and JUnit were not included; standard Java file storage and a standalone test runner are used instead.
