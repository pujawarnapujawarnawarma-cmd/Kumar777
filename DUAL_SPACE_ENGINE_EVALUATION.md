# Kumar 777 — Dual Space engine evaluation

## Current status

This branch is an isolated evaluation branch. The existing Kumar 777 and Kumar 666 modules are not changed.

The previous `:dualspacelite` module is only a launcher and does not provide isolated app data. The `:workprofile` module starts Android's managed-profile setup and is not an in-app virtualization engine.

## Candidate reviewed

Candidate repository: https://github.com/fdavids77/BlackBoxReborn

The candidate README claims Android 14+ compatibility and reports that an already-registered WhatsApp account can run in its virtual environment. It also documents a limitation with WhatsApp companion linking. These are upstream claims, not tests performed on Kumar 777 or on the target device.

## Blocking checks before integration

1. Verify the candidate's actual source history and upstream provenance.
2. Resolve the licensing inconsistency: its README advertises GPL-3.0 while the checked-in LICENSE begins with Apache License 2.0. Do not copy or redistribute its code/APK until the applicable license is confirmed.
3. Build the candidate independently and inspect the resulting APK, native libraries, permissions, and dependencies.
4. Test on the target Android 14 device with a separate WhatsApp account. Confirm the original WhatsApp data remains untouched, app data is isolated, and reboot/update behavior is stable.
5. Only after those checks, adapt the host UI and package identity for Kumar 777 in this branch.

## Release rule

Do not label a launcher, profile helper, or untested upstream APK as a finished Kumar 777 Dual Space clone. A release is ready only after the isolated WhatsApp instance has been installed and tested on a real Android 14 device.
