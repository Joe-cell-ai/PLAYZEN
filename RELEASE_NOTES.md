# PLAYZEN release notes

## Branding and application identity

- Standardized the user-facing product name as **PLAYZEN**.
- Updated the repository README to describe PLAYZEN rather than presenting the upstream project as the app.
- Updated the About and license wording to use PLAYZEN branding while retaining the required open-source attribution in the source tree.
- Fixed Android build variants so the installed application label remains **PLAYZEN** instead of appending the Git branch name (for example, `PLAYZEN main`).

## Compatibility

- Kept the existing Android application ID and internal package/database identifiers unchanged to protect update compatibility and existing user data.
- Kept original copyright headers, SPDX notices, license files, and upstream attribution required by the applicable open-source licenses.

## Validation

- CI/build validation is required for this commit. Do not treat this release note as evidence that a new build has passed.
