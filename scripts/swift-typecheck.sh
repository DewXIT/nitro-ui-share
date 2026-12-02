#!/usr/bin/env bash
# Type-checks package/ios/*.swift against the nitrogen-generated specs and the iOS
# simulator SDK. NitroModules is replaced by stand-ins (scripts/swift-typecheck/), so
# this runs with any Xcode 26+, while a full build needs the Xcode 27 that NitroUI uses.
# Run `bun run specs` first.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
gen="$root/package/nitrogen/generated/apple/swift"
[ -d "$gen" ] || { echo "Missing $gen. Run bun run specs first." >&2; exit 1; }

work="$(mktemp -d "${TMPDIR:-/tmp}/swift-typecheck.XXXXXX")"
cleanup() {
  case "${work:?}" in
    "${TMPDIR:-/tmp}"/swift-typecheck.*) rm -r -- "$work" ;;
  esac
}
trap cleanup EXIT
cp "$root/scripts/swift-typecheck/NitroModules.swift" "$work/"

strip() {
  sed -E \
    -e '/^[[:space:]]*(public |internal )?import (NitroModules|CxxStdlib|Nitro[A-Za-z]*AppleCxx)$/d' \
    -e 's/@_expose\(Cxx\)//' \
    -e '/@_spi\(NitroCxx\)/,/^  }$/d' \
    "$1"
}

for file in "$gen"/*.swift; do
  case "$(basename "$file")" in
    *_cxx.swift|Promise_*.swift) continue ;;
  esac
  strip "$file" > "$work/gen_$(basename "$file")"
done

# The spec base class keeps a weak reference to its C++ wrapper.
for spec in $(grep -ho 'Hybrid[A-Za-z]*Spec_cxx' "$gen"/Hybrid*Spec.swift | sort -u); do
  printf 'public final class %s {\n  public init(_ value: any %s) {}\n}\n' "$spec" "${spec%_cxx}" > "$work/stub_$spec.swift"
done

# One `.pending()` per promised type, like the generated Promise bridges.
{ grep -ho 'Promise<[^>]*>' "$root"/package/ios/*.swift || true; } | sort -u | while read -r promise; do
  type="${promise#Promise<}"
  type="${type%>}"
  printf 'extension Promise<%s> where Self == StubPromise<%s> {\n  public static func pending() -> Self { StubPromise<%s>() }\n}\n' "$type" "$type" "$type"
done > "$work/stub_promises.swift"

for file in "$root"/package/ios/*.swift; do
  strip "$file" > "$work/src_$(basename "$file")"
done

xcrun --sdk iphonesimulator swiftc -typecheck \
  -target arm64-apple-ios16.0-simulator \
  -swift-version 5 \
  -enable-upcoming-feature InternalImportsByDefault \
  -enable-upcoming-feature MemberImportVisibility \
  -warnings-as-errors \
  "$work"/*.swift
echo "Swift sources type-check against the generated specs."
