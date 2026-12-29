Helium Launcher

7

+

3

+A lightweight Android home-screen launcher with an alphabetical app grid and

4

5

+live app-name search. Tap an app to open it. Select **Helium Launcher** as the

+Home app in Android's launcher chooser or Home settings to use it.

6

+

+## Build in Termux

8+

9 +Install the Android build tools available in your Termux

10

11

setup, then place an

+Android API `android.jar at `android-stub.jar in this directory (or set

+`ANDROID_JAR` to its path). The script also expects `aapt', `javac`, `dx`,

+`apksigner`, `keytool', and `zip', plus `/system/ framework/framework-res.apk

12

13 +

14 +Run:

15

16 +'sh

17 +chmod +x build.sh

18 +./build.sh

+

19

20 +

21 +The signed debug APK is written to `helium.apk`. To use non-default paths, set

22

+`ANDROID_JAR`, `FRAMEWORK_RES`, or `KEYSTORE in the environment. The debug

23

+signing key is local and is ignored by Git.