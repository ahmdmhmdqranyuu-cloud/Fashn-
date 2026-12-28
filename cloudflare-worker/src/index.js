/**
 * Al-Fashn Store — Secure Free-Tier Telegram Image Storage Proxy (Cloudflare Worker)
 *
 * Security design:
 * - TELEGRAM_BOT_TOKEN, TELEGRAM_CHANNEL_ID, and ADMIN_ALLOWED_EMAILS live strictly
 *   in Cloudflare Worker Secrets (wrangler secret put). NEVER placed in the Android APK.
 * - Upload (/upload) and Delete (/delete) endpoints require a valid RS256 Firebase Auth
 *   ID Token verified against Google's public JWKS (securetoken@system.gserviceaccount.com)
 *   AND verify `email_verified === true` + membership in `ADMIN_ALLOWED_EMAILS`
 *   (or optional `ADMIN_UPLOAD_SECRET` if explicitly configured for automation).
 * - Public GET /image/:fileId streams image bytes from Telegram CDN without exposing the
 *   Bot Token, with strict file_id validation and immutable caching headers.
 */

const GOOGLE_JWKS_URL =
  "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com";
const MAX_UPLOAD_BYTES = 5 * 1024 * 1024; // 5 MB
const ALLOWED_MIME_TYPES = new Set(["image/jpeg", "image/png", "image/webp"]);
const SAFE_FILE_ID_REGEX = /^[A-Za-z0-9_-]{10,256}$/;

let cachedJwks = null;
let cachedJwksExpiry = 0;

function jsonResponse(body, status = 200, extraHeaders = {}) {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store",
      "X-Content-Type-Options": "nosniff",
      ...extraHeaders,
    },
  });
}

function base64UrlToUint8Array(str) {
  const normalized = str.replace(/-/g, "+").replace(/_/g, "/");
  const padLen = (4 - (normalized.length % 4)) % 4;
  const padded = normalized + "=".repeat(padLen);
  const binary = atob(padded);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) {
    bytes[i] = binary.charCodeAt(i);
  }
  return bytes;
}

function decodeJwtPart(part) {
  const bytes = base64UrlToUint8Array(part);
  const text = new TextDecoder().decode(bytes);
  return JSON.parse(text);
}

async function fetchGoogleJwks() {
  const now = Date.now();
  if (cachedJwks && now < cachedJwksExpiry) {
    return cachedJwks;
  }
  const resp = await fetch(GOOGLE_JWKS_URL);
  if (!resp.ok) {
    throw new Error("Failed to load Google public JWKS");
  }
  const cacheControl = resp.headers.get("Cache-Control") || "";
  const maxAgeMatch = cacheControl.match(/max-age=(\d+)/);
  const maxAgeSec = maxAgeMatch ? parseInt(maxAgeMatch[1], 10) : 3600;
  const data = await resp.json();
  cachedJwks = data.keys || [];
  cachedJwksExpiry = now + Math.max(300, maxAgeSec - 60) * 1000;
  return cachedJwks;
}

async function verifyFirebaseIdToken(token, projectId) {
  const parts = token.split(".");
  if (parts.length !== 3) {
    throw new Error("Malformed ID token");
  }
  const header = decodeJwtPart(parts[0]);
  const payload = decodeJwtPart(parts[1]);

  if (header.alg !== "RS256" || !header.kid) {
    throw new Error("Unsupported token algorithm");
  }

  const nowSec = Math.floor(Date.now() / 1000);
  if (!payload.exp || payload.exp <= nowSec) {
    throw new Error("Token expired");
  }
  if (payload.iat && payload.iat > nowSec + 300) {
    throw new Error("Token issued in the future");
  }
  if (projectId) {
    const expectedIss = `https://securetoken.google.com/${projectId}`;
    if (payload.aud !== projectId || payload.iss !== expectedIss) {
      throw new Error("Invalid token audience or issuer");
    }
  }
  if (!payload.sub || typeof payload.sub !== "string") {
    throw new Error("Missing token subject");
  }

  const keys = await fetchGoogleJwks();
  const jwk = keys.find((k) => k.kid === header.kid);
  if (!jwk) {
    throw new Error("Signing key not found");
  }

  const cryptoKey = await crypto.subtle.importKey(
    "jwk",
    jwk,
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["verify"]
  );
  const signedData = new TextEncoder().encode(`${parts[0]}.${parts[1]}`);
  const signature = base64UrlToUint8Array(parts[2]);
  const valid = await crypto.subtle.verify("RSASSA-PKCS1-v1_5", cryptoKey, signature, signedData);
  if (!valid) {
    throw new Error("Invalid token signature");
  }
  return payload;
}

