package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.cloud.CloudOrder
import com.example.ui.components.formatEgp
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

const val STORE_WHATSAPP_NUMBER = "201554867720"
const val STORE_WHATSAPP_DISPLAY = "+201554867720"

fun buildDirectProductWhatsAppMessage(
    customerName: String,
    customerAddress: String,
    customerPhone: String,
    productName: String,
    productDetails: String,
    quantity: Int,
    totalPrice: Double,
    customerNotes: String
): String = buildString {
    val cleanNotes = customerNotes.trim().ifEmpty { "لا توجد ملاحظات" }
    appendLine("طلب جديد من متجر الفشن")
    appendLine()
    appendLine("اسم العميل: ${customerName.trim()}")
    appendLine()
    appendLine("عنوان العميل: ${customerAddress.trim()}")
    appendLine()
    appendLine("رقم التواصل: ${customerPhone.trim()}")
    appendLine()
    appendLine("اسم المنتج: ${productName.trim()}")
    appendLine()
    appendLine("تفاصيل المنتج: ${productDetails.trim()}")
    appendLine()
    appendLine("الكمية: $quantity")
    appendLine()
    appendLine("السعر الإجمالي: ${formatEgp(totalPrice)}")
    appendLine()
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

fun buildWhatsAppUrl(message: String): String {
    val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.toString())
        .replace("+", "%20")
    return "https://wa.me/$STORE_WHATSAPP_NUMBER?text=$encoded"
}

fun openWhatsAppOrder(context: Context, message: String): Boolean {
    val uri = Uri.parse(buildWhatsAppUrl(message))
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
