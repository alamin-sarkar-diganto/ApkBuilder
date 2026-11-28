# TGDrive — v1.2.2 (versionCode 10)

A drive app that stores your files in **your own Telegram account**,
using Telegram's unlimited storage. Files go into five private channels
(Photos, Videos, Documents, Music, APKs) — all five sit inside ONE
**TGDrive chat folder** in Telegram; this app keeps the local index
(name, size, hash, version, trash state, channel) in a Room database
on the phone.

## What is new in v1.2.2

- **New app logo (Option 4)** — Telegram paper plane + Google Drive
  triangle merged into one glassy gradient logo, chosen because it
  matches the app's soft-green glassy UI. Launcher icon replaced in all
  densities (mipmap PNGs), round icon, and the adaptive icon
  (foreground scaled to the 66dp safe zone + matching gradient
  background). The text version of the logo ("TgDrive" wordmark) is
  saved with the project for the splash/about screens.

## What is new in v1.2.1

- **Premium UI** — storage ring on Home (category mix), category cards
  with cover thumbnails, spring entrance, shimmer loading, pull-to-refresh
  in Files. Soft-green house style kept, dark/light parity kept.
- **Stream upload** — photos/videos picked from the system Gallery
  (including Google Photos cloud photos) stream through a temp cache copy
  that is deleted right after upload. Nothing is saved permanently on the
  phone. Honest note: the bytes still pass through the phone (download +
  upload bandwidth), because Google Photos has no direct transfer to
  Telegram. Full Google Photos Library API (OAuth) is a v1.3 item — it
  needs Google app verification first.
- **"Saved in" channel** — every file card and the file details show
  which channel the file is saved in ("Saved in: TGDrive Videos"), with
  the channel title stored in Room (DB v2, migrated).
- **All channels private** — channels are created private (no username,
  no public link, ever) and share links use the private t.me/c/...
  format only. Settings says so in plain words.
- **Thumbnails for everything** — backed-up and not-backed-up photos,
  videos (frame), APKs (app icon when a real path exists) and PDFs
  (first page), cached under cacheDir/thumbs. Other documents get a
  clear type tile + extension badge.
- **Gallery browse** — Files is now a gallery: photo/video grid +
  filter chips (All / Backed Up / Not Backed Up / Photos / Videos /
  Apps / Documents), pull-to-refresh, full photo preview, tap-to-play
  for videos.
- **Telegram API section in Settings** — api_id / api_hash with a
  tappable "api_id ar api_hash kothay pabo? — my.telegram.org" link row.
- **Phone login with country code picker** — default +880 Bangladesh,
  50+ codes; type only the rest of the number (leading 0 is dropped).
- **TGDrive chat folder** — after the channels are created, the app
  creates (or reuses) ONE Telegram chat folder named **TGDrive** and
  puts all five channels inside it. Folders are account-level, so the
  folder shows in every Telegram app on the account. If folder creation
  fails (e.g. folder limit reached), the app says so and the manual
  steps are below.
- **Upload can no longer fail silently (v1.1.5 fix)** — see
  "If an upload does not arrive" below.

## If an upload does not arrive (read this first)

v1.1.5 had a silent-failure bug: auto-backup swallowed every error, so
a broken backup looked exactly like a working one — files never reached
the channels and nothing said why. v1.2 fixes the whole path:

1. **Upload screen blocks with the exact missing piece** — "API keys
   missing", "Telegram is not logged in", or "Storage channels are not
   ready" — and the Upload button stays disabled until it is fixed.
2. **Channels are validated before every upload** — a stored channel id
   is checked with GetChat; a deleted/stale id is re-created instead of
   sending into the void.
3. **A file is recorded in Files ONLY after Telegram confirms** the
   message landed in the exact channel (real message id + matching chat
   id are checked; a mismatch is treated as a failed upload and nothing
   is saved). A file shown in Files is therefore really in the channel.
4. **A stalled upload fails loudly** — if TDLib sends no upload
   progress for 5 minutes, the upload stops with "Upload stalled —
   check your connection" instead of showing "Uploading…" forever.
