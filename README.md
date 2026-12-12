# nitro-ui-share

[![npm](https://img.shields.io/npm/v/nitro-ui-share?cacheSeconds=3600)](https://www.npmjs.com/package/nitro-ui-share)
[![CI](https://github.com/DewXIT/nitro-ui-share/actions/workflows/ci.yml/badge.svg)](https://github.com/DewXIT/nitro-ui-share/actions/workflows/ci.yml)
[![license: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

Open the native share sheet in [NitroUI](https://github.com/margelo/nitro-ui) apps on iOS and Android.

<table>
  <tr>
    <th>iOS</th>
    <th>Android</th>
  </tr>
  <tr>
    <td><img src="https://raw.githubusercontent.com/DewXIT/nitro-ui-share/main/.github/assets/demo-ios.gif" width="280" alt="Share demo on iOS"></td>
    <td><img src="https://raw.githubusercontent.com/DewXIT/nitro-ui-share/main/.github/assets/demo-android.gif" width="280" alt="Share demo on Android"></td>
  </tr>
</table>

## Install

```sh
bun add nitro-ui-share
bun run nitro-ui prepare
```

Then rebuild the native app.

## Use

```tsx
import { Share } from 'nitro-ui-share'

const result = await Share.share({
  text: 'Field notes from today',
  url: 'https://example.com/notes/42',
  title: 'Field notes', // Android: email subject (and chooser title before Android 10)
})

if (result.status === 'completed') {
  console.log('Shared via', result.activityType)
}
```

`share()` rejects when you pass neither `text` nor `url`, or when `url` is not a valid URL with a scheme such as `https:`.

## Result

| `status` | Meaning | Platform |
| --- | --- | --- |
| `completed` | The user picked a target. `activityType` names it: an activity type on iOS, a package name on Android. | iOS, Android |
| `dismissed` | The user closed the sheet without picking a target. | iOS, Android |
| `presented` | No longer returned. Kept in the type so existing code compiles. | |

On Android, `completed` means an app was picked from the chooser. Android doesn't report whether the user then sent anything. The promise resolves when your app is back in front, after the chooser or the picked app closes. Calling `share()` again while a sheet is open rejects.

On iPad, the sheet opens as a popover centered on the top view controller.

On Android, `title` sets the subject in apps that read `EXTRA_SUBJECT`, such as email.

## Compatibility

- NitroUI SDK `0.2.x` with `nitro-core` `1.0.0-alpha` (Nitro v1, `bare` environment). `nitro-core` is a peer dependency, so the library follows the SDK version your app uses.

## Related

More NitroUI modules from [DewXIT](https://dewxit.com): [`nitro-ui-haptics`](https://github.com/DewXIT/nitro-ui-haptics) · [`nitro-ui-clipboard`](https://github.com/DewXIT/nitro-ui-clipboard).

## Contributing

Bug reports and pull requests are welcome. See [CONTRIBUTING.md](https://github.com/DewXIT/nitro-ui-share/blob/main/CONTRIBUTING.md). The [`example/`](https://github.com/DewXIT/nitro-ui-share/tree/main/example) app shows every API in a realistic screen.

## License

[MIT](LICENSE) © [DewXIT](https://dewxit.com) Marcin Falkowski
