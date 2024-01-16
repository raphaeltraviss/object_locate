<p align="center">
  <img src="app/src/main/res/drawable-nodpi/flavor_image.png" alt="Locate Object" width="373" />
</p>

# Locate Object

A pocket-sized metal detector for Android, powered by your phone's built-in magnetometer. Wave the phone over a surface, watch the live confidence trace, and let the app tell you when something ferrous is hiding nearby.

## Overview

Locate Object turns the magnetometer that your phone normally uses for the compass into a continuous metal-detection sensor. The app samples the 3-axis magnetic field at ~50 Hz, computes the field magnitude, compares it against an ambient baseline, and renders the result as a live graph plus a smoothed indicator showing the current reading in microtesla (µT). Every detection session can be saved to a local Room database and reviewed later from a side drawer.

Amaze your friends with your incredible magic powers!

## Usage

<p align="center">
  <img src="IMG_3180.JPG" alt="Locate Object in use" width="600" />
</p>

**Compatibility:** Android 7.0 (Nougat, API 24) and up. The phone must have a magnetometer — the manifest declares `android.hardware.sensor.compass` as required, so devices without one are filtered out at install time.

### Environment setup

You'll need:

- **Android SDK** with the platform 34 package installed (Android Studio → SDK Manager, or `sdkmanager "platforms;android-34"`)
- **JDK 17** — the project's Gradle config picks up `JAVA_HOME`. On macOS:
  ```sh
  export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
  ```
- A `local.properties` file at the repo root pointing to your SDK:
  ```
  sdk.dir=/Users/<you>/Library/Android/sdk
  ```
- `adb` on your PATH (`$ANDROID_HOME/platform-tools`)

### Build & install on a connected phone

Plug the phone in with USB debugging enabled and accept the host-key prompt, then from the repo root:

```sh
./gradlew :app:installDebug
adb shell am start -n com.skyleafdesign.locateobject/.MainActivity
```

If you have multiple devices attached, prefix `adb` commands with `-s <serial>` (find serials with `adb devices`).

### Using the app

Tap **New Detect** to start a session. The graph fills left-to-right with raw readings; the orange line and µT label track a 300 ms moving average so the number isn't twitchy. Bring metal near the back of the phone — coins, keys, hinges — and watch the trace climb. Tap **Stop Detect** to end the session. Swipe right from the left edge or tap the menu button to open the sessions drawer; tap a row to revisit any previous session.

## Theory

A magnetometer measures the strength and direction of the magnetic field at the phone's location, returning a 3-component vector (x, y, z) in microtesla. Most modern phones use a tiny **MEMS magnetoresistive sensor** — a chip whose electrical resistance changes in proportion to the local magnetic field. Three of them, oriented orthogonally, give a full 3D vector reading.

In Android, you access it through the **Sensor Framework**: get the system service (`Context.getSystemService(SENSOR_SERVICE) as SensorManager`), look up the sensor by type (`Sensor.TYPE_MAGNETIC_FIELD`), and register a `SensorEventListener` to receive `SensorEvent`s on each tick. Each event hands you a `FloatArray` of length 3 — the x, y, z components in µT.

To make readings rotation-invariant (so the value doesn't shift every time you tilt the phone), this app reduces the vector to its magnitude: `sqrt(x² + y² + z²)`. That single number is the *strength* of the local field regardless of direction.

**Why does it react to metal?** Earth's geomagnetic field is fairly uniform (~25-65 µT depending on where you are). Ferromagnetic objects — iron, steel, nickel, and most coins and structural metals — distort that field locally because they have high magnetic permeability: lines of magnetic flux concentrate through them. The phone's sensor sees the resulting bump in field strength as a spike above ambient. Stronger objects, larger objects, or objects closer to the sensor produce bigger spikes. Aluminum, copper, and gold are non-ferromagnetic and won't show up — this is a metal detector for *iron-bearing* metals, not all metals.

## Architecture

The app follows the **MVVM + repository + Hilt** pattern, classic Android Views (no Compose), single Activity hosting multiple Fragments, Room for persistence, Kotlin Coroutines + `Flow` for the reactive plumbing.

```
UI (Fragments)
   ↓
ViewModel (state + logic)
   ↓
Repository (single source of truth)
   ↓
Data sources
  ├─ Room (persisted sessions + samples)
  └─ Magnetometer (live sensor stream)
```

I use my own spring layout animations as well.

Enjoy!
