# nitro-ui-share example

A NitroUI app whose screen calls every `Share` API and prints the result. CI builds it for Android on every pull request.

It installs the library with a `file:../package` dependency, which Bun copies at install time. After changing the library, run `bun run example:sync` from the repository root and rebuild.

```sh
bun install
bun run start                          # dev server; press a or i to build and open
bun run android --device <adb-serial>
DEVELOPER_DIR=/Applications/Xcode-27.app/Contents/Developer bun run ios --device <simulator-udid>
```

## What to check

| Button | Expected status line |
| --- | --- |
| `share(text + url)` / `share(text)` | the share sheet opens; iOS reports `completed` or `dismissed`, Android `presented` |
| `share({}) → should reject` | `Error: ... Share.share needs text or url.` |
| `share(bad url) → should reject` | `Error: ... not a url is not a valid URL.` |

After a Fast Refresh, NitroUI 0.2.1 can stop delivering taps. Relaunch the app if nothing reacts.
