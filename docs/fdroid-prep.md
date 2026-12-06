# F-Droid Status

Updated: 2026-12-06

Codex prepared the operator-approved release, published its source and APK,
and verified CI, download identity and local F-Droid reproducibility. The
operator performed the trainer rides, reviewed the text/images and executed
Codex's signing helper with the existing protected release key.

## Current Release: 1.0.6

Android **1.0.6 / code 10** was published on GitHub on **6 December 2026**.
It fixes complete-timeline FIT retention and save-location recovery, and adds
optional distance correction with whole-metre comparison, direct factor entry
and a dynamic example. The [changelog](../CHANGELOG.md) and
[user guide](user-guide/getting-started.md) explain the changes and upgrade path.

- [GitHub Release](https://github.com/Ewoc2026/ewoc/releases/tag/v1.0.6).
- [Signed reference APK](https://github.com/Ewoc2026/ewoc/releases/download/v1.0.6/ewoc-1.0.6-rb.apk).
- Immutable tag: `v1.0.6`.
- APK source: `3bcebe0930b5b6e221c870b04e398f8e24ae29fb`.
- APK SHA-256: `23ee6e24e82363c86e6bd10ab2d4f0cbae836036b6a3d9cff72054255e551e21`.

[PR #8](https://github.com/Ewoc2026/ewoc/pull/8) is merged. PR, branch, merge and
[tag checks](https://github.com/Ewoc2026/ewoc/actions/runs/47624722958) passed.
The 21 PR instrumentation cases passed without retries. Codex verified that
merged main and the tagged APK source have identical source trees. Later
status-documentation commits do not move the release tag or replace the APK.

Two isolated local fdroidserver 2.4.5 builds on Python 3.11.17 produced identical
unsigned APKs. Signing preserved alignment and the existing certificate.
Signature copying onto the second build reproduced the signed bytes exactly.
After publication, a third local build fetched the public source and release
URL, passed source scanning, reference comparison and the allowed-signer check.
Codex also downloaded the published APK anonymously and verified byte identity
and its signature. These are local build checks, not F-Droid production results.

## F-Droid Distribution: Pending for 1.0.6

At the **6 December 10:02 Europe/Helsinki** check, upstream metadata and the
[package catalogue](https://f-droid.org/packages/io.github.ewoc2026.ewoc/)
still list **1.0.5 / code 9**. No open Ewoc update MR was found. Version 1.0.6
is not yet available through F-Droid.

`AutoUpdateMode: Version` and `UpdateCheckMode: Tags` remain enabled. Codex ran
the normal tag update locally: it generated the exact version 10 recipe and
metadata lint passed. No manual metadata submission is needed at this point.
The [metadata draft](fdroiddata-metadata-draft.yml) records that verified recipe
while retaining earlier build entries; it does not change upstream metadata.
The remaining milestones are the automatic update MR, metadata integration,
production build and catalogue/download availability.

No F-Droid client installation or new physical-device ride was performed in
this release-publication round. The prior candidate validation and its trainer
coverage remain documented in the changelog. No local monitoring is running.

## Previous Release: 1.0.5

- Application ID: `io.github.ewoc2026.ewoc`.
- License: `GPL-3.0-or-later`.
- Source: <https://github.com/Ewoc2026/ewoc>.
- Issues: <https://github.com/Ewoc2026/ewoc/issues>.
- GitHub and F-Droid Android version: `1.0.5` / code `9`.
- Release: <https://github.com/Ewoc2026/ewoc/releases/tag/v1.0.5>.
- Reference APK: <https://github.com/Ewoc2026/ewoc/releases/download/v1.0.5/ewoc-1.0.5-rb.apk>.
- Source tag: `v1.0.5`.
- Source commit: `d7369f8d176bd3949da554f65900807a166a87a9`.
- Reference APK SHA-256:
  `5fd70df728bdaedccee23ac3fe80330c0cf1ad3719c531a7e21c7ce6c40a8baa`.

## Previous 1.0.5 Distribution Verification

Android `1.0.5` / code `9` adds recovery from malformed workout-format
fields, FIT destination-opening failures, and inaccessible stored workout
documents during startup. It also includes the About feedback changes already
merged into public main. No desktop release or trainer-control change is part
of this release. Existing screenshots remain applicable to the unchanged main
riding experience.

The published download matches the prepared APK byte-for-byte and retains the
existing release certificate. The [tag checks](https://github.com/Ewoc2026/ewoc/actions/runs/44517084367)
passed. A local fdroidserver 2.4.5 build on Python 3.11.17 used the public source
and published `Binaries` URL, passed source scanning, reproduced the prepared
unsigned APK, and passed the signed-reference comparison and allowed-signer
check. This is local build evidence, not an F-Droid production-server result.

F-Droid's automatic [MR !58232](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/58232)
merged on 20 November with the exact verified version 9 recipe. At the
24 November 03:10 Europe/Helsinki check, the
[package catalogue](https://f-droid.org/packages/io.github.ewoc2026.ewoc/)
suggests `1.0.5` / code `9`, added on 23 November. The
[production log](https://f-droid.org/repo/io.github.ewoc2026.ewoc_9.log.gz)
confirms successful building from the source commit above, comparison against
the GitHub APK and acceptance of the expected signer.

The [F-Droid APK](https://f-droid.org/repo/io.github.ewoc2026.ewoc_9.apk) is
byte-identical to the prepared signed package and matches the previously
verified GitHub download hash. Static inspection confirms its version and
valid signature. Distribution is verified; no F-Droid client installation or
trainer ride was performed in this status-only check. Earlier runtime limits
remain unchanged.

The immutable 1.0.5 tag and its published APK remain unchanged. The metadata
draft now adds the verified 1.0.6 recipe while preserving the 1.0.5 build entry.

## Packaging Contract

- The Android app has no active Google Play Billing, Health Connect, Firebase,
  Crashlytics, analytics, advertising or backend-upload dependency.
- The release manifest does not declare `INTERNET` or `ACCESS_NETWORK_STATE`.
- Documentation and feedback destinations open only after a user action.
- Bluetooth permissions support FTMS trainers and heart-rate sensors.
- Workout, session, settings and FIT files remain local unless shared.
- Unsigned release assembly works without private signing variables.
- Append new fdroiddata build entries; preserve published history.
- Use `subdir: app`, `gradle: [yes]`, `AutoUpdateMode: Version`, and
  `UpdateCheckMode: Tags`.
- Developer-signed reference APKs must come from the fdroidserver-built
  unsigned output and use `apksigner --alignment-preserved true`.
- Verify signature-copy reproducibility against a separately built output.
- Expected signing certificate SHA-256:
  `4c916c9c69984f8aa9313838ca8cd7f8938af62500b6e85afb5e1afba5451e63`.

The [release checklist](release-checklist.md) owns commands and recovery notes.
Historical releases and device validation remain in Git and fdroiddata history.
