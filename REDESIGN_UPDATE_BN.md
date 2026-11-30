# Room Vara — Reference UI Update (v1.6)

এই আপডেটে দেওয়া Reference Design অনুসরণ করে UI সাজানো হয়েছে।

## Updated screens
- Home Dashboard: green gradient header, owner/property image, total balance, due/paid summary, 2-column room cards with room photo thumbnails, and compact History/Receipt shortcuts.
- Add: central Add tab opens a room chooser with photo cards for all four rooms.
- History: month navigation, calendar grid, monthly rent/electricity/Wi-Fi/due summary, and recent payments.
- Receipts: white receipt preview card with room selector and PDF, Print, Share actions; combined 4-room receipt actions remain available.

## Assets
- `roomvara_house.png` and `roomvara_room.png` are cropped reference-image thumbnails included as visual placeholders. Replace them with original high-resolution property/room photographs if available.
- Existing `roomvara_logo.png` is retained.

## Data and compatibility
- Existing SQLite records, tenant profiles, documents, payment history, reminders, backup/restore, and PDF generation code are retained.
- On first launch after this UI revision, the old saved dark-mode preference is reset once so the app opens in the light green reference theme. Users can enable Dark Mode again from Settings.
- Version: 1.6 (versionCode 8).

Note: Source files have been updated. An Android APK build was not run in this environment because Gradle/Android build tooling is unavailable here.
