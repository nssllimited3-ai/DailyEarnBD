Daily Earn BD - Android Studio Project

এই প্রজেক্টে আপনার দেওয়া google-services.json যুক্ত করা হয়েছে।
Package: com.dailyearnbd.app

APK বানানোর ধাপ:
1) কম্পিউটারে Android Studio ইনস্টল করুন।
2) এই ZIP Extract করে Android Studio থেকে DailyEarnBD ফোল্ডার Open করুন।
3) Gradle Sync শেষ হলে Build > Build Bundle(s) / APK(s) > Build APK(s) চাপুন।
4) APK পাওয়া যাবে app/build/outputs/apk/debug/app-debug.apk ফাইলে।

Firebase চালু করার আগে:
- Firebase Console > Authentication > Sign-in method > Phone চালু করুন।
- Project settings > Your apps থেকে SHA-1 ও SHA-256 fingerprint যোগ করুন।
- বাস্তব SMS OTP চালাতে Firebase-এর ফোন অথেনটিকেশন কনফিগারেশন/কোটা প্রযোজ্য হবে।

সীমাবদ্ধতা:
- এটি প্রাথমিক লগইন-সহ অ্যাপের সোর্স প্রজেক্ট, তৈরি APK নয়।
- Wallet কেবল ডেমো; বাস্তব আয়, টাকা জমা/উত্তোলন, bKash/Nagad পেমেন্ট, কাজের তালিকা,
  Admin panel বা ৫ জন Admin-এর permission এখনো যুক্ত নেই।
- বাস্তব টাকা বা ইউজারের ব্যালেন্স চালুর আগে নিরাপদ backend, Firestore security rules,
  server-side transaction validation এবং payment-provider integration দরকার।
- Google services config-এ থাকা API key অ্যাপ কনফিগারেশনের অংশ; Firebase security rules-ই
  ডেটা সুরক্ষার মূল ব্যবস্থা। ফাইলটি পাবলিক জায়গায় শেয়ার করবেন না।
