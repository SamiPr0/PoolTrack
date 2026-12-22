# Releasing

Releases are automatic. When `main` gets a new app version, the [Release workflow](../.github/workflows/release.yml) builds a signed APK and publishes it as a GitHub release. The in-app updater reads the latest release, and updates are mandatory: users must install it the next time they open PoolTrack.

## Publish a release

Bump `appVersionName` in `app/build.gradle.kts` (e.g. `1.2.0` → `1.3.0`) in a pull request and merge it. `versionCode` is derived from it. That's all. Once CI passes on `main`, the Release workflow:

1. skips if `v<version>` is already released, so merges that keep the version publish nothing;
2. refuses a version older than the latest release, which would break updates;
3. builds and signs the APK, checks it can sign in with Google, then tags the merge commit `v<version>` and publishes the release.

The release notes are generated from the merged pull requests, and are what users read on the update screen. If a release fails, fix the cause and use **Actions → Release → Run workflow** to retry the current `main`.

## Signing key

Every release must be signed with the **same key**. If the key changes, Android refuses to install the new APK over the old one and users have to uninstall first. Keep the keystore backed up and out of the repo.

To create one:

```bash
keytool -genkeypair -v -keystore release.jks -alias pooltrack -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 release.jks   # the value of RELEASE_KEYSTORE
```

## Repository secrets

Add this one under Settings → Secrets and variables → Actions (CI needs it too):

| Secret | Content |
| --- | --- |
| `GOOGLE_SERVICES` | `app/google-services.json`, base64-encoded |

## The `release` environment (signing key)

The signing key must only be readable by a release built from `main`. The release job runs in a
GitHub environment called `release` (created automatically on its first run). Open Settings →
Environments → `release` and:

1. under **Deployment branches and tags**, choose *Selected branches and tags* and add `main`, so a
   branch with a modified copy of the workflow that is started by hand can never read the secrets;
2. optionally add yourself under **Required reviewers**, so every release needs a click;
3. add these as **environment secrets** there (and delete them from the repository secrets):

| Secret | Content |
| --- | --- |
| `RELEASE_KEYSTORE` | the `.jks` keystore, base64-encoded |
| `RELEASE_KEYSTORE_PASSWORD` | the keystore password |
| `RELEASE_KEY_ALIAS` | the key alias (`pooltrack` above) |
| `RELEASE_KEY_PASSWORD` | the key password |

A secret's value cannot be read back, so moving one means setting it again from your copy of the
keystore and passwords. In PowerShell, from the folder holding `release.jks` (the password commands
prompt for the value):

```powershell
gh secret set RELEASE_KEYSTORE --env release -R SamiPr0/PoolTrack --body ([Convert]::ToBase64String([IO.File]::ReadAllBytes("$PWD\release.jks")))
gh secret set RELEASE_KEYSTORE_PASSWORD --env release -R SamiPr0/PoolTrack
gh secret set RELEASE_KEY_ALIAS --env release -R SamiPr0/PoolTrack
gh secret set RELEASE_KEY_PASSWORD --env release -R SamiPr0/PoolTrack
gh secret list --env release -R SamiPr0/PoolTrack
```

Once the last command lists all four, delete the repository copies:

```powershell
"RELEASE_KEYSTORE", "RELEASE_KEYSTORE_PASSWORD", "RELEASE_KEY_ALIAS", "RELEASE_KEY_PASSWORD" | ForEach-Object { gh secret delete $_ -R SamiPr0/PoolTrack }
```

## Firebase

`google-services.json` holds a client API key. It ships inside every APK, so it is not a secret;
what protects the data is the Firestore rules, and the restrictions limit what else the key can be
used for. In Google Cloud console → APIs & Services → Credentials → the Android key, keep:

- **Application restrictions**: *Android apps*, package `com.github.se.pooltrack`, with the SHA-1 of
  the release certificate (and of a debug certificate only while it is needed);
- **API restrictions**: only the APIs the app calls (Identity Toolkit, Token Service, Cloud
  Firestore);
- in Firebase → Authentication → Sign-in method, **Google** as the only enabled provider.

Merging a change to `firestore.rules` does not deploy it. After one, deploy from an up-to-date
`main`, then compare the console's Firestore → Rules tab with the file:

```bash
firebase deploy --only firestore:rules --project <project-id>
```

Also turn on two-factor authentication for the GitHub account that owns the repository: whoever
controls it controls what the in-app updater installs.
