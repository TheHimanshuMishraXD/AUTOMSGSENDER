# AutoMsgSender Progress

## Phase 1 — Core project and accessibility engine
- [x] Add minimal Android project structure and manifest/service configuration
- [x] Add shared in-memory `DataHolder`
- [x] Add accessibility paste-and-click engine
- [x] Validate Phase 1 files with editor diagnostics (no errors reported)
- [ ] Gradle assemble check (not run: Gradle and a wrapper are unavailable in this environment)

Phase 1 implementation is complete.

## Phase 2 — Main screen
- [x] Add message list and delay inputs with safe minimum validation
- [x] Add Accessibility and overlay settings shortcuts
- [x] Add start/stop controls and live status text
- [x] Register MainActivity as the launcher activity
- [x] Validate changed files with editor diagnostics (no errors reported)

Phase 2 implementation is complete.

## Phase 3 — Floating overlay
- [x] Add compact floating Play/Pause button layout and state colors
- [x] Add draggable WindowManager overlay with API 24+ window type handling
- [x] Toggle accessibility sending from overlay tap; keep launch in ready/paused state
- [x] Wire overlay permission check and clean Stop behavior in MainActivity
- [x] Register overlay service and remove its window on destruction
- [x] Validate changed files with editor diagnostics (no errors reported)

Phase 3 implementation is complete.

## Phase 4 — Persistence and safety
- [x] Add SharedPreferences helper for raw messages and sleep time
- [x] Restore saved messages and delay when the main screen opens
- [x] Save valid messages and delay when Start is tapped
- [x] Guard accessibility node access and ACTION_SET_TEXT/ACTION_CLICK calls
- [x] Clear accessibility handler callbacks during interruption and destruction
- [x] Ensure overlay removal tolerates an already-detached view
- [x] Validate changed files with editor diagnostics (no errors reported)

## Final testing checklist
- [ ] Restart the app and confirm messages and delay are restored
- [ ] Verify the floating button can be dragged and toggles Play/Pause
- [ ] Tap Stop and confirm sending stops and the overlay is removed
- [ ] Build and install the debug APK on a device or emulator (blocked: `./gradlew` and system `gradle` are unavailable; no APK was generated)

## Build verification attempt
- [x] Attempted `./gradlew clean assembleDebug` from the project root
- [x] Checked for a system Gradle fallback
- [ ] Build verification complete (blocked: no Gradle wrapper or system Gradle installation)

## Local test sandbox
- [x] Add internal `TestChatActivity` with in-memory message list, Send, and Clear controls for local accessibility/overlay testing

## Optional send limit
- [x] Add persisted max-message setting (`0` means unlimited)
- [x] Count successful sends and automatically stop the handler loop at the configured positive limit
