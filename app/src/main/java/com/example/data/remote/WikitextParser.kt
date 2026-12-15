package com.example.data.remote

import com.example.data.model.Alignment
import com.example.data.model.WikiGalleryImage

data class ParsedWikiCharacter(
    val realName: String = "",
    val currentAlias: String = "",
    val aliases: List<String> = emptyList(),
    val universe: String = "",
    val affiliation: String = "",
    val creators: String = "",
    val firstAppearance: String = "",
    val alignment: Alignment = Alignment.MULTIVERSE,
    val powers: List<String> = emptyList(),
    val equipment: List<String> = emptyList(),
    val costumeParagraphs: List<String> = emptyList(),
    val galleryCaptions: Map<String, String> = emptyMap()
)

object WikitextParser {

    fun parse(wikitext: String, title: String, categoryNames: List<String>): ParsedWikiCharacter {
        if (wikitext.isBlank()) {
            return ParsedWikiCharacter(
                universe = inferUniverseFromTitleOrCategories(title, categoryNames),
                alignment = inferAlignment(categoryNames)
            )
        }

        val realName = extractTemplateField(wikitext, listOf("RealName", "Name", "FullName"))
        val currentAlias = extractTemplateField(wikitext, listOf("CurrentAlias", "Alias"))
        val rawAliases = extractTemplateField(wikitext, listOf("Aliases", "OtherAliases"))
        val aliases = rawAliases.split(",", ";", "\n", "*")
            .map { cleanWikiMarkup(it).trim() }
            .filter { it.isNotBlank() && it.length > 1 }
            .distinct()
            .take(12)

        val universeField = cleanWikiMarkup(
            extractTemplateField(wikitext, listOf("Universe", "Reality"))
        ).ifBlank { inferUniverseFromTitleOrCategories(title, categoryNames) }

        val affiliation = cleanWikiMarkup(
            extractTemplateField(wikitext, listOf("Affiliation", "Affiliations", "Team"))
        )
        val creators = cleanWikiMarkup(
            extractTemplateField(wikitext, listOf("Creators", "Creator"))
        )
        val firstAppearance = cleanWikiMarkup(
            extractTemplateField(wikitext, listOf("First", "FirstAppearance"))
        )
        val alignmentRaw = cleanWikiMarkup(
            extractTemplateField(wikitext, listOf("Alignment"))
        )

        val alignment = when {
            alignmentRaw.contains("Good", ignoreCase = true) -> Alignment.HERO
            alignmentRaw.contains("Bad", ignoreCase = true) -> Alignment.VILLAIN
            alignmentRaw.contains("Neutral", ignoreCase = true) -> Alignment.ANTI_HERO
            else -> inferAlignment(categoryNames)
        }

        val powersSection = extractSection(wikitext, listOf("Powers", "Abilities", "Powers and Abilities"))
        val powers = extractBulletPoints(powersSection).take(10)

        val equipmentSection = extractSection(
            wikitext,
            listOf("Equipment", "Paraphernalia", "Costume", "Costumes", "Suits", "Weapons", "Transportation")
        )
        val equipment = extractBulletPoints(equipmentSection).take(12)

        val costumeParagraphs = buildCostumeParagraphs(wikitext, equipmentSection)
        val galleryCaptions = extractGalleryCaptions(wikitext)

        return ParsedWikiCharacter(
            realName = cleanWikiMarkup(realName),
            currentAlias = cleanWikiMarkup(currentAlias),
            aliases = aliases,
            universe = universeField,
            affiliation = affiliation,
            creators = creators,
            firstAppearance = firstAppearance,
            alignment = alignment,
            powers = powers,
            equipment = equipment,
            costumeParagraphs = costumeParagraphs,
            galleryCaptions = galleryCaptions
        )
    }

    fun inferUniverseFromTitleOrCategories(title: String, categories: List<String>): String {
        val parenMatch = Regex("\\(([^)]+)\\)").find(title)?.groupValues?.getOrNull(1)
        if (!parenMatch.isNullOrBlank()) return parenMatch
        val universeCat = categories.firstOrNull {
            it.contains("Earth", ignoreCase = true) ||
                it.contains("Universe", ignoreCase = true) ||
                it.contains("Arrowverse", ignoreCase = true) ||
                it.contains("Flashpoint", ignoreCase = true) ||
                it.contains("Injustice", ignoreCase = true)
        }
        return universeCat?.removePrefix("Category:")?.replace("_", " ") ?: "DC Multiverse"
    }

    fun inferAlignment(categories: List<String>): Alignment {
        val joined = categories.joinToString(" ").lowercase()
        return when {
            joined.contains("villain") || joined.contains("rogues") -> Alignment.VILLAIN
            joined.contains("anti-hero") -> Alignment.ANTI_HERO
            joined.contains("hero") || joined.contains("justice league") || joined.contains("titans") -> Alignment.HERO
            else -> Alignment.MULTIVERSE
        }
    }

