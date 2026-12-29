# Security and license audit — Kumar Dual Space linked-device helper

Date: 2026-12-29
Branch: dual-space-linked-device

## Scope and findings

- Reviewed the helper Android manifest, activity, device-admin receiver, and device-admin policy XML.
- The manifest declares no SMS, contacts, phone, storage, accessibility, overlay, package-install, or network permissions.
- `android:allowBackup="false"` is set on the application.
- The only receiver is protected by `android.permission.BIND_DEVICE_ADMIN`; its policy XML requests no device-admin policies.
- The app uses Android's public managed-profile provisioning flow. It does not read, copy, export, or transmit WhatsApp private app data, SMS, credentials, or QR contents.
- Work Profile creation is user-initiated and subject to Android/device policy support.
- WhatsApp companion linking is the official linked-device flow and links the same account; it is not a second independent account.

## CI correction

The first helper workflow failed before Gradle ran because the Android SDK setup action requested the obsolete SDK package `tools`. The workflow now requests only `platform-tools`, `platforms;android-35`, and `build-tools;35.0.0`.

## License / redistribution status

- This helper's own source is maintained in the Kumar777 repository; no third-party virtualization engine is packaged by this helper.
- The separate BlackBoxReborn evaluation source is NOT included in this helper and must not be redistributed as part of a Kumar release until its exact license files and all bundled third-party notices are reconciled. Its README/LICENSE licensing statements were previously found inconsistent; treat redistribution as blocked pending legal review.
- This audit is a technical inventory, not legal advice or a certification.

## Remaining validation

- A successful CI build and installation test on Android 14 are still required.
- Work Profile provisioning is OEM/device-policy dependent and cannot be guaranteed on every phone.
