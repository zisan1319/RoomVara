# Room Vara v1.5 — Smart Room Rent Manager

বাংলা ও English সমর্থিত Android room-rent management app। Project root হলো এই `RoomVara/` ফোল্ডার।

## অন্তর্ভুক্ত ফিচার

- ৪টি রুমের মাসিক ভাড়া, ভাড়াটিয়ার নাম, বিদ্যুৎ মিটার ও Wi-Fi হিসাব
- পেমেন্ট এন্ট্রি, বকেয়া হিসাব ও পেমেন্ট ইতিহাস
- Calendar-ভিত্তিক মাস নির্বাচন ও মাসিক সারাংশ
- Single-room ও combined receipt PDF, Print এবং Android Share chooser
- Dark Mode
- SQLite database backup / restore
- ভাড়ার reminder ও reboot-এর পর reminder পুনরায় schedule
- ভাড়াটিয়ার profile এবং NID / agreement / photo / PDF document storage
- bKash, Nagad, অতিরিক্ত Nagad ও Upay নম্বর সেটিংস
- PIN login এবং বাংলা / English UI
- GitHub Actions দিয়ে APK build

## GitHub Cloud Build

Project-এর `.github/workflows/android.yml` workflow push এবং manual `workflow_dispatch`-এ APK build করে। Build artifact-এর নাম `Room-Vara-debug-apk`।

## Termux Upload Guide

আগের GitHub repository-তে এই project কপি করে push করার সম্পূর্ণ command `TERMUX_UPLOAD_BN.md` ফাইলে আছে।

## গুরুত্বপূর্ণ

UI-টি reference image-এর সব প্রধান screen ও feature অনুসরণ করে সাজানো হয়েছে; তবে এটি reference image-এর pixel-perfect clone নয়। এখানে কোনো live Android device test বা successful APK compile-এর দাবি করা হচ্ছে না। GitHub Actions-এর build log যাচাই করে APK ইনস্টল করবেন।

পুরোনো app-এর data update-এ রাখতে একই signing key প্রয়োজন। GitHub Actions-এর ephemeral debug key আলাদা হলে update install ব্যর্থ হতে পারে। সে ক্ষেত্রে uninstall-এর আগে Settings থেকে database backup নিন। Database backup tenant document files বা PIN preferences অন্তর্ভুক্ত করে না।
