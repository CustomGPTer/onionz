# Onionz 0.2.3-beta1

## What's new in 0.2.3-beta1

Onionz now speaks German, Spanish, French, Portuguese (Brazil), Russian, Hindi and Simplified Chinese as well as English. It follows the phone's language, or the choice in Settings > Language. No other change.

## What's new in 0.2.2-beta1

Onionz is now open source under GPL-3.0. About shows the source address (as text only) and a credit line. No other change.


A private, on-device onion discovery and search app for Android 10 and later.

## What's new in 0.2.1-beta1

Scheduled refresh now carries on in short runs until it finishes and survives restarts; the crawler looks like Tor Browser to sites; unlock-screen and notification-icon fixes; TorusApps opening screen, About section and More apps card. Details: docs/FIXES_0_2_1.md.

## Faster crawling in 0.2.0-beta1

- **Four URLs in parallel by default**, adjustable from **1 to 6** under **Settings → Crawling behaviour → Parallel URLs**. Changes apply during a crawl; already started requests finish if the setting is lowered.
- Different onion services are chosen first. Each onion service, including its subdomains, still has at most one actual HTTP request at a time and keeps its robots.txt/minimum two-second delay. A queue containing just one service can therefore still show one active URL.
- Activity now shows active page workers and actual HTTP fetching counts.
- Shared robots lookups/failures and reusable Tor-proxied HTTP connections avoid duplicate work. Page parsing/indexing is serialized to limit memory use while networking runs in parallel.
- Pause cancels all HTTP requests and preserves unfinished claims. Page budgets reserve space for in-flight tasks, so parallel dispatch cannot overshoot the configured budget. Lowering a budget below already dispatched work cannot undo requests already started.
- Tor-only routing, local DNS blocking, onion-only redirects, encrypted storage and all existing limits are retained. There is no database schema/key change.

Real speed depends on Tor, site response times, crawl delays and how many different onion services are available. Higher parallelism uses more memory, battery and data; it does not promise a proportional speed increase.

On a phone **without Onionz**, install normally. If Onionz is **already installed**, install the new APK as an update to retain its index. The original package and signing key are retained; no uninstall or data reset is required.

## Startup fix retained from 0.1.1-beta1

Install this APK over the previous Onionz version. **Do not uninstall or clear app data.** The package and signing key are unchanged; the current versionCode is 6.

The first build used `execSQL` for `journal_mode` and `secure_delete` PRAGMAs that return a row. Android SQLCipher rejects returned rows through that API. Both settings now use the appropriate scalar-query APIs and verify the resulting values. Encryption, existing database keys and data are retained; there is no delete/reset/plaintext fallback. A setup failure closes the database handle, and the startup screen now identifies the stage and exception details.

A new native-host SQLite regression reproduces the old API-contract failure and checks the repaired setup, repeated opening, FTS, retained pages/bookmarks and database integrity. This is not a physical Android device test.

## Install and start

1. Open `Onionz_0_2_3_beta1.apk` on your Android phone and follow Android's installation prompts.
2. Open Onionz and go to **Sources**. Three publisher-listed onion starting sources are included.
3. Add more v3 onion addresses, one per line, if wanted. Each source can be enabled or removed.
4. Tap **Start crawling**. Tor first connects, which can take several minutes. Keep the app open unless you enable background mode.
5. The **Activity** screen shows progress, failures and the saved queue. Pause whenever needed.
6. Search the saved index from **Search**. Searches make no network requests.
7. Tap a result to read saved text. **Open in Tor Browser** requires the separately installed official Tor Browser.

The index is initially empty. Starting addresses are discovery seeds, not pre-crawled search results.

## Your selected settings

- Name: Onionz. Graphite/violet interface with dark, light and system themes.
- Android minimum: 10/API 29. ARM64, ARMv7 and x86_64 native libraries included.
- Phone-only crawling and encrypted local search. No hosted backend, accounts, ads or analytics.
- Embedded Tor; Orbot is not required.
- Text reader inside Onionz, with explicit live-page opening in official Tor Browser only.
- Three starting sources: Tor Project onion directory, Ahmia onion list and SecureDrop directory.
- Automatically follows discovered onion sites. Normal-web website requests and redirects are blocked.
- **Default 1,000 processed URLs per run. Slider: 10 to Unlimited.** The logarithmic slider offers budgets up to 100,000 before the Unlimited endpoint.
- **Default 3 GB encrypted-index cap. Slider: 200 MB to 10 GB.** Decimal MB/GB units. The cap includes the database and journal with a safety margin; installed app and Tor working files are separate.
- Pause/resume with a persistent queue. Resuming starts a fresh per-run page budget.
- Background mode off by default. Optional foreground notification and scheduled daily/weekly refresh while charging on an unmetered network. Android controls actual job timing.
- Optional PIN or device biometric/credential lock. No search history by default; optional history stays local.
- Local FTS5 relevance ranking, title weighting, snippets, phrase/exclusion/site queries, newest/title sorting, deduplicated content and bookmarks.
- Per-site removal, database integrity check, source JSON import/export and in-app help.

