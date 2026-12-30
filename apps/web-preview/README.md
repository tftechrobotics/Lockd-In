# Live web preview

Runs the Android app's real screens (Compose) in a browser, for design review. `prepare.py` copies `ui/`, `engine/` and
`state/` from `apps/android`; small stand-ins in `src/wasmJsMain/kotlin/{shim,standin}` replace Android and the network.
It shows layout, taps and animation. It does **not** show that blocking, notifications, audio or permissions work.

Build: `python3 prepare.py && gradle wasmJsBrowserDistribution` (JDK 17+, Gradle 8.14) → `build/dist/wasmJs/productionExecutable`.
Web pages: `node web-pages.mjs <out>`. Page states: `Scenes.kt`. Used by the "Lockd In page review" artifact.
