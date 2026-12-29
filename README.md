# Kiddie Xylophone for Android

A native Android port of [Kiddie Xylophone](https://github.com/rabolista/KiddieXylophone) for phones and tablets. Eight rainbow bars from low C to high C, four sounds synthesized in the app, eight play-along songs, an Echo memory game, and a tune recorder. A small child-directed banner ad can appear on the Songs list and Settings. Music still works offline. The privacy policy is in [PRIVACY_POLICY.md](PRIVACY_POLICY.md). The app does not link to it.

- Package: `com.rabolista.kiddiexylophone`
- Version: 7.1 (versionCode 2)
- minSdk 24, targetSdk 36 (Google Play's requirement as of August 31, 2026), compileSdk 37 (required by current Jetpack)

## Requirements

- JDK 17 or newer
- Android SDK platform 37 and build-tools 36 (targetSdk stays 36)
- `ANDROID_HOME` pointing at the SDK, or a `local.properties` file containing `sdk.dir=/path/to/sdk`

## Build and test

```bash
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`. Debug builds use Google's public AdMob test IDs.

Unit tests cover the song book, Echo scoring, star rules, recording JSON, the synthesizer envelope, and banner placement rules. They run on the JVM and do not need a device.

## AdMob IDs

Real IDs belong only in [`admob.properties`](admob.properties):

```properties
admobAppId=ca-app-pub-9241118886665900~8919527643
bannerAdUnitId=ca-app-pub-9241118886665900/6293364302
```

Release builds read those values. Debug builds ignore this file and keep Google's public test IDs. `assembleRelease` and `bundleRelease` fail with a clear message if either ID is missing or is still a Google test ID.

Ads use Google Mobile Ads SDK `play-services-ads` 25.5.0, with no mediation. That version is allowed by the Families Self-Certified Ads SDK Program (`play-services-ads` 19.0.0 or later) and compiles with this project's Kotlin 2.2.21. Every request is child-directed, limited to G-rated ads, and non-personalized. The AdMob console already caps this app at G, but it has no app-level child-directed setting, so the code tags every request. The merged manifest must not contain `com.google.android.gms.permission.AD_ID`.

## Release signing

Release builds read `keystore.properties` from the project root (it is gitignored). Copy the example and point it at a keystore you keep out of git:

```bash
cp keystore.properties.example keystore.properties
```

```properties
storeFile=kiddie-release.jks
storePassword=your-store-password
keyAlias=kiddie
keyPassword=your-key-password
```

`storeFile` is relative to the project root. If `keystore.properties` is missing, incomplete, or the keystore file is not there, `assembleRelease` still runs and produces an unsigned APK, as long as the real AdMob IDs are present. Debug builds never need a keystore. Do not commit `keystore.properties`, `.jks`, or `.keystore` files.

```bash
./gradlew assembleRelease
```

## Play Store assets

`play-assets/` holds:

- `icon-512.png` — 512×512 launcher icon, resized from the iOS app icon
- `feature-graphic-1024x500.png` — 1024×500 feature graphic using that artwork
- `phone/` — phone screenshots, when they have been captured from the debug build

Listing copy for Play Console is in `PLAY_LISTING.md`.

## Project map

| Piece | Where |
| --- | --- |
| Notes, songs, Echo, stars, recordings | `app/src/main/java/.../model` |
| Additive synth (pure Kotlin) | `app/src/main/java/.../audio/Synth.kt` |
| Low-latency playback | `ToneEngine.kt` (`AudioTrack`, 16-bit PCM) |
| On-device storage | DataStore Preferences (`DeviceStore.kt`) |
| UI | Jetpack Compose under `.../ui` |

Nunito is bundled for the wordmark and labels (SIL Open Font License, `third_party/nunito/OFL.txt`). Song emoji use the system emoji font.

## Differences from the iOS app

The music, songs, star rules, Echo levels, and recorder behavior follow the SwiftUI app. A few platform differences:

- Sound is the same partials, attack, decay, and tanh limiter, played through `AudioTrack` instead of `AVAudioEngine`.
- Stars, settings, and recordings are stored in DataStore instead of UserDefaults. The JSON shape is local to this app.
- More than one finger can play at once. The iOS gesture is a single drag.
- A saved tune can be renamed from My Songs. iOS has the same store method; the iPhone UI names a tune only when you stop recording.
- The bottom bar is a Compose capsule in the spirit of the iOS 18 tab bar, not a system `TabView`.
- Application id is `com.rabolista.kiddiexylophone` (the iOS bundle id is `com.climatechangewatch`). versionCode is 2.
- There is no link out of the app. The privacy policy URL in `PLAY_LISTING.md` is store-listing metadata only.
- Android shows a Families-compliant banner ad. The iOS app's ad behavior is separate from this port.
