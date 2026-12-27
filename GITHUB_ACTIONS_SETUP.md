# إعداد البناء التلقائي عبر GitHub Actions (Release APK + AAB)

ملف سير العمل المحدّث موجود في:
`.github/workflows/android-build.yml`

يستخدم سير العمل **JDK 21** و **Gradle 9.3.1** و **AGP 9.1.1** مع تفعيل **R8 Minification & Resource Shrinking** في نسخ Release وحماية موارد Firebase وGoogle Sign-In وApp Check عبر `app/proguard-rules.pro` و`app/src/main/res/raw/keep.xml`.

## 1) حل خطأ "ملف إعدادات Firebase (google-services.json) غير مدمج"
أصبح سير العمل **يرفض البناء فوراً** إذا لم يجد `app/google-services.json` أو إذا لم يطابق الحزمة `com.aistudio.alfashnstore.qkmzrx`، كما يتحقق بعد البناء من وجود `google_app_id` و`default_web_client_id` ورابط Cloudflare Worker داخل ملفات APK وAAB الناتجة.

إذا لم يكن `app/google-services.json` مرفوعاً في مستودع GitHub، أضف السر:
- **`GOOGLE_SERVICES_JSON_BASE64`**: محتوى ملف `app/google-services.json` محوّلاً إلى Base64.

## 2) مفاتيح توقيع Release في GitHub Secrets
لا تضع أي كلمات مرور أو ملفات `.jks` داخل المستودع أو الكود. أضف الأسرار التالية من:
**GitHub Repository → Settings → Secrets and variables → Actions → New repository secret**

1. أنشئ مفتاح التوقيع (Keystore) على جهازك بالاسم المستعار `upload`:
   ```bash
   keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
   ```
2. حوّل الملف إلى Base64 بدون أسطر جديدة:
   - على Linux / Mac: `base64 -w 0 my-upload-key.jks`
   - على Windows PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Set-Clipboard`
3. أضف الأسرار الثلاثة في GitHub Secrets:
   - **`KEYSTORE_BASE64`**
   - **`STORE_PASSWORD`**
   - **`KEY_PASSWORD`**
4. **مهم جداً لـ Google Sign-In في Release:** استخرج بصمة SHA-1 لمفتاح `upload` وأضفها في Firebase Console ← Project Settings ← Android app (`com.aistudio.alfashnstore.qkmzrx`):
   ```bash
   keytool -list -v -keystore my-upload-key.jks -alias upload
   ```
   (وبعد رفع AAB على Google Play، أضف أيضاً بصمة SHA-1 الخاصة بـ **App signing key** من Play Console!)

## 3) تنزيل الملفات الناتجة
من **GitHub → Actions → آخر تشغيل ناجح → Artifacts**:
- `alfashn-store-debug-apk` (`app-debug.apk`)
- `alfashn-store-debug-aab` (`app-debug.aab`)
- `alfashn-store-release-apk` (`app-release.apk` — موقّع وجاهز للتثبيت المباشر)
- `alfashn-store-release-aab` (`app-release.aab` — موقّع وجاهز للرفع على Google Play)
