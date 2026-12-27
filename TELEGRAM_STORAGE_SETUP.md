# دليل إعداد تخزين صور متجر الفشن عبر Telegram و Cloudflare Worker (مجاني بالكامل)

تم إلغاء الاعتماد على **Firebase Storage** بالكامل واستبداله بنظام مجاني يعتمد على:
- **Telegram Bot API** لتخزين صور المنتجات والاحتفاظ بمعرّف كل صورة `file_id`.
- **Cloudflare Worker (الخطة المجانية)** كوسيط آمن يحمل `TELEGRAM_BOT_TOKEN` بعيداً تماماً عن ملف APK.
- **Firebase Firestore (خطة Spark المجانية — بدون Blaze)** لمزامنة بيانات المنتجات (الأسماء، الأقسام، الأسعار، الخصومات، `telegramFileId`، رابط الصورة `imageUrl`، وأرقام واتساب).

---

## الخطوة 1: إنشاء Telegram Bot وقناة خاصة

1. افتح تيليجرام وابحث عن `@BotFather`.
2. أرسل `/newbot` واتبع الخطوات، واحفظ الـ **Bot Token**.
3. أنشئ **قناة خاصة (Private Channel)** لحفظ صور منتجات متجر الفشن.
4. أضف البوت كـ **مشرف (Administrator)** في القناة مع صلاحية إرسال وحذف الرسائل.
5. احصل على معرّف القناة (`TELEGRAM_CHANNEL_ID`) — عادة يبدأ بـ `-100` (يمكنك إرسال رسالة داخل القناة ثم فتح `https://api.telegram.org/bot<TOKEN>/getUpdates` لاستخراج `chat.id`).

> **تحذير أمني:** لا تضع `TELEGRAM_BOT_TOKEN` داخل كود التطبيق أو ملف `.env` أو ملف APK أبداً.

---

## الخطوة 2: نشر Cloudflare Worker على الخطة المجانية

من جهازك (أو عبر لوحة Cloudflare Workers المجانية):

1. افتح مجلد `cloudflare-worker/`:
   ```bash
   cd cloudflare-worker
   ```
2. عدّل قيمة `FIREBASE_PROJECT_ID` داخل `wrangler.toml` لتطابق `project_id` الموجود في `app/google-services.json`.
3. سجّل الدخول وانشر الـ Worker:
   ```bash
   npx wrangler login
   npx wrangler deploy
   ```
4. اضبط الأسرار الآمنة داخل Cloudflare فقط (لن تظهر في APK):
   ```bash
   npx wrangler secret put TELEGRAM_BOT_TOKEN
   npx wrangler secret put TELEGRAM_CHANNEL_ID
   npx wrangler secret put ADMIN_ALLOWED_EMAILS
   ```
   - في `TELEGRAM_CHANNEL_ID`: أدخل رقم القناة مثل `-1001234567890`.
   - في `ADMIN_ALLOWED_EMAILS`: أدخل بريد المدير العام المعتمد (أو أكثر مفصولاً بفاصلة `,`).

5. رابط الـ Worker المنشور والمربوط افتراضياً في التطبيق:
   ```
   https://fashn.ahmdmhmdqrany1.workers.dev
   ```
6. اختبر الاتصال عبر فتح الرابط:
   ```
   https://fashn.ahmdmhmdqrany1.workers.dev/health
   ```
   يجب أن ترى `{"ok":true,"service":"alfashn-telegram-proxy","configured":true}`.

---

## الخطوة 3: ربط الرابط بتطبيق متجر الفشن

تم ربط الرابط `https://fashn.ahmdmhmdqrany1.workers.dev` افتراضياً داخل التطبيق (`BuildConfig.TELEGRAM_PROXY_URL`) من أول تشغيل.
يمكنك تغييره أو فحصه في أي وقت من:
1. **لوحة الإدارة** في التطبيق ← تبويب **واتساب** ← بطاقة **إعدادات تخزين صور تيليجرام**.
2. الصق رابط الـ Worker العام (`https://...`) واضغط **حفظ الرابط**، ثم **فحص**.
3. (اختياري وقت البناء) يمكنك أيضاً تمرير الخاصية غير السرية `TELEGRAM_PROXY_URL=https://...` إلى Gradle عند بناء APK/AAB لتغيير الرابط الافتراضي.

---

## كيف يعمل النظام؟

- عند رفع صورة منتج من لوحة الإدارة: يرسل التطبيق الصورة المضغوطة (مع رمز دخول Firebase Auth الخاص بالمدير) إلى `POST /upload` على الـ Worker.
- يتحقق الـ Worker من توقيع Google RS256 ومن صلاحية البريد، ثم يرسل الصورة إلى تيليجرام ويُرجع `{ file_id, image_url }`.
- يحفظ التطبيق `telegramFileId` و `imageUrl` (`https://<worker>/image/<file_id>`) في Room و Firestore.
- عند عرض المنتج للعملاء: يحمّل Coil الصورة من `https://<worker>/image/<file_id>` عبر الـ Worker مع تخزين مؤقت دائم (`Cache-Control: immutable`) دون أن يظهر التوكن لأي مستخدم.
- عند فشل المزامنة أو الرفع: لا يتم عرض أي بيانات تجريبية أو روابط محلية، وتظهر رسالة خطأ واضحة مع زر إعادة المحاولة.
