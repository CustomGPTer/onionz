# Onionz beta verification — 19 November 2026

## 0.1.1-beta1 startup correction

The first APK failed on the owner's phone with a generic SQLiteException. Review found two definite startup API errors: row-returning journal_mode and secure_delete PRAGMA setters were passed to execSQL, which only accepts statements that do not return rows. They now use SQLiteStatement.simpleQueryForString / simpleQueryForLong, matching the SQLCipher wrapper's own journal configuration pattern. The reported abbreviated error does not establish whether there are additional device-specific issues.

20 additional native-host SQLite startup regression checks passed, including reproducing the old failure and exercising repeated corrected initialization without deleting retained test pages/bookmarks. Evidence: `startup-regression.txt`, `tests/startup_regression.py`. The test enforces the Android SQLCipher native SQLITE_ROW versus SQLITE_DONE contract but does not load the Android SQLCipher binary, run Android Keystore or use a physical device.

Package `com.onionz.app` and signing certificate are unchanged. VersionCode 2 supports installing over versionCode 1. No database format, key, storage path, schema or privacy-policy change is introduced.

## Parallel crawling release 0.2.0-beta1

- 42 host parallel-crawl checks passed: bounded concurrency, per-service scheduling, exact budget reservation, pause/resume claims, storage stop, live parallelism changes, single-flight robots caching, host pacing, concurrent real HTTP-over-fake-SOCKS calls, all-call cancellation and gate release on completion/blocked redirects.
- Existing 41 URL/query/robots/network policy checks passed.
- 45 mocked-bridge Chromium UI checks passed, including the new slider endpoints and active/fetching counters at phone/tablet widths.
- 3 host checks passed for the production queue-claim SQL, including subdomains, explicit ports and preserving completed claims during pause.
- 20 native-host startup regression and 4 host FTS checks passed. The startup fix remains in place.
- A simulated 12-page test with artificial 80 ms per-page latency completed faster at four workers than one. This is a scheduler test, not a live Tor speed measurement.

Native Android service/lifecycle, Tor bootstrap, real onion crawling and device memory/battery effects remain untested here. Package/signature/alignment and offline recovery rebuilding are checked separately.

## Completed checks

| Area | Result | Evidence |
|---|---|---|
| URL policy, query parsing, robots rules and local SOCKS network boundary | 41 host checks passed | `host-tests.txt`, `tests/CoreTest.java` |
| Search/home/sources/activity/settings, sliders, themes, bookmarks, reader and hostile HTML handling | 45 headless Chromium checks passed using a mocked Android bridge | `ui-tests.txt`, `tests/ui-test.cjs` |
| Responsive interface | No horizontal overflow in four screens at 320, 360, 393, 600 and 800 px | Included in UI checks |
| FTS5 phrases, ranking, exclusions, snippets and insert/update/delete/bookmark triggers | 4 host SQLite integration checks passed | `sql-tests.txt`, `tests/sql_test.py` |
| APK signing | Valid v3 signature; release certificate recorded | `apk-verification.txt` |
| APK structure | Package `com.onionz.app`, min API 29, target API 35, versionCode 3 | `package.txt` |
| Native packaging | ARM64, ARMv7, x86_64 libraries; 16 KiB-compatible ELF segments for 64-bit ABIs | `native-alignment.txt` |
| ZIP alignment | SDK zipalign check passed | `alignment.txt` |
| Offline compilation | Bundled JDK/SDK and pinned dependencies produced signed APK | `build-log.txt` |

The network tests use a local fake SOCKS server and exercise the same `OnionClient` class packaged in the APK. They verify unresolved onion hostnames, rejected clear-web inputs/redirects, no cookie sending, response-size bounds, skipped non-text bodies, cancellation and no fallback when SOCKS is unavailable. They do not prove Tor anonymity or inspect real Tor traffic.

The SQL tests exercise the actual schema/query patterns with host SQLite. They do not verify Android SQLCipher native loading or encryption on a phone. UI tests run the shipped HTML/JS against simulated Android replies; native app locks, services, imports/exports and lifecycle require separate device checks.

## Still required on Android devices

- Fresh install and cold launch on Android 10 and a current Samsung Android device.
- Native SQLCipher startup; persistence after process death; index file encryption validation.
- Built-in Tor bootstrap and actual reachability of the three starter services.
- A short crawl with monitoring for unwanted DNS/normal-web website connections, then a longer run.
- Pause/resume, network loss/recovery, app backgrounding, process termination and storage-limit behaviour.
- Notification permission both allowed/denied; Android foreground-service time limits.
- PIN creation/unlock/failure cooldown and biometric/device-credential lock.
- Document picker import/export, scheduled jobs and app updates using the retained signing key.
- Independent security/privacy review before any claim of production-grade anonymity.

No physical device, emulator run, live Tor crawl, penetration test or independent audit is claimed.
