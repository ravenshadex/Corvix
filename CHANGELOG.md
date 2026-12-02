# Corvix Changelog

## v1.0.10 (Build 11)
### Nokia XpressMusic S60v5 Skin & Sony Ericsson Walkman Scale Polish
- **Nokia XpressMusic Skin (`NokiaXpressMusicSkinScreen`):** Added an authentic 2008 S60v5 full-bleed player with matte charcoal `#121212` canvas, brushed metallic headers/softkeys, crimson `#D91E2A -> #8E1118` glass category highlights (`All songs`, `Playlists`, `Artists`, `Albums`, `Genres`, `Podcasts`), `Now Playing:` ticker bar, crimson seek bar, metallic controls, Repeat/Shuffle toggles, and Up Next queue strip across all 7 skin modes.
- **Sony Ericsson Walkman Polish:** Removed Memory Stick / status icons from the Now Playing header for a clean `03 / N` counter and scaled up the Walkman header, menu rows, artwork bezel, 5-band LED EQ, seekbar, transport buttons, and softkey bar.

## v1.0.9 (Build 10)
### Sony Ericsson W800i Walkman, Apple Music & VLC Skin Redesigns
- **Sony Ericsson Walkman (W800i) Hardware Skin (`SonyEricssonWalkmanSkinScreen`):** Added an authentic 2005 full-bleed Walkman interface (hiding the system status bar) with brushed-metal top headers, Walkman `"W."` dividers, 6-item numbered Home Menu with custom skeuomorphic icons (`1. Now Playing` through `6. Settings`), Memory Stick metadata strip, Now Playing screen with riveted silver bezel artwork, live 5-band orange LED equalizer, interactive segmented seek bar, and tactile 3-button softkey bars.
- **VLC Skin Reference Redesign:** Clean white canvas (`#FFFFFF`), VLC traffic cone `"VLC / Audio"` top bar with Search/History/Filter/Overflow actions, balanced **Artists · Albums · Tracks · Genres · Playlists** underline tabs, `#F1F3F4` search pill, `#E8EAED` `"Sort: Date Added"` chip, `#E0E0E0` track cards with `⋮` menu & active orange equalizer, sticky `#F8F9FA` full-width mini-player with top `3.dp` orange progress bar, and **Audio · Browse · Playlists · More** bottom bar.
- **Apple Music OLED Skin Reference Redesign:** Pure `#000000` canvas with `#1C1C1E` cards/dividers and `#FA2D48` crimson-pink accents, bold `"Library"` header, `10.dp` search box, **Shuffle**/**Sort** buttons, **Songs · Artists · Albums · Playlists** filter pills, `"Recently Played ›"` coverflow (`12.dp` corners & 5-dot indicator), borderless rows with `#FA2D48` equalizer replacing active index + `•••` menu, frosted `14.dp` mini-player, and **Listen Now · Browse · Library · Search** bottom bar.

## v1.0.8 (Build 9)
### Apple Music, VLC & Sony Ericsson Skins + Unified Skin Switcher
- **Three New Player Skins (`AppSkin`):** Added `APPLE_MUSIC` (crimson accents, frosted iOS cards & hairline track rows), `VLC_PLAYER` (cone-orange Material surface & orange controls), and `SONY_ERICSSON` (brushed gunmetal Walkman metallic hardware shell & orange LED highlights).
- **Full-App Skin Adaptation:** Updated `CorvixTheme`, `GlassComponents` (`GlassSurface`, `GlassPill`, `GlassToggleSwitch`, `CorvixAmbientOrbs`), `FloatingGlassBottomDock` (half-screen Mini-Player + Shuffle pill + 4-tab dock), `LibraryScreen`, `NowPlayingScreen`, `SeekAndEqSliders`, `WidgetPreviewScreen`, and `WelcomeScreen` (onboarding thumbnails) to reflect all 6 skins.
- **Skin Switcher in Every Skin Settings:** Promoted the **Player Skin** selector (`Liquid Shell`, `Apple Music`, `VLC`, `Sony Ericsson`, `Classic iPod`, `Winamp Classic`) to the top of `SettingsScreen`, gated `Liquid Glass Engine` shader controls to `Liquid Shell`, and added a `SKINS` shortcut in the Winamp sub-screen bar.

## v1.0.7 (Build 8)
### Theme Reactivity, Playback Order, Audio Stability & Compact Mini-Player
- **Theme-Reactive `Shuffle All` & Song Rows:** Updated `GlassPill(active = true)` and `smokedCrystalBrush` (`LiquidGlass.kt`, `GlassComponents.kt`, `LibraryAndIpodScreens.kt`) so `Shuffle All`, active controls, and song row surfaces visibly adapt across all 9 `GlassThemePreset` styles in Dark, AMOLED, and Light tones.
- **Sequential `Up Next` Order on Normal Play:** Synced `tracks` with `librarySortOrder` (`Date Added`, `Title A–Z`, etc.) on scan and sort changes, persisted `library_sort_order`, and cleared leftover shuffle when starting a track normally from Library or Carousel.
- **Background & DSP Audio Stability:** Defaulted `ReverbSpace.OFF`, attached `PresetReverb` via auxiliary session `0` (`setAuxEffectInfo`) instead of directly on the media session, tightened `AudioRecordingCallback` to actual mic/call captures, added a short `PARTIAL_WAKE_LOCK` across `STATE_ENDED` track transitions, and guarded player volume on `loadTrack`.
- **Half-Screen Mini-Player + Shuffle Button:** Resized the floating Mini-Player to `54%` width (`54.dp` height) and added a matching Liquid Glass **Shuffle** button right beside it.

## v1.0.6 (Build 7)
### UI Polish & Cleanups
- **Creator Signature Card Polish:** Removed the `"PERSONAL SIGNATURE"`, `"· SIGNATURE"`, and `"Serial ..."` labels from `CreatorSignature.kt` for a cleaner Liquid Glass showcase and onboarding footer.
- **Profile Screen Cleanup:** Removed the unused `Export Card` button from the `Your Recap` header in `ProfileScreen.kt`.

## v1.0.5 (Build 6)
### Personal Signature Emblem & Cryptographic Release-Key Seal
- **Personal Creator Signature Emblem:** Added the bespoke crimson-and-obsidian `ravenshadex` emblem (`ravenshadex_signature.png`) to the Liquid Glass Settings signature card and Welcome/Onboarding footer with tap-to-replay animation.
- **Cryptographic Release-Key Seal (`CreatorSealCrypto`):** Bound the signature seal to the private release keystore (`corvix-release.jks`) SHA-256 certificate fingerprint (`EAAE1247...28B0`), verifying the live APK signing certificate at runtime (`Key Verified` / `Dev Build` / `Unverified Key`) and rendering a deterministic 32-bar SHA-256 key waveform.

## v1.0.4 (Build 5)
### Real Liquid Glass UI, Now Playing Redesign & Release Signing
- **Real Liquid Glass Material System:** Updated `LiquidGlass.kt` with rounded-rectangle SDF edge-refraction AGSL shaders (eliminating inner rectangle artifacts), outer-only `ClipOp.Difference` drop shadows, stronger `0..100` glass blur & prism dispersion, and frosted `94%` smoked-crystal backing on the Mini-Player, Dock, and Lyrics Manager.
- **Redesigned Now Playing & Pull-Up Queue:** Edge-to-edge status bar & flush bottom `UP NEXT` sheet with live vertical drag-to-expand, drag-to-reorder (`=`) tracks, shuffle-synced queue order, iOS-style heart favorite icon, 4-pill utility bar (`EQ`, `Speed`, `Sleep Timer`, `Lyrics`), and spacious in-place Lyrics view.
- **2-Page Liquid Glass Onboarding & Clean Fresh Install:** Replaced the onboarding flow with a 2-page Real Liquid Glass welcome & permissions experience and removed all wireframe/sample track defaults and initial playback state.
- **Live IEM / USB DAC Detection & Skin Polish:** Added `AudioDeviceCallback` hardware output detection (showing connected USB DAC / Wired IEM / Bluetooth device names), collapsible `Liquid Glass Engine` settings, interactive Profile category drill-down, Classic iPod skin chooser submenu, Winamp Classic clutterbar cleanup, and tablet/landscape layout polish.
- **Signed Release Universal APK:** Configured v1 + v2 + v3 release signing in `app/build.gradle.kts`.

## v1.0.3 (Build 4)
### Hotfix
- **Restored Media Notification Bar & Seek Bar Slider:** Replaced Kotlin interface delegation (`Player.Listener by listener`) in `CorvixPlaybackService` with an explicit `CommandAugmentingPlayerListener` forwarding all 37 `Player.Listener` callbacks (including `onTimelineChanged`, `onPlaybackStateChanged`, `onIsPlayingChanged`, `onMediaItemTransition`, `onPositionDiscontinuity`, and `onAvailableCommandsChanged`). Kotlin delegation over Java default interface methods previously dropped playback/timeline updates to `MediaSession` & `MediaController`, which hid the notification bar and blocked seeking while still advertising Next/Previous skip commands.
- **Refined Recorder Pause Filter:** Excluded silenced clients, `REMOTE_SUBMIX`, and system `HOTWORD` sources in `AudioRecordingCallback` so background assistant listeners do not interrupt playback while active recorder apps still pause playback immediately.

## v1.0.2 (Build 3)
### Bug Fixes & Stability
- **Pause automatically when turning on Recorder / Mic apps:** Added `AudioManager.AudioRecordingCallback` monitoring inside `CorvixPlaybackService` alongside Media3 audio focus handling so playback pauses immediately when a voice recorder or external mic capture starts.
- **Continuous Playback Reliability & Auto-Recovery:**
  - Enabled `C.WAKE_MODE_LOCAL` on `ExoPlayer` so the CPU stays awake across track transitions when the screen is off.
  - Guarded `CorvixAudioController` track transitions (`loadJob` cancellation, `isSwitchingTrack` protection against transient `isPlaying = false` flickers, duplicate `STATE_ENDED` protection, and `onPlayerError` recovery with up to 3 automatic skips on corrupted/unplayable files).
  - Removed competing timer auto-advance races in `CorvixViewModel` while ExoPlayer position is active, and added `CorvixServiceQueue` fallback so `CorvixPlaybackService` continues advancing tracks even if the UI/ViewModel is destroyed in the background.
- **Notification "Next" Skip Control Fix:** Fixed `ForwardingPlayer` listener delegation (`onAvailableCommandsChanged` and `onEvents`) plus `MediaSession.Callback.onConnect` so `COMMAND_SEEK_TO_NEXT` and `COMMAND_SEEK_TO_NEXT_MEDIA_ITEM` remain enabled in Android's media notification alongside Previous.

## v1.0.1 (Build 2)
- **Search & Animations:** Multi-token search across title, artist, album, genre, format, and language with title-prefix relevance ranking; lively Liquid Glass search bar animations (spring focus lift, border shimmer, cycling placeholder hints, live animated match count, clear button, smooth carousel collapse, and `animateItem` result transitions).
- **Versioning:** Added build version tracking and a `Corvix Version` card in Settings.

## v1.0.0 (Build 1)
- Initial release of Corvix offline lossless audio player.
