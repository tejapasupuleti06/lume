package com.lume.tracker.tracking

import com.lume.tracker.data.MerchantRuleEntity
import com.lume.tracker.data.TxKind
import kotlin.math.roundToLong

data class ParsedPayment(
    val merchant: String,
    val amount: Double,
    val sector: String,
    val source: String,
    val kind: String,
    val fingerprint: String
)

object PaymentParser {
    // Matches INR / USD / EUR / GBP formats: "₹450", "Rs. 1,299.50", "INR 850", "$14.20"
    private val amountRegex = Regex(
        """(?:₹|rs\.?|inr|\$|€|£)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""",
        RegexOption.IGNORE_CASE
    )

    // Matches merchant phrases like "to Swiggy", "at Uber", "paid to Blue Bottle"
    private val merchantRegex = Regex(
        """(?:paid to|sent to|at|to|from|towards|merchant[:\s]+)\s*([A-Za-z0-9&'.\- ]{2,32})""",
        RegexOption.IGNORE_CASE
    )

    private val debitWords = listOf("debited", "paid", "spent", "sent", "charged", "purchase", "payment of", "deducted", "withdrawn")
    private val refundWords = listOf("refund", "credited", "cashback", "reversed", "received")
    private val selfTransferWords = listOf("self transfer", "own account", "linked account", "credit card bill", "internal transfer")

    private val knownPaymentPackages = setOf(
        "com.google.android.apps.nbu.paisa.user", // Google Pay (India)
        "com.phonepe.app",                        // PhonePe
        "net.one97.paytm",                        // Paytm
        "in.org.npci.upiapp",                     // BHIM
        "in.amazon.mShop.android.shopping",       // Amazon Pay
        "com.whatsapp",                           // WhatsApp Pay
        "com.snapwork.hdfc",                      // HDFC
        "com.csam.icici.bank.imobile",            // ICICI iMobile
        "com.sbi.lotusintouch",                   // SBI YONO
        "com.axis.mobile",                        // Axis
        "com.msf.kbank.mobile",                   // Kotak
        "com.google.android.apps.messaging",      // SMS (Google Messages)
        "com.samsung.android.messaging",          // Samsung Messages
        "com.google.android.apps.walletnfcrel"    // Google Wallet
    )

    fun parseNotification(
        packageName: String,
        title: String,
        text: String,
        timestampMs: Long,
        rules: List<MerchantRuleEntity>
    ): ParsedPayment? {
        val combined = "$title $text".trim()
        val lower = combined.lowercase()

        // Ignore OTPs & promotional spam immediately
        if (lower.contains("otp") || lower.contains("verification code") || lower.contains("offer") || lower.contains("get up to")) {
            return null
        }

        val isPaymentSource = packageName in knownPaymentPackages ||
            lower.contains("upi") || lower.contains("a/c") || lower.contains("acct") || lower.contains("card")
        if (!isPaymentSource) return null

        val hasTxKeyword = debitWords.any { lower.contains(it) } ||
            refundWords.any { lower.contains(it) } ||
            selfTransferWords.any { lower.contains(it) }
        if (!hasTxKeyword) return null

        val amtMatch = amountRegex.find(combined) ?: return null
        val amount = amtMatch.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
        if (amount <= 0.0) return null

        val kind = when {
            selfTransferWords.any { lower.contains(it) } -> TxKind.SELF_TRANSFER
            refundWords.any { lower.contains(it) } && debitWords.none { lower.contains(it) } -> TxKind.REFUND
            else -> TxKind.EXPENSE
        }

        val rawMerchant = merchantRegex.find(combined)?.groupValues?.get(1)
            ?.split(" via ", " on ", " using ", " ref ", " avl ", " bal ", " uPI ", ignoreCase = true)
            ?.firstOrNull()
            ?.trim()
            ?.takeIf { it.length >= 2 }
            ?: title.trim().ifBlank { "Payment" }.take(28)

        val sector = classifySector(rawMerchant, lower, rules)
        val source = when {
            lower.contains("upi") || packageName.contains("paisa") || packageName.contains("phonepe") || packageName.contains("paytm") -> "Auto · UPI"
            lower.contains("card") || packageName.contains("wallet") -> "Auto · Card"
            packageName.contains("messaging") -> "Auto · SMS"
            else -> "Auto · Bank"
        }

        // 5-minute deduplication window prevents double logging when UPI + Bank SMS both fire
        val fiveMinBucket = timestampMs / 300_000L
        val normalizedMerchant = rawMerchant.lowercase().replace(Regex("[^a-z0-9]"), "").take(12)
        val fingerprint = "${normalizedMerchant}_${amount.roundToLong()}_${kind}_$fiveMinBucket"

        return ParsedPayment(
            merchant = rawMerchant,
            amount = amount,
            sector = sector,
            source = source,
            kind = kind,
            fingerprint = fingerprint
        )
    }

    fun classifySector(merchant: String, contextText: String, rules: List<MerchantRuleEntity>): String {
        val mLower = merchant.lowercase()
        rules.firstOrNull { mLower.contains(it.pattern.lowercase()) }?.let { return it.sector }
        rules.firstOrNull { contextText.contains(it.pattern.lowercase()) }?.let { return it.sector }
        return "Shopping"
    }

    fun ruleToken(merchant: String): String? =
        merchant.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), "")
            .trim()
            .split(Regex("\\s+"))
            .firstOrNull()
            ?.takeIf { it.length >= 3 }
}
