# MEXLOMIX — Quest 3 soundboard starter

**Made by slimrgt**

This is a native Android soundboard starter project intended for testing as a 2D app on Meta Quest 3.

## Included
- Import audio through Android's document picker (audio files supported by Android's media decoder, commonly MP3, WAV, and OGG).
- Saved sound list using persistent document URI permissions.
- Play imported sounds through the headset's normal audio output.
- Playback foreground service with a stop action notification.
- Dark purple interface.
- GitHub Actions workflow to build a debug APK in the cloud.

## Important limitation
This project does **not** inject sound into another game's microphone or create a virtual microphone. Meta Quest's standard third-party Android app APIs do not provide a universal system-wide virtual mic or a supported way to route one app's playback into every other game's voice chat. Background playback may also be paused or restricted by Quest OS or an individual game.

The microphone is not required for normal soundboard playback. Requesting microphone permission would not make the app's output become the microphone input of another game.

## Build without owning a PC
1. Create a GitHub repository and upload the contents of this folder.
2. Open the repository's **Actions** tab.
3. Run **Build MEXLOMIX APK** (or push to `main`).
4. Download the `MEXLOMIX-debug-apk` artifact from the completed workflow.
5. Transfer the APK to the Quest 3 and install it using a trusted sideloading method.

## Build locally
Install JDK 17 and Gradle, then run:
```bash
gradle assembleDebug
```
APK output:
`app/build/outputs/apk/debug/app-debug.apk`

This is a starter build, not a certified Meta Quest Store application. Test on-device before relying on background playback.
