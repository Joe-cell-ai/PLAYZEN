# PLAYZEN

PLAYZEN is an open-source Android media streaming app for discovering, watching, listening to, and organizing media from supported services.

## Features

- Browse supported video and audio services.
- Search videos, audio, channels, playlists, and albums.
- Stream video with resolution selection, subtitles, and live-stream support.
- Background audio playback and a floating player.
- Channel subscriptions, channel groups, and feed updates.
- Watch history, playback resume, bookmarks, and local playlists.
- Download supported media and subtitles.
- Import and export app data.

## Build

The project uses Gradle and JDK 21.

```bash
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is generated under `app/build/outputs/apk/debug/`.

## Project identity and compatibility

The application is branded **PLAYZEN**. The existing Android application ID, internal package namespaces, database schema identifiers, and migration history are intentionally retained so existing installations can update safely and preserve user data. These internal identifiers are not user-facing branding.

## Open-source attribution and license

PLAYZEN is an independent community project derived from the NewPipe open-source codebase. Original copyright notices, SPDX headers, upstream attribution, and applicable third-party license notices are retained in the source tree as required by their licenses. PLAYZEN is distributed under the GNU General Public License v3 or later where applicable. See [LICENSE](LICENSE) and the source-file notices for the complete terms.

PLAYZEN is not the official NewPipe application and is not affiliated with the upstream project. Product branding, screenshots, and release information in this repository refer to PLAYZEN.

## Release notes

See [RELEASE_NOTES.md](RELEASE_NOTES.md) for the current release summary.
