# Changelog

All notable changes to HardcorezBrowser are documented in this file.
Versioning follows [Semantic Versioning](https://semver.org/).

## [v0.7.0] - 2026-12-23

### Added
- **Brave Search Default & Automatic AI Answers:** Set `Brave Search` as the default search engine with `&summary=1` automatic top-of-page AI summaries (no login or API key required), an `Auto AI` badge, and a bilingual Settings toggle (including one-time migration for installs still on legacy default `DuckDuckGo`).
- **Encrypted DNS (DoH + ECH):** Enabled strict `TRR_MODE_ONLY` DNS-over-HTTPS by default with IP-literal bootstrap-free endpoints (`Cloudflare 1.1.1.1`, `Quad9 9.9.9.9`, `AdGuard DNS 94.140.14.14`, or `System DNS (Off)`) and Encrypted Client Hello (`network.dns.echconfig.enabled`, `network.dns.http3_echconfig.enabled`). Automatically switches to `TRR_MODE_DISABLED` while Tor is active to prevent DNS leaks outside Tor.
- **1-Tap Embedded Tor Mode:** Integrated `info.guardianproject:tor-android:0.4.9.18.1` (`libtor.so`) routed through a built-in fail-closed GeckoView WebExtension (`tor-proxy@hardcorez.browser`) with private browsing enabled, `proxyDNS: true`, blocking kill-switch during bootstrap/errors, live bootstrap progress banner, **New IP (New Circuit)** (`NEWNYM`) action, and automatic circuit rotation on Burn.
- **Unit Tests:** Added `TorBootstrapParserTest` and expanded `UrlSanitizerTest` & `AppStringsTest`.

### Security & Bug Fixes (Deep Audit)
- **WebRTC & HTTP/3 QUIC Leak Mitigation:** Applied runtime hardening prefs via `GeckoPreferenceController` (`media.peerconnection.ice.default_address_only`, `proxy_only_if_behind_proxy`, `no_host`, `socks_remote_dns`) and disabled WebRTC (`media.peerconnection.enabled=false`) and HTTP/3 QUIC (`network.http.http3.enable=false`) while Tor is active/starting.
- **Tor Anti-Leak Guards:** Blocked Android `DownloadManager` handoffs while Tor Mode is engaged (preventing clearnet IP/DNS leaks) and paused local history recording even in Balanced mode while Tor is active.
- **Atomic Burn Fix:** Fixed potential `NoSuchElementException` crash in `burnAll()` by creating and inserting the clean Start Page tab before closing old sessions and wiping storage.
- **Lifecycle & Race Fixes:** Added `sessionToken` generation guards in `TorManager` so late callbacks after `stop()` cannot overwrite `OFF`; ensured `MainActivity.onDestroy()` always calls `releaseSessions()`, clears all 6 `GeckoSession` delegates, cancels pending reload callbacks, and invokes `TorProxyBridge.resetAndDetach()`; added `uiMode|fontScale|density` to `configChanges`.
- **Android 12+ Zero-Backup Rules:** Added `data_extraction_rules.xml` and `backup_rules.xml` excluding all app storage from cloud backups and device transfers.
- **Other Fixes:** Honored `settings.stripTrackingParams` in `onLoadRequest()`, guarded `history[0]` title updates in `onTitleChange()` against private/Tor modes, woke hibernated tabs before `loadUri()` in `loadUrlInTab()`, localized the Library bookmark toast, and switched `findMatchCurrent`/`findMatchTotal` to `mutableIntStateOf`.

## [v0.6.0] - 2026-12-01

### Added
- Live Indonesian/English i18n switching without restart.
- In-app User Guide sheet (`?`) and bilingual `GUIDE.md` / `GUIDE.id.md`.

## [v0.5.0] - 2026-11-30

### Added
- Obsidian & Crimson Press UI polish, flexible local settings, core browser features (Bookmarks, History, Find in Page, Downloads), per-tab RAM hibernation (`TabMemoryPolicy`), bilingual README, and All Rights Reserved license.

## [v0.1.2] - 2026-11-29

### Added
- Initial Android HardcorezBrowser with Mozilla GeckoView, 2 privacy modes (`Balanced` / `Hardcore`), built-in uBlock Origin, and unified Orbit Void app icon.
