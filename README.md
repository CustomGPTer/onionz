<p align="center"><img src="screens/onionz-icon.svg" width="96" height="96" alt="Onionz icon"></p>

<h1 align="center">Onionz</h1>

<p align="center"><b>Private onion search on your phone.</b><br>A free Android app, in beta. No adverts, no tracking.</p>

<p align="center"><a href="https://torusapps.com/onionz/"><b>Download Onionz APK</b></a> &nbsp;·&nbsp; <a href="https://torusapps.com/apps/">All Torus apps</a> &nbsp;·&nbsp; <a href="https://torusapps.com/onionz/privacy/">Privacy policy</a></p>

<p align="center"><img src="screens/onionz-1.webp" width="220" alt="Onionz screen 1"> <img src="screens/onionz-2.webp" width="220" alt="Onionz screen 2"> <img src="screens/onionz-3.webp" width="220" alt="Onionz screen 3"></p>

## Open source

Onionz is free and open source under the [GNU GPL version 3](LICENSE), with the additional terms in [NOTICE](NOTICE). Anyone can read the code, check what it does and build it themselves.

- **Source code:** the [`Onionz/`](Onionz/) folder.
- **How it is secured:** [SECURITY.md](SECURITY.md) explains what it protects against and how.
- **Every release is checked:** the [Verify release](../../actions/workflows/verify.yml) workflow builds Onionz from this code and confirms the published APK matches it file for file (apart from its signature).
- **Forks are welcome,** but they must keep the credit "Based on Onionz by Jonathan Jackson – torusapps.com" in their About screen, use their own name and icon, and stay under GPL-3.0.
- **Questions and ideas:** [Torus Apps community](https://github.com/CustomGPTer/torus-community/discussions).

### Build it yourself

Python 3, JDK 21 and the Android SDK (build tools 37.0.0, platform 37.2), on Linux or WSL. Make a `toolchain` folder in `Onionz` holding `jdk`, `sdk/build-tools/37.0.0` and `sdk/platforms/android-37.2` (links are fine), then:

```
cd Onionz
python3 build.py
python3 tests/run.py
python3 ../.github/verify_apk.py Onionz.apk Onionz_0_2_3_beta1-unsigned.apk
```

Without the private signing key in `signing/`, the build stops with an unsigned APK. The last line compares your build with an APK downloaded from torusapps.com or the Releases page.

## About Onionz

Onionz finds and searches onion sites over Tor, on the phone itself, so no search company sees what you look for. In beta.

### Finding

- **Tor built in:** Onionz runs its own Tor connection. Orbot is not needed.
- **Onion sites only:** Normal websites and redirects to them are blocked.
- **Polite crawling:** Obeys robots.txt and waits between requests to each site.
- **Several at once:** Up to six different sites at a time, four by default.

### Searching

- **Proper search:** Ranked results, phrases in quotes, words to leave out, and one site at a time.
- **Saved text reader:** Read a page as text, with no images or scripts.
- **Bookmarks:** Keep the pages you want to come back to.

### Control

- **Limits:** Pages per crawl from 10 to unlimited, and a storage cap from 200 MB to 10 GB.
- **Pause any time:** The queue is kept, so you pick up where you left off.
- **Background or not:** Off by default. Optional refresh while charging on Wi-Fi.
- **Eight languages:** English, French, Spanish, German, Portuguese (Brazil), Russian, Hindi and Simplified Chinese. It follows your phone, or pick one in Settings > Language.

### Privacy

- **Encrypted index:** Pages, sources, queue and bookmarks are all encrypted.
- **App lock:** Optional PIN or fingerprint.
- **No screenshots:** Screenshots and recent-app previews are blocked.

> **Please read before you download:** Some uses of Onionz can break the law. [What the law says](https://torusapps.com/law/#onionz).

## Download the Onionz APK

- **Official download:** [torusapps.com/onionz](https://torusapps.com/onionz/), where you confirm you have read the note above before the APK downloads.
- **Needs:** Android 10 or later. **Works on:** phones, tablets, foldables.
- **Updates:** the free [Torus Apps](https://torusapps.com/torusapps/) app installs every Torus app and keeps them up to date.

## Privacy

| Adverts | Trackers | Internet access |
| :---: | :---: | :---: |
| None | None | Yes |

Full details: [privacy policy](https://torusapps.com/onionz/privacy/) and [terms of use](https://torusapps.com/onionz/terms/).

---

Onionz is developed by Jonathan Jackson and is one of the free Android apps at [Torus Apps](https://torusapps.com/), all with no adverts and no tracking. Questions: [hello@torusapps.com](mailto:hello@torusapps.com).

If it's useful to you, you can [buy me a coffee](https://torusapps.com/coffee?from=github). Even one helps, and nothing is ever locked.
