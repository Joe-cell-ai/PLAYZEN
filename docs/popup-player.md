# PLAYZEN floating Popup Player

PLAYZEN already includes a real floating video player through the NewPipe playback engine. Do not add a second playback service or a separate ExoPlayer instance for this feature.

## What the Popup Player does

The Popup Player is the floating video window shown above other apps. It reuses the active `PlayerService` player and its video surface, so playback position, queue, audio/video tracks, and playback controls stay attached to the same playback session.

The implementation lives in:

- `app/src/main/java/org/schabi/newpipe/player/ui/PopupPlayerUi.java` — creates and removes the overlay window, attaches the existing video surface, sizes the window, and handles close behavior.
- `app/src/main/java/org/schabi/newpipe/player/gesture/PopupPlayerGestureListener.kt` — drag, resize, fling, close-target, and tap-to-return-to-main-player gestures.
- `app/src/main/java/org/schabi/newpipe/player/PlayerService.java` — owns the single playback session.
- `app/src/main/java/org/schabi/newpipe/player/helper/PlayerHolder.java` — exposes the existing player service to the app.
- `app/src/main/java/org/schabi/newpipe/util/PermissionHelper.java` — checks overlay permission and guides users through Android's restricted-settings flow.

## Permission distinction

The floating Popup Player uses Android's **Display over other apps** special access, represented by `Settings.canDrawOverlays()` and `SYSTEM_ALERT_WINDOW`.

This permission is only needed for the Popup Player:

| Playback mode | Display over other apps permission |
| --- | --- |
| In-app bottom-sheet mini-player | Not required |
| Android native Picture-in-Picture | Not required |
| Floating Popup Player above other apps | Required |

PLAYZEN cannot grant this special access itself. On Android 13 and newer, Android may additionally block special access for APKs installed from outside a trusted store. In that case, the user must enable **Allow restricted settings** from the PLAYZEN App info three-dot menu, then return to PLAYZEN and grant **Allow display over other apps**.

## User flow when Android blocks overlay access

1. Choose Popup Player in PLAYZEN.
2. If Android blocks the special permission, follow the in-app explanation to open PLAYZEN App info.
3. In App info, open the three-dot menu and enable **Allow restricted settings**.
4. Return to PLAYZEN, choose Popup Player again, and enable **Allow display over other apps** in Android settings.
5. Return to playback. The existing player session is switched to Popup mode.

Declining the Android permission leaves playback in the current mode; it must not be represented as a successful floating-player launch.

## Why a second service must not be added

A standalone overlay service with its own Boolean playback state or a second player would not control the active PLAYZEN video. It could display misleading Play/Pause icons, lose synchronization with the queue and playback position, or compete for the video surface. All floating-player behavior must continue to use the existing `PlayerService` and `PopupPlayerUi`.
