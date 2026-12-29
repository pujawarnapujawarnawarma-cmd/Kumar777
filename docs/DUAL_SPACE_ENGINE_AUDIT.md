# Dual Space engine evaluation — integration gate

Date: 2026-12-29

## Current Kumar module status

`dualspacelite` is currently an app catalogue/launcher. Its `MainActivity` calls
`PackageManager.queryIntentActivities()` and starts the original package's
launcher intent. It does not import an APK into a virtual runtime, create a
second app identity, or isolate the app's private data. It must not be shipped
or described as a cloning engine in this state.

The `workprofile` module provisions an Android-managed profile. That is a
separate Android feature and is not the requested in-app virtualization.

## Candidate evaluated

- Repository: https://github.com/ISEKHON/VirtualApp
- Pinned upstream revision: `b3c634ad7941765df3da84a207aca94b7861afae`
- Upstream license file: Apache License 2.0.
- Upstream project warning: highly unstable, active development, not recommended
  for production use.
- Upstream architecture is a full host app plus `:lib` engine, JNI/native
  libraries, app-plugin infrastructure and launcher components. This is not a
  small Android library that can safely be added as one Gradle dependency.
- Upstream build baseline: Gradle 7.5 / Android Gradle Plugin 7.4.2-era setup,
  compile SDK 34, Java 8, NDK 21.4.7075529, legacy Android Support libraries.
  Kumar's existing modules use a newer Gradle/Android setup and Java 17.
  A direct merge would create dependency, plugin, manifest, SDK and native-build
  conflicts; isolate the engine first.

## Material limitations for the requested Android 14 device

Upstream documentation records:
- Xposed/Epic/SandHook are disabled or incompatible on Android 14+.
- Hidden API bypass can fail on Android 15/16.
- Background activity launch restrictions can prevent launches.
- Certificate parsing can fall back to a fake signature; apps doing strict
  signature verification (including some banking/GMS apps) may refuse to run.
- Cloned processes use the host app's SELinux context; some storage/vendor
  operations may fail.
- GMS push token relay (FCM/GCM) is not implemented; Google Maps proxy support
  is absent.
- Play Integrity is not bypassed. No attempt will be made to bypass it.
- The upstream's documented Android 14 physical test device is a Xiaomi Redmi
  Snapdragon 695 / MIUI configuration; this does not establish compatibility
  with every Android 14 phone or with WhatsApp.

## Safe integration plan

1. Keep this engine isolated in a dedicated module/branch until it builds.
2. Preserve the pinned upstream revision and its Apache-2.0 license/attribution.
3. First produce an arm64 debug build and test a benign sample APK.
4. Verify import, virtual launch (not the original launcher intent), two
   independent data stores, restart persistence, removal, and crash handling.
5. Separately test permissions, notifications, storage, camera and lifecycle.
6. Evaluate WhatsApp only after the sample-app gate passes. Registration,
   Play Integrity, and FCM behavior must be reported honestly; do not copy
   private session data, intercept SMS, spoof signatures, or bypass account
   security.

## Release gate

No APK is to be labelled a working Dual Space clone until the above virtual
execution and independent-data tests pass on a real Android 14 device. A
successful Work Profile setup or a launcher-only build does not satisfy this
gate.
