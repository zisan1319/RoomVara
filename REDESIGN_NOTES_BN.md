# Room Vara v1.5 UI Redesign

- Home dashboard redesigned with a deep green theme, owner panel, balance panel, due/paid summary, four room cards in a 2-column layout, and bottom navigation.
- Existing Room Vara application ID and SQLite database name/schema/version are unchanged to preserve existing on-device data when installed as an update over the same app signing identity.
- Existing PIN preferences, room records, tenant profiles/documents, payments, reminders, backup/restore, PDF and print code are retained.
- Version metadata updated to 1.5 (versionCode 6).

Important: The ZIP is source code, not a verified APK. Build with the included GitHub Actions workflow. A same-app update must be signed with the same signing key; uninstalling the old app or installing a differently signed package can remove/prevent access to old local data. Create a backup before updating.
