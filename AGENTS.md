# Notes for coding agents

This repository holds `nitro-ui-share`, a Nitro v1 native module for NitroUI. Read [CONTRIBUTING.md](CONTRIBUTING.md) for setup and commands.

- Build on `nitro-core` 1.0 (`bare` environment) and `nitro-ui-renderer`; import native APIs only from these packages.
- The spec in `package/src/Share.nitro.ts` is the source of truth. After changing it, run `bun run typecheck`, then read the generated `HybridShareSpec` in `package/nitrogen/generated/` before implementing Swift or Kotlin. Do not edit or commit generated files.
- Kotlin `Promise` is `com.margelo.nitro.core.Promise` and needs an explicit import. Swift returns `any Promise<T>` and uses `.pending()`, `.resolve(result:)` and `.reject(error:)` (the labels are required).
- Android code gets its `Activity` from the `NitroActivityInitializer` declared under `nitroUI.android.activityInitializer` in `package/package.json`.
- JavaScript runs on the UI thread. Keep synchronous calls cheap.
- After editing Swift, run `bun run typecheck:swift`; it type-checks `package/ios` against the generated specs.
- Keep `README.md` and `package/README.md` identical. Run `bun run check:package` before finishing.
- Report what you actually ran: typecheck, native build, and behavior in `example/`. Full iOS builds use Xcode 27.
