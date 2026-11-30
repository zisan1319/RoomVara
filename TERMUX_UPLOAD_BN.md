# Termux দিয়ে আগের GitHub Repository আপডেট ও APK Build

এই ZIP-এর ভেতরে `RoomVara/` ফোল্ডারটি Android project root। GitHub repository-তে `app/`, `build.gradle`, `settings.gradle`, `.github/` সরাসরি root-এ থাকতে হবে।

## 1) Termux প্রস্তুত করুন

```bash
pkg update -y && pkg upgrade -y
pkg install git unzip -y
termux-setup-storage
```

ChatGPT থেকে `RoomVara-v1.5-Full-Complete.zip` ডাউনলোড করুন। Android-এর Download ফোল্ডারে ফাইলটি রাখুন।

## 2) ZIP extract করুন

```bash
mkdir -p ~/roomvara-update
unzip -o ~/storage/downloads/RoomVara-v1.5-Full-Complete.zip -d ~/roomvara-update
```

## 3) আগের GitHub repository clone করুন (আগে clone করা না থাকলে)

`USERNAME` ও `REPOSITORY` নিজের GitHub তথ্য দিয়ে বদলাবেন:

```bash
cd ~
git clone https://github.com/USERNAME/REPOSITORY.git
cd REPOSITORY
```

যদি repository Termux-এ আগেই clone করা থাকে, শুধু তার ফোল্ডারে যান:

```bash
cd ~/REPOSITORY
```

## 4) আগের GitHub code-এর backup branch রাখুন

```bash
git status
git branch backup-before-v1.5
git push -u origin backup-before-v1.5
```

যদি `backup-before-v1.5` branch আগে থেকেই থাকে, অন্য নাম ব্যবহার করুন, যেমন `backup-before-v1.5-2`। `git status`-এ আগে থেকে নিজের অসম্পূর্ণ পরিবর্তন থাকলে সেগুলো commit বা backup না করে overwrite করবেন না।

## 5) নতুন project files আগের repository-তে কপি করুন

```bash
cp -a ~/roomvara-update/RoomVara/. .
```

এতে `.github/workflows/android.yml`-সহ hidden files-ও কপি হবে; `.git` ফোল্ডার কপি হবে না, তাই আগের repository connection থাকবে।

## 6) GitHub-এ upload / push করুন

```bash
git add -A
git commit -m "Upgrade Room Vara to v1.5 full UI"
git push origin HEAD
```

## 7) GitHub থেকে APK নিন

1. GitHub repository খুলুন।
2. **Actions** tab খুলুন।
3. **Build Room Vara APK** workflow নির্বাচন করুন।
4. Push-এর কারণে workflow নিজে থেকেই শুরু হওয়ার কথা; না হলে **Run workflow** চাপুন।
5. সবুজ check mark হলে build run খুলুন।
6. নিচের **Artifacts** থেকে `Room-Vara-debug-apk` ডাউনলোড করুন।
7. ZIP extract করে `app-debug.apk` ইনস্টল করুন।

## জরুরি ডেটা সতর্কতা

- অ্যাপের package name একই রাখা হয়েছে এবং SQLite schema version বাড়ানো হয়নি; একই signing key দিয়ে APK update করলে Android সাধারণত আগের app data রেখে দেয়।
- GitHub Actions-এর সাধারণ debug signing key প্রতিটি নতুন runner-এ আলাদা হতে পারে। তাই পুরোনো APK-এর signing key-এর সঙ্গে নতুন APK না মিললে Android update install করতে দেবে না। সে ক্ষেত্রে uninstall করার আগে অ্যাপের **Settings → Backup Data** দিয়ে `.db` backup নিন। তারপর পুরোনো app uninstall করে নতুন APK install করে **Restore Data** ব্যবহার করুন।
- বর্তমান `.db` backup-এ database-এর তথ্য থাকে; app-এর internal storage-এ রাখা tenant document ফাইল এবং PIN preference এই backup-এ থাকে না। এগুলো গুরুত্বপূর্ণ হলে uninstall করবেন না; আগে আলাদা করে নিরাপদে কপি/সংরক্ষণ করতে হবে।
- APK এই পরিবেশে compile করে পরীক্ষা করা হয়নি; GitHub Actions build result দেখে তারপর ফোনে ইনস্টল করবেন।
