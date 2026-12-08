package com.example.core.constants

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.GlutenFreeShop
import com.example.data.model.ProductEntry

object ShareHelper {
    private const val APP_DOWNLOAD_LINK = "https://play.google.com/store/apps/details?id=com.aistudio.celiacdz.krmpqt"

    fun shareShop(context: Context, shop: GlutenFreeShop) {
        val statusLabel = if (shop.status == "verified") {
            "موثّق مجتمعياً ✅"
        } else {
            val remaining = (AlgerianSeedCatalog.VERIFICATION_CONFIRMATION_THRESHOLD - shop.confirmationsCount).coerceAtLeast(1)
            "قيد التحقق (يحتاج $remaining تأكيدات للتوثيق) ⏳"
        }
        val text = buildString {
            appendLine("🌿 محل يوفر منتجات خالية من الغلوتين في ولاية ${shop.wilayaName}:")
            appendLine("📍 ${shop.name}")
            appendLine("🏠 العنوان: ${shop.address}")
            if (shop.availableItems.isNotBlank()) {
                appendLine("🥖 المتوفر: ${shop.availableItems}")
            }
            appendLine("حالة التوثيق: $statusLabel")
            appendLine()
            appendLine("ساهم معنا في تأكيد المحل ومساعدة مرضى السيلياك في الجزائر عبر تطبيق سيلياك الجزائر:")
            append(APP_DOWNLOAD_LINK)
        }
        sharePlainText(context, text, "مشاركة محل خالٍ من الغلوتين")
    }

    fun shareProduct(context: Context, product: ProductEntry) {
        val badge = when (product.safetyStatus) {
            "safe" -> "آمن ✅"
            "traces" -> "قد يحتوي على آثار ⚠️"
            else -> "غير آمن ❌"
        }
        val text = buildString {
            appendLine("🔍 فحص منتج لمرضى السيلياك في الجزائر:")
            appendLine("📦 ${product.nameAr} (${product.brand})")
            appendLine("الحالة: $badge")
            if (product.notesAr.isNotBlank()) {
                appendLine("ملاحظة: ${product.notesAr}")
            }
            appendLine("تاريخ آخر تحقق: ${product.lastVerifiedDate}")
            appendLine()
            appendLine("تصفح دليل المنتجات الكامل مجاناً عبر تطبيق سيلياك الجزائر:")
            append(APP_DOWNLOAD_LINK)
        }
        sharePlainText(context, text, "مشاركة حالة منتج")
    }

    fun shareReferral(context: Context, referralCode: String) {
        val text = buildString {
            appendLine("💚 أدعوك لتجربة تطبيق «سيلياك الجزائر» المجاني لمرضى السيلياك وعائلاتهم!")
            appendLine("🗺️ خريطة محلات بدون غلوتين في 58 ولاية")
            appendLine("🛒 دليل المنتجات الجزائرية الآمنة")
            appendLine("🩺 متابعة الوزن والفيتامينات ومجتمع داعم")
            appendLine()
            appendLine("استعمل رمز الدعوة الخاص بي عند التسجيل: $referralCode")
            append(APP_DOWNLOAD_LINK)
        }
        sharePlainText(context, text, "دعوة صديق لتطبيق سيلياك الجزائر")
    }

    fun openInGoogleMaps(context: Context, latitude: Double, longitude: Double, label: String) {
        val encodedLabel = Uri.encode(label)
        val uri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    private fun sharePlainText(context: Context, text: String, chooserTitle: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
