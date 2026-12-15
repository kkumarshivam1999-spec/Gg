package com.example.data.model

enum class Alignment(val label: String) {
    HERO("Hero"),
    VILLAIN("Villain"),
    ANTI_HERO("Anti-Hero"),
    MULTIVERSE("Multiverse Entity")
}

enum class CostumeEra(val label: String, val years: String) {
    GOLDEN_AGE("Golden Age", "1938–1955"),
    SILVER_AGE("Silver Age", "1956–1970"),
    BRONZE_AGE("Bronze Age", "1971–1985"),
    MODERN_AGE("Modern Age", "1986–2010"),
    NEW_52_REBIRTH("New 52 / Rebirth", "2011–Present"),
    ARMOR_TECH("Armor & Tech", "Special Suit"),
    ELSEWORLDS("Elseworlds & Alt Earths", "Multiverse"),
    LANTERN_CORPS("Lantern Corps", "Emotional Spectrum")
}

enum class MultiverseCategory(
    val displayName: String,
    val wikiCategory: String,
    val badgeCode: String
) {
    ALL_CHARACTERS("All 200K+ Archive", "Category:Characters", "MULTIVERSE"),
    PRIME_EARTH("Prime Earth", "Category:Prime_Earth", "EARTH-0"),
    NEW_EARTH("New Earth", "Category:New_Earth", "NEW EARTH"),
    EARTH_ONE("Earth-One", "Category:Earth-One", "EARTH-1"),
    EARTH_TWO("Earth-Two", "Category:Earth-Two", "EARTH-2"),
    JUSTICE_LEAGUE("Justice League", "Category:Justice_League_members", "JLA"),
    BATMAN_FAMILY("Batman Family", "Category:Batman_Family", "GOTHAM"),
    SUPERMAN_FAMILY("Superman Family", "Category:Superman_Family", "METROPOLIS"),
    GREEN_LANTERN("Green Lantern Corps", "Category:Green_Lantern_Corps", "OA-2814"),
    TEEN_TITANS("Teen Titans", "Category:Teen_Titans_members", "TITANS"),
    VILLAINS("Supervillains", "Category:Villains", "ROGUES"),
    DCAU("DC Animated", "Category:DC_Animated_Universe", "DCAU"),
    ARROWVERSE("Arrowverse", "Category:Arrowverse", "CW-EARTH"),
    DCEU("DC Films", "Category:DC_Extended_Universe", "CINEMA"),
    DARK_MULTIVERSE("Dark Multiverse", "Category:Dark_Multiverse", "DARK")
}

data class DcCostume(
    val id: String,
    val characterId: String,
    val characterName: String,
    val name: String,
    val era: CostumeEra,
    val debutYear: String,
    val firstAppearance: String,
    val description: String,
    val suitTechAndPowers: List<String>,
    val primaryColorArgb: Long,
    val secondaryColorArgb: Long,
    val accentColorArgb: Long,
    val imageUrl: String? = null,
    val wikiSearchQuery: String = ""
)

data class DcCharacter(
    val id: String,
    val wikiTitle: String,
    val name: String,
    val alterEgo: String,
    val universe: String,
    val alignment: Alignment,
    val teamAffiliation: String,
    val firstAppearance: String,
    val summary: String,
    val powers: List<String>,
    val imageUrl: String? = null,
    val accentColorArgb: Long = 0xFF1F85FF,
    val costumes: List<DcCostume> = emptyList(),
    val isFromLiveArchive: Boolean = false
)

data class WikiGalleryImage(
    val title: String,
    val url: String,
    val caption: String
)

data class CharacterDossier(
    val character: DcCharacter,
    val liveSummary: String,
    val realName: String,
    val aliases: List<String>,
    val universe: String,
    val affiliation: String,
    val creators: String,
    val firstAppearance: String,
    val costumeLoreParagraphs: List<String>,
    val equipmentList: List<String>,
    val galleryImages: List<WikiGalleryImage>,
    val relatedCostumePages: List<DcCharacter>,
    val isLiveLoaded: Boolean = false,
    val liveError: String? = null
)

data class ArchivePageResult(
    val characters: List<DcCharacter>,
    val nextContinueToken: String?,
    val nextOffset: Int?,
    val totalArchiveCount: Int? = null
)
