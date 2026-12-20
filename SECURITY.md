# Onionz security

This page explains how Onionz keeps your onion index private, in plain terms, with pointers to the code so anyone can check it.

## What Onionz does

Onionz crawls onion sites over Tor and builds a private search index on your phone. It shows saved page text only; live pages open only in the official Tor Browser.

## What Onionz protects against

- **Your searches being seen.** Search runs entirely on the phone. No query leaves it.
- **Crawling outside Tor.** Pages are fetched through Tor's local SOCKS proxy with direct DNS switched off and no direct-connection fallback. Only HTTP and HTTPS on v3 onion addresses (ports 80 and 443) are accepted (`Core.java`, `OnionClient.java`).
- **Standing out to sites.** The crawler sends the same browser headers as Tor Browser for Android, and still obeys robots.txt (`OnionClient.java`).
- **Someone copying the app's files.** The index is an SQLCipher database whose key is protected by Android Keystore (`Store.java`).
- **Someone picking up your phone.** An optional PIN or fingerprint lock, search history off by default, screenshots and recent-app previews blocked, and Android backup switched off.

Tor comes from the Guardian Project's tor-android release, rebuilt from its exact release sources during the build (`build.py`). Onionz is a beta and has not had an independent security audit. Tor does not protect an unlocked or compromised phone.

## Permissions

Internet (for Tor only), a foreground service and notifications for crawling, starting after a restart for scheduled refresh, and fingerprint (optional). No adverts, trackers or analytics.

## Check the APK matches this code

Every release is checked automatically: the **Verify release** workflow builds Onionz from this source and compares every file inside the published APK with its own build. The only files allowed to differ are the signature files, which only the original signing key can make, and Android's start-up speed hints in `assets/dexopt/`, which the build tools write slightly differently on each machine. You can run the same check yourself with `.github/verify_apk.py`.

## Reporting a problem

If you find a security problem, please email **hello@torusapps.com** with "Onionz security" in the subject, rather than opening a public issue. Reports are read by the developer, and confirmed issues are fixed and credited (with your permission) on torusapps.com.
