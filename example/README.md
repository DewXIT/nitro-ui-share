# nitro-ui-share example

A NitroUI app with an article screen that shares its link and a quote through the system share sheet. A toast shows the result.

The library is installed from `../package`. After changing it, run `bun run example:sync` from the repository root and rebuild.

```sh
bun install
bun run start                          # dev server; press a or i to build and open
bun run android --device <adb-serial>
DEVELOPER_DIR=/Applications/Xcode-27.app/Contents/Developer bun run ios --device <simulator-udid>
```

## Android share results

Check both the legacy callback on Android 14 or earlier and the chooser result on Android 15 or later.

- Tap **Share article**, then go back. Expect **Share sheet closed**.
- Pick an app, then return to the example. Expect **Selected** with the last part of the package name, even if you canceled in that app.
- Return immediately after selecting an app and repeat in split-screen mode. Both cases should show the selected app.
- Tap **Share quote** after each case. The chooser should open again.
- To check launch failure in a debug build, simulate a `SecurityException` at the first `startActivity` call. Verify the call rejects and the next tap opens the chooser.