5. **The last upload result stays on the Upload screen** ("Uploaded to
   TGDrive Videos — 2.4 MB" or "Upload failed: <real error>"), not
   just a snackbar.
6. **Auto-backup reports its status** — Settings → Auto backup shows
   "Last backup: …" (files backed up, or the exact skip/fail reason).

If v1.2 still shows nothing in the channels, check in this order:
Settings → API keys set? → logged in (phone + OTP)? → Upload screen
says "Storage channels are ready"? → try one manual upload and read
the exact result line on the Upload screen. Paste that line (or the
full build/log) when reporting it.

## Chat folder — manual steps (only if the app could not create it)

Telegram → Settings → Chat Folders → Create new folder → name it
**TGDrive** → Add chats → tick the five channels (TGDrive Photos,
TGDrive Videos, TGDrive Documents, TGDrive Music, TGDrive APKs) →
Save. The folder then shows in every Telegram app on the account.

## First run

1. **Get your API keys** — open https://my.telegram.org in a browser,
   log in with your phone number, open **API development tools**, create
   an application, and copy the `api_id` and `api_hash`.
   - These are your **account keys**. Keep them private. **Never paste
     them into a chat, a screenshot, or a public repo.** TGDrive stores
     them only in this app's DataStore on your phone and sends them only
     to TDLib on this phone.
2. Open TGDrive, enter the two keys, then log in with your phone number
   → the OTP code Telegram sends you → your 2FA password if the account
   has one. The session is kept by TDLib, so this is one-time.
3. On first login the app creates the five private channels
   ("TGDrive Photos", "TGDrive Videos", …) automatically.

## Build (AndroidIDE, on the phone)

1. **Delete** any old `TgDrive` folder on the phone first (extraction
   alone does not delete old files).
2. Extract this zip into a **fresh folder** and open that folder in
   AndroidIDE.
3. Build and run. First build downloads Gradle + the TDLib AAR (~40 MB),
   so it needs internet and takes a while.

## What v1 does

- **Browse by category** — Home shows per-category counts and total size;
  Files has search (by name, with category filter).
- **Upload** — pick any file (SAF), smart category is suggested from the
  file type (screenshots are detected by name), you can override it.
- **Deduplication** — SHA-256 is computed before upload; a file that is
  already in the drive is linked to the existing copy instead of being
  uploaded again.
- **Files over 2 GB** — split into ~1.9 GB chunks, each uploaded as its
  own message, joined again on download (Telegram's per-file limit is 2 GB).
- **Pause / resume uploads** — paused uploads are kept in the Uploads list
  and can be resumed. Note the honest limit: TDLib's public API has no
  "cancel upload" call, so pausing stops the progress and defers the send;
  when the same file is sent again TDLib resumes from the parts it already
  uploaded. Pausing between chunks of a >2 GB file is a real pause.
- **Client-side encryption** — optional. AES-GCM with a master key held in
  the Android Keystore; files are encrypted on the phone before upload and
  decrypted after download. Switching it on asks for a passphrase — only
  its PBKDF2 hash + salt are stored, the passphrase itself never is, and
  it must be entered once per app session. **If you forget the passphrase,
  encrypted files cannot be opened again.**
- **Versioning** — uploading a file with the same name in the same category
  creates a new version instead of overwriting; versions are listed in the
  file details.
- **Trash (30 days)** — deleting moves a file to Trash; it can be restored,
  and anything older than 30 days is deleted permanently (Telegram message
  + local row) on app start.
- **Share links** — a Telegram message link (t.me/c/…) for the file, with
  copy + Android share sheet. Private-channel links only open for the
  account owner — that is stated in the app.
- **Auto backup** — optional toggle in Settings. A WorkManager job (every
  15 minutes, only when online) uploads new photos/videos from MediaStore.
- **Web access** — optional toggle in Settings. Starts a small HTTP server
  on the phone's Wi-Fi/LAN (port 8080) with a file browser + download page,
  protected by an access token shown in Settings. LAN-only, stops when the
  toggle is off or the app is closed.

## TDLib dependency (verified)

TDLib is **not** built from source here. The app uses the verified
prebuilt AAR **`io.github.tdlib-android:core:0.1.3`** (TDLib 1.8.x,
`libtdjni.so` for arm64-v8a / armeabi-v7a / x86 / x86_64), checked on
Maven Central on 2026-11-28:
https://central.sonatype.com/artifact/io.github.tdlib-android/core

Source: https://github.com/AkashPriyadarshii/tdlib-android (community
maintained, auto-updated, Boost licence). The app talks to TDLib only
through `data/telegram/TelegramClient.kt` (interface) and
`data/telegram/TdlibClient.kt` (implementation), so the Telegram layer can
be swapped without touching the repository, workers or UI. ProGuard keeps
`org.drinkless.tdlib.**` (JNI reflection).

## Verification status — read this before building

- **Build NOT verified here.** This environment has no Java/Android SDK,
  so the project was not compiled and not tested on a device. Do **not**
  treat it as bug-free.
- Unverified risks, in order:
  1. **TDLib AAR download** — Gradle must fetch `io.github.tdlib-android:core:0.1.3`
     (~40 MB) from Maven Central on first build. If the phone is offline or
     the download fails, the build fails at dependency resolution.
  2. **TDLib Java API signatures** — the code uses the TDLib 1.8.x
     `org.drinkless.tdlib` API (`SetTdlibParameters`, `CreateNewSupergroupChat`,
     `SendMessage`, `InputMessageDocument`, `DownloadFile`, `GetMessageLink`,
     `GetChat`, `CreateChatFolder`, `EditChatFolder`, `GetChatFolder`).
     The folder functions were verified against the real AAR's class files
     on 2026-11-28 (constructors + return types). If the bundled TDLib
     version differs, the first compile error will name the exact
     constructor — paste the full build log and it will be fixed.
  3. **Coil 2.7.0** — new in v1.2, verified to exist on Maven Central
     (io.coil-kt:coil-compose:2.7.0). If it fails to resolve in AndroidIDE,
     report the log.
  4. **minSdk 26** — TDLib core 0.1.3 declares minSdk 26 in its own
     manifest. Phones on Android 7 or older cannot install this build.
  5. **KSP** — Room uses KSP `2.1.0-1.0.29` (matches Kotlin 2.1.0). If KSP
     fails to resolve in AndroidIDE, switch Room to `kapt` and report the log.
  6. **Room migration 1 → 2** — v1.2 adds the `channelTitle` column via a
     real migration (no data loss). If the migration fails on an existing
     install, the fallback is destructive (data re-downloads from Telegram).
- Next step: fresh-folder build in AndroidIDE, then send the full log (or a
  screenshot of the first error) if it fails. After a successful build:
  log in, check that the five channels appear inside the TGDrive folder in
  Telegram, upload one photo manually, and confirm the message is in the
  TGDrive Photos channel before trusting auto-backup.

## Project notes

- Package `com.dev.alamin.tgdrive.app`, minSdk 26, targetSdk 34,
  compileSdk 36, AGP 8.13.0, Kotlin 2.1.0, Compose BOM 2025.10.01.
- Sources stay under `app/src/main/kotlin/` (the template's folder — the
  compiler reads it as-is).
- Every settings field has a matching DataStore key in `data/SettingsStore.kt`.
- No dead buttons: every control on screen is wired to a real feature.
