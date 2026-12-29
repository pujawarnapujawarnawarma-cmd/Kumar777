# Kumar Dual Space — Work Profile implementation (Step 1)

## Architecture decision
Use Android's official Managed/Work Profile APIs as the supported isolation boundary. This is a separate Android profile managed by the OS, not an in-app virtualization container. Apps installed in that profile have separate app storage/accounts and are marked with the briefcase badge.

## What this step implements
- A dedicated `:workprofile` Android application module, isolated from the existing Kumar 777, Kumar 666, admin, and survey modules.
- A user-initiated provisioning flow using `DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE`.
- A minimal DeviceAdminReceiver that names/enables the profile after Android reports provisioning complete.
- A dedicated GitHub Actions build for this module.

## Device and user limitations
- The phone/OEM must support Android managed profiles and allow profile provisioning.
- Android owns the setup/consent screens. The app cannot silently create or hide a profile.
- The user must install WhatsApp from the Play Store inside the briefcase profile and register a second number normally.
- This module does not clone WhatsApp APK/data, copy sessions, intercept SMS, or bypass Play Integrity/account security.
- Some OEMs disable managed profiles or restrict provisioning. Build success does not prove device support.

## Acceptance checks still required
1. CI build succeeds.
2. Install on the user's Android 14 phone and confirm the OS setup screen opens.
3. Complete setup and confirm a briefcase-badged Work Profile appears.
4. Install WhatsApp from Play Store inside that profile and register a second number.
5. Confirm original WhatsApp remains signed in and both apps receive notifications.

**Status:** implementation/build validation is in progress. Do not mark Step 1 complete until CI succeeds and the user's Android 14 device passes checks 2–3.
