package com.example.data.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import com.example.data.model.BusinessCard
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.regex.Pattern
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class OcrScanResult(
    val rawText: String,
    val parsedCard: BusinessCard,
    val imageUri: String = ""
)

object CardOcrHelper {

    fun saveBitmapToStorage(context: Context, bitmap: Bitmap, prefix: String = "card"): String {
        return try {
            val dir = java.io.File(context.filesDir, "scanned_cards")
            if (!dir.exists()) dir.mkdirs()
            val file = java.io.File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
            java.io.FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            ""
        }
    }

    fun rotateBitmapIfNeeded(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return bitmap
            val exif = android.media.ExifInterface(inputStream)
            inputStream.close()
            val orientation = exif.getAttributeInt(
                android.media.ExifInterface.TAG_ORIENTATION,
                android.media.ExifInterface.ORIENTATION_NORMAL
            )
            val matrix = android.graphics.Matrix()
            when (orientation) {
                android.media.ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                android.media.ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                android.media.ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                else -> return bitmap
            }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            bitmap
        }
    }

    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private val emailPattern = Pattern.compile(
        "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}",
        Pattern.CASE_INSENSITIVE
    )

    private val phonePattern = Pattern.compile(
        "(?:\\+?\\d{1,3}[-.\\s]?)?\\(?\\d{3}\\)?[-.\\s]?\\d{3}[-.\\s]?\\d{4}"
    )

    private val websitePattern = Pattern.compile(
        "(https?://[a-zA-Z0-9.-]+(?:\\.[a-zA-Z]{2,})|www\\.[a-zA-Z0-9.-]+(?:\\.[a-zA-Z]{2,})|[a-zA-Z0-9.-]+\\.(?:com|ai|io|co|org|net|design|tech|app|dev))",
        Pattern.CASE_INSENSITIVE
    )

    private val titleKeywords = listOf(
        "ceo", "cto", "cfo", "coo", "cmo", "founder", "co-founder", "president",
        "vice president", "vp", "director", "head of", "manager", "lead", "engineer",
        "designer", "architect", "partner", "consultant", "developer", "specialist"
    )

    private val companyKeywords = listOf(
        "inc", "llc", "ltd", "corp", "corporation", "technologies", "labs", "capital",
        "partners", "ventures", "studio", "group", "holdings", "design", "agency"
    )

    suspend fun processImage(image: InputImage): OcrScanResult =
        suspendCancellableCoroutine { continuation ->
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val lines = visionText.textBlocks.flatMap { it.lines.map { line -> line.text.trim() } }
                        .filter { it.isNotBlank() }
                    val rawText = visionText.text
                    val heights = visionText.textBlocks.flatMap { it.lines }
                        .associate { it.text.trim() to (it.boundingBox?.height() ?: 0) }
                    val parsed = parseLinesToCard(lines, rawText, heights)
                    continuation.resume(OcrScanResult(rawText, parsed))
                }
                .addOnFailureListener { e ->
                    continuation.resumeWithException(e)
                }
        }

    fun parseLinesToCard(lines: List<String>, fullRawText: String, heights: Map<String, Int> = emptyMap()): BusinessCard {
        fun rx(p: String) = Regex(p, RegexOption.IGNORE_CASE)
        val tld = "(com|in|org|net|io|co|ai|dev|app|tech|biz|info)"
        val emailRx = rx("[a-z0-9._%+-]+@[a-z0-9-]+(\\.[a-z0-9-]+)+")
        val urlRx = rx("(https?://)?(www\\.)?[a-z0-9-]+(\\.[a-z0-9-]+)*\\.$tld\\b(/\\S*)?")
        val linkLine = rx("@|www|https?:|\\.\\s?$tld\\b")
        val phoneRx = Regex("\\+?\\(?\\d[\\d\\s().-]{6,}\\d")
        val addressRx = rx("\\b(road|rd|street|st|lane|nagar|floor|estate|marg|sector|plot|shop|office no|near|opp|bldg|building|tower|complex|suite|ave|blvd|mumbai|thane|pune|delhi|bengaluru|bangalore|chennai|hyderabad|kolkata)\\b|\\b\\d{3}\\s?\\d{3}\\b")
        val titleRx = rx("\\b(ceo|cto|cfo|coo|founder|president|vp|director|head|manager|lead|engineer|designer|architect|partner|consultant|developer|proprietor|owner|executive|officer|analyst|advocate|doctor|professor)\\b")
        val companyRx = rx("\\b(pvt|ltd|llp|llc|inc|corp|company|technologies|solutions|industries|enterprises|labs|studios?|group|associates|ventures|systems|services|traders|agency|clinic|hospital)\\b")

        var email = ""
        var website = ""
        var landline = ""
        val mobiles = mutableListOf<String>()
        val rest = mutableListOf<String>()
        val address = mutableListOf<String>()

        for (raw in lines.map { it.trim() }.filter { it.isNotBlank() }) {
            if (linkLine.containsMatchIn(raw)) {
                // OCR often splits links ("john @ acme . com"): close gaps around punctuation first
                var t = raw.replace(Regex("\\s*([@./])\\s*"), "$1")
                emailRx.find(t)?.let { if (email.isBlank()) email = it.value.lowercase() }
                t = emailRx.replace(t, " ")
                urlRx.find(t)?.let { if (website.isBlank()) website = it.value.lowercase() }
                if (emailRx.containsMatchIn(raw.replace(" ", "")) || urlRx.containsMatchIn(t)) continue
            }
            if (addressRx.containsMatchIn(raw)) { address += raw; continue }
            val numbers = phoneRx.findAll(raw).map { it.value.trim() }
                .filter { n -> n.count { it.isDigit() } in 8..13 }.toList()
            if (numbers.isNotEmpty()) {
                if (!rx("\\bfax\\b").containsMatchIn(raw)) numbers.forEach { n ->
                    if (n.startsWith("0") || rx("\\b(tel|off|office|landline)\\b").containsMatchIn(raw)) {
                        if (landline.isBlank()) landline = n
                    } else if (n !in mobiles) mobiles += n
                }
                continue
            }
            rest += raw
        }

        fun squash(v: String) = v.lowercase().filter { it.isLetterOrDigit() }
        val free = setOf("gmail", "yahoo", "hotmail", "outlook", "rediffmail", "icloud")
        val domain = (if (website.isNotBlank()) website.substringAfter("//").removePrefix("www.") else email.substringAfter("@", ""))
            .substringBefore(".").takeIf { it !in free }.orEmpty()

        val title = rest.firstOrNull { titleRx.containsMatchIn(it) }.orEmpty()
        var company = rest.firstOrNull { companyRx.containsMatchIn(it) && it != title }
            ?: rest.firstOrNull { domain.length > 2 && squash(it).length > 2 && (squash(it).contains(domain) || domain.contains(squash(it))) }
            ?: ""
        val local = squash(email.substringBefore("@", ""))
        val names = rest.filter { l ->
            val words = l.split(Regex("\\s+"))
            l != title && l != company && words.size in 1..4 &&
                l.all { it.isLetter() || it in " .'-" } && words.all { it.first().isUpperCase() } &&
                !titleRx.containsMatchIn(l) && !companyRx.containsMatchIn(l)
        }.sortedWith(compareByDescending<String> { l ->
            // a name that matches the email address beats position or size
            (if (l.split(" ").any { it.length > 2 && local.contains(squash(it)) }) 4 else 0) +
                (if (l.trim().contains(' ')) 2 else 0)
        }.thenByDescending { heights[it] ?: 0 }) // then largest print
        val name = names.firstOrNull().orEmpty()
        val second = names.getOrNull(1)?.takeIf { it.contains(' ') && mobiles.size > 1 }.orEmpty()
        if (company.isBlank() && domain.isNotBlank()) company = domain.replaceFirstChar { it.uppercase() }

        val about = "$company $title ${rest.joinToString(" ")}"
        val category = listOf(
            "Healthcare" to "clinic|hospital|doctor|dental|pharma|health|medical",
            "Legal" to "advocate|legal|law|attorney|notary",
            "Finance" to "finance|capital|bank|insurance|invest|accountant|wealth",
            "Design" to "design|studio|creative|architect|interior|photograph",
            "Manufacturing" to "industries|manufactur|laser|engineering works|fabricat|steel|metal",
            "Technology" to "tech|software|digital|developer|systems|engineer|data"
        ).firstOrNull { rx("\\b(${it.second})").containsMatchIn(about) }?.first ?: "Misc"

        return BusinessCard(
            name = name, secondaryName = second, company = company, title = title,
            phone = mobiles.getOrNull(0).orEmpty(), secondaryPhone = mobiles.getOrNull(1).orEmpty(),
            telephone = landline, email = email, website = website,
            address = address.joinToString(", "), category = category,
            notes = "", tags = emptyList()
        )
    }

    fun createSampleCardBitmap(isBackSide: Boolean): Bitmap {
        val width = 1050
        val height = 600
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint().apply {
            color = if (isBackSide) Color.rgb(15, 23, 42) else Color.rgb(24, 30, 48)
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 32f, 32f, bgPaint)

        // Accent strip
        val accentPaint = Paint().apply {
            color = if (isBackSide) Color.rgb(14, 165, 233) else Color.rgb(0, 245, 212)
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(40f, 40f, 80f, height.toFloat() - 40f), 12f, 12f, accentPaint)

        val textPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
        }

        if (!isBackSide) {
            // Front side
            textPaint.textSize = 52f
            textPaint.isFakeBoldText = true
            canvas.drawText("JORDAN STERLING", 120f, 130f, textPaint)

            textPaint.textSize = 34f
            textPaint.isFakeBoldText = false
            textPaint.color = Color.rgb(0, 245, 212)
            canvas.drawText("Founder & Chief Architect", 120f, 185f, textPaint)

            textPaint.textSize = 40f
            textPaint.isFakeBoldText = true
            textPaint.color = Color.rgb(226, 232, 240)
            canvas.drawText("SYNAPSE QUANTUM SYSTEMS", 120f, 290f, textPaint)

            textPaint.textSize = 30f
            textPaint.isFakeBoldText = false
            textPaint.color = Color.rgb(203, 213, 225)
            canvas.drawText("Phone: +1 (555) 789-0123", 120f, 370f, textPaint)
            canvas.drawText("Email: jordan@synapsequantum.io", 120f, 420f, textPaint)
            canvas.drawText("Web: https://synapsequantum.io", 120f, 470f, textPaint)
            canvas.drawText("Office: 100 Innovation Blvd, Suite 400, Austin, TX", 120f, 520f, textPaint)
        } else {
            // Back side
            textPaint.textSize = 48f
            textPaint.isFakeBoldText = true
            textPaint.color = Color.rgb(14, 165, 233)
            canvas.drawText("NEXT-GEN QUANTUM CLOUD", 120f, 160f, textPaint)

            textPaint.textSize = 32f
            textPaint.isFakeBoldText = false
            textPaint.color = Color.rgb(226, 232, 240)
            canvas.drawText("Accelerating Discovery with Edge QPU Architectures", 120f, 220f, textPaint)

            textPaint.textSize = 28f
            textPaint.color = Color.rgb(148, 163, 184)
            canvas.drawText("• Series B Funded • 25+ Global Patents • SOC2 Certified", 120f, 320f, textPaint)
            canvas.drawText("Scan QR or connect on LinkedIn: /in/jordan-sterling", 120f, 380f, textPaint)
            canvas.drawText("Partner Inquiries: partners@synapsequantum.io", 120f, 440f, textPaint)
        }

        return bitmap
    }
}
