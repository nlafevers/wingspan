# Releasing Wingspan

Releases are built and published by GitHub Actions
([`.github/workflows/release.yml`](../.github/workflows/release.yml)). Pushing a tag such as
`v0.2.0` runs the unit tests, builds a release APK signed with the Wingspan release key, and
publishes it on the repository's Releases page as `wingspan-0.2.0.apk`, with a SHA-256
checksum file and release notes generated from the commits since the previous release.

## The release key

Every release must be signed with the same key. Android refuses to update an installed app
with an APK signed by a different key, so if the key is lost, every user has to uninstall
the app (losing its data) to move to a newer version. Keep at least two backups of the
keystore file and its password somewhere other than this computer, for example a password
manager plus an offline copy.

The key is never committed: `*.jks`, `*.keystore` and `release-key/` are git-ignored. The
workflow reads it from three repository secrets (**Settings → Secrets and variables →
Actions → New repository secret**):

| Secret | Value |
| --- | --- |
| `WINGSPAN_KEYSTORE_BASE64` | The keystore file, base64-encoded on a single line |
| `WINGSPAN_KEYSTORE_PASSWORD` | The keystore password (the key uses the same password) |
| `WINGSPAN_KEY_ALIAS` | The key alias, `wingspan` |

To create a new key (only ever needed once):

```bash
keytool -genkeypair -keystore wingspan-release.jks -storetype PKCS12 -alias wingspan \
  -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Wingspan"
base64 -w0 wingspan-release.jks > wingspan-release.jks.base64
```

## Cutting a release

1. In `app/build.gradle.kts`, increase `versionCode` by one and set `versionName` to the new
   version. Android only installs an update whose `versionCode` is higher than the installed
   one.
2. Commit the change and push it to `main`.
3. Tag the commit with `v` followed by exactly the `versionName`, and push the tag:

   ```bash
   git tag v0.2.0
   git push origin v0.2.0
   ```

4. Watch the run under the repository's **Actions** tab. When it finishes, the release
   appears under **Releases**. The workflow stops without publishing if the tag does not
   match `versionName`, if a secret is missing, or if a unit test fails.

## Building a signed APK locally

The build reads the same three values from environment variables. Without them,
`assembleRelease` produces an unsigned APK.

```bash
export WINGSPAN_KEYSTORE_FILE=/path/to/wingspan-release.jks
export WINGSPAN_KEYSTORE_PASSWORD='...'
export WINGSPAN_KEY_ALIAS=wingspan
./gradlew assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

## Debug and release builds on the same phone

Debug builds use the application ID `com.wingspan.app.debug` and release builds use
`com.wingspan.app`, so both can be installed at once. They keep separate data.
