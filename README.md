# Launcher clone (milestone A0)

Open this folder in Android Studio (Ladybug or newer, JDK 17), let Gradle sync, run on a phone or emulator with Android 10+.
Then press Home and choose this app as the default home app.

Unit tests: `./gradlew :app:testDebugUnitTest` (grid engine). Not run yet.
Status and gaps: see `../build-log.md`.

## Get an APK without Android Studio (GitHub builds it)

1. Create a new private repository on GitHub and upload the contents of this folder (the `.github` folder must be at the top level).
2. Open the repository's Actions tab, choose "Build APK", press "Run workflow".
3. When it turns green (about 5 to 10 minutes), open the run and download the `launcher-debug-apk` artifact. Unzip it, copy the `.apk` to your phone and install it (allow installs from this source when asked).
4. If it turns red, open the failed step and send the error text to Claude; fixes are usually one or two lines.

The debug APK is fine for your own phone. A release build for other people needs your own signing key; that comes later.
