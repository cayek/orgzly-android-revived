# Personal build of Orgzly Revived

## Releasing to the phone
`orgzly-apk/` (project root, git-ignored) is the release directory shared with my
phone (`HMD XR21`) through Syncthing: folder ID `orgzly-apk`, send-only.

To ship a new version:
1. Raise `versionCode` in `app/build.gradle`.
2. `ANDROID_HOME=$HOME/Android/Sdk ./gradlew assembleFdroidRelease`
3. Copy `app/build/outputs/apk/fdroid/release/app-fdroid-release.apk` to
   `orgzly-apk/orgzly-kc-<versionName>-<versionCode>.apk`.
4. Add the user-visible changes to `FORK-CHANGELOG.md` under the new version code.

Keep `orgzly-apk/.stfolder`: Syncthing needs it.
