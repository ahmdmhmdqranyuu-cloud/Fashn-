# إعداد البناء التلقائي عبر GitHub Actions (APK و AAB)

تم تجهيز ملف العمل في:
`.github/workflows/android-build.yml`

يستخدم سير العمل **JDK 17** و **`android-actions/setup-android@v4`** مع الحزم الحديثة (`platform-tools`، `platforms;android-37.0`، `platforms;android-35`، `build-tools;37.0.0`) بدون الحزمة القديمة المحذوفة `tools`، ومثبّتة اختبارات Robolectric 4.16.1 على **API 35** المتوافق مع JDK 17.

## 1) مفاتيح التوقيع المطلوبة في GitHub Secrets
لا تضع أي كلمات مرور أو ملفات `.jks` داخل المستودع. أضف الأسرار التالية من:
**GitHub Repository → Settings → Secrets and variables → Actions → New repository secret**

1. **`KEYSTORE_BASE64`**: ملف مفتاح التوقيع (`my-upload-key.jks`) محوّلاً إلى Base64.
   - يجب إنشاء المفتاح باسم مستعار (Alias) هو `upload` ليطابق إعداد `app/build.gradle.kts`:
     ```bash
     keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
     base64 -w 0 my-upload-key.jks
     ```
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
  - `alfashn-store-debug-apk` (`app-debug.apk`)
  - `alfashn-store-release-apk` (`app-release.apk`)
  - `alfashn-store-release-aab` (`app-release.aab` — لرفعه على Google Play Console)
- ومن صفحة **Releases** عند دفع Tag مثل `v1.1.0`.
