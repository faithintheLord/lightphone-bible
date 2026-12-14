# Light SDK readiness review

## Current upgrade — December 4, 2026

Bible 1.0.0 (version code 1) under package `com.faithinthelord.bible` targets official [SDK v0.2.14](https://github.com/lightphone/light-sdk/releases/tag/v0.2.14), commit `c7ba06f0f8017041fa3dd5c54410a32d36e59c62`, with unmodified SDK sources. The migration reviews the [changes since v0.2.10](https://github.com/lightphone/light-sdk/compare/v0.2.10...v0.2.14) relevant to the app, its build wiring, metadata, and submission flow. This is a compatibility review, not a fresh security certification or a repeat of the historical file-by-file audit below.

- Root `gradle.properties` must declare `sdkVersion=0.2.14`. Light [uses this field to select its builder image](https://github.com/lightphone/light-sdk/blob/v0.2.14/docs/repo/README.md#required-files); updating the submodule alone is insufficient.
- The local version catalog must match the SDK, including Tool Manager `v0.0.21` from JitPack (`com.github.lightphone.light-tool-manager:*`), Light keyboard `v0.0.21`, and media3 aliases. Compile SDK 36, minimum/target SDK 34, JDK 17, Kotlin 2.3.20, and AGP 8.12.3 remain unchanged.
- Tool ID changed from reserved `com.lightphone.bible` to owned `com.faithinthelord.bible`. Kotlin packages, launch scripts, and listing docs follow the new ID. This is a new Dashboard tool; `versionCode` resets to 1.
- Between 0.2.10 and 0.2.14 the SDK added audio/player helpers, WAV/MP3 asset allowlisting, Tool Manager USB tether status, and related demo updates. Bible does not use detached audio, DASH, alerts, NFC, or camera capabilities; no app API migrations were required for those additions.
- Production metadata must target `com.lightos`; the emulator launch script already supplies the alternate-server opt-in for temporary emulator builds.

Tests, lint, debug assembly, extracted-source release, final-commit CI, and runtime results are recorded in [SUBMISSION.md](../SUBMISSION.md). Light's signed build and physical-device testing remain separate requirements.

## Historical review — November 23, 2026 (SDK 0.2.10)

Bible previously targeted SDK v0.2.10 while still using reserved package `com.lightphone.bible`. That candidate documented the reserved-ID policy and keyboard changes; it does not validate the current package or SDK pin.

## Historical review — October 16, 2026 (SDK 0.2.0)

The following records describe the original SDK 0.2.0 migration and do not establish validation of SDK 0.2.14.

### Versions reviewed

- Previous application SDK: 0.0.9, commit `ef859bff63a123a44339be058dd33474ae5cfb90`, with a local context-access patch.
- Official release selected for that migration: [v0.2.0](https://github.com/lightphone/light-sdk/tree/v0.2.0), commit `0577efca9bde782fbfd37309adcf78aa4d5b29df`.

### App changes in the 0.2.0 migration

- Replace patched Android context exposure with official `SealedLightContext.readAsset`.
- Use the current `LightJobResult` constructors and handle SDK 0.2.0's job-input string representation.
- Update dependency catalog and Android minimum/target to SDK defaults (compile 36, minimum/target 34, JDK 17).
- Resolve keyboard through the SDK's pinned public JitPack coordinate; remove locally patched keyboard composite build.
- Commit production server `com.lightos`; keep emulator settings temporary and local.
- Place source in `tool/`, with metadata and an independently extractable build script.

### Notes for reviewers

The tool metadata declares internet and network-state access. Standard SDK manifests contribute additional permissions for shared SDK functionality; inspect the merged release manifest, rather than assuming the metadata list is the entire APK list. The app does not invoke camera, location, microphone, or push features.
