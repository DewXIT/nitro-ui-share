# Contributing

Contributions are welcome: bug reports with a reproduction, fixes and documentation. English and Polish reports are both fine. For an API change, open an issue first and describe the problem and the proposed API.

## Repository layout

| Path | Contents |
| --- | --- |
| `package/` | The npm package: `src/Share.nitro.ts` spec, `ios/` Swift, `android/` Kotlin, `nitro.json`, `Package.swift` |
| `example/` | A NitroUI app that calls every API. It has its own lockfile. |
| `scripts/` | Release preflight |
| `.github/workflows` | CI and releases |

## Set up

You need [Bun](https://bun.sh) 1.4.5 or newer and Node 22.13 or newer. For native builds:

- **Android:** JDK 17, Android SDK 36, NDK `29.0.14206865`, CMake 3.22.1 and Ninja, with `ANDROID_HOME` set.
- **iOS:** an Apple Silicon Mac with Xcode 27. You can keep an older Xcode as the default and prefix iOS commands with `DEVELOPER_DIR=/Applications/Xcode-27.app/Contents/Developer`.

> The NitroUI Android build fails when the project path contains a space. Clone into a path without spaces.

```sh
bun install            # workspace tools: nitro-core, nitrogen, TypeScript
bun run typecheck      # generates bindings and type-checks the package
bun run typecheck:swift # type-checks package/ios with any Xcode 26+ (after typecheck)
bun run check:package  # checks what `npm publish` would ship
bun run example:sync   # installs the package into the example app
```

## Run the example

```sh
cd example
bun run start                                    # dev server
bun run android --device <adb-serial>            # or press `a` in the dev server
DEVELOPER_DIR=/Applications/Xcode-27.app/Contents/Developer bun run ios --device <simulator-udid>
```

On an Android emulator, if the app cannot reach `localhost:8081`, pick the dev server under **Nearby** in the dev launcher.

## Make a change

1. Create a branch for one focused change.
2. Edit the spec in `package/src/Share.nitro.ts` first, then run `bun run typecheck` to regenerate bindings. Implement the generated Swift and Kotlin specs in `package/ios/` and `package/android/`.
3. Keep calls on the main thread cheap. Use a `Promise` for anything that waits on the user or the system.
4. Update `README.md` for behavior or platform changes, then copy it to `package/README.md` (the preflight checks they match).
5. Run the checks above and exercise the change in `example/` on each platform you can.
6. Open a pull request. Say which platforms you ran it on and what you saw. A typecheck or build alone is not proof that the feature works.

### Commit messages

Releases are generated from [Conventional Commits](https://www.conventionalcommits.org/):

```
feat: add an onChange listener
fix: handle an empty clipboard on Android 9
docs: explain the iOS paste prompt
```

`feat` and `fix` appear in the changelog and trigger a release. `feat!` or a `BREAKING CHANGE:` footer marks a breaking change.

## Code of conduct and license

Follow the [code of conduct](CODE_OF_CONDUCT.md). Report security issues as described in [SECURITY.md](SECURITY.md), not in public issues. Contributions are made under the [MIT license](LICENSE).
