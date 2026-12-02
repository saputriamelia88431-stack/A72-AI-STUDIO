package com.a72.aistudio.engine

data class PromptOptions(
    val type: String,
    val style: String,
    val language: String,
    val ratio: String,
    val camera: String,
    val lighting: String,
    val duration: String
)

data class PromptResult(val prompt: String, val negative: String)

/**
 * Hybrid v1: deterministic prompt templates + rule-based composition.
 * This is not a cloud LLM; it runs offline and does not call a paid API.
 */
object PromptEngine {
    fun generate(idea: String, options: PromptOptions): PromptResult {
        val subject = idea.trim().ifBlank { "A creative subject in a visually interesting environment" }
        val isVideo = options.type == "VIDEO"
        val style = options.style
        val ratio = options.ratio

        val english = buildString {
            append(subject)
            append(". ")
            append("Visual style: $style. ")
            append("Composition: clear subject separation, balanced framing, coherent background, rich environmental details. ")
            append("Camera: ${options.camera}. ")
            append("Lighting: ${options.lighting}. ")
            append("Aspect ratio: $ratio. ")
            if (isVideo) {
                append("Create a ${options.duration} video sequence. ")
                append("Motion: natural subject movement, physically plausible motion, smooth camera movement, consistent subject appearance and environment between shots. ")
                append("Temporal continuity: maintain the same character identity, clothing, colors, proportions, location, and lighting throughout. ")
                append("Avoid abrupt scene changes; use a clear beginning, middle, and ending. ")
                append("High detail, cinematic composition, stable visual quality.")
            } else {
                append("Photorealistic details, accurate anatomy and proportions, refined textures, crisp focus on the main subject, professional visual quality.")
            }
        }

        val indonesian = buildString {
            append(subject)
            append(". ")
            append("Gaya visual: $style. ")
            append("Komposisi: subjek terlihat jelas, framing seimbang, latar yang mendukung, dan detail lingkungan yang konsisten. ")
            append("Kamera: ${options.camera}. ")
            append("Pencahayaan: ${options.lighting}. ")
            append("Rasio gambar: $ratio. ")
            if (isVideo) {
                append("Buat rangkaian video berdurasi ${options.duration}. ")
                append("Gerakan: gerakan subjek alami, gerakan kamera halus, serta kesinambungan karakter dan lingkungan antaradegan. ")
                append("Jaga identitas karakter, pakaian, warna, proporsi, lokasi, dan pencahayaan tetap konsisten. ")
                append("Hindari perpindahan adegan mendadak; susun pembukaan, bagian tengah, dan penutup yang jelas. ")
            } else {
                append("Detail realistis, anatomi dan proporsi akurat, tekstur halus, fokus tajam pada subjek utama, kualitas visual profesional.")
            }
        }

        val negativeEn = "low quality, blurry, distorted anatomy, extra fingers, missing fingers, malformed hands, duplicated subject, inconsistent face, unwanted text, watermark, logo, oversaturated colors, artifacts"
        val negativeId = "kualitas rendah, buram, anatomi terdistorsi, jari berlebih, tangan tidak wajar, objek ganda, wajah tidak konsisten, teks yang tidak diminta, watermark, logo, warna berlebihan, artefak"

        val prompt = when (options.language) {
            "Indonesia" -> indonesian
            "English" -> english
            else -> "$english\n\nVersi Indonesia:\n$indonesian"
        }
        val negative = if (options.language == "English") negativeEn
            else if (options.language == "Indonesia") negativeId
            else "$negativeEn\n\n$negativeId"

        return PromptResult(prompt, negative)
    }

    fun storyboard(idea: String, duration: String): List<String> {
        val base = idea.trim().ifBlank { "Karakter utama dalam sebuah cerita cinematic" }
        val seconds = duration.substringBefore(" ").toIntOrNull() ?: 60
        val segment = seconds / 6
        val labels = listOf(
            "Establishing shot: perkenalkan $base dan lingkungan.",
            "Medium shot: karakter mulai melakukan tindakan utama.",
            "Detail shot: tampilkan petunjuk atau perkembangan cerita.",
            "Dynamic shot: tingkatkan energi dan intensitas visual.",
            "Resolution: tunjukkan hasil dari tindakan karakter.",
            "Closing shot: akhiri dengan komposisi cinematic yang kuat."
        )
        return labels.mapIndexed { index, label ->
            val start = index * segment
            val end = if (index == 5) seconds else (index + 1) * segment
            "Scene ${index + 1} ($start–${end}s) — $label"
        }
    }
}
