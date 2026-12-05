# Light Tool Library submission

Repository: https://github.com/faithintheLord/lightphone-bible

This is a submission candidate, not a Light-approved release. Light builds, signs, and reviews the public source commit. The local unsigned APK is a validation artifact.

## Submission fields

| Field | Value |
| --- | --- |
| Tool name | Bible |
| Package | `com.faithinthelord.bible` |
| Source directory | `tool/` |
| Version | `1.0.0` (`versionCode = 1`) |
| Candidate branch | `cursor/new-tool-id-sdk-0-2-14-73e4` (use its final immutable commit when submitting) |
| SDK | `v0.2.14`, commit `c7ba06f0f8017041fa3dd5c54410a32d36e59c62` |
| Production server | `com.lightos` |
| Listing and changelog | [STORE_LISTING.md](docs/STORE_LISTING.md) |
| Privacy | [PRIVACY.md](PRIVACY.md) |
| Content notices | [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md) |
| Listing images | [Historical screenshots](docs/screenshots/README.md); refresh after candidate device testing |

Root `gradle.properties` sets `sdkVersion=0.2.14`, which [selects Light's server builder image](https://github.com/lightphone/light-sdk/blob/v0.2.14/docs/repo/README.md#required-files). The vendored SDK and local dependency catalog match that version. Because this is a new package ID, `versionCode` starts at 1.

## New Tool ID

Earlier candidates used `com.lightphone.bible`. That ID is in a [namespace reserved for Light](https://github.com/lightphone/light-sdk/blob/v0.2.14/docs/tool_metadata/README.md#id--your-tools-unique-identifier) (`*.lightphone.*` / `*.thelightphone.*`). Light asked for a new Tool ID; this candidate uses the owned package `com.faithinthelord.bible` (from the GitHub account `faithintheLord`).

Effects Warren must handle on the Dashboard:

1. Register **Submit New Tool** with package `com.faithinthelord.bible` from this repository's default branch once this PR is merged (or submit from this branch only if Light accepts a non-default ref for registration — package metadata is read from the default branch per Light's docs).
2. Treat the old `com.lightphone.bible` listing as obsolete; it cannot be reused under the reserved namespace.
3. On devices that already installed `com.lightphone.bible`, uninstall the old package before installing the new one. Saved Scripture downloads and user data do **not** migrate automatically across package IDs.

## Current candidate validation — December 4, 2026

Record results for 1.0.0 / SDK 0.2.14 / `com.faithinthelord.bible` here and in [the release test checklist](docs/TEST_CHECKLIST.md). Historical results below do not validate this candidate.

- Debug/release unit tests: **passed** locally — 38 tests each variant, 0 failures/errors (America/Chicago, Dec 4, 2026).
- Android lint + debug assembly: **passed** locally (`:tool:check :tool:assembleDebug`). Debug APK package `com.faithinthelord.bible`, `versionCode=1`, `versionName=1.0.0`, SDK meta `0.2.14`.
- SDK metadata / dependency validation (`:tool:lightSdkValidateDependencies`): **passed**; no reserved-namespace warning for the new package.
- Official source extraction and optimized unsigned ARM64 release: pending (`./scripts/verify-submission.sh`).
- GitHub Linux CI for the final candidate commit: pending after push.
- Device/emulator runtime and keyboard checks: not performed for this candidate.
- Light's server build, signed APK testing, and approval: pending.

## Historical validation — prior package / SDK pins

Earlier local validation used package `com.lightphone.bible` against SDK 0.2.0 (October 17, 2026) and later attempted SDK 0.2.10 while retaining that reserved ID. Those results and [release evidence](docs/review-evidence/release-build.json) apply only to the old package identity.

## Reviewer notes

An initial connection downloads BSB and WEB Scripture followed by BSB word mappings. This can take several minutes and many chapter requests. Downloaded chapters survive interrupted downloads, and completed translations become readable while word mappings continue. Word-study dictionaries and reading plans are bundled. Notes, bookmarks, highlights, and progress stay in local app storage; see the privacy policy for third-party download requests and system-backup behavior.

The metadata requests internet and network-state access. Inspect the candidate's merged manifest for SDK/transitive permissions. Bible does not invoke camera, microphone, location, push, or alerts features. WorkManager manages resumable background work. SDK 0.2.14 uses the external Light keyboard when available and falls back to the embedded keyboard; exercise both search and note editing paths.

## Submit through Light

Follow [Light's current submission instructions](https://github.com/lightphone/light-sdk#submitting-your-tool):

1. Merge this candidate so `tool/lighttool.toml` on the default branch declares `id = "com.faithinthelord.bible"` and `sdkVersion=0.2.14`.
2. In the [Light Dashboard](https://dashboard.thelightphone.com/), enable Developer Account → Manage Custom Tools → **Submit New Tool** with this repository URL.
3. Confirm the Dashboard shows package `com.faithinthelord.bible` (not the old reserved ID).
4. Add listing copy and at least one screenshot, then Submit Build with the final public immutable Git commit and the release notes from the listing document.
5. Inspect the server build result. A successful build produces Light's signed APK and a pending-approval version. Test that artifact on Light Phone III.
6. Resolve review feedback. Uninstall any old `com.lightphone.bible` install before installing the new package.

Preparing this candidate does not submit it to Light or establish approval.
