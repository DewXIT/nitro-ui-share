# Notes for coding agents

This repository holds `nitro-ui-share`, a Nitro v1 native module for NitroUI. Read [CONTRIBUTING.md](CONTRIBUTING.md) for setup and commands.

- NitroUI is not React Native. Use `nitro-core` 1.0 (`bare` environment) and `nitro-ui-renderer`, never `react-native` or `react-native-nitro-modules`.
- The spec in `package/src/Share.nitro.ts` is the source of truth. After changing it, run `bun run typecheck`, then read the generated `HybridShareSpec` in `package/nitrogen/generated/` before implementing Swift or Kotlin. Do not edit or commit generated files.
- Kotlin `Promise` is `com.margelo.nitro.core.Promise` and needs an explicit import. Swift returns `any Promise<T>` and uses `.pending()`, `.resolve(result:)` and `.reject(error:)` (the labels are required).
- Android code gets its `Activity` from the `NitroActivityInitializer` declared under `nitroUI.android.activityInitializer` in `package/package.json`.
- JavaScript runs on the UI thread. Keep synchronous calls cheap.
- After editing Swift, run `bun run typecheck:swift`; it type-checks `package/ios` against the generated specs without Xcode 27.
- Keep `README.md` and `package/README.md` identical. Run `bun run check:package` before finishing.
- Report what you actually ran. Keep typecheck, native compile and behavior in `example/` separate. iOS needs Xcode 27; if it is unavailable, say the Swift code is uncompiled.
