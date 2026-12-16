package com.example.model

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.ApiVoiceDto
import java.util.Locale

enum class VoiceCategory(val label: String) {
    ALL("All"),
    MALE("Male"),
    FEMALE("Female"),
    KIDS("Kids")
}

data class VoicePersona(
    val id: String,
    val name: String,
    val accent: String,
    val gender: String,
    val style: String,
    val category: VoiceCategory,
    val roleLabel: String,
    val samplePhrase: String,
    @DrawableRes val avatarRes: Int
)

enum class AccentFlagStyle {
    UK, US, NIGERIA, GHANA, KENYA, SOUTH_AFRICA, INDIA, AUSTRALIA, CANADA, FRANCE, GLOBE
}

data class AccentOption(
    val id: String,
    val fullName: String,
    val shortName: String,
    val dropdownLabel: String,
    val flagStyle: AccentFlagStyle,
    val isPopular: Boolean = false
)

data class UserProfile(
    val displayName: String = "Engnr Fannyuy",
    val email: String = "engnrbenignfannyuy@gmail.com",
    val defaultAccentId: String = "",
    val defaultVoiceId: String = "",
    val autoPlay: Boolean = true,
    val saveHistory: Boolean = true,
    val notificationsEnabled: Boolean = false,
    val language: String = "English",
    val proUnlocked: Boolean = true,
    val apiBaseUrl: String = ""
)

