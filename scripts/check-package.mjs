#!/usr/bin/env node
// Release preflight: checks what `npm publish` would ship.
// - the package version matches the workspace version that Release Please bumps
// - README.md and LICENSE in package/ are identical to the repository root copies
// - the tarball holds exactly the files NitroUI needs, and no generated bindings
import { execFileSync } from 'node:child_process'
import { readFileSync } from 'node:fs'
import { join } from 'node:path'

const root = new URL('..', import.meta.url).pathname
const pkg = join(root, 'package')
const read = (path) => readFileSync(path, 'utf8')
const workspace = JSON.parse(read(join(root, 'package.json')))
const manifest = JSON.parse(read(join(pkg, 'package.json')))
const nitro = JSON.parse(read(join(pkg, 'nitro.json')))
const required = ['LICENSE', 'README.md', 'Package.swift', 'nitro.json', 'package.json', 'src/index.ts']
const allowedTop = new Set(['LICENSE', 'README.md', 'Package.swift', 'nitro.json', 'package.json', 'src', 'ios', 'android'])
const failures = []
const fail = (message) => failures.push(message)

if (manifest.name !== 'nitro-ui-share') fail(`package name is ${manifest.name}`)
if (manifest.version !== workspace.version) fail(`package version ${manifest.version} differs from workspace version ${workspace.version}`)
if (manifest.license !== 'MIT') fail('license must be MIT')
if (!manifest.peerDependencies?.['nitro-core']?.startsWith('>=1.')) fail('nitro-core must be a peer dependency on the 1.x line')
if (manifest.dependencies?.['nitro-core']) fail('nitro-core must not be a regular dependency; the app provides the SDK version')
if (nitro.environment !== 'bare') fail('nitro.json must use the bare environment')
if (!manifest.nitroUI?.android?.activityInitializer) fail('missing nitroUI.android.activityInitializer')
for (const file of ['README.md', 'LICENSE']) {
  if (read(join(root, file)) !== read(join(pkg, file))) fail(`package/${file} differs from ${file}; copy the root file into package/`)
}

const [report] = JSON.parse(execFileSync('npm', ['pack', '--dry-run', '--json', '--ignore-scripts'], { cwd: pkg, encoding: 'utf8' }))
const files = report.files.map((file) => file.path)
for (const file of required) if (!files.includes(file)) fail(`tarball is missing ${file}`)
for (const file of files) {
  if (!allowedTop.has(file.split('/')[0])) fail(`tarball contains unexpected ${file}`)
  if (file.includes('nitrogen/') || file.includes('node_modules/')) fail(`tarball contains generated or installed ${file}`)
}

if (failures.length > 0) {
  console.error(failures.map((line) => `FAIL ${line}`).join('\n'))
  process.exit(1)
}
console.log(`ok  ${manifest.name}@${manifest.version}  ${files.length} files, ${report.size} bytes`)
