# Releasing

[Release Please](https://github.com/googleapis/release-please) reads [Conventional Commits](https://www.conventionalcommits.org/) on `main` and keeps a release PR open with the next version and changelog, as in Margelo's own packages.

## How a release happens

1. Merge pull requests into `main` with `feat:`, `fix:` and other conventional commit titles.
2. The **Release** workflow opens or updates a PR titled `chore: release X.Y.Z`. It bumps `package.json`, `package/package.json` and `CHANGELOG.md`.
3. A maintainer reviews and merges that PR.
4. The workflow tags `vX.Y.Z`, creates the GitHub release, runs the full CI on the tagged commit, and publishes `nitro-ui-share` to npm with provenance.

The first release is `0.1.0`. Before `1.0.0`, `feat` bumps the minor version and `fix` bumps the patch version.

If publishing fails after the tag exists, fix the cause and run **Release** manually with `release_tag` set to the existing tag. A version already on npm is skipped.

## Prereleases

To publish `0.2.0-alpha.0` and so on under the `alpha` dist-tag, add these to the `"."` entry in `release-please-config.json`:

```json
"prerelease": true,
"prerelease-type": "alpha",
"versioning": "prerelease"
```

The publish step uses the prerelease identifier (`alpha`, `beta`, `rc`) as the npm dist-tag, so `npm install nitro-ui-share` keeps resolving the last stable version.

## One-time setup

### GitHub

- **Actions may create pull requests:** Release Please opens its PR with the workflow token. Allow it under the organization's and this repository's **Settings → Actions → General → Workflow permissions**, or add a `RELEASE_PLEASE_TOKEN` secret.
- **Optional `RELEASE_PLEASE_TOKEN` secret:** a fine-grained token with contents, pull requests and issues write access to this repository. With it, CI also runs on the release PR.
- **Optional `IOS_RUNNER` variable:** a runner label with Xcode 27 enables the iOS build in CI. Set `XCODE_27_DEVELOPER_DIR` if Xcode 27 is not at `/Applications/Xcode-27.app`.

### npm trusted publishing

Releases publish through [npm trusted publishing](https://docs.npmjs.com/trusted-publishers) (OIDC), so no long-lived npm token stays in the repository. npm can add a trusted publisher only to a package that already exists:

1. **First release only:** add an `NPM_TOKEN` repository secret (a granular npm token that can publish new packages), then merge the first release PR.
2. On npmjs.com, open `nitro-ui-share` → **Settings → Trusted publishing → GitHub Actions**, with organization `DewXIT`, repository `nitro-ui-share`, workflow `release.yml` and environment `npm`.
3. Delete the `NPM_TOKEN` secret and revoke the token. Later releases authenticate with OIDC only.

## Upgrading NitroUI

`nitro-core`, `nitrogen` and the NitroUI SDK are released in lockstep:

1. Set `nitro-core` and `nitrogen` in the root `package.json` to the versions the new `nitro-ui-cli` depends on (`npm view nitro-ui-cli@<version> dependencies`).
2. Update the `nitro-ui-*` versions in `example/package.json`.
3. Run `bun install`, `bun run typecheck`, `bun run example:sync`, and build and run the example on both platforms.
