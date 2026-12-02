# مذاكرتي

تطبيق أندرويد لتنظيم المذاكرة، مبني بـ Kotlin و Jetpack Compose و Room.

## التشغيل
1. افتح المشروع في Android Studio.
2. انتظر انتهاء Gradle Sync (قد يعرض تحديث نسخة Gradle أو AGP، وافق عليه).
3. شغّل التطبيق على محاكي أو جهاز أندرويد.

## الحالة
- الشاشة الرئيسية (`ui/home`).
- مذكراتي (`ui/notes`): بحث، تصنيفات، حذف، وقائمة تحدّث نفسها من قاعدة البيانات.
- إنشاء مذكرة (`ui/create`): تُحفظ في قاعدة بيانات Room (`data/`) وتبقى بعد إغلاق التطبيق.
- أنواع الأسئلة: اختيار من متعدد، صح أو خطأ، أكمل الفراغ، سؤال وجواب قصير، سؤال مقالي، توصيل بين العناصر، المقارنة.
- اختبرني (`ui/quiz`): من قائمة الخيارات (⋮) في بطاقة المذكرة، مع نتيجة في النهاية.
- قيد العمل: تحرير المذكرة، المهام، الإحصائيات، المكتبة، الحساب، التنسيق داخل النص (عريض/مائل/مسطّر)، الصور والمرفقات.

## البناء على GitHub
يوجد ملف `.github/workflows/build.yml` يبني التطبيق تلقائيًا عند كل رفع (Push)، ويحفظ ملف APK في تبويب Actions.
بعد فتح المشروع مرة في Android Studio ارفع أيضًا الملفات التي ينشئها: `gradlew` و`gradlew.bat` و`gradle/wrapper/gradle-wrapper.jar`.

## الخط
لتغيير الخط ضع ملفي الخط في `app/src/main/assets/fonts/` بهذين الاسمين:
`app_regular.ttf` (إلزامي) و`app_bold.ttf` (اختياري). وإن لم يوجدا يُستخدم خط النظام.

## التوقيع
النسخة تُوقَّع بمفتاح اختبار ثابت (`app/debug.keystore`) حتى تُثبَّت كل نسخة جديدة فوق السابقة. لا تستخدمه للنشر على المتجر.

## تسجيل الدخول بحساب Google

1. افتح [Google Cloud Console](https://console.cloud.google.com/) وأنشئ مشروعاً (أو اختر موجوداً).
2. **APIs & Services → OAuth consent screen**: اضبط الشاشة (External أو Internal).
3. **Credentials → Create credentials → OAuth client ID**:
   - نوع **Android**:
     - Package name: `com.example.mozakerati`
     - SHA-1 لمفتاح الـ debug في هذا المشروع:
       `8B:26:85:F6:D7:D9:2C:51:37:A5:51:BA:53:0B:5C:16:A1:DD:1A:BF`
   - (اختياري) نوع **Web application** انسخ الـ Client ID إلى  
     `app/src/main/res/values/strings.xml` → `default_web_client_id`  
     إذا أردت `idToken` للخادم لاحقاً.
4. ابنِ التطبيق وشغّله على جهاز فيه حساب Google وخدمات Play.
5. من تبويب **حسابي** اضغط **تسجيل الدخول بحساب Google**.

الجلسة تُحفظ محلياً (الاسم، البريد، معرّف Google). المذكرات تبقى على الجهاز؛ الربط السحابي غير مفعّل بعد.

## مزامنة المذكرات (Firebase)

1. أنشئ مشروعاً في [Firebase Console](https://console.firebase.google.com/).
2. أضف تطبيق Android: package `com.example.mozakerati` و SHA-1:
   `8B:26:85:F6:D7:D9:2C:51:37:A5:51:BA:53:0B:5C:16:A1:DD:1A:BF`
3. حمّل `google-services.json` وضعْه مكان الملف في `app/google-services.json`.
4. Authentication → Sign-in method → فعّل **Google**.
5. Firestore Database → أنشئ قاعدة (ابدأ في وضع test أو rules مناسبة).
6. من Project settings انسخ **Web client ID** إلى  
   `app/src/main/res/values/strings.xml` → `default_web_client_id`.

بعدها من التطبيق: **حسابي → تسجيل الدخول بحساب Google → مزامنة المذكرات الآن**.

المسار في Firestore: `users/{uid}/notes/{cloudId}`.

## السحابة
تسجيل الدخول بحساب Google ومزامنة المذكرات عبر Firebase. راجع `FIREBASE_SETUP.md` لإعدادها (الملف الحالي `google-services.json` وهمي).
