package com.example.data.repository

import com.example.data.catalog.CuratedCatalog
import com.example.data.local.RecentCharacterEntity
import com.example.data.local.SavedCharacterEntity
import com.example.data.local.SavedCostumeEntity
import com.example.data.local.VaultDao
import com.example.data.model.Alignment
import com.example.data.model.ArchivePageResult
import com.example.data.model.CharacterDossier
import com.example.data.model.DcCharacter
import com.example.data.model.DcCostume
import com.example.data.model.MultiverseCategory
import com.example.data.model.WikiGalleryImage
import com.example.data.remote.DcWikiService
import com.example.data.remote.WikiPageDto
import com.example.data.remote.WikitextParser
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow

class DcVaultRepository(
    private val wikiService: DcWikiService,
    private val vaultDao: VaultDao
) {
    val savedCharacters: Flow<List<SavedCharacterEntity>> = vaultDao.observeSavedCharacters()
    val savedCostumes: Flow<List<SavedCostumeEntity>> = vaultDao.observeSavedCostumes()
    val recentCharacters: Flow<List<RecentCharacterEntity>> = vaultDao.observeRecentCharacters()

    fun observeIsCharacterSaved(id: String): Flow<Boolean> = vaultDao.observeIsCharacterSaved(id)
    fun observeIsCostumeSaved(id: String): Flow<Boolean> = vaultDao.observeIsCostumeSaved(id)

    suspend fun toggleSaveCharacter(character: DcCharacter, currentlySaved: Boolean) {
        if (currentlySaved) {
            vaultDao.deleteSavedCharacter(character.id)
        } else {
            vaultDao.insertSavedCharacter(
                SavedCharacterEntity(
                    id = character.id,
                    wikiTitle = character.wikiTitle,
                    name = character.name,
                    alterEgo = character.alterEgo,
                    universe = character.universe,
                    alignment = character.alignment.label,
                    imageUrl = character.imageUrl,
                    summary = character.summary,
                    costumeCount = character.costumes.size
                )
            )
        }
    }

    suspend fun toggleSaveCostume(costume: DcCostume, currentlySaved: Boolean) {
        if (currentlySaved) {
            vaultDao.deleteSavedCostume(costume.id)
        } else {
            vaultDao.insertSavedCostume(
                SavedCostumeEntity(
                    id = costume.id,
                    characterId = costume.characterId,
                    characterName = costume.characterName,
                    costumeName = costume.name,
                    eraLabel = costume.era.label,
                    debutYear = costume.debutYear,
                    description = costume.description,
                    primaryColorArgb = costume.primaryColorArgb,
                    accentColorArgb = costume.accentColorArgb,
                    imageUrl = costume.imageUrl
                )
            )
        }
    }

    suspend fun recordRecentVisit(character: DcCharacter) {
        vaultDao.insertRecentCharacter(
            RecentCharacterEntity(
                id = character.id,
                wikiTitle = character.wikiTitle,
                name = character.name,
                alterEgo = character.alterEgo,
                universe = character.universe,
                imageUrl = character.imageUrl
            )
        )
    }

    suspend fun removeSavedCharacter(id: String) = vaultDao.deleteSavedCharacter(id)
    suspend fun removeSavedCostume(id: String) = vaultDao.deleteSavedCostume(id)
    suspend fun clearRecent() = vaultDao.clearRecentCharacters()

    suspend fun fetchArchiveCount(): Result<Int> = runCatching {
        val response = wikiService.getCategoryStats()
        val catCount = response.query?.pages?.firstOrNull()?.categoryInfo?.pages ?: 0
        val totalPages = response.query?.statistics?.articles ?: 0
        maxOf(catCount, totalPages, 185_000)
    }

    suspend fun fetchCuratedPortraits(characters: List<DcCharacter>): Map<String, String> = runCatching {
        val joinedTitles = characters.take(24).joinToString("|") { it.wikiTitle }
        val response = wikiService.getBatchThumbnails(titles = joinedTitles)
        val result = mutableMapOf<String, String>()
        response.query?.pages.orEmpty().forEach { page ->
            val src = page.thumbnail?.source
            if (!src.isNullOrBlank()) {
                result[page.title] = src
            }
        }
        result
    }.getOrDefault(emptyMap())

    suspend fun fetchCategoryCharacters(
        category: MultiverseCategory,
        continueToken: String? = null
    ): Result<ArchivePageResult> = runCatching {
        val response = wikiService.getCategoryMembers(
            categoryTitle = category.wikiCategory,
            continueToken = continueToken
        )
        val pages = response.query?.pages.orEmpty()
        val mapped = pages.map { dto -> mapDtoToCharacter(dto) }
        ArchivePageResult(
            characters = mapped,
            nextContinueToken = response.continueData?.gcmContinue,
            nextOffset = null
        )
    }

    suspend fun searchMultiverseCharacters(
        query: String,
        offset: Int? = null
    ): Result<ArchivePageResult> = runCatching {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            return@runCatching ArchivePageResult(emptyList(), null, null)
        }
        val response = wikiService.searchCharacters(
            searchQuery = trimmed,
            offset = offset
        )
        val pages = response.query?.pages.orEmpty()
            .sortedBy { it.index ?: Int.MAX_VALUE }
        val mapped = pages.map { dto -> mapDtoToCharacter(dto) }
        ArchivePageResult(
            characters = mapped,
            nextContinueToken = null,
            nextOffset = response.continueData?.gsrOffset,
            totalArchiveCount = response.query?.searchInfo?.totalHits
        )
    }

    suspend fun loadCharacterDossier(idOrWikiTitle: String): CharacterDossier = coroutineScope {
        val curated = CuratedCatalog.findCuratedByWikiTitleOrId(idOrWikiTitle)
        val targetTitle = curated?.wikiTitle ?: idOrWikiTitle

        val baseCharacter = curated ?: DcCharacter(
            id = targetTitle,
            wikiTitle = targetTitle,
            name = targetTitle.substringBefore(" (").trim(),
            alterEgo = targetTitle.substringBefore(" (").trim(),
            universe = WikitextParser.inferUniverseFromTitleOrCategories(targetTitle, emptyList()),
            alignment = Alignment.MULTIVERSE,
            teamAffiliation = "DC Multiverse Archive",
            firstAppearance = "Loading archive...",
            summary = "Fetching character dossier and costume gallery from DC Database...",
            powers = emptyList(),
            costumes = CuratedCatalog.findCuratedCostumesForTitle(targetTitle),
            isFromLiveArchive = true
        )

        return@coroutineScope try {
            val detailDeferred = async { wikiService.getCharacterDetails(titles = targetTitle) }
            val imagesDeferred = async { wikiService.getPageImages(titles = targetTitle) }

            val detailResp = detailDeferred.await()
            val imagesResp = imagesDeferred.await()

            val page = detailResp.query?.pages?.firstOrNull()
            val wikitext = page?.revisions?.firstOrNull()?.slots?.main?.content.orEmpty()
            val categoryNames = page?.categories?.map { it.title }.orEmpty()
            val parsed = WikitextParser.parse(wikitext, page?.title ?: targetTitle, categoryNames)

            val galleryImages = WikitextParser.filterAndMapGalleryImages(
                pages = imagesResp.query?.pages.orEmpty(),
                captions = parsed.galleryCaptions
            )

            // Search for dedicated suit/costume pages if user opens any character
            val heroBaseName = baseCharacter.name.substringBefore(" (").trim()
            val relatedSuitSearch = runCatching {
                wikiService.searchCharacters(
                    searchQuery = "$heroBaseName suit costume",
                    limit = 8
                ).query?.pages.orEmpty()
                    .filter { !it.title.equals(page?.title ?: targetTitle, ignoreCase = true) }
                    .map { mapDtoToCharacter(it) }
            }.getOrDefault(emptyList())

            val thumbUrl = page?.thumbnail?.source?.takeIf { it.isNotBlank() }
                ?: galleryImages.firstOrNull()?.url

            val mergedCostumes = if (baseCharacter.costumes.isNotEmpty()) {
                baseCharacter.costumes
            } else {
                CuratedCatalog.findCuratedCostumesForTitle(page?.title ?: targetTitle)
            }

            val enrichedCharacter = baseCharacter.copy(
                wikiTitle = page?.title?.takeIf { it.isNotBlank() } ?: baseCharacter.wikiTitle,
                name = baseCharacter.name,
                alterEgo = parsed.realName.ifBlank { baseCharacter.alterEgo },
                universe = parsed.universe.ifBlank { baseCharacter.universe },
                alignment = if (curated != null) curated.alignment else parsed.alignment,
                teamAffiliation = parsed.affiliation.ifBlank { baseCharacter.teamAffiliation },
                firstAppearance = parsed.firstAppearance.ifBlank { baseCharacter.firstAppearance },
                summary = page?.extract?.takeIf { it.isNotBlank() } ?: baseCharacter.summary,
                powers = if (baseCharacter.powers.isNotEmpty()) baseCharacter.powers else parsed.powers,
                imageUrl = thumbUrl ?: baseCharacter.imageUrl,
                costumes = mergedCostumes
            )

            CharacterDossier(
                character = enrichedCharacter,
                liveSummary = page?.extract?.takeIf { it.isNotBlank() } ?: enrichedCharacter.summary,
                realName = parsed.realName.ifBlank { enrichedCharacter.alterEgo },
                aliases = parsed.aliases,
                universe = parsed.universe.ifBlank { enrichedCharacter.universe },
                affiliation = parsed.affiliation.ifBlank { enrichedCharacter.teamAffiliation },
                creators = parsed.creators,
                firstAppearance = parsed.firstAppearance.ifBlank { enrichedCharacter.firstAppearance },
                costumeLoreParagraphs = parsed.costumeParagraphs,
                equipmentList = parsed.equipment,
                galleryImages = galleryImages,
                relatedCostumePages = relatedSuitSearch,
                isLiveLoaded = true,
                liveError = null
            )
        } catch (e: Exception) {
            CharacterDossier(
                character = baseCharacter,
                liveSummary = baseCharacter.summary,
                realName = baseCharacter.alterEgo,
                aliases = emptyList(),
                universe = baseCharacter.universe,
                affiliation = baseCharacter.teamAffiliation,
                creators = "",
                firstAppearance = baseCharacter.firstAppearance,
                costumeLoreParagraphs = emptyList(),
                equipmentList = emptyList(),
                galleryImages = emptyList(),
                relatedCostumePages = emptyList(),
                isLiveLoaded = false,
                liveError = e.localizedMessage ?: "Live archive offline — showing cached Vault dossier"
            )
        }
    }

    private fun mapDtoToCharacter(dto: WikiPageDto): DcCharacter {
        val categories = dto.categories?.map { it.title }.orEmpty()
        val cleanName = dto.title.substringBefore(" (").trim()
        val universe = WikitextParser.inferUniverseFromTitleOrCategories(dto.title, categories)
        val alignment = WikitextParser.inferAlignment(categories)
        val curatedCostumes = CuratedCatalog.findCuratedCostumesForTitle(dto.title)

        return DcCharacter(
            id = dto.title,
            wikiTitle = dto.title,
            name = cleanName,
            alterEgo = universe,
            universe = universe,
            alignment = alignment,
            teamAffiliation = categories.firstOrNull { !it.contains("Characters", true) }
                ?.removePrefix("Category:")?.replace("_", " ") ?: "DC Multiverse",
            firstAppearance = "DC Database Entry #${dto.pageId ?: 0}",
            summary = dto.extract?.takeIf { it.isNotBlank() }
                ?: "Canonical DC Database character entry from $universe.",
            powers = emptyList(),
            imageUrl = dto.thumbnail?.source,
            accentColorArgb = when (alignment) {
                Alignment.HERO -> 0xFF1F85FF
                Alignment.VILLAIN -> 0xFFEF4444
                Alignment.ANTI_HERO -> 0xFFF5C518
                Alignment.MULTIVERSE -> 0xFF10B981
            },
            costumes = curatedCostumes,
            isFromLiveArchive = true
        )
    }
}
