# MyFirstApp - Android Hello World

A simple Android application built in Termux demonstrating basic Android development on Android devices.

## Project Information

- **Package Name**: com.example.myfirstapp
- **App Name**: MyFirstApp
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Language**: Java

## Prerequisites

Before building this app, ensure you have the following installed in Termux:

1. OpenJDK 25 (or compatible version)
2. Android SDK (located at ~/android-sdk)
3. Gradle
4. **AAPT2 (ARM-native)**: `pkg install aapt2`

**IMPORTANT for ARM devices**: The standard Android Gradle Plugin downloads x86_64 AAPT2 binaries which won't work on ARM devices. This project is configured to use the ARM-native AAPT2 from Termux packages.

## Project Structure

```
MyFirstApp/
├── app/
│   ├── build.gradle                    # App-level build configuration
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml     # App manifest
│           ├── java/
│           │   └── com/example/myfirstapp/
│           │       └── MainActivity.java
│           └── res/
│               ├── layout/
│               │   └── activity_main.xml
│               └── values/
│                   └── strings.xml
├── build.gradle                        # Project-level build configuration
├── settings.gradle                     # Project settings
├── gradle.properties                   # Gradle properties
└── README.md                          # This file
```

## Environment Setup

Before building, ensure your Android SDK path is set:

```bash
export ANDROID_HOME=~/android-sdk
export ANDROID_SDK_ROOT=~/android-sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools
```

Add these to your `~/.bashrc` or `~/.bash_profile` to make them permanent:

```bash
echo 'export ANDROID_HOME=~/android-sdk' >> ~/.bashrc
echo 'export ANDROID_SDK_ROOT=~/android-sdk' >> ~/.bashrc
echo 'export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools' >> ~/.bashrc
source ~/.bashrc
```

## Building the APK

### Quick Build (Recommended)

Use the included build script to build and install the app in one command:

```bash
cd ~/projects/android/MyFirstApp
./build-and-install.sh
```

**Build script options:**
- `-c, --clean`: Clean build (removes previous build artifacts)
- `-s, --skip-install`: Build only, skip installation
- `-h, --help`: Show help message

**Examples:**
```bash
./build-and-install.sh              # Build and install
./build-and-install.sh --clean      # Clean build and install
./build-and-install.sh --skip-install  # Build only
```

### Manual Build

Navigate to project directory:

```bash
cd ~/projects/android/MyFirstApp
```

Build debug APK:

```bash
gradle assembleDebug
```

### Build release APK (unsigned):

```bash
./gradlew assembleRelease
```

## Finding Your APK

After a successful build, the APK will be located at:

- **Debug APK**: `app/build/outputs/apk/debug/app-debug.apk`
- **Release APK**: `app/build/outputs/apk/release/app-release-unsigned.apk`

## Installing the APK

### Install on connected device via ADB:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Install on the same device (Termux):

```bash
cp app/build/outputs/apk/debug/app-debug.apk ~/storage/downloads/
# Then use a file manager to install the APK
```

Or directly:

```bash
termux-open app/build/outputs/apk/debug/app-debug.apk
```

## Common Gradle Commands

- **Clean build**: `./gradlew clean`
- **Build debug APK**: `./gradlew assembleDebug`
- **Build release APK**: `./gradlew assembleRelease`
- **List all tasks**: `./gradlew tasks`
- **Build with stacktrace**: `./gradlew assembleDebug --stacktrace`

## Troubleshooting

### Issue: Gradle daemon issues

```bash
./gradlew --stop
./gradlew assembleDebug
```

### Issue: Out of memory

Edit `gradle.properties` and adjust:
```
org.gradle.jvmargs=-Xmx1024m -Dfile.encoding=UTF-8
```

### Issue: SDK not found

Ensure ANDROID_HOME is set correctly:
```bash
echo $ANDROID_HOME
ls $ANDROID_HOME
```

### Issue: Missing SDK components

You may need to install required SDK components:
```bash
sdkmanager "platforms;android-34" "build-tools;34.0.0"
```

## App Icon Note

This project references launcher icons (`ic_launcher` and `ic_launcher_round`) in the AndroidManifest.xml. For a complete app, you should add proper icon files to the mipmap directories. For now, the build may work without them, or you can:

1. Use Android Asset Studio to generate icons
2. Download free icons and place them in the appropriate mipmap folders
3. Or comment out the icon lines in AndroidManifest.xml (lines with `android:icon` and `android:roundIcon`)

## What This App Does

When you launch the app, it displays a simple screen with the text "Hello from Termux!" in the center. This demonstrates:

- Basic Android project structure
- Activity lifecycle (MainActivity)
- XML layouts (ConstraintLayout)
- String resources
- Material Design components

## Next Steps

To extend this app, you could:
- Add buttons and click listeners
- Create multiple activities
- Add navigation between screens
- Implement data persistence
- Add networking capabilities
- Customize the UI with themes and styles

## License

This is a sample educational project and is free to use and modify.
