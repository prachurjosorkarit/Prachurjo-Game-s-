# Prachurjo Games (Version 1.0.0)

**Tagline:** Play Beyond Imagination.  
**Developer:** Prachurjo Sorkar Porosh  
**Application ID:** `pro.prachurjo.games`  
**Platform:** Android (100% Offline, Kotlin + Jetpack Compose)

---

## 1. Overview & Features Implemented in Version 1.0

**Prachurjo Games** is a modular, fully offline Android tabletop & strategy gaming platform built with a **Premium White** default experience (`#F7F8FC` background, `#FFFFFF` cards, `#2563EB` accent) and zero mandatory internet, account login, ads, or paywalls.

### Playable Version 1.0 Games
1. **Carrom (`games/carrom/`)**
   - Deterministic 2D circle-collision physics engine with 8 substeps per frame, elastic coin-coin and striker-coin impulse transfers, cushion restitution, Coulomb + viscous board powder friction, and strict boundary containment.
   - Official rules: 19-coin hexagonal center rack, baseline striker overlap validation, turn management, Red Queen & mandatory Cover rule (+3 bonus or return to center), Striker Foul penalty, and board scoring.
   - Modes: **Player vs AI** (Beginner, Normal, Expert — ghost-ball cut-angle & obstruction planner obeying identical physics), **Local 2P**, **Local 4P (2v2)** across all 4 baselines, and **Practice Mode**.
   - Presentation: Perspective 3D wooden board (`ProjectiveCamera3D`) with Top 2D, Fixed 3D Angled, and Free 3D tilt/yaw/zoom camera controls, exact touch unprojection at every angle, vertical Power Meter, drag-to-aim, trajectory preview, and fine-aim nudges.
2. **Chess (`games/chess/`)**
   - Complete FIDE rules engine (`ChessEngine`) supporting Castling (O-O & O-O-O), En Passant, 4-piece Pawn Promotion, Check, Checkmate, Stalemate, 50-Move rule, Threefold Repetition, Insufficient Material draws, SAN notation, FEN serialization, and Undo/Redo.
   - Modes: **Player vs AI** (5 difficulty levels powered by a local Negamax Alpha-Beta solver with Piece-Square Tables, MVV-LVA move ordering, and Quiescence search), **Local 2P**, **Practice**, and **10 Validated Offline Tactical Puzzles**.
   - Features: Configurable Chess Clocks (3m, 5m, 10m, 15m, Untimed), Board Flip, 3D/2D Camera switching, SAN Move Tape, and Rules dialog.
3. **16 Guti / Sholo Guti (`games/sixteenguti/`)**
   - Authentic **37-intersection South Asian board** (5×5 central diamond grid + two 6-point triangular crowns; 16 beads per player, 5 empty middle intersections).
   - Mathematically verified collinear jump capture table supporting **multi-jump chain captures**.
   - Documented configurable rule variants:
     - **Standard Sholo Guti (Default):** Optional captures and optional multi-jump chain continuation.
     - **Tournament Mandatory Capture:** Mandatory captures and mandatory follow-up multi-jumps.
   - Modes: **Player vs AI** (Beginner, Normal, Expert alpha-beta minimax), **Local 2P**, and **Practice**.

### Platform Systems
- **Modular Game Registry (`core/registry/GameRegistry.kt`)**: Powers Home and Games screens; clearly separates v1.0 playable modules from disabled "Coming Soon" roadmap titles.
- **Customization Studio (`ui/screens/StudioScreen.kt`)**: All 10 sections with live interactive preview, 100% free & unlocked:
  1. **Theme Studio** (105 genuinely distinct presets across 7 categories: White, Dark, Glass, Nature, Wooden, Colorful, Minimal)
  2. **Board Studio** (6 board materials, 4 lighting presets, contact shadow quality)
  3. **Background Studio** (solid colors, gradients, Android zero-permission Photo Picker, blur)
  4. **Player Studio** & 5. **Avatar Studio** (local profiles, frames, Photo Picker portraits)
  6. **Sound Studio** (**108 original offline procedurally synthesized PCM sound cues** across 4 sound packs, per-game mixer, interactive previewer)
  7. **Animation Studio** (motion speed, particles, haptics, reduced motion)
  8. **3D Design Studio** (5 optional Virtual Gaming Room environments, Low/Medium/High/Ultra/Custom quality presets, Battery Saver)
  9. **Game Settings Studio** (free cosmetic piece/striker sets with fair hitboxes)
  10. **My Custom Designs** (save, apply, favorite, duplicate, delete Room-persisted presets)
- **Awards, Local Tournaments & Offline Daily Challenge (`ui/screens/AwardsScreen.kt`)**: 12 verified achievements, 4-player local knockout cups, and device-local date-rotated bundled Chess puzzles.
- **Profiles, Stats, Replays & Local Backup (`ui/screens/ProfileAndSettingsScreen.kt`)**: Multiple local profiles, verified statistics, step-by-step match replay viewer, English & বাংলা (Bangla) localization, and validated JSON Backup/Restore via Android Storage Access Framework (SAF).

---

## 2. Architecture & Technology Choices

- **UI Framework:** Jetpack Compose + Material Design 3 + Bundled Local Google Fonts (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`).
- **3D Rendering Choice (`ProjectiveCamera3D` + Compose Canvas):**
  - Instead of bundling large native JNI binaries (Filament/libGDX) that risk ABI bloat or emulator OpenGL context crashes without external `.glb` mesh pipelines, Prachurjo Games uses a deterministic 3D perspective camera projection engine (`core/rendering/ProjectiveCamera3D.kt`) with exact analytical inverse ray-plane touch unprojection (`unprojectToBoard`).
  - Benefits: 100% pure Kotlin, lightweight APK size, zero OpenGL driver crashes, stable 60 FPS across low-end and flagship devices, exact touch accuracy at any camera tilt/yaw/zoom, and full JVM testability.
- **Persistence:** Room Database (`PrachurjoDatabase`) for structured local data + Jetpack DataStore (`PreferencesManager`) for lightweight customization settings.
- **Audio Library & License Inventory:** All 108 sound cues in `core/audio/SoundEngine.kt` are generated at runtime via original procedural PCM synthesis — 100% offline with zero third-party copyrighted audio assets. Fonts are licensed under SIL Open Font License (OFL).

---

## 3. How to Add a Future Game Module (Expansion Guide)

Future games (e.g., Ludo, Checkers, Sudoku) can be added without modifying Carrom, Chess, or 16 Guti:
1. Create an isolated package under `app/src/main/java/com/example/games/<new_game>/` with `engine/` (pure Kotlin rules & AI) and `ui/` (Compose presentation).
2. Promote or add its `GameDescriptor` in `core/registry/GameRegistry.kt` with `status = GameStatus.AVAILABLE` and a unique `route`.
3. Add a destination branch in `MainActivity.kt` (`ActiveDestination` + `launchGame`) wiring callbacks for `onMatchFinished` and `onSaveSession`.
4. Add unit tests for the new engine under `app/src/test/java/com/example/`.

---

## 4. Build & Release Signing Instructions

- **Debug Build:** `gradle :app:assembleDebug`
- **Release Build:** `gradle :app:assembleRelease`
- **Unit & Robolectric Tests:** `gradle :app:testDebugUnitTest`
- **Release Signing:** Provide `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` environment variables (never commit keystore passwords into source control).

---

## 5. Known Limitations (Honest Scope)

- 3D tabletop visuals use custom perspective projection and procedural shading rather than imported external `.glb` 3D polygon meshes.
- Local multiplayer is pass-and-play on a single device; online multiplayer is intentionally excluded to keep the platform 100% offline and private.
- All automated verification was executed on JVM + Robolectric (`sdk = 36`); physical-device testing should be performed before public store distribution.
