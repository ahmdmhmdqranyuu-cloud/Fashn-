package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.cloud.CloudOrder
import com.example.data.model.Product
import com.example.ui.components.formatEgp
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

const val STORE_WHATSAPP_NUMBER = "201554867720"
const val STORE_WHATSAPP_DISPLAY = "+201554867720"

fun normalizeWhatsAppNumber(
    raw: String?,
    fallback: String = STORE_WHATSAPP_NUMBER
): String {
    if (raw.isNullOrBlank()) return fallback
    val ascii = buildString(raw.length) {
        for (ch in raw) {
            when (ch) {
                in '٠'..'٩' -> append('0' + (ch - '٠'))
                in '۰'..'۹' -> append('0' + (ch - '۰'))
                in '0'..'9' -> append(ch)
            }
        }
    }
    var digits = ascii
    if (digits.startsWith("00") && digits.length > 2) {
        digits = digits.drop(2)
    }
    // Convert Egyptian local mobile format (01xxxxxxxxx) to international 201xxxxxxxxx
    if (digits.length == 11 && digits.startsWith("01")) {
        digits = "2$digits"
    } else if (digits.length == 10 && digits.startsWith("1")) {
        digits = "20$digits"
    }
    return if (digits.length in 8..15) digits else fallback
}

fun formatWhatsAppDisplay(raw: String?): String {
    val clean = normalizeWhatsAppNumber(raw, fallback = STORE_WHATSAPP_NUMBER)
    return "+$clean"
}

fun resolveProductWhatsAppNumber(
    product: Product?,
    defaultStoreNumber: String = STORE_WHATSAPP_NUMBER
): String {
    val globalClean = normalizeWhatsAppNumber(defaultStoreNumber, fallback = STORE_WHATSAPP_NUMBER)
    val productSpecific = normalizeWhatsAppNumber(product?.whatsappNumber, fallback = "")
    return productSpecific.ifEmpty { globalClean }
}

fun buildDirectProductWhatsAppMessage(
    customerName: String,
    customerAddress: String,
    customerPhone: String,
    productName: String,
    productDetails: String,
    quantity: Int,
    totalPrice: Double,
    customerNotes: String,
    categoryName: String = "",
    unitPrice: Double = 0.0,
    productDescription: String = ""
): String = buildString {
    val cleanNotes = customerNotes.trim().ifEmpty { "لا توجد ملاحظات" }
    appendLine("طلب جديد من متجر الفشن")
    appendLine("━━━━━━━━━━━━━━")
    appendLine("اسم المنتج: ${productName.trim()}")
    if (categoryName.isNotBlank()) {
        appendLine("القسم: ${categoryName.trim()}")
    }
    if (productDescription.isNotBlank()) {
        appendLine("وصف المنتج: ${productDescription.trim()}")
    }
    if (unitPrice > 0.0) {
        appendLine("السعر: ${formatEgp(unitPrice)}")
    }
    appendLine("الكمية: $quantity")
    appendLine("تفاصيل المنتج: ${productDetails.trim()}")
    appendLine("━━━━━━━━━━━━━━")
    appendLine("اسم العميل: ${customerName.trim()}")
    appendLine("رقم التواصل: ${customerPhone.trim()}")
    appendLine("عنوان العميل: ${customerAddress.trim()}")
    appendLine("━━━━━━━━━━━━━━")
    appendLine("السعر الإجمالي: ${formatEgp(totalPrice)}")
    append("ملاحظات العميل: $cleanNotes")
}

fun buildOrderWhatsAppMessage(
    orderNumber: String,
    customerName: String,
    customerPhone: String,
    deliveryAddress: String,
    deliveryNotes: String,
    paymentMethod: String,
    promoCode: String,
    itemsSummary: String,
    subtotal: Double,
    discountAmount: Double,
    deliveryFee: Double,
    totalAmount: Double
): String = buildString {
    appendLine("طلب جديد من متجر الفشن")
    appendLine("━━━━━━━━━━━━━━")
    appendLine("رقم الطلب: #$orderNumber")
    appendLine("اسم العميل: $customerName")
    appendLine("رقم التواصل: $customerPhone")
    appendLine("عنوان العميل: $deliveryAddress")
    if (deliveryNotes.isNotBlank()) {
        appendLine("ملاحظات العميل: $deliveryNotes")
    }
    appendLine("طريقة الدفع: $paymentMethod")
    if (promoCode.isNotBlank()) {
        appendLine("كود الخصم: $promoCode")
    }
    appendLine("━━━━━━━━━━━━━━")
    appendLine("المنتجات:")
    appendLine(itemsSummary)
    appendLine("━━━━━━━━━━━━━━")
    appendLine("المجموع الفرعي: ${formatEgp(subtotal)}")
    if (discountAmount > 0.0) {
        appendLine("الخصم: - ${formatEgp(discountAmount)}")
    }
    appendLine("رسوم التوصيل: ${if (deliveryFee == 0.0) "مجاني" else formatEgp(deliveryFee)}")
    append("السعر الإجمالي: ${formatEgp(totalAmount)}")
}

fun buildOrderWhatsAppMessage(order: CloudOrder): String =
    buildOrderWhatsAppMessage(
        orderNumber = order.orderNumber,
        customerName = order.customerName,
        customerPhone = order.customerPhone,
        deliveryAddress = order.deliveryAddress,
        deliveryNotes = order.deliveryNotes,
        paymentMethod = order.paymentMethod,
        promoCode = order.promoCode,
        itemsSummary = order.itemsSummary,
        subtotal = order.subtotal,
        discountAmount = order.discountAmount,
        deliveryFee = order.deliveryFee,
        totalAmount = order.totalAmount
    )

fun buildWhatsAppUrl(
    message: String,
    targetNumber: String = STORE_WHATSAPP_NUMBER
): String {
    val cleanNumber = normalizeWhatsAppNumber(targetNumber, fallback = STORE_WHATSAPP_NUMBER)
    val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.toString())
        .replace("+", "%20")
    return "https://wa.me/$cleanNumber?text=$encoded"
}

fun openWhatsAppOrder(
    context: Context,
    message: String,
    targetNumber: String = STORE_WHATSAPP_NUMBER
): Boolean {
    val uri = Uri.parse(buildWhatsAppUrl(message, targetNumber))
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: Exception) {
        false
    }
}
