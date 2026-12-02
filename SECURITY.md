# Security policy

These packages are early (`0.x`). Only the latest published version and the current `main` branch receive fixes.

## Report a vulnerability privately

Use [GitHub private vulnerability reporting](https://github.com/DewXIT/nitro-ui-share/security/advisories/new). Include the affected package and version, a minimal reproduction, the likely impact and a suggested fix if you have one. Do not post exploitable details in a public issue or pull request before a fix is available. There is no bounty program or guaranteed response time.

Do not include real clipboard contents, tokens, passwords or personal data in a report. Use invented values.

## Scope

In scope: clipboard data exposure (for example, the `sensitive` option not taking effect), content leaking through the share sheet, crashes triggered by app-supplied input, and supply-chain issues in the published packages.

Out of scope: issues in NitroUI, Nitro, iOS or Android themselves. Report those to Margelo, Apple or Google.
