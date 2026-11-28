# TGDrive — Design Rules

## Anchor
Material 3 (Material You structure) with the house soft-green accent.
Apple-Music / Arc-style polish on chrome only (top bar, bottom nav) —
translucent surfaces, spring press feedback. No purple-neon, no gradients,
no AI-generated look.

## Tokens (single source of truth)
- `app/src/main/kotlin/com/dev/alamin/tgdrive/app/ui/theme/Color.kt` —
  light + dark colour schemes, soft-green seed `#1E7A4C` (light primary)
  / `#8FD8AE` (dark primary). All M3 roles populated.
- `Type.kt` — Material 3 type scale, `FontFamily.Default` (Roboto).
- `Shape.kt` — `extraSmall` 4, `small` 8, `medium` 12, `large` 16,
  `largeIncreased` 20, `extraLarge` 28, `extraLargeIncreased` 32.
  Large cards use `extraLarge` (28dp, house rule). Buttons and small icon
  cards are true pills (`full`).
- `Spacing.kt` — 8dp system (`xs` 4, `sm` 8, `md` 16, `lg` 24, `xl` 32,
  `xxl` 48) via `MaterialTheme.spacing`.
- `Theme.kt` — `TgDriveTheme`, honours the system dark theme, dark/light
  parity through the real light and dark colour schemes.

## Bans (active)
- No magic dp or `Color(0xFF…)` inside a composable — every dp from
  `MaterialTheme.spacing` / `MaterialTheme.shapes`, every colour from
  `MaterialTheme.colorScheme`.
- No purple→pink or indigo→purple gradients; no `.blur()` on cards.
- No dead buttons: every button on screen does the thing it says.
- No filler copy, no lorem ipsum, no "Lightning fast / Powered by AI".
- Touch targets ≥ 48dp (`minimumInteractiveComponentSize` where needed).
- Edge-to-edge always on; TalkBack labels on every icon-only button.

## Verification
- Token Audit + UI Audit from the android skill before claiming done.
- `./gradlew detekt lint` cannot run in this environment (no Java/Android
  SDK) — run the checklist items that can be checked from code, and name
  the ones that could not be run instead of claiming they passed.
- Build is NOT verified here. First build must be a fresh-folder build in
  AndroidIDE; paste the full log if it fails.

## v1.2 additions
- Premium UI: storage ring, cover thumbnails, shimmer, spring entrance,
  pull-to-refresh — all inside existing tokens (no new colours/dps).
- Thumbnails via Coil 2.7.0 (verified on Maven Central); cached thumbs
  under cacheDir/thumbs; TDLib minithumbnail bytes preferred (no download).
- Upload honesty rules: pre-flight block with the exact missing piece,
  channel validated with GetChat before every upload, Room row only after
  Telegram confirms message id + matching chat id, 5-minute stall
  watchdog, last result kept on screen, auto-backup status in Settings.
- Chat folder: the app creates ONE "TGDrive" folder (CreateChatFolder,
  verified against the real AAR) and puts all five channels in it.
- No custom Shapes anywhere (M3 constructor + copy() are internal);
  pills use RoundedCornerShape(50) only.
