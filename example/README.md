# nitro-ui-share example

A NitroUI app with an article screen that shares its link and a quote through the system share sheet. A toast shows the result.

The library is installed from `../package`. After changing it, run `bun run example:sync` from the repository root and rebuild.

```sh
bun install
bun run start                          # dev server; press a or i to build and open
bun run android --device <adb-serial>
DEVELOPER_DIR=/Applications/Xcode-27.app/Contents/Developer bun run ios --device <simulator-udid>
```
