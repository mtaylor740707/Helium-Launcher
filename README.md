# Helium Launcher

A lightweight Android home-screen launcher with an alphabetical app grid and
live app-name search. Tap an app to open it. Select **Helium Launcher** as the
Home app in Android's launcher chooser or Home settings to use it.

## Build in Termux

Install the Android build tools available in your Termux setup, then place an
Android API `android.jar` at `android-stub.jar` in this directory (or set
`ANDROID_JAR` to its path). The script also expects `aapt`, `javac`, `dx`,
`apksigner`, `keytool`, and `zip`, plus `/system/framework/framework-res.apk`.

Run:

```sh
chmod +x build.sh
./build.sh
```

The signed debug APK is written to `helium.apk`. To use non-default paths, set
`ANDROID_JAR`, `FRAMEWORK_RES`, or `KEYSTORE` in the environment. The debug
signing key is local and is ignored by Git.
