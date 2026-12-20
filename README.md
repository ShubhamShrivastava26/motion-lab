<p align="center">
  <img src="docs/icon.png" width="128" alt="Motion Lab icon" />
</p>

<h1 align="center">Motion Lab</h1>

<p align="center">
  Tune spring and tween animations with sliders, watch them play on real UI components,<br/>
  and export the Jetpack Compose code.
</p>

<p align="center">
  <a href="https://github.com/ShubhamShrivastava26/motion-lab/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/ShubhamShrivastava26/motion-lab/actions/workflows/ci.yml/badge.svg" /></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84" />
  <img alt="Kotlin 2.5" src="https://img.shields.io/badge/Kotlin-2.5-7F52FF" />
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4" />
  <img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-lightgrey" />
</p>

## Overview

Motion Lab is a native Android design tool for developers who build with Jetpack Compose.
Choosing `dampingRatio = 0.6f, stiffness = 380f` by rebuilding the app over and over is slow, and
numbers alone don't show how a bottom sheet will *feel*. Motion Lab lets you shape motion with
sliders and a draggable curve, see it on real components immediately, and take the code with you.

Presets are stored on the device. There are no accounts and no network calls.

## Features

| Screen | What you can do |
| --- | --- |
| **Lab** | Switch between **spring** and **tween**. Springs get damping and stiffness sliders (stiffness on a log scale) and a live graph of position over time. Tweens get duration, delay and a cubic Bézier curve shaped by dragging its two handles. Play the result on a card, a bottom sheet, a button, a switch or a staggered list, once or on a loop, with settle time, overshoot and swing count shown as you tune. |
| **Compare** | Put any two specs side by side, from the Lab, saved presets or the starters. Both previews start on the same frame and both curves share one graph. |
| **Presets** | Starters taken from Material 3 motion tokens and Compose's own constants, plus everything you save. Open one in the Lab, or delete with undo. |
| **Export** | Ready-to-paste code in three shapes: the spec itself, an `animateFloatAsState` call, or an `Animatable` in a `LaunchedEffect`. Copy or share it. |

## Architecture

```
motion/   Pure Kotlin, no Android: specs, spring physics, Bézier maths, metrics, presets, code generator
app/
├── data/          Preset storage (DataStore) and the shared Workbench holding the spec being tuned
└── ui/
    ├── lab/        Lab screen, its ViewModel and the spring and tween controls
    ├── compare/    Side-by-side comparison
    ├── presets/    Starters and saved presets
    ├── export/     Code sheet and a small Kotlin syntax highlighter
    ├── components/ Playback engine, preview components, graphs, Bézier editor
    ├── navigation/ Navigation 3 back stack and the adaptive scaffold
    └── theme/
```

- **Platform-free domain module.** Everything about *how a spec moves* lives in `:motion`, a plain Kotlin/JVM module. The physics, curve maths and generated code are unit tested without an emulator.
- **Single activity, one ViewModel per screen.** State is exposed as `StateFlow` and collected with `collectAsStateWithLifecycle`. There are no singletons.
- **Manual dependency injection.** A small `AppContainer` provides the repository and the `Workbench`. At this size a DI framework would add weight without benefit.
- **Shared working state.** The `Workbench` is a shared `StateFlow`, so opening a preset or moving a slider in the Lab is reflected live in Compare.

## Engineering notes

**Graphs that match what Compose plays.** `SpringPhysics` solves the damped harmonic oscillator
in closed form for the under-damped, critically damped and over-damped cases, the same model
Compose's `spring()` uses. Settle time, peak overshoot (`e^(−πζ/√(1−ζ²))`) and visible swing
count come from the same maths. The Bézier side uses Newton's method with a bisection fallback,
like `CubicBezierEasing`. See [`SpringPhysics.kt`](motion/src/main/kotlin/io/github/shubhamshrivastava26/motionlab/motion/SpringPhysics.kt).

**Animating without recomposing.** Previews read animation values inside `graphicsLayer`,
`offset {}` and `drawBehind` lambdas, so a running spring only redraws and never recomposes the
screen. Graphs sample a spec once when it changes and read only the playhead clock in their
draw pass.

**Calm sliders.** Dragging a slider updates the numbers and graph live without restarting the
preview on every frame. The preview replays once, on release.

**Stiffness on a log scale.** Stiffness spans 50 to 10,000. On a linear slider everything below
1,000 would be squeezed into the first tenth of the track, so the slider maps onto a log scale
and rounds to values a person would type (380, 1,400).

**Generated code worth keeping.** The generator uses Compose's named constants when values match
(`Spring.DampingRatioMediumBouncy`, `FastOutSlowInEasing`), labels Material 3 easing tokens in a
comment, names the spec after the preset (`snappyCardSpec`), and imports only what the snippet
uses. See [`ComposeCodeGenerator.kt`](motion/src/main/kotlin/io/github/shubhamshrivastava26/motionlab/motion/ComposeCodeGenerator.kt).

## Tech stack

- **Kotlin 2.5** and **Jetpack Compose** (BOM 2026.12) with **Material 3**, dynamic colour and edge-to-edge
- **Navigation 3** with `NavigationSuiteScaffold`: a bottom bar on phones and a navigation rail on tablets
- **ViewModel** and **StateFlow**
- **DataStore** with a **kotlinx.serialization** JSON serializer for saved presets
- **Compose animation APIs**: `Animatable`, `spring`, `tween`, `CubicBezierEasing`
- **Canvas** drawing for graphs and the Bézier editor, with `pointerInput` drag gestures
- **AGP 9** with built-in Kotlin, a version catalog and the configuration cache

## Getting started

Requirements: a recent Android Studio with JDK 17 or later, and a device or emulator running
Android 8.0 or later.

1. Clone the repository and open the project folder in Android Studio.
2. Run the **app** configuration.

## Testing

```sh
./gradlew :motion:test :app:testDebugUnitTest
```

Unit tests use JUnit 4, kotlinx-coroutines-test and Turbine. They cover the spring physics,
Bézier solving and code generation in `:motion`, and the ViewModels and preset serialization in
`:app`. GitHub Actions runs the tests, Android lint, and debug and release builds on every pull
request.

## Accessibility

Sliders announce their value and a plain description ("0.6f, Bouncy"). The Bézier editor and
graphs have content descriptions with their values, icon buttons are labelled, and curve handles
have touch targets larger than the handles themselves. The Lab shows a notice when system
animations are turned off, since every preview would otherwise jump straight to its end state.

## Roadmap

- Screenshots and a short screen recording in this README
- Keyframe specs, and `animateContentSize` and shared-element previews
- Import and export presets as JSON to share with a team
- Palettes from Palette Lab and gradients from Mesh Studio as preview backgrounds

## Related projects

Motion Lab is one of three design tools, one per platform:

- [**Mesh Studio**](https://github.com/ShubhamShrivastava26/mesh-studio) (iOS, SwiftUI): mesh gradients
- [**Palette Lab**](https://github.com/ShubhamShrivastava26/palette-lab) (Flutter): colour palettes and contrast checking
- **Motion Lab** (Android, Jetpack Compose): spring and tween animation tuning

## License

Released under the MIT License. See [LICENSE](LICENSE). Copyright (c) 2026 Kumar Shubham.
