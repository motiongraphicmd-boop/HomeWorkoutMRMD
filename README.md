# Home Workout with MR MD

تطبيق تمارين منزلية للأندرويد (عربي + إنجليزي) مع إعلانات AdMob.

## ما يحتويه التطبيق
- 35 تمرينًا برسوم متحركة وشرح بالعربية والإنجليزية
- تمارين حسب الجزء: الجسم كاملًا، البطن، الصدر، الذراعان، الساقان، الأرداف، حرق الدهون HIIT، الإطالة
- 3 مستويات: مبتدئ، متوسط، متقدم
- 3 تحديات 30 يومًا مع أيام راحة
- 3 تمارين سريعة (تسخين الصباح، 7 دقائق، إطالة قبل النوم)
- مؤقّت، عدّ تنازلي، استراحة، إرشاد صوتي، أصوات تنبيه
- تقرير: السجل، رسم بياني أسبوعي، الوزن، مؤشر كتلة الجسم BMI، شرب الماء
- تذكير يومي بالإشعارات
- AdMob: بانر + إعلان بيني بعد إنهاء التمرين (مرة كل دقيقة على الأكثر) + نافذة الموافقة للمستخدمين في أوروبا

## أين أغيّر معرّفات AdMob؟
في ملف واحد فقط: `app/build.gradle.kts` (في الأعلى):
- `admobAppId` ← App ID
- `admobBannerId` ← معرّف البانر
- `admobInterstitialId` ← معرّف الإعلان البيني
- `privacyPolicyUrl` ← رابط سياسة الخصوصية

المعرّفات الموجودة الآن معرّفات **تجريبية** من Google. لا تنشر التطبيق بها.

## بناء ملف APK على GitHub (بدون برامج على جهازك)
1. أنشئ حسابًا على github.com ثم مستودعًا جديدًا (New repository) باسم `HomeWorkoutMRMD` (Public).
2. اضغط **uploading an existing file** واسحب كل محتويات هذا المجلد، ثم **Commit changes**.
3. ادخل تبويب **Actions**. إن لم يظهر "Build Android App": اضغط **set up a workflow yourself**، الصق محتوى الملف `github-workflow-build.yml`، ثم **Commit**.
4. انتظر حوالي 5 دقائق حتى تظهر علامة ✓ خضراء، ثم افتح التشغيل وحمّل **HomeWorkout-test-apk** من أسفل الصفحة. هذا ملف للتجربة على هاتفك.

## ملف النشر على Google Play (AAB موقّع)
في المستودع: **Settings ← Secrets and variables ← Actions ← New repository secret**، وأضف:
- `KEYSTORE_BASE64` ← محتوى الملف `KEYSTORE_BASE64.txt` (من ملف مفتاح التوقيع المرسل منفصلًا)
- `KEYSTORE_PASSWORD` ← كلمة السر الموجودة في نفس الملف

بعدها أعد التشغيل من Actions (Run workflow)، وحمّل **HomeWorkout-release-for-google-play**. بداخله ملف `.aab` الذي ترفعه على Google Play Console.

⚠️ احتفظ بمفتاح التوقيع وكلمة السر في مكان آمن. ستحتاجهما لكل تحديث.

## سياسة الخصوصية
الملف `docs/privacy-policy.html` جاهز. غيّر فيه `YOUR-EMAIL@example.com` إلى بريدك.
لنشره مجانًا: في المستودع **Settings ← Pages ← Branch: main / folder: /docs ← Save**.
يصبح الرابط: `https://اسم-حسابك.github.io/HomeWorkoutMRMD/privacy-policy.html`. ضعه في `privacyPolicyUrl` وفي Google Play Console.

## صور المتجر
في مجلد `store-assets`: أيقونة 512×512 وصورة الواجهة (Feature graphic) 1024×500.
