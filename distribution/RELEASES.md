# PLAYZEN release signing and distribution

## GitHub signed releases

The signed release workflow is `.github/workflows/android-release.yml`. It runs for tags matching `v*` and publishes the signed APK to a GitHub Release. It intentionally fails if any signing secret is missing.

Create a dedicated Android upload/release keystore and retain a secure offline backup. Do not reuse a personal key or commit the keystore.

Example keystore creation command (run locally; choose and protect your own passwords):

```bash
keytool -genkeypair -v \
  -keystore playzen-release.jks \
  -alias playzen \
  -keyalg RSA -keysize 4096 -validity 10000
```

Encode the keystore as one base64 line:

```bash
base64 -w 0 playzen-release.jks
```

Add the following repository Actions secrets under **Settings → Secrets and variables → Actions**:

| Secret | Value |
|---|---|
| `PLAYZEN_KEYSTORE_BASE64` | Base64 output of the keystore |
| `PLAYZEN_STORE_PASSWORD` | Keystore password |
| `PLAYZEN_KEY_ALIAS` | `playzen` (or the alias you selected) |
| `PLAYZEN_KEY_PASSWORD` | Private-key password |

Never put these values in workflow files, source code, issues, or chat. Keep the same signing key for every update on this release channel. If the key is lost, Android will not accept future APKs as in-place updates signed by the original key.

After configuring secrets and verifying the version in `buildSrc/src/main/kotlin/ProjectConfig.kt`, push a matching version tag, for example:

```bash
git tag v0.29.3
git push origin v0.29.3
```

Do not reuse a tag for different source code. Increment `NEWPIPE_VERSION_CODE` and update `NEWPIPE_VERSION_NAME` before each subsequent release. The GitHub Actions debug artifact is not a production release.

## F-Droid preparation

The file `distribution/fdroid/com.joecellai.playzen.yml` is a metadata draft for a future F-Droid submission. It is not an F-Droid listing, repository, or approval. F-Droid inclusion requires a separate review in the official `fdroiddata` repository and successful reproducible-build/metadata checks. Review all dependency licenses, network behavior, build reproducibility, SDK requirements, and app-specific patches before submitting.

The F-Droid build must be unsigned by the upstream build process so that F-Droid can sign it with its own repository key. Do not upload the GitHub release-signed APK as an F-Droid build. A self-hosted F-Droid repository also requires repository metadata generation, signing, hosting, and secure key management; this repository does not create or host that repository.

## Android restricted permissions

The app requests the standard overlay permission used by NewPipe's Popup Player. Android controls whether the permission can be granted and whether the user must enable restricted settings. Signing an APK does not itself override Android's installation-source restrictions. Distribution through a recognized trusted channel may improve installation trust, but no app-side code can guarantee that Android will remove the restriction on every device.

The in-app mini-player does not need overlay permission. Only the floating Popup Player that appears over other apps needs it.