function parseAllowedEmails(raw) {
  return new Set(
    (raw || "")
      .split(",")
      .map((s) => s.trim().toLowerCase())
      .filter((s) => s.length > 0)
  );
}

async function authorizeAdmin(request, env) {
  const authHeader = request.headers.get("Authorization") || "";
  if (!authHeader.startsWith("Bearer ")) {
    return { ok: false, status: 401, error: "مطلوب تسجيل الدخول بحساب مدير معتمد." };
  }
  const token = authHeader.slice(7).trim();
  if (!token) {
    return { ok: false, status: 401, error: "رمز المصادقة مفقود." };
  }

  if (!env.FIREBASE_PROJECT_ID) {
    return { ok: false, status: 500, error: "FIREBASE_PROJECT_ID غير مضبوط في إعدادات Worker." };
  }

  const allowedEmails = parseAllowedEmails(env.ADMIN_ALLOWED_EMAILS);
  if (allowedEmails.size === 0) {
    return { ok: false, status: 500, error: "ADMIN_ALLOWED_EMAILS غير مضبوط في أسرار Worker." };
  }

  try {
    const claims = await verifyFirebaseIdToken(token, env.FIREBASE_PROJECT_ID);
    const email = (claims.email || "").trim().toLowerCase();
    const verified = claims.email_verified === true;
    if (!verified || !email || !allowedEmails.has(email)) {
      return { ok: false, status: 403, error: "هذا الحساب غير مصرح له برفع أو حذف صور المنتجات." };
    }
    return { ok: true, uid: claims.sub, email };
  } catch (err) {
    return { ok: false, status: 401, error: `جلسة الدخول غير صالحة: ${err.message}` };
  }
}

function ensureTelegramConfigured(env) {
  if (!env.TELEGRAM_BOT_TOKEN || !env.TELEGRAM_CHANNEL_ID) {
    return "لم يتم ضبط أسرار تيليجرام (TELEGRAM_BOT_TOKEN / TELEGRAM_CHANNEL_ID) في Cloudflare Worker.";
  }
  return null;
}

function sanitizeCaption(productId) {
  const safe = String(productId || "product")
    .replace(/[^A-Za-z0-9_-]/g, "_")
    .slice(0, 64);
  return `alfashn_product:${safe}`;
}

function contentTypeFromPath(filePath) {
  const lower = (filePath || "").toLowerCase();
  if (lower.endsWith(".png")) return "image/png";
  if (lower.endsWith(".webp")) return "image/webp";
  return "image/jpeg";
}

async function handleUpload(request, env, origin) {
  const configErr = ensureTelegramConfigured(env);
  if (configErr) return jsonResponse({ ok: false, error: configErr }, 500);

  const authResult = await authorizeAdmin(request, env);
  if (!authResult.ok) {
    return jsonResponse({ ok: false, error: authResult.error }, authResult.status);
  }

  let formData;
  try {
    formData = await request.formData();
  } catch {
    return jsonResponse({ ok: false, stage: "VALIDATION", error: "صيغة الطلب غير صالحة. يجب إرسال multipart/form-data." }, 400);
  }

  const file = formData.get("photo");
  const productId = formData.get("productId") || "product";

  if (!file || typeof file === "string") {
    return jsonResponse({ ok: false, stage: "VALIDATION", error: "ملف الصورة (photo) مفقود." }, 400);
  }

  if (file.size <= 0 || file.size > MAX_UPLOAD_BYTES) {
    return jsonResponse({ ok: false, stage: "VALIDATION", error: "حجم الصورة غير مسموح (الحد الأقصى 5 ميجابايت)." }, 413);
  }

  const rawHeaderBytes = new Uint8Array(await file.slice(0, 16).arrayBuffer());
  const sniffedMime =
    rawHeaderBytes.length >= 3 &&
    rawHeaderBytes[0] === 0xff &&
    rawHeaderBytes[1] === 0xd8 &&
    rawHeaderBytes[2] === 0xff
      ? "image/jpeg"
      : rawHeaderBytes.length >= 8 &&
          rawHeaderBytes[0] === 0x89 &&
          rawHeaderBytes[1] === 0x50 &&
          rawHeaderBytes[2] === 0x4e &&
          rawHeaderBytes[3] === 0x47 &&
          rawHeaderBytes[4] === 0x0d &&
          rawHeaderBytes[5] === 0x0a &&
          rawHeaderBytes[6] === 0x1a &&
          rawHeaderBytes[7] === 0x0a
        ? "image/png"
        : rawHeaderBytes.length >= 12 &&
            rawHeaderBytes[0] === 0x52 &&
            rawHeaderBytes[1] === 0x49 &&
            rawHeaderBytes[2] === 0x46 &&
            rawHeaderBytes[3] === 0x46 &&
            rawHeaderBytes[8] === 0x57 &&
            rawHeaderBytes[9] === 0x45 &&
            rawHeaderBytes[10] === 0x42 &&
            rawHeaderBytes[11] === 0x50
          ? "image/webp"
          : null;

  const declaredMime = String(file.type || "").split(";")[0].trim().toLowerCase();
  const normalizedDeclared = declaredMime === "image/jpg" ? "image/jpeg" : declaredMime;
  const mimeType = sniffedMime || (normalizedDeclared && normalizedDeclared !== "application/octet-stream" ? normalizedDeclared : "");
  if (!ALLOWED_MIME_TYPES.has(mimeType)) {
    return jsonResponse(
      { ok: false, stage: "FORMAT", error: "نوع الملف غير مدعوم. المسموح: JPEG أو PNG أو WebP." },
      415
    );
  }

  const ext = mimeType === "image/png" ? "png" : mimeType === "image/webp" ? "webp" : "jpg";
  const uploadBlob = new Blob([await file.arrayBuffer()], { type: mimeType });

  const tgForm = new FormData();
  tgForm.append("chat_id", env.TELEGRAM_CHANNEL_ID);
  tgForm.append("caption", sanitizeCaption(productId));
  tgForm.append("disable_notification", "true");
  tgForm.append("photo", uploadBlob, `product_${Date.now()}.${ext}`);

  let tgResp;
  try {
    tgResp = await fetch(`https://api.telegram.org/bot${env.TELEGRAM_BOT_TOKEN}/sendPhoto`, {
      method: "POST",
      body: tgForm,
    });
  } catch {
    return jsonResponse({ ok: false, stage: "TELEGRAM", error: "تعذر الاتصال بخادم تيليجرام لرفع الصورة." }, 502);
  }

  let tgJson;
  try {
    tgJson = await tgResp.json();
  } catch {
    return jsonResponse({ ok: false, stage: "TELEGRAM", error: "استجابة غير صالحة من خادم تيليجرام." }, 502);
  }

  if (!tgResp.ok || !tgJson.ok) {
    return jsonResponse(
      { ok: false, stage: "TELEGRAM", error: tgJson?.description || "فشل إرسال الصورة إلى تيليجرام." },
      502
    );
  }

  const photos = tgJson.result?.photo;
  const bestPhoto = Array.isArray(photos) && photos.length > 0 ? photos[photos.length - 1] : null;
  const fileId = bestPhoto?.file_id;
  const messageId = tgJson.result?.message_id ?? null;

  if (!fileId || !SAFE_FILE_ID_REGEX.test(fileId)) {
    return jsonResponse({ ok: false, stage: "TELEGRAM", error: "لم يرجع تيليجرام معرّف صورة (file_id) صالح." }, 502);
  }

  const imageUrl = `${origin}/image/${encodeURIComponent(fileId)}`;
  return jsonResponse({
    ok: true,
    file_id: fileId,
    message_id: messageId,
    image_url: imageUrl,
    mime_type: mimeType,
  });
}

async function handleGetImage(fileId, env) {
  const configErr = ensureTelegramConfigured(env);
  if (configErr) return jsonResponse({ ok: false, error: configErr }, 500);

  let cleanFileId;
  try {
    cleanFileId = decodeURIComponent(fileId || "").trim();
  } catch {
    return jsonResponse({ ok: false, error: "معرّف الصورة غير صالح." }, 400);
  }
  if (!SAFE_FILE_ID_REGEX.test(cleanFileId)) {
    return jsonResponse({ ok: false, error: "معرّف الصورة غير صالح." }, 400);
  }

  const getFileUrl = `https://api.telegram.org/bot${env.TELEGRAM_BOT_TOKEN}/getFile?file_id=${encodeURIComponent(cleanFileId)}`;
  let metaResp;
  let metaJson;
  try {
    metaResp = await fetch(getFileUrl);
    if (!metaResp.ok) {
      return jsonResponse({ ok: false, error: "تعذر جلب مسار الصورة من تيليجرام." }, 404);
    }
    metaJson = await metaResp.json();
  } catch {
    return jsonResponse({ ok: false, error: "تعذر الاتصال بخدمة تيليجرام لجلب الصورة." }, 502);
  }
  const filePath = metaJson?.result?.file_path;
  if (!metaJson?.ok || typeof filePath !== "string" || !filePath || filePath.includes("..")) {
    return jsonResponse({ ok: false, error: "الصورة غير موجودة في تيليجرام." }, 404);
  }

  const cdnUrl = `https://api.telegram.org/file/bot${env.TELEGRAM_BOT_TOKEN}/${filePath}`;
  let imgResp;
  try {
    imgResp = await fetch(cdnUrl);
  } catch {
    return jsonResponse({ ok: false, error: "تعذر تنزيل بيانات الصورة من تيليجرام." }, 502);
  }
  if (!imgResp.ok || !imgResp.body) {
    return jsonResponse({ ok: false, error: "تعذر تنزيل بيانات الصورة." }, 502);
  }

  return new Response(imgResp.body, {
    status: 200,
    headers: {
      "Content-Type": imgResp.headers.get("Content-Type") || contentTypeFromPath(filePath),
      "Cache-Control": "public, max-age=31536000, immutable",
      "X-Content-Type-Options": "nosniff",
    },
  });
}

async function handleDelete(request, env) {
  const configErr = ensureTelegramConfigured(env);
  if (configErr) return jsonResponse({ ok: false, error: configErr }, 500);

  const authResult = await authorizeAdmin(request, env);
  if (!authResult.ok) {
    return jsonResponse({ ok: false, error: authResult.error }, authResult.status);
  }

  let body;
  try {
    body = await request.json();
  } catch {
    return jsonResponse({ ok: false, error: "JSON غير صالح." }, 400);
  }

  const messageId = Number(body?.message_id);
  if (!Number.isInteger(messageId) || messageId <= 0) {
    return jsonResponse({ ok: true, skipped: true, reason: "no_message_id" });
  }

  const tgResp = await fetch(`https://api.telegram.org/bot${env.TELEGRAM_BOT_TOKEN}/deleteMessage`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      chat_id: env.TELEGRAM_CHANNEL_ID,
      message_id: messageId,
    }),
  });
  const tgJson = await tgResp.json().catch(() => ({ ok: false }));
  if (!tgResp.ok || !tgJson.ok) {
    return jsonResponse({ ok: false, error: tgJson?.description || "تعذر حذف الرسالة من تيليجرام." }, 502);
  }
  return jsonResponse({ ok: true, deleted: true });
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const path = url.pathname;

    if (request.method === "GET" && path === "/health") {
      return jsonResponse({
        ok: true,
        service: "alfashn-telegram-proxy",
        configured: Boolean(env.TELEGRAM_BOT_TOKEN && env.TELEGRAM_CHANNEL_ID && env.ADMIN_ALLOWED_EMAILS),
      });
    }

    if (request.method === "POST" && path === "/upload") {
      return handleUpload(request, env, url.origin);
    }

    if (request.method === "POST" && path === "/delete") {
      return handleDelete(request, env);
    }

    if (request.method === "GET" && path.startsWith("/image/")) {
      const fileId = path.slice("/image/".length);
      return handleGetImage(fileId, env);
    }

    return jsonResponse({ ok: false, error: "المسار غير موجود." }, 404);
  },
};
