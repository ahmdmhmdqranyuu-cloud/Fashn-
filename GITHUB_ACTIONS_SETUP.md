# إعداد البناء التلقائي عبر GitHub Actions (APK و AAB)

تم تجهيز ملف العمل في:
`.github/workflows/android-build.yml`

يستخدم سير العمل **JDK 21** (متطابق مع بيئة البناء المعتمدة) و **`android-actions/setup-android@v4`** مع تثبيت ذكي للحزم الحديثة (`platform-tools`، `platforms;android-35`، `platforms;android-37.0` مع بديل تلقائي `platforms;android-37` وربط رمزي، و`build-tools;37.0.0`) بدون الحزمة القديمة المحذوفة `tools`، ومثبّتة اختبارات Robolectric 4.16.1 على **API 35**.

## 1) مفاتيح التوقيع المطلوبة في GitHub Secrets
لا تضع أي كلمات مرور أو ملفات `.jks` داخل المستودع. أضف الأسرار التالية من:
**GitHub Repository → Settings → Secrets and variables → Actions → New repository secret**

1. **`KEYSTORE_BASE64`**: ملف مفتاح التوقيع (`my-upload-key.jks`) محوّلاً إلى Base64.
   - يجب إنشاء المفتاح باسم مستعار (Alias) هو `upload` ليطابق إعداد `app/build.gradle.kts`:
     ```bash
     keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
     base64 -w 0 my-upload-key.jks
     ```
   - يدعم سير العمل إزالة المسافات والأسطر الجديدة تلقائياً عند فك Base64، ويتحقق من صحة المفتاح وكلمة المرور والاسم المستعار `upload` قبل بدء بناء Release.
2. **`STORE_PASSWORD`**: كلمة مرور ملف الـ Keystore.
3. **`KEY_PASSWORD`**: كلمة مرور المفتاح (`upload`).
4. **`GOOGLE_SERVICES_JSON_BASE64`** (اختياري إذا لم يكن `app/google-services.json` مرفوعاً): محتوى ملف `google-services.json` بصيغة Base64.

## 2) التشغيل وإنتاج الملفات
- **يدوياً:** افتح تبويب **Actions** ← اختر **Android Build & Release (APK + AAB)** ← اضغط **Run workflow**.
- **عند كل إصدار جديد (Release):** أنشئ Tag يبدأ بحرف `v` ثم ادفعه:
  ```bash
  git tag v1.1.0
  git push origin v1.1.0
  ```

## 3) تنزيل الملفات الناتجة
- من **Actions → آخر تشغيل ناجح → Artifacts**:
  - `alfashn-store-debug-apk` (`app-debug.apk` — يُنتَج دائماً)
  - `alfashn-store-debug-aab` (`app-debug.aab` — يُنتَج دائماً)
  - `alfashn-store-release-apk` (`app-release.apk` — عند إضافة أسرار التوقيع)
  - `alfashn-store-release-aab` (`app-release.aab` — لرفعه على Google Play Console عند إضافة أسرار التوقيع)
- ومن صفحة **Releases** عند دفع Tag مثل `v1.1.0` (كإصدار رسمي عند وجود أسرار التوقيع، أو Pre-Release لنسختي Debug APK وAAB عند عدم إضافتها).
