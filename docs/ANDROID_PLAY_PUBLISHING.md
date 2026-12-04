# Google Play Internal Testing Guide

The **Android release** workflow (`.github/workflows/android-release.yml`) builds a signed App Bundle from `androidApp/` and uploads it to the Google Play **internal testing** track with [Gradle Play Publisher](https://github.com/Triple-T/gradle-play-publisher).

| Parameter | Value |
|---|---|
| **Package name** | `com.estebanl.minimalpairs` (same as the iOS bundle ID; permanent once uploaded) |
| **Gradle module** | `:androidApp` (host Activity for the shared `:composeApp` library) |
| **Track** | `internal` |
| **GitHub environment** | `google-play` |

The repository is public. The keystore and the Play credentials exist only as GitHub secrets. Never commit them: `*.jks` and `*.keystore` are already ignored.

---

## 1. Running a release

- **Manual:** Actions → **Android release** → **Run workflow**. Leave **Upload** on, and optionally set a version name (default `1.0.0`).
- **Tag:** push a tag such as `v1.0.1`. The version name is the tag without the `v`.

The version code is handled automatically. CI starts from `100 + run number`, and on upload Gradle Play Publisher raises it above the highest version code Play already has (`ResolutionStrategy.AUTO`). Manual and CI uploads therefore never collide.

Turning **Upload** off builds and verifies the signed bundle and keeps it as a workflow artifact for 3 days, without contacting Play. Use this for the first release (step 4 below).

---

## 2. One-time setup

### Step 1: Create the upload keystore (skip if you already have one)

Play App Signing keeps the real app signing key at Google. This keystore is only the **upload key**, and Google can reset it if it is lost.

```bash
keytool -genkeypair -v -keystore minimalpairs-upload.jks \
  -alias upload -keyalg RSA -keysize 4096 -validity 10000 \
  -dname "CN=Minimal Pairs"
```

Store the `.jks` file and both passwords in your password manager, outside the repository.

### Step 2: Create the app in Play Console

1. In [Play Console](https://play.google.com/console), choose **Create app**, name it, choose App, Free, and accept the declarations.
2. Under **Test and release → Testing → Internal testing**, create an email list of testers and add yourself.

### Step 3: Add the GitHub secrets

In the repository, open **Settings → Environments → New environment**, name it `google-play`, and under **Deployment branches and tags** allow only `main` and tags matching `v*`. Add these environment secrets:

| Secret | Value |
|---|---|
| `ANDROID_UPLOAD_KEYSTORE_BASE64` | Output of `base64 -i minimalpairs-upload.jks \| pbcopy` (macOS) |
| `ANDROID_UPLOAD_STORE_PASSWORD` | Keystore password |
| `ANDROID_UPLOAD_KEY_ALIAS` | `upload` (or your alias) |
| `ANDROID_UPLOAD_KEY_PASSWORD` | Key password |
| `PLAY_SERVICE_ACCOUNT_JSON` | Full contents of the service account JSON key (step 5) |

### Step 4: Upload the first bundle by hand

Google's API cannot upload to an app that has never had a release, so the first one is manual.

1. Run **Android release** with **Upload** turned off.
2. Download the `minimalpairs-release-aab` artifact from the run and unzip it.
3. In Play Console → **Internal testing → Create new release**, accept Play App Signing, upload the `.aab`, and roll it out.

You can also build the signed bundle on your own machine. The signing secrets live in Doppler (project `minimal-pairs`, config `dev`) under the same `ANDROID_UPLOAD_*` names:

```bash
tmp=$(mktemp -d)
doppler secrets get ANDROID_UPLOAD_KEYSTORE_BASE64 --plain --project minimal-pairs --config dev | base64 --decode > "$tmp/upload.jks"
ANDROID_UPLOAD_STORE_FILE="$tmp/upload.jks" doppler run --project minimal-pairs --config dev -- \
  ./gradlew :androidApp:bundleRelease -PversionCode=1 -PversionName=1.0.0
rm -rf "$tmp"
```

The bundle lands in `androidApp/build/outputs/bundle/release/`. Gradle Play Publisher stays off unless `ANDROID_PUBLISHER_CREDENTIALS` is set, so this build never contacts Play.

### Step 5: Create the service account

1. In [Google Cloud Console](https://console.cloud.google.com/), pick or create a project and enable the **Google Play Android Developer API**.
2. Under **IAM & Admin → Service accounts**, create a service account (no roles needed), then **Manage keys → Add key → JSON**. Paste the downloaded file's contents into the `PLAY_SERVICE_ACCOUNT_JSON` secret and delete the local file.
3. In Play Console → **Users and permissions → Invite new user**, enter the service account's email, give it access to Minimal Pairs only, and grant **Release apps to testing tracks** (plus **View app information**). Leave production release permission off.

After this, every manual run or `v*` tag publishes to internal testing.

---

## 3. Troubleshooting

- **"Signing secret … is missing" / "PLAY_SERVICE_ACCOUNT_JSON secret is missing":** a secret is unset or was added to a different environment.
- **403 or "The caller does not have permission":** the service account invite in Play Console is missing or lacks testing-track permission. New permissions can take a few minutes to apply.
- **"Package not found":** the first manual upload (step 4) has not been done, or the Play app uses a different package name.
