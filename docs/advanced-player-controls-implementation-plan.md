# Advanced Player Controls — Implementation Plan

This document tracks the proposed advanced player work for the YouTube Music-inspired NewPipe customization.

## Scope

- Consolidate player options behind one settings/overflow entry point.
- Add independently configurable left/right double-tap actions and seek intervals.
- Add popup-player resize and opacity controls.
- Add searchable subtitle transcript with timestamp seeking and active-line highlighting.
- Investigate and implement subtitle synchronization using the actual subtitle renderer.
- Investigate audio synchronization against the actual audio renderer; do not expose a non-functional control if the current engine cannot support it.
- Add A–B repeat, frame stepping where renderer capabilities permit, and a lifecycle-safe sleep timer.
- Preserve existing Home, Music, Search, Library, Downloads, channel navigation, and subscription live-feed behavior.
- Resolve player/fragment lifecycle and Android compatibility crashes encountered during testing.

## Source/API verification requirements

The supplied implementation snippets are proposals, not verified patches. Before implementation, inspect this repository's exact branch source, Gradle dependency versions, generated bindings, player interfaces, and resource names.

In particular:
- Do not assume `settings_player.xml`; locate the actual player preference XML.
- Do not assume `Subtitle` when the extractor version may expose `SubtitlesStream`.
- Do not assume `currentStreamInfo`, subtitle delay methods, audio offset methods, or renderer methods without verifying their declarations.
- Do not treat cue copying as subtitle delay: cue timestamps are controlled by the renderer/output timing.
- Do not mark audio delay supported unless the active renderer can apply a real synchronization offset.
- Do not claim frame-accurate stepping when the player only supports timestamp seeking.
- Do not add menu entries until the corresponding action is functional.

## Acceptance criteria

- Every visible control performs a real operation or is explicitly unavailable with a clear explanation.
- Preferences survive process/app restarts where appropriate.
- Asynchronous subtitle/network work does not block the main thread.
- Player, popup, fragment, and timer resources are cleaned up with their lifecycle.
- Tests cover parsers, preference defaults, seek/loop boundary logic, and timer behavior.
- Run `./gradlew testDebugUnitTest` and `./gradlew assembleDebug`; report actual results without claiming unrun tests.
- Test on a device/emulator for popup resizing, opacity, transcript seeking, subtitles, and lifecycle behavior.

## Delivery policy

- This work belongs on `feature/advanced-player-controls`.
- Keep the existing PR #1 unchanged.
- This PR is opened as a draft while implementation and verification proceed.
- Update this PR with implementation commits and CI evidence; do not represent this planning document as completed functionality.
