# Onionz 0.2.1-beta1 (Rev 3) — fixes and TorusApps update

## Fixes
- **Scheduled refresh works within Android's limits.** Android gives a background job about ten minutes, and Tor can take up to three of them to connect. A scheduled refresh now runs as a series of short jobs. Each one carries on from the saved crawl queue, and a follow-up job is booked 15 minutes later (while charging on an unmetered network) until the refresh is finished. Jobs are persisted, so the schedule survives a phone restart (new permission: RECEIVE_BOOT_COMPLETED). A quiet "Scheduled refresh finished" notification appears at the end. When the app is closed, Tor disconnects after each run. Code: `RefreshJob.java`.
- **The crawler no longer names itself.** It used to send "OnionzBot/0.1" (which named the app and had the wrong version). It now sends the same browser identity, Accept and Accept-Language headers as Tor Browser for Android (153 ESR), so sites cannot single Onionz users out. robots.txt is still obeyed, including any rules written for OnionzBot. Code: `OnionClient.java`.
- **Unlock screen.** After 5 wrong PINs, the "Please wait" box can no longer be closed with Back, which used to leave a blank screen. Switching the lock to device authentication now deletes the old PIN hash.
- **Notification icon.** The crawl notification used the full app icon, which Android draws as a solid white square. It now uses a white onion outline drawn at run time. Code: `NotifyIcon.java`.

## TorusApps update
- 2.5-second animated opening screen. It shows once per app start, is skipped when the screen rotates, and shortens with reduced-motion settings.
- Android 12+ splash colours (`res/values-v31/styles.xml`).
- **About Onionz** at the bottom of Settings: website, updates, more apps, privacy policy, email, version, and © 2026 Jonathan Jackson.
- **More apps** card on the Search screen.
- All addresses are plain text. Onionz still never opens the normal web.

## Checked
- The package and signing certificate are unchanged (SHA-256 002ff229…d745).
- Host tests: run.py, sql_test, queue_claim_test and startup_regression all pass.
- UI test: 45 checks pass.
- Not yet run on a phone.
