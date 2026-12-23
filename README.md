# NOVA

A private two-person Android messaging app prototype.

## Build
GitHub Actions builds a debug APK on every push to `main`. Download it from the workflow run's Artifacts section.

## Current status
This first scaffold contains the Android chat interface and local preview behavior only. It does **not** send messages between devices yet. A private backend, authentication, access rules, media storage and push notifications must be configured before real messaging is enabled. Never put a shared admin/service secret in the APK.