    fun filterAndMapGalleryImages(
        pages: List<WikiPageDto>,
        captions: Map<String, String>
    ): List<WikiGalleryImage> {
        return pages.mapNotNull { page ->
            val info = page.imageInfo?.firstOrNull() ?: return@mapNotNull null
            val url = info.url ?: return@mapNotNull null
            val mime = info.mime.orEmpty()
            val width = info.width ?: 0
            val height = info.height ?: 0
            val titleLower = page.title.lowercase()

            val isValidImage = (mime.startsWith("image/") && !mime.contains("svg")) &&
                (width == 0 || width >= 140) &&
                (height == 0 || height >= 140) &&
                !titleLower.contains("placeholder") &&
                !titleLower.contains("stub") &&
                !titleLower.contains("icon") &&
                !titleLower.contains("flag_") &&
                !titleLower.contains("dc_comics_logo")

            if (!isValidImage) return@mapNotNull null

            val cleanTitle = page.title.removePrefix("File:").substringBeforeLast(".")
                .replace("_", " ")
            val normalizedKey = page.title.removePrefix("File:").lowercase().replace(" ", "_")
            val caption = captions[normalizedKey]
                ?: inferCostumeCaption(cleanTitle)

            WikiGalleryImage(
                title = cleanTitle,
                url = url,
                caption = caption
            )
        }.sortedByDescending { img ->
            val lower = (img.title + " " + img.caption).lowercase()
            when {
                lower.contains("suit") || lower.contains("costume") || lower.contains("armor") -> 3
                lower.contains("rebirth") || lower.contains("new 52") || lower.contains("earth") -> 2
                else -> 1
            }
        }
    }

    private fun inferCostumeCaption(cleanTitle: String): String {
        val lower = cleanTitle.lowercase()
        return when {
            lower.contains("suit") || lower.contains("armor") || lower.contains("costume") ->
                "Canonical Suit / Costume Variant"
            lower.contains("beyond") -> "Futuristic / Beyond Suit Variant"
            lower.contains("lantern") -> "Lantern Corps Uniform"
            lower.contains("rebirth") -> "DC Rebirth Era Look"
            lower.contains("new 52") || lower.contains("001") -> "Prime Earth / Modern Look"
            lower.contains("cover") || lower.contains("vol") -> "Comic Issue Appearance"
            else -> "Archive Visual / Appearance"
        }
    }

    private fun extractTemplateField(wikitext: String, fieldNames: List<String>): String {
        for (field in fieldNames) {
            val regex = Regex(
                """\|\s*$field\s*=\s*(.+?)(?=\n\s*\||\n\s*\}\}|$)""",
                setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
            )
            val match = regex.find(wikitext)?.groupValues?.getOrNull(1)?.trim()
            if (!match.isNullOrBlank()) {
                return match
            }
        }
        return ""
    }

    private fun extractSection(wikitext: String, sectionNames: List<String>): String {
        for (name in sectionNames) {
            val regex = Regex(
                """={2,4}\s*$name\s*={2,4}(.*?)(?=\n={2,4}[^=]|\Z)""",
                setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
            )
            val match = regex.find(wikitext)?.groupValues?.getOrNull(1)?.trim()
            if (!match.isNullOrBlank()) return match
        }
        return ""
    }

    private fun extractBulletPoints(sectionText: String): List<String> {
        if (sectionText.isBlank()) return emptyList()
        return sectionText.lines()
            .filter { it.trim().startsWith("*") }
            .map { line ->
                cleanWikiMarkup(line.trim().trimStart('*')).trim()
            }
            .filter { it.length > 2 && !it.startsWith("=") }
    }

    private fun buildCostumeParagraphs(wikitext: String, equipmentSection: String): List<String> {
        val appearanceSection = extractSection(wikitext, listOf("Appearance", "Physical Description", "Costume", "Costumes"))
        val combined = listOf(appearanceSection, equipmentSection)
            .filter { it.isNotBlank() }
            .flatMap { section ->
                section.split("\n\n")
                    .map { cleanWikiMarkup(it).trim() }
                    .filter { it.length > 35 && !it.startsWith("*") && !it.startsWith("<gallery") }
            }
        return combined.distinct().take(4)
    }

    private fun extractGalleryCaptions(wikitext: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        val galleryRegex = Regex("""<gallery[^>]*>(.*?)</gallery>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        galleryRegex.findAll(wikitext).forEach { block ->
            block.groupValues[1].lines().forEach { line ->
                val trimmed = line.trim()
                if (trimmed.isNotBlank() && trimmed.contains("|")) {
                    val filePart = trimmed.substringBefore("|")
                        .removePrefix("File:")
                        .removePrefix("Image:")
                        .trim()
                        .lowercase()
                        .replace(" ", "_")
                    val caption = cleanWikiMarkup(trimmed.substringAfter("|")).trim()
                    if (filePart.isNotBlank() && caption.isNotBlank()) {
                        map[filePart] = caption
                    }
                }
            }
        }
        return map
    }

    fun cleanWikiMarkup(input: String): String {
        if (input.isBlank()) return ""
        var text = input
        // Remove HTML comments and refs
        text = text.replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
        text = text.replace(Regex("<ref[^>]*>.*?</ref>", RegexOption.DOT_MATCHES_ALL), "")
        text = text.replace(Regex("<ref[^/]*/?>"), "")
        text = text.replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), ", ")
        text = text.replace(Regex("<[^>]+>"), "")
        // Replace [[Target|Label]] with Label and [[Target]] with Target
        text = text.replace(Regex("""\[\[(?:[^|\]]*\|)?([^\]]+)\]\]"""), "$1")
        // Simplify templates like {{c|Batman}} or {{a|New Earth}}
        text = text.replace(Regex("""\{\{[^{}|]+\|([^{}|]+)(?:\|[^{}]*)?\}\}"""), "$1")
        text = text.replace(Regex("""\{\{[^{}]*\}\}"""), "")
        // Remove bold/italic quotes
        text = text.replace("'''", "").replace("''", "")
        // Collapse whitespace
        text = text.replace(Regex("\\s+"), " ").trim()
        return text.trim(',', ';', ' ')
    }
}
