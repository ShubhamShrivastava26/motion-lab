<p align="center">
  <img src="docs/icon.png" width="128" alt="Motion Lab icon" />
</p>

<h1 align="center">Motion Lab</h1>

<p align="center">
  Tune spring and tween animations with sliders, watch them play on real UI,<br/>
  and copy the Jetpack Compose code.
</p>

<p align="center">
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84" />
  <img alt="Kotlin 2.5" src="https://img.shields.io/badge/Kotlin-2.5-7F52FF" />
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4" />
  <img alt="Material 3" src="https://img.shields.io/badge/design-Material%203-6750A4" />
</p>

---

<!-- Screen recording and screenshots go here once captured on device. -->

## What it does

Motion Lab is a small design tool for people who build Android apps. Picking `dampingRatio = 0.6f, stiffness = 380f` by rebuilding the app over and over is slow, and numbers alone don't tell you how a sheet will *feel*. Here you shape the motion with sliders and a draggable curve, see it on real components straight away, and take the code with you.

| Screen | What you can do |
| --- | --- |
| **Lab** | Switch between **spring** and **tween**. Springs get damping and stiffness sliders (stiffness on a log scale) and a live graph of position over time. Tweens get duration, delay and a cubic Bézier curve you shape by dragging its two handles. Play the result on a card, a bottom sheet, a button, a switch or a staggered list, once or on a loop. Settle time, overshoot and swings are shown as you tune. |
| **Compare** | Put any two specs side by side, from the Lab, your presets or the starters. Both previews start on the same frame, and both curves share one graph. |
| **Presets** | Starters taken from Material 3 motion tokens and Compose's own constants, plus everything you save. Tap one to open it in the Lab; delete with undo. |
| **Export** | A bottom sheet with ready-to-paste code in three shapes: the spec itself, an `animateFloatAsState` call, or an `Animatable` in a `LaunchedEffect`. Copy or share it. |

Presets are saved on the device. There are no accounts and no network calls.

## Built with

- **Kotlin 2.5** and **Jetpack Compose** (BOM 2026.12) with **Material 3**, dynamic colour and edge-to-edge
- **Navigation 3** with a `NavigationSuiteScaffold`, so phones get a bottom bar and tablets a rail
- **ViewModel + StateFlow**, collected with `collectAsStateWithLifecycle`
- **DataStore** with a **kotlinx.serialization** JSON serializer for saved presets
- **Compose animation APIs**: `Animatable`, `spring`, `tween`, `CubicBezierEasing`
- **Canvas** drawing for the graphs and the Bézier editor, with `pointerInput` drag gestures
- **JUnit 4**, **kotlinx-coroutines-test** and **Turbine** for tests; **GitHub Actions** runs tests, lint and both APK builds on every pull request
- AGP 9 with built-in Kotlin, a version catalog, and Gradle's configuration cache

## How it's put together

```
motion/   Pure Kotlin, no Android: specs, spring physics, Bézier maths, metrics, presets, code generator
app/
├── data/          Preset storage (DataStore) and the shared Workbench holding the spec being tuned
└── ui/
    ├── lab/       Lab screen, its ViewModel and the spring and tween controls
    ├── compare/   Side-by-side comparison
    ├── presets/   Starters and saved presets
    ├── export/    Code sheet and a tiny Kotlin syntax highlighter
    ├── components/ Playback engine, preview components, graphs, Bézier editor
    ├── navigation/ Navigation 3 back stack and the adaptive scaffold
    └── theme/
```

- Everything about *how a spec moves* lives in the `:motion` module, which is plain Kotlin/JVM. The physics, the curve maths and the generated code are all unit tested without an emulator.
- Single activity, one `ViewModel` per screen, no singletons. A small `AppContainer` hands out the repository and the `Workbench`; at this size a DI framework would be noise.
- The `Workbench` is a shared `StateFlow`. Opening a preset on the Presets tab, or tweaking a slider in the Lab, shows up live in Compare.

## The interesting parts

**Graphs that match what Compose plays.** The spring graph isn't a guess: `SpringPhysics` solves the damped harmonic oscillator in closed form for the under-damped, critically damped and over-damped cases, the same model Compose's `spring()` uses. Settle time, peak overshoot (`e^(−πζ/√(1−ζ²))`) and the number of visible swings come from the same maths. The Bézier side uses Newton's method with a bisection fallback, like `CubicBezierEasing`. See [`SpringPhysics.kt`](motion/src/main/kotlin/io/github/shubhamshrivastava26/motionlab/motion/SpringPhysics.kt).

**Animating without recomposing.** The previews read animation values inside `graphicsLayer`, `offset {}` and `drawBehind` lambdas, so a running spring only redraws; it never recomposes the screen. The graphs sample a spec once when it changes and only read the playhead clock in their draw pass.

**Sliders that feel calm.** Dragging a slider updates the numbers and the graph live but doesn't restart the preview on every frame. The preview replays once, when you let go.

**Stiffness on a log scale.** Stiffness runs from 50 to 10 000. On a linear slider everything softer than 1 000 would be squeezed into the first tenth of the track, so the slider maps onto a log scale and rounds to values a person would type (380, 1 400).

**Code people would keep.** The generator uses Compose's named constants when values match (`Spring.DampingRatioMediumBouncy`, `FastOutSlowInEasing`), labels Material 3 easing tokens in a comment, names the spec after your preset (`snappyCardSpec`), and only imports what the snippet uses. See [`ComposeCodeGenerator.kt`](motion/src/main/kotlin/io/github/shubhamshrivastava26/motionlab/motion/ComposeCodeGenerator.kt).

## Getting started

Requirements: a recent Android Studio with JDK 17 or later, and a device or emulator on Android 8.0 or later.

1. Clone the repo and open the project folder in Android Studio.
2. Run the **app** configuration.
3. Run the tests from the command line:

```bash
./gradlew :motion:test :app:testDebugUnitTest
```

## Accessibility

Sliders announce their value and a plain description ("0.6f, Bouncy"). The Bézier editor and graphs have content descriptions with their numbers, icon buttons have labels, and touch targets for curve handles are larger than the handles themselves. The Lab says so when system animations are turned off, because every preview would otherwise jump straight to the end.

## Roadmap

- Screen recording and screenshots in this README
- Keyframe specs, and `animateContentSize` and shared-element previews
- Import and export presets as JSON to share with a team
- Palettes from Palette Lab and gradients from Mesh Studio as preview backgrounds, tying the three apps together

---

Designed and built by Kumar Shubham.
