# PLAYZEN — Initial project release notes

PLAYZEN is an independent Android media-streaming application derived from NewPipe. This first project release establishes the PLAYZEN application identity and documents the upstream functionality on which the app is based.

## Included application functionality

- Search and browse media exposed by the configured NewPipe Extractor services.
- Video and background audio playback using the shared NewPipe-derived player architecture.
- In-app playback navigation and the existing floating Popup Player, subject to Android overlay permission.
- Downloads through the integrated NewPipe download manager.
- Subscriptions, feed groups, bookmarks, watch history, and local playlists.
- Database/settings backup and restore, plus subscription import/export.
- Feed refresh and optional new-stream notifications through Android WorkManager.

## PLAYZEN-specific additions

- PLAYZEN user-facing branding and dedicated Android application identity.
- A Home discovery feed that ranks service-provided results using local subscription affinity and enabled watch/search history. It does not generate new media results or upload personalization signals.
- Individual names for configured feed-group tabs.

## Upstream components and service compatibility

Core extraction, playback, download, database, backup/restore, and feed mechanisms are inherited from or integrated with NewPipe and third-party libraries. They are included application functionality, but are not presented as wholly new PLAYZEN implementations.

Available services, channel tabs, media formats, and playback options depend on the current extractor and the service itself. Periodic feed notifications depend on WorkManager scheduling, network constraints, app preferences, and Android notification permissions. A service is not guaranteed to expose a channel Home tab.

## Known release limitations

- Repository screenshots are upstream NewPipe reference images; verified PLAYZEN device screenshots have not yet been captured.
- A production release must be built and signed using the configured PLAYZEN release keystore.
- Android overlay permission is required for the floating Popup Player and is controlled by the operating system.
- No claim of store publication or F-Droid availability is made by these notes.

## Attribution

PLAYZEN retains NewPipe and third-party license notices and attributions. See [LICENSE](LICENSE).