## Search examples

- `privacy tools` requires both terms.
- `"open source"` searches for that phrase.
- `privacy -spam` excludes pages containing spam.
- `site:FULL_56_CHARACTER_ADDRESS.onion privacy` restricts results to that full hostname.

## Privacy and data

No app can guarantee complete anonymity. This beta has not had an independent security audit.

Website fetching uses an explicitly configured loopback Tor SOCKS proxy, with direct DNS disabled and no direct connection fallback. Only HTTP/HTTPS v3-shaped onion hosts on ports 80/443 are accepted. Tor itself contacts its relay/directory infrastructure. A provider may detect Tor use. OnionzBot identifies itself as a crawler, so remote sites can recognise the application type. A compromised device or traffic-analysis adversary is outside the protections this app can guarantee.

The index, sources, queue, bookmarks and optional query history use SQLCipher encryption. A random database key is wrapped with an Android Keystore AES-GCM key. Backups and device-transfer extraction are disabled by configuration. Screenshots and recent-app previews are blocked. An optional app lock gates the interface; it does not turn the crawler into an independently audited anonymity system.

**Uninstalling or clearing app data deletes the index.** The recovery bundle restores the software/build/signing identity, not a phone's Keystore key or indexed pages. Losing an app PIN requires clearing app data. Source export JSON is deliberately unencrypted and contains onion addresses and labels.

## Crawl safeguards

- robots.txt, longest-match allow/disallow rules, bot-specific groups, crawl delays, meta robots and X-Robots-Tag directives.
- A minimum two-second interval between requests to a host; higher declared delays up to 120 seconds.
- Every redirect destination is validated and checked against that host's robots rules before page fetching.
- No website JavaScript, images, videos, document files, downloads, cookies or form submissions.
- Maximum 1 MiB fetched text per page; 256 KiB robots file; 250,000 saved body characters; 500 title characters.
- At most 5,000 discovered links per document, depth 20 and 50,000 pending URLs. These bound crawl traps even when the page-budget slider is Unlimited.
- Failed requests remain inspectable and can be requeued manually. Database insertion is transactional.
- Crawling pauses for the index cap or when less than 100 MiB device space remains. Lowering a cap keeps existing pages and pauses further growth.

## Validation status

See `docs/TEST_REPORT.md`. Automated host network/policy tests, mocked Android-bridge interface tests, host SQL integration checks and APK signature/package/native-alignment checks passed. There was no attached Android phone or emulator. Live Tor bootstrap/crawling, Android Keystore/SQLCipher startup, biometric prompts, foreground-service behaviour and scheduled jobs have **not** been exercised on a device. Treat this build as a beta for device evaluation.

## Offline rebuild

On **Linux x86_64**, with Python 3 available:

```sh
python3 build.py
python3 tests/run.py
python3 tests/sql_test.py
python3 tests/startup_regression.py
python3 tests/queue_claim_test.py
```

The bundle includes JDK 21, Android SDK Build Tools 37.0.0, Android 37.2 `android.jar`, the Eclipse compiler, all pinned APK dependencies, source and signing material. No Gradle/Android Studio/network download is needed to rebuild the APK. On Windows use a Linux environment such as WSL; the bundled tools are Linux binaries. `build.py` restores executable flags commonly lost during ZIP extraction.

Output: `Onionz_0_2_3_beta1.apk` (or `Onionz_0_2_3_beta1-unsigned.apk` when the private signing key is not present). Compile SDK 37; target SDK 35; minimum SDK 29. Target 35 is a deliberate baseline for this sideloaded beta; no Play Store acceptance is claimed.

Browser UI tests are in `tests/ui-test.cjs`. They require a separately available Node.js, Playwright and Chromium. They use a mocked Android bridge and do not test Android's native WebView or Tor. Set `ONIONZ_CHROMIUM` to an available browser binary when necessary. They write temporary screenshots under `build/ui-tests`, not into the deliverables.

## Signing and future updates

**Keep the PRIVATE recovery ZIP private.** `signing/Onionz_Release.p12` and `signing/password.txt` permit signing future updates. The alias is `onionz-release`; a public certificate is also included. Onionz has its own signing identity and package (`com.onionz.app`), separate from QVR.

To update without losing data, retain the package and signing key and increase `versionCode`. Never replace the key just to fix a build. Preserve the Android Keystore/database format, or write and test a migration. `build.py` currently sets versionCode 6 and versionName 0.2.3-beta1; change both the manifest and build link arguments for a new release.

See `docs/HANDOVER.md` for implementation notes and remaining device checks. Third-party components retain their own licenses and notices in `docs` and the bundled dependency artifacts.
