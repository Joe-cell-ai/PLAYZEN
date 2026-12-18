# PLAYZEN

<p align="center"><strong>An open-source media streaming app for Android.</strong></p>

<p align="center">
  <a href="https://github.com/Joe-cell-ai/YouTube/actions/workflows/android-build.yml"><img src="https://github.com/Joe-cell-ai/YouTube/actions/workflows/android-build.yml/badge.svg?branch=main" alt="Android build status"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0--or--later-blue.svg" alt="License GPL-3.0-or-later"></a>
</p>

<p align="center">
  <a href="#screenshots">Screenshots</a> •
  <a href="#supported-services">Supported services</a> •
  <a href="#features">Features</a> •
  <a href="#installation">Installation</a> •
  <a href="#build-from-source">Build from source</a> •
  <a href="#updating-from-upstream-newpipe">Upstream source updates</a> •
  <a href="#moving-your-newpipe-data-to-playzen">Move your NewPipe data</a> •
  <a href="#contributing">Contributing</a> •
  <a href="#license-and-attribution">License</a>
</p>

> [!warning]
> PLAYZEN is an independent community project derived from the NewPipe codebase. It is not an official NewPipe release and is not affiliated with NewPipe e.V. Streaming services can change their websites and APIs at any time, so playback or extraction may temporarily stop working. Use the app in accordance with the terms and laws that apply to you.

## Screenshots

The screenshot files currently present in this repository were inherited from the upstream NewPipe project. They are shown here as **upstream reference screenshots**, not as a claim that they depict the current PLAYZEN interface. Replace this gallery with fresh PLAYZEN device captures before publishing a PLAYZEN release.

<p align="center">
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/00.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/00.png" alt="Upstream NewPipe reference screenshot 00" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/01.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/01.png" alt="Upstream NewPipe reference screenshot 01" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/02.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/02.png" alt="Upstream NewPipe reference screenshot 02" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/03.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/03.png" alt="Upstream NewPipe reference screenshot 03" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/04.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/04.png" alt="Upstream NewPipe reference screenshot 04" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/05.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/05.png" alt="Upstream NewPipe reference screenshot 05" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/06.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/06.png" alt="Upstream NewPipe reference screenshot 06" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/07.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/07.png" alt="Upstream NewPipe reference screenshot 07" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/08.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/08.png" alt="Upstream NewPipe reference screenshot 08" width="160"></a>
</p>

## Supported services

PLAYZEN inherits service extraction support from the NewPipe project and its extractor libraries. The available services depend on the extractor version bundled by the current build. The upstream project has supported services such as:

- YouTube and YouTube Music
- PeerTube and compatible instances
- Bandcamp
- SoundCloud
- media.ccc.de

This list describes upstream extractor support and is not a guarantee that every service is working in every PLAYZEN release. Check the app and the current release notes for the behavior of the version you are using.

## Features

- Discover and search supported video and audio content.
- Browse channels, playlists, and albums where supported by the service.
- Stream video with available resolution and subtitle options.
- Background audio playback and floating-player support.
- Channel subscriptions, groups, and feed updates.
- Watch history, playback resume, bookmarks, and local playlists.
- Download supported media and subtitles.
- Import and export supported app data.

Features and availability can vary by service and by build.

## Contributing

Bug reports, fixes, documentation improvements, and tested feature contributions are welcome. Before opening a change, check the existing issues and workflows, keep changes focused, and run the relevant Gradle checks.

When contributing changes derived from upstream projects or third-party libraries, preserve their copyright notices, SPDX headers, license files, and required attribution.

## Privacy

PLAYZEN's network requests depend on the service being accessed and the features you use. Review the app's permissions and the privacy information of the services you access. Do not assume that a third-party streaming service receives no request metadata simply because PLAYZEN does not require you to sign in.

## License and attribution

PLAYZEN is derived from the [NewPipe open-source project](https://github.com/TeamNewPipe/NewPipe) and includes other third-party components. The applicable source files retain their original copyright and SPDX notices. Do not remove or rewrite those notices when modifying the code.

The project is licensed under the GNU General Public License, version 3 or (at your option) any later version, where applicable. See [LICENSE](LICENSE) and individual source-file notices for the license terms. Third-party dependencies may have their own licenses.

PLAYZEN is an independent project. NewPipe and the NewPipe name belong to their respective rights holders; this repository is not the official NewPipe project.
