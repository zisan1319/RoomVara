# Room Vara — Android project

বাংলা ভাষার অফলাইন ভাড়া হিসাব অ্যাপ।

## ফিচার
- প্রথমবার ৪–৮ সংখ্যার PIN তৈরি, পরেরবার PIN দিয়ে Login
- ৪টি রুমের আলাদা হিসাব
- প্রতি মাসে ভাড়াটিয়ার নাম ও মাসিক ভাড়া
- আগের ও বর্তমান মিটার রিডিং, ইউনিট রেট ও স্বয়ংক্রিয় বিদ্যুৎ বিল
- আলাদা Wi-Fi বিল, মোট পাওনার সঙ্গে যোগ
- একাধিক পেমেন্ট এন্ট্রি, তারিখ ও সময় স্বয়ংক্রিয়ভাবে সংরক্ষণ
- মাসভিত্তিক বকেয়া ও পেমেন্ট ইতিহাস
- তথ্য ফোনের SQLite ডেটাবেজে থাকে; ইন্টারনেট লাগে না

## GitHub Actions দিয়ে APK তৈরি
1. এই প্রজেক্ট GitHub repository-তে push করুন।
2. GitHub repository-র **Actions** ট্যাব খুলুন।
3. **Build Room Vara APK** workflow নির্বাচন করে **Run workflow** চাপুন; `main` branch-এ push করলেও build হবে।
4. কাজ শেষ হলে workflow run-এর **Artifacts** অংশ থেকে `Room-Vara-debug-apk` ডাউনলোড করুন। ZIP-এর ভিতরে `app-debug.apk` থাকবে।

## Termux দিয়ে GitHub-এ আপলোড
GitHub-এ আগে একটি খালি repository তৈরি করুন, যেমন `RoomVara`। এরপর Termux-এ ZIP extract করে প্রজেক্ট ফোল্ডারে যান:

```bash
pkg update -y && pkg install git unzip -y
termux-setup-storage
cd ~/storage/downloads
unzip RoomVara-Android-Project.zip
cd RoomVara

git init
git add .
git commit -m "Initial Room Vara app"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/RoomVara.git
git push -u origin main
```

`YOUR_USERNAME`-এর জায়গায় আপনার GitHub username দিন। GitHub password নয়, প্রয়োজনে Personal Access Token ব্যবহার করতে হবে।

## নিরাপত্তা ও সীমাবদ্ধতা
- PIN ফোনে SHA-256 hash হিসেবে রাখা হয়; এটি সাধারণ ব্যক্তিগত অ্যাপ-লক, উচ্চ-নিরাপত্তার authentication নয়।
- PIN ভুলে গেলে অ্যাপের ডেটা clear করলে PIN reset হবে, তবে ফোনে থাকা ভাড়ার ডেটাও মুছে যাবে। আগে ব্যাকআপের ব্যবস্থা করুন।
- ডেটা শুধু ওই ফোনেই থাকে; অ্যাপের ডেটা মুছে গেলে বা ফোন বদলালে ব্যাকআপ ছাড়া হিসাব হারাতে পারেন।
- প্রথম MVP-তে মাসভিত্তিক তথ্য আলাদা করে লিখতে হবে; আগের মাসের মিটার রিডিং পরের মাসে নিজে কপি করতে হবে।

## নতুন ফিচার: ভাড়া নেওয়ার রিমাইন্ডার
- হোম পেজ থেকে **ভাড়া নেওয়ার রিমাইন্ডার** খুলুন।
- রুম নির্বাচন করে নিজের মতো বার্তা লিখুন।
- তারিখ ও সময় নির্বাচন করে সেভ করুন।
- নির্ধারিত সময়ে ফোনে নোটিফিকেশন আসবে; Android 13 বা পরের সংস্করণে নোটিফিকেশন অনুমতি দিতে হবে।
- ফোন রিস্টার্ট হলে ভবিষ্যতের রিমাইন্ডারগুলো আবার schedule করার ব্যবস্থা আছে।
- Android-এর ব্যাটারি সেভার/Doze নীতির কারণে কিছু ফোনে নোটিফিকেশন কয়েক মিনিট দেরিতে আসতে পারে।
