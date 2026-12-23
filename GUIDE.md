<div align="center">
  <h1>HardcorezBrowser — User Guide</h1>
  <p><strong>English</strong> · <a href="GUIDE.id.md">Bahasa Indonesia</a> · <a href="README.md">Back to README</a></p>
</div>

---

## 1. Getting Around the Browser

HardcorezBrowser places navigation and security controls in a two-tier dock (at the bottom by default for one-handed thumb reach, or moved to the top in Settings):

- **Address Bar Strip:**
  - **Shield Icon (Left):** Opens **Privacy Shield** with live blocked tracker & stripped parameter counts for the active tab.
  - **URL Field (Center):** Displays the current host and HTTPS lock/warning indicator. Tap to type a domain or search query and see live suggestions from your bookmarks and browsing history.
  - **Reload / Stop & Quick Menu (`⋮`, Right):** Refresh or stop page loading, or open the **Quick Menu**.
- **Navigation Strip:**
  - **Back / Forward:** Navigate page history (pressing Back on the first page of an open site returns cleanly to the Start Page).
  - **Mode Pill (`Balanced` / `Hardcore`):** Quickly switch privacy posture.
  - **Tab Counter (`N`):** Opens the **Tabs** sheet to switch tabs, inspect hibernated tabs, or open a new Balanced/Hardcore tab.
  - **Burn Button (Flame Icon):** Closes all open tabs and wipes cookies, caches, site data, and browsing history immediately.

---

## 2. Privacy Modes: Balanced vs Hardcore

Switch modes anytime from the **Start Page**, the **Navigation Strip** mode pill, or **Privacy Shield**:

| Feature | Balanced Mode | Hardcore Mode |
| --- | --- | --- |
| **Session Isolation** | Standard browsing context | Private ephemeral session |
| **Tracking Protection** | Mozilla ETP Standard + Total Cookie Protection | ETP Strict + Fingerprinting defense |
| **Ad & Tracker Blocking** | Built-in **uBlock Origin** | Built-in **uBlock Origin** |
| **URL Parameter Stripping** | Strips tracking queries (`utm_*`, `fbclid`, `gclid`, etc.) when enabled | Always active (setting-aware) |
| **Screenshot / Recents Block** | Disabled | Automatic `FLAG_SECURE` enabled |
| **Pop-up Blocking** | Configurable | Enforced on |
| **Local History Recording** | Saved only when enabled in Settings | Never recorded |

> **Tip:** Opening a new tab lets you choose **New Balanced** or **New Hardcore** explicitly, and each tab displays its own mode badge in the Tabs sheet.

---

## 3. Privacy Shield, DoH+ECH, Tor Mode & uBlock Origin

Tap the **Shield** icon next to the address bar to open **Privacy Shield**:

1. View live **Trackers Blocked** and **Params Stripped** metrics for the active tab.
2. Check **uBlock Origin** extension status (`Active`, `Installing`, or `Retry` if initialization was interrupted).
3. Control **Encrypted DNS (DoH + ECH)** & **1-Tap Tor Mode (Anonymous)**:
   - By default, daily browsing uses **DoH + ECH** (`Cloudflare 1.1.1.1`) to bypass ISP DNS blocks without slowing traffic.
   - Toggle **Tor Mode** on to route all browser traffic and DNS (`proxyDNS: true`) through the embedded Tor daemon. Traffic is strictly **fail-closed** (paused during bootstrap or errors) to prevent leaks; WebRTC and HTTP/3 QUIC are disabled while Tor is active, local history is paused, and direct Android `DownloadManager` handoffs are blocked.
   - Once connected, tap **New IP (New Circuit)** to rotate your Tor exit circuit (`NEWNYM`).
4. Toggle per-session/browser protections:
   - **HTTPS-Only:** Upgrades connections to HTTPS when supported.
   - **Block Pop-ups:** Prevents unwanted pop-up windows (shows an optional **Open** snackbar if you want to allow a blocked pop-up).
   - **Desktop Site:** Requests desktop layouts on the current tab.
   - **JavaScript:** Disable JavaScript on demand for the current session.

