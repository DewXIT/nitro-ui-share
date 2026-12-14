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
  console.log('Selected activity:', result.activityType)
}
```

`share()` rejects when you pass neither `text` nor `url`, or when `url` is not a valid URL with a scheme such as `https:`.

## Result

| `status` | Meaning | Platform |
| --- | --- | --- |
| `completed` | The activity finished on iOS, or the user picked an app on Android. `activityType` identifies the target. | iOS, Android |
| `dismissed` | The sheet closed without a completed activity on iOS or a reported app selection on Android. | iOS, Android |
| `presented` | Retained in the type for compatibility. Android now waits for a result instead of returning this status when the sheet opens. | |

Call `share()` from the foreground on Android. `activityType` is the package name of the selected app. After the chooser returns and your app is active, the library waits up to 300 ms for a pending selection. If the host activity is destroyed, it reports the result available at that point. The chooser's Copy action can return `dismissed`. Calling `share()` again while a sheet is open rejects.

On iPad, the sheet opens as a popover centered on the top view controller.

On Android, `title` sets the subject in apps that read `EXTRA_SUBJECT`, such as email.

## Compatibility

The example app uses NitroUI SDK `0.6.1`. The library uses your app's `nitro-core` (Nitro v1, `bare` environment) as a peer dependency.

## Related

More NitroUI modules from [DewXIT](https://dewxit.com): [`nitro-ui-haptics`](https://github.com/DewXIT/nitro-ui-haptics) · [`nitro-ui-clipboard`](https://github.com/DewXIT/nitro-ui-clipboard).

## Contributing

Bug reports and pull requests are welcome. See [CONTRIBUTING.md](https://github.com/DewXIT/nitro-ui-share/blob/main/CONTRIBUTING.md). The [`example/`](https://github.com/DewXIT/nitro-ui-share/tree/main/example) app shows every API in a realistic screen.

## License

[MIT](LICENSE) © [DewXIT](https://dewxit.com) Marcin Falkowski