data class VoiceGeneration(
    val id: String,
    val text: String,
    val voiceId: String,
    val voiceName: String,
    val accentId: String,
    val accentName: String,
    val durationSeconds: Long,
    val favorite: Boolean,
    val audioFilePath: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

object AccentVoiceCatalog {

    fun fromApiVoices(apiVoices: List<ApiVoiceDto>): List<VoicePersona> {
        val usedAvatars = mutableSetOf<Int>()
        var femaleCount = 0
        var maleCount = 0
        var kidCount = 0

        return apiVoices.map { dto ->
            val nameClean = dto.name.trim().ifBlank { dto.id }
            val accentClean = dto.accent.trim().ifBlank { "English" }
            val genderClean = dto.gender.trim().ifBlank { "Voice" }
            val styleClean = dto.style?.trim().orEmpty()
            val category = classifyCategory(nameClean, genderClean, styleClean)
            val role = if (category == VoiceCategory.KIDS) "(Kid)" else "($genderClean)"

            val catIndex = when (category) {
                VoiceCategory.KIDS -> kidCount++
                VoiceCategory.MALE -> maleCount++
                else -> femaleCount++
            }
            val avatar = pickDistinctAvatar(
                name = nameClean,
                accent = accentClean,
                gender = genderClean,
                category = category,
                categoryIndex = catIndex,
                usedAvatars = usedAvatars
            )
            usedAvatars.add(avatar)

            VoicePersona(
                id = dto.id,
                name = nameClean,
                accent = accentClean,
                gender = genderClean,
                style = styleClean,
                category = category,
                roleLabel = role,
                samplePhrase = "Hello! I am $nameClean. Speak in any accent, anywhere!",
                avatarRes = avatar
            )
        }
    }

    fun deriveAccents(voices: List<VoicePersona>): List<AccentOption> {
        val uniqueAccents = voices.map { it.accent.trim() }.filter { it.isNotBlank() }.distinct()
        val mapped = uniqueAccents.map { rawAccent ->
            val flag = mapAccentFlag(rawAccent)
            val short = extractShortAccentName(rawAccent, flag)
            val twoLine = formatTwoLineAccentName(rawAccent, short)
            val dropdown = formatDropdownLabel(rawAccent, short)
            val popular = flag in setOf(
                AccentFlagStyle.UK,
                AccentFlagStyle.US,
                AccentFlagStyle.NIGERIA,
                AccentFlagStyle.GHANA
            )
            AccentOption(
                id = rawAccent,
                fullName = twoLine,
                shortName = short,
                dropdownLabel = dropdown,
                flagStyle = flag,
                isPopular = popular
            )
        }

        // Order popular accents nicely: British, American, Nigerian, Ghanaian, then alphabetical
        val priorityOrder = listOf(
            AccentFlagStyle.UK,
            AccentFlagStyle.US,
            AccentFlagStyle.NIGERIA,
            AccentFlagStyle.GHANA
        )
        return mapped.sortedWith(
            compareBy<AccentOption> { option ->
                val idx = priorityOrder.indexOf(option.flagStyle)
                if (idx >= 0) idx else Int.MAX_VALUE
            }.thenBy { it.shortName }
        )
    }

    fun popularAccents(accents: List<AccentOption>): List<AccentOption> {
        val preferred = accents.filter { it.isPopular }
        return if (preferred.size >= 4) {
            preferred.take(4)
        } else {
            (preferred + accents.filterNot { it in preferred }).take(4)
        }
    }

    private fun classifyCategory(name: String, gender: String, style: String): VoiceCategory {
        val combined = "$name $gender $style".lowercase(Locale.ROOT)
        return when {
            "kid" in combined || "child" in combined || "boy" in combined ||
                "girl" in combined || "junior" in combined || "princess" in combined -> VoiceCategory.KIDS
            gender.equals("male", ignoreCase = true) -> VoiceCategory.MALE
            gender.equals("female", ignoreCase = true) -> VoiceCategory.FEMALE
            else -> VoiceCategory.ALL
        }
    }

    private val femaleAvatarPool = listOf(
        R.drawable.avatar_female_us,
        R.drawable.avatar_female_uk,
        R.drawable.avatar_aisha,
        R.drawable.avatar_fatima,
        R.drawable.avatar_female_au,
        R.drawable.avatar_female_in,
        R.drawable.avatar_female_ca,
        R.drawable.avatar_female_fr,
        R.drawable.avatar_female_ke,
        R.drawable.avatar_female_za
    )

    private val maleAvatarPool = listOf(
        R.drawable.avatar_male_us,
        R.drawable.avatar_male_uk,
        R.drawable.avatar_bello,
        R.drawable.avatar_samuel,
        R.drawable.avatar_male_au,
        R.drawable.avatar_male_in,
        R.drawable.avatar_male_ca,
        R.drawable.avatar_male_fr,
        R.drawable.avatar_male_gh,
        R.drawable.avatar_male_ng
    )

    private val kidsAvatarPool = listOf(
        R.drawable.avatar_junior,
        R.drawable.avatar_princess
    )

    @DrawableRes
    private fun pickDistinctAvatar(
        name: String,
        accent: String,
        gender: String,
        category: VoiceCategory,
        categoryIndex: Int,
        usedAvatars: Set<Int>
    ): Int {
        val lowerName = name.lowercase(Locale.ROOT)
        val exactMatch = when {
            "bello" in lowerName -> R.drawable.avatar_bello
            "aisha" in lowerName -> R.drawable.avatar_aisha
            "samuel" in lowerName -> R.drawable.avatar_samuel
            "fatima" in lowerName -> R.drawable.avatar_fatima
            "junior" in lowerName -> R.drawable.avatar_junior
            "princess" in lowerName -> R.drawable.avatar_princess
            else -> null
        }
        if (exactMatch != null && exactMatch !in usedAvatars) return exactMatch

        if (category == VoiceCategory.KIDS) {
            return if (gender.equals("female", ignoreCase = true)) {
                R.drawable.avatar_princess
            } else if (gender.equals("male", ignoreCase = true)) {
                R.drawable.avatar_junior
            } else {
                kidsAvatarPool[categoryIndex % kidsAvatarPool.size]
            }
        }

        val isMale = category == VoiceCategory.MALE
        val pool = if (isMale) maleAvatarPool else femaleAvatarPool
        val flag = mapAccentFlag(accent)

        val preferredByAccent = when (flag) {
            AccentFlagStyle.US -> if (isMale) R.drawable.avatar_male_us else R.drawable.avatar_female_us
            AccentFlagStyle.UK -> if (isMale) R.drawable.avatar_male_uk else R.drawable.avatar_female_uk
            AccentFlagStyle.NIGERIA -> if (isMale) R.drawable.avatar_bello else R.drawable.avatar_aisha
            AccentFlagStyle.GHANA -> if (isMale) R.drawable.avatar_male_gh else R.drawable.avatar_fatima
            AccentFlagStyle.KENYA -> if (isMale) R.drawable.avatar_male_ng else R.drawable.avatar_female_ke
            AccentFlagStyle.SOUTH_AFRICA -> if (isMale) R.drawable.avatar_samuel else R.drawable.avatar_female_za
            AccentFlagStyle.INDIA -> if (isMale) R.drawable.avatar_male_in else R.drawable.avatar_female_in
            AccentFlagStyle.AUSTRALIA -> if (isMale) R.drawable.avatar_male_au else R.drawable.avatar_female_au
            AccentFlagStyle.CANADA -> if (isMale) R.drawable.avatar_male_ca else R.drawable.avatar_female_ca
            AccentFlagStyle.FRANCE -> if (isMale) R.drawable.avatar_male_fr else R.drawable.avatar_female_fr
            AccentFlagStyle.GLOBE -> null
        }

        if (preferredByAccent != null && preferredByAccent !in usedAvatars) {
            return preferredByAccent
        }

        val nextUnused = pool.firstOrNull { it !in usedAvatars }
        return nextUnused ?: pool[categoryIndex % pool.size]
    }

    fun mapAccentFlag(accent: String): AccentFlagStyle {
        val lower = accent.lowercase(Locale.ROOT)
        return when {
            "united kingdom" in lower || "british" in lower || "uk" in lower || "england" in lower -> AccentFlagStyle.UK
            "united states" in lower || "american" in lower || "us" in lower -> AccentFlagStyle.US
            "nigeria" in lower -> AccentFlagStyle.NIGERIA
            "ghana" in lower -> AccentFlagStyle.GHANA
            "kenya" in lower -> AccentFlagStyle.KENYA
            "south africa" in lower -> AccentFlagStyle.SOUTH_AFRICA
            "india" in lower -> AccentFlagStyle.INDIA
            "australia" in lower -> AccentFlagStyle.AUSTRALIA
            "canada" in lower -> AccentFlagStyle.CANADA
            "france" in lower || "french" in lower -> AccentFlagStyle.FRANCE
            else -> AccentFlagStyle.GLOBE
        }
    }

    private fun extractShortAccentName(rawAccent: String, flag: AccentFlagStyle): String {
        return when (flag) {
            AccentFlagStyle.UK -> "British"
            AccentFlagStyle.US -> "American"
            AccentFlagStyle.NIGERIA -> "Nigerian"
            AccentFlagStyle.GHANA -> "Ghanaian"
            AccentFlagStyle.KENYA -> "Kenyan"
            AccentFlagStyle.SOUTH_AFRICA -> "South African"
            AccentFlagStyle.INDIA -> "Indian"
            AccentFlagStyle.AUSTRALIA -> "Australian"
            AccentFlagStyle.CANADA -> "Canadian"
            AccentFlagStyle.FRANCE -> "French"
            AccentFlagStyle.GLOBE -> {
                val parens = Regex("\\(([^)]+)\\)").find(rawAccent)?.groupValues?.getOrNull(1)
                parens?.trim()?.ifBlank { rawAccent } ?: rawAccent
            }
        }
    }

    private fun formatTwoLineAccentName(rawAccent: String, shortName: String): String {
        val langPrefix = rawAccent.substringBefore("(").trim().ifBlank { "English" }
        return if (langPrefix.equals(shortName, ignoreCase = true)) {
            shortName
        } else {
            "$shortName\n$langPrefix"
        }
    }

    private fun formatDropdownLabel(rawAccent: String, shortName: String): String {
        return if ("(" in rawAccent) rawAccent else "$shortName Accent"
    }
}