---

## 4. Quick Menu (`⋮`), Library, Find & Downloads

Tap **`⋮`** beside the address bar:

- **Quick Actions (when a page is open):**
  - **Bookmark / Saved:** Save or remove the current page from your local bookmarks.
  - **Copy:** Copies the active URL to your Android clipboard.
  - **Share:** Opens the Android Share sheet with the page title and URL.
  - **Find:** Opens **Find in Page** powered by GeckoView `SessionFinder` with `current/total` match navigation (`Up` / `Down`).
- **Desktop Site Toggle:** Switch the active tab between mobile and desktop view.
- **Bookmarks & History (`Library`):**
  - Switch between **Bookmarks** and **History** tabs and filter both live with the search bar.
  - Bookmark the current page right from the Library header, open items in the current tab or a new tab, or clear individual/all history entries.
- **Downloads:** View files downloaded during this session, clear the in-app list, or jump directly to **Open Android Downloads**.
- **Guide (`?`):** Opens the built-in **User Guide** sheet directly inside the app in Indonesian or English.
- **Settings:** Opens full app customization.

---

## 5. Flexible Settings & Live Language Switch

Open **Settings** from the Start Page gear button, Quick Menu, or Privacy Shield:

- **Language (`Indonesia` / `English`):** Changes all app menus, labels, Start Page, Privacy Shield, Settings, Library, Downloads, and the in-app Guide **immediately** without restarting the app or closing open tabs.
- **Theme (`System` / `Dark` / `Light`):** Updates the app interface and syncs `prefers-color-scheme` with loaded web pages.
- **Address Bar (`Bottom` / `Top`):** Place the chrome dock at the bottom for thumb reach or at the top for classic browser ergonomics.
- **Default Search Engine (`Brave Search`, `DuckDuckGo`, `Startpage`, `Google`):** Choose where non-URL queries in the address bar are searched. Defaults to **Brave Search** with **Automatic AI Answers (`&summary=1`)** toggle (no login or API key needed).
- **Encrypted DNS (`DoH + ECH`):** Pick `Cloudflare 1.1.1.1` (default), `Quad9 9.9.9.9`, `AdGuard DNS`, or `System DNS (Off)`. Automatically hands DNS over to Tor when Tor Mode is active.
- **Default Startup Mode (`Balanced` / `Hardcore`):** Pick which privacy mode opens when you launch HardcorezBrowser.
- **Toggles:**
  - **Start Page Bookmarks:** Show/hide Quick Access tiles on the Start Page.
  - **Strip URL Trackers:** Automatically remove tracking parameters before loading links.
  - **Save Balanced History:** Choose whether Balanced mode records local visits (Hardcore mode never saves history).
  - **Confirm Before Burn:** Show a confirmation dialog before the Burn button wipes everything (disable for one-tap instant panic wipe).
- **Reset to Defaults:** Restores all settings cleanly in one tap.

---

## 6. One-Tap Burn & Tab RAM Management

### One-Tap Burn
Tapping the **Flame** button (or **Burn All** in the Tabs sheet) atomically switches to a clean Start Page, closes all open tabs, rotates the Tor circuit (`NEWNYM`) if Tor is connected, and instructs GeckoView `StorageController` to purge cookies, caches, site data, and saved browsing history while leaving your bookmarks and preferences intact.

### Per-Tab Memory Policy (`TabMemoryPolicy`)
- Background tabs are automatically throttled (`setActive(false)` and `PRIORITY_DEFAULT`) so they do not waste battery or CPU.
- Up to **4 recently used tabs** stay live in RAM for instant switching.
- Older background tabs automatically **hibernate** (marked with a `Sleep` badge in the Tabs sheet) by capturing their `SessionState` in memory and closing the underlying engine session, then transparently **restore** when you tap them again.
- Under Android low-memory pressure (`onTrimMemory`), background tabs release memory aggressively to keep the active tab stable.
