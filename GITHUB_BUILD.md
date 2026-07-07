# Build APK without a computer — using GitHub Actions

This project ships with a ready-to-use **GitHub Actions** workflow that builds the APK on free cloud runners. You don't need to install Android Studio or Gradle on your own machine.

---

## One-time setup (5 minutes)

### 1. Create a GitHub account
Go to [github.com](https://github.com) and sign up (free).

### 2. Create a new repository
- Click **+** → **New repository**
- Name: `TS-RP-Bank` (or anything)
- Visibility: **Public** (required for free build minutes) or Private (also fine)
- ✅ **Add a README file**
- Click **Create repository**

### 3. Upload the project
On your repo page:
- Click **Add file** → **Upload files**
- Drag-and-drop **all files and folders** from the unzipped `TS-RP-Bank/` directory
- Click **Commit changes**

### 4. Wait for the build
- Go to the **Actions** tab on your repo
- You'll see **Build APK** running
- After ~5–10 minutes it turns green ✅

### 5. Download the APK
- Click on the completed workflow run
- Scroll down to **Artifacts**
- Download **TS-RP-Bank-debug**
- Inside the ZIP you'll find `app-debug.apk`

### 6. Install on your phone
- Transfer `app-debug.apk` to your Android phone (USB / cloud drive / WhatsApp to yourself / email)
- On the phone: open the file → allow **Install unknown apps** for your file manager
- Tap **Install**
- Open **TS-RP Bank** and sign in with `demo` / `1234`

---

## How it works

The workflow in `.github/workflows/build.yml`:

1. Checks out your code on a fresh Ubuntu runner
2. Installs JDK 17 + Android SDK 34
3. Runs `./gradlew assembleDebug` to produce the APK
4. Uploads the APK as a downloadable artifact

Every future `git push` will trigger a fresh build automatically.

---

## Building a release APK

The default workflow builds a **debug** APK (signed with the auto-generated debug keystore — fine for personal use).

For a signed release APK you'll need to add your own keystore as a GitHub secret and extend the workflow. See [BUILD_INSTRUCTIONS.md](BUILD_INSTRUCTIONS.md).

---

## Free-tier limits

- Public repos: **unlimited** build minutes
- Private repos: 2,000 minutes/month free
- A clean build takes ~5–8 minutes, so you can do ~250 builds/month on a private repo.

That's plenty for personal use.