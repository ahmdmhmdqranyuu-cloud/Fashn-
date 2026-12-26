package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.StoreUiState
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BeigeBorder
import com.example.ui.theme.BeigeOnAccent
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen
import com.example.util.TelegramImageStorageHelper
import com.example.util.formatWhatsAppDisplay
import com.example.util.normalizeWhatsAppNumber
import kotlinx.coroutines.launch

@Composable
fun AdminWhatsAppSettingsTab(
    uiState: StoreUiState,
    onSaveDefaultWhatsApp: (rawNumber: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onSaveTelegramProxyUrl: (rawUrl: String, onResult: (Boolean, String) -> Unit) -> Unit = { _, cb -> cb(true, "") },
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var phoneInput by remember(uiState.defaultWhatsAppNumber) {
        mutableStateOf(uiState.defaultWhatsAppNumber)
    }
    var statusMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    var proxyInput by remember(uiState.telegramProxyUrl) {
        mutableStateOf(uiState.telegramProxyUrl)
    }
    var proxyStatus by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var isCheckingProxy by remember { mutableStateOf(false) }

    val previewNormalized = remember(phoneInput) {
        normalizeWhatsAppNumber(phoneInput, fallback = "")
    }
    val normalizedProxy = remember(proxyInput) {
        TelegramImageStorageHelper.normalizeProxyBaseUrl(proxyInput)
    }
    val customCount = remember(uiState.managedProducts) {
        uiState.managedProducts.count { !it.whatsappNumber.isNullOrBlank() }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_whatsapp_settings_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "global_whatsapp_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, BeigeBorder),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Phone, contentDescription = null, tint = BrandOrangeDeep)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "رقم واتساب العام لاستقبال الطلبات",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Text(
                                "الرقم الحالي: ${formatWhatsAppDisplay(uiState.defaultWhatsAppNumber)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SuccessGreen
                            )
                        }
                    }

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = {
                            phoneInput = it
                            statusMessage = null
                        },
                        label = { Text("رقم واتساب (مثال: 201554867720 أو 01554867720)") },
                        placeholder = { Text("201554867720") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_default_whatsapp_input")
                    )

                    if (previewNormalized.isNotEmpty()) {
                        Text(
                            "الصيغة الدولية المستخدمة في الإرسال: $previewNormalized (بدون + أو مسافات)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (phoneInput.isNotBlank()) {
                        Text(
                            "يرجى إدخال رقم دولي صالح من 8 إلى 15 رقماً",
                            style = MaterialTheme.typography.labelMedium,
                            color = BadgeRed
                        )
                    }

                    Button(
                        onClick = {
                            onSaveDefaultWhatsApp(phoneInput) { ok, msg ->
                                statusMessage = ok to msg
                            }
                        },
                        enabled = !uiState.isSubmitting && previewNormalized.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandOrange,
                            contentColor = BeigeOnAccent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_save_whatsapp_button")
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = BeigeOnAccent,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جارٍ الحفظ والمزامنة...")
                        } else {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("حفظ ومزامنة رقم واتساب العام", fontWeight = FontWeight.Bold)
                        }
                    }

                    statusMessage?.let { (ok, msg) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                                contentDescription = null,
                                tint = if (ok) SuccessGreen else BadgeRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (ok) SuccessGreen else BadgeRed
                            )
                        }
                    }
                }
            }
        }

        item(key = "per_product_hint_card") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "أرقام واتساب الخاصة بكل منتج",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                    )
                    Text(
                        "يمكنك تحديد رقم واتساب خاص لأي منتج من شاشة إضافة/تعديل المنتج. عند ترك الحقل فارغاً يستخدم التطبيق الرقم العام أعلاه تلقائياً. رقم استقبال الطلبات مستقل تماماً عن رقم هاتف العميل.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "عدد المنتجات التي تستخدم رقماً مخصصاً حالياً: $customCount",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrandOrangeDeep
                    )
                }
            }
        }

        item(key = "telegram_storage_settings_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, BeigeBorder),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_telegram_settings_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = BrandOrangeDeep)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "إعدادات تخزين صور تيليجرام",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Text(
                                if (uiState.telegramProxyUrl.isNotBlank()) "الوسيط متصل ومُعد للمزامنة" else "لم يتم ربط رابط وسيط Cloudflare Worker بعد",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (uiState.telegramProxyUrl.isNotBlank()) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        "يُحفظ رمز البوت (Bot Token) داخل أسرار Cloudflare Worker فقط ولا يُخزَّن داخل التطبيق أبداً. أدخل هنا رابط الوسيط العام الذي يبدأ بـ https:// فقط.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = proxyInput,
                        onValueChange = {
                            proxyInput = it
                            proxyStatus = null
                        },
                        label = { Text("رابط وسيط تيليجرام (Cloudflare Worker)") },
                        placeholder = { Text("https://alfashn-telegram-proxy.example.workers.dev") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_telegram_proxy_input")
                    )

                    if (proxyInput.isNotBlank() && normalizedProxy.isEmpty()) {
                        Text(
                            "أدخل رابطاً آمناً يبدأ بـ https:// بدون استعلامات أو مسافات",
                            style = MaterialTheme.typography.labelMedium,
                            color = BadgeRed
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onSaveTelegramProxyUrl(proxyInput) { ok, msg ->
                                    proxyStatus = ok to msg
                                }
                            },
                            enabled = !uiState.isSubmitting && normalizedProxy.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandOrange,
                                contentColor = BeigeOnAccent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_save_telegram_proxy_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("حفظ الرابط", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                isCheckingProxy = true
                                proxyStatus = null
                                scope.launch {
                                    val health = TelegramImageStorageHelper.checkHealth(proxyInput)
                                    isCheckingProxy = false
                                    proxyStatus = (health.reachable && health.configured) to health.message
                                }
                            },
                            enabled = !isCheckingProxy && normalizedProxy.isNotEmpty(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("admin_test_telegram_proxy_button")
                        ) {
                            if (isCheckingProxy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = BrandOrangeDeep
                                )
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("فحص")
                        }
                    }

                    proxyStatus?.let { (ok, msg) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                                contentDescription = null,
                                tint = if (ok) SuccessGreen else BadgeRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (ok) SuccessGreen else BadgeRed
                            )
                        }
                    }
                }
            }
        }
    }
}
