package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.CuratedCatalog
import com.example.data.local.DcVaultDatabase
import com.example.data.local.RecentCharacterEntity
import com.example.data.local.SavedCharacterEntity
import com.example.data.local.SavedCostumeEntity
import com.example.data.model.Alignment
import com.example.data.model.CharacterDossier
import com.example.data.model.CostumeEra
import com.example.data.model.DcCharacter
import com.example.data.model.DcCostume
import com.example.data.model.MultiverseCategory
import com.example.data.remote.DcWikiService
import com.example.data.repository.DcVaultRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val archivePageCount: Int = 200_000,
    val selectedAlignmentFilter: Alignment? = null,
    val curatedCharacters: List<DcCharacter> = CuratedCatalog.characters,
    val featuredCostumes: List<DcCostume> = CuratedCatalog.allCostumes.take(12),
    val multiverseHighlights: List<DcCharacter> = emptyList(),
    val isLoadingMultiverse: Boolean = false,
    val multiverseError: String? = null,
    val multiverseContinueToken: String? = null
)

data class ExploreUiState(
    val searchQuery: String = "",
    val selectedCategory: MultiverseCategory = MultiverseCategory.ALL_CHARACTERS,
    val results: List<DcCharacter> = emptyList(),
    val totalHits: Int? = null,
    val nextContinueToken: String? = null,
    val nextSearchOffset: Int? = null,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null
)

data class CostumeVaultUiState(
    val selectedEra: CostumeEra? = null,
    val selectedCharacterFilter: String = "All",
    val searchText: String = "",
    val costumes: List<DcCostume> = CuratedCatalog.allCostumes
)

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Ready(val dossier: CharacterDossier) : DetailUiState
}

class DcVaultViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DcVaultRepository by lazy {
        val db = DcVaultDatabase.getInstance(application)
        DcVaultRepository(
            wikiService = DcWikiService.create(),
            vaultDao = db.vaultDao()
        )
    }

    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _exploreState = MutableStateFlow(ExploreUiState())
    val exploreState: StateFlow<ExploreUiState> = _exploreState.asStateFlow()

    private val _costumeState = MutableStateFlow(CostumeVaultUiState())
    val costumeState: StateFlow<CostumeVaultUiState> = _costumeState.asStateFlow()

    private val _detailState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val detailState: StateFlow<DetailUiState> = _detailState.asStateFlow()

    val savedCharacters: StateFlow<List<SavedCharacterEntity>> = repository.savedCharacters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedCostumes: StateFlow<List<SavedCostumeEntity>> = repository.savedCostumes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentCharacters: StateFlow<List<RecentCharacterEntity>> = repository.recentCharacters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var searchDebounceJob: Job? = null
    private var portraitMap: Map<String, String> = emptyMap()

    init {
        loadInitialArchiveData()
        loadExploreCategory(MultiverseCategory.ALL_CHARACTERS)
    }

    private fun loadInitialArchiveData() {
        viewModelScope.launch {
            repository.fetchArchiveCount().onSuccess { count ->
                _homeState.update { it.copy(archivePageCount = count) }
            }
        }
        viewModelScope.launch {
            val portraits = repository.fetchCuratedPortraits(CuratedCatalog.characters)
            if (portraits.isNotEmpty()) {
                portraitMap = portraits
                val updatedCurated = CuratedCatalog.characters.map { ch ->
                    val img = portraits[ch.wikiTitle] ?: ch.imageUrl
                    val updatedCostumes = ch.costumes.map { c ->
                        if (c.imageUrl == null && img != null) c.copy(imageUrl = img) else c
                    }
                    ch.copy(imageUrl = img, costumes = updatedCostumes)
                }
                _homeState.update { state ->
                    state.copy(
                        curatedCharacters = filterCuratedList(updatedCurated, state.selectedAlignmentFilter),
                        featuredCostumes = updatedCurated.flatMap { it.costumes }.take(12)
                    )
                }
                applyCostumeFilters()
            }
        }
        loadMoreHomeMultiverse(reset = true)
    }

    fun selectHomeAlignmentFilter(alignment: Alignment?) {
        _homeState.update { state ->
            val allWithPortraits = CuratedCatalog.characters.map { ch ->
                val img = portraitMap[ch.wikiTitle] ?: ch.imageUrl
                ch.copy(imageUrl = img)
            }
            state.copy(
                selectedAlignmentFilter = alignment,
                curatedCharacters = filterCuratedList(allWithPortraits, alignment)
            )
        }
    }

    private fun filterCuratedList(list: List<DcCharacter>, alignment: Alignment?): List<DcCharacter> {
        return if (alignment == null) list else list.filter { it.alignment == alignment }
    }

    fun loadMoreHomeMultiverse(reset: Boolean = false) {
        val current = _homeState.value
        if (current.isLoadingMultiverse) return
        val token = if (reset) null else current.multiverseContinueToken
        if (!reset && token == null && current.multiverseHighlights.isNotEmpty()) return

        viewModelScope.launch {
            _homeState.update { it.copy(isLoadingMultiverse = true, multiverseError = null) }
            repository.fetchCategoryCharacters(MultiverseCategory.PRIME_EARTH, token)
                .onSuccess { page ->
                    _homeState.update { state ->
                        val merged = if (reset) page.characters else (state.multiverseHighlights + page.characters).distinctBy { it.id }
                        state.copy(
                            multiverseHighlights = merged,
                            multiverseContinueToken = page.nextContinueToken,
                            isLoadingMultiverse = false
                        )
                    }
                }
                .onFailure { err ->
                    _homeState.update {
                        it.copy(
                            isLoadingMultiverse = false,
                            multiverseError = err.localizedMessage ?: "Unable to reach live DC Database"
                        )
                    }
                }
        }
    }

    fun onExploreSearchChanged(query: String) {
        _exploreState.update { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(380)
            if (query.isBlank()) {
                loadExploreCategory(_exploreState.value.selectedCategory)
            } else {
                executeExploreSearch(query, offset = null, append = false)
            }
        }
    }

    fun submitExploreSearchNow() {
        searchDebounceJob?.cancel()
        val q = _exploreState.value.searchQuery
        if (q.isBlank()) {
            loadExploreCategory(_exploreState.value.selectedCategory)
        } else {
            viewModelScope.launch {
                executeExploreSearch(q, offset = null, append = false)
            }
        }
    }

    fun selectExploreCategory(category: MultiverseCategory) {
        searchDebounceJob?.cancel()
        _exploreState.update { it.copy(selectedCategory = category, searchQuery = "") }
        loadExploreCategory(category)
    }

    private fun loadExploreCategory(category: MultiverseCategory) {
        viewModelScope.launch {
            _exploreState.update { it.copy(isLoading = true, error = null, totalHits = null) }
            repository.fetchCategoryCharacters(category, continueToken = null)
                .onSuccess { page ->
                    _exploreState.update {
                        it.copy(
                            results = page.characters,
                            nextContinueToken = page.nextContinueToken,
                            nextSearchOffset = null,
                            isLoading = false
                        )
                    }
                }
                .onFailure { err ->
                    _exploreState.update {
                        it.copy(
                            isLoading = false,
                            error = err.localizedMessage ?: "Failed to load DC Multiverse category"
                        )
                    }
                }
        }
    }

    private suspend fun executeExploreSearch(query: String, offset: Int?, append: Boolean) {
        if (append) {
            _exploreState.update { it.copy(isLoadingMore = true, error = null) }
        } else {
            _exploreState.update { it.copy(isLoading = true, error = null) }
        }

        // Include matching curated characters at the top for first page
        val localMatches = if (!append) {
            CuratedCatalog.characters.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.alterEgo.contains(query, ignoreCase = true) ||
                    it.teamAffiliation.contains(query, ignoreCase = true)
            }.map { ch -> ch.copy(imageUrl = portraitMap[ch.wikiTitle] ?: ch.imageUrl) }
        } else emptyList()

        repository.searchMultiverseCharacters(query, offset)
            .onSuccess { page ->
                _exploreState.update { state ->
                    val combined = if (append) {
                        (state.results + page.characters).distinctBy { it.id }
                    } else {
                        (localMatches + page.characters).distinctBy { it.wikiTitle }
                    }
                    state.copy(
                        results = combined,
                        totalHits = page.totalArchiveCount,
                        nextSearchOffset = page.nextOffset,
                        nextContinueToken = null,
                        isLoading = false,
                        isLoadingMore = false
                    )
                }
            }
            .onFailure { err ->
                _exploreState.update { state ->
                    state.copy(
                        results = if (!append && localMatches.isNotEmpty()) localMatches else state.results,
                        isLoading = false,
                        isLoadingMore = false,
                        error = if (localMatches.isEmpty()) (err.localizedMessage ?: "Search failed") else null
                    )
                }
            }
    }

    fun loadMoreExploreResults() {
        val state = _exploreState.value
        if (state.isLoading || state.isLoadingMore) return

        if (state.searchQuery.isNotBlank()) {
            val offset = state.nextSearchOffset ?: return
            viewModelScope.launch {
                executeExploreSearch(state.searchQuery, offset = offset, append = true)
            }
        } else {
            val token = state.nextContinueToken ?: return
            viewModelScope.launch {
                _exploreState.update { it.copy(isLoadingMore = true, error = null) }
                repository.fetchCategoryCharacters(state.selectedCategory, continueToken = token)
                    .onSuccess { page ->
                        _exploreState.update { cur ->
                            cur.copy(
                                results = (cur.results + page.characters).distinctBy { it.id },
                                nextContinueToken = page.nextContinueToken,
                                isLoadingMore = false
                            )
                        }
                    }
                    .onFailure { err ->
                        _exploreState.update {
                            it.copy(
                                isLoadingMore = false,
                                error = err.localizedMessage ?: "Unable to load more entries"
                            )
                        }
                    }
            }
        }
    }

    fun selectCostumeEra(era: CostumeEra?) {
        _costumeState.update { it.copy(selectedEra = era) }
        applyCostumeFilters()
    }

    fun selectCostumeCharacterFilter(characterName: String) {
        _costumeState.update { it.copy(selectedCharacterFilter = characterName) }
        applyCostumeFilters()
    }

    fun updateCostumeSearch(text: String) {
        _costumeState.update { it.copy(searchText = text) }
        applyCostumeFilters()
    }

    private fun applyCostumeFilters() {
        val state = _costumeState.value
        val allWithPortraits = CuratedCatalog.allCostumes.map { costume ->
            val parent = CuratedCatalog.findCuratedByWikiTitleOrId(costume.characterId)
            val img = parent?.let { portraitMap[it.wikiTitle] } ?: costume.imageUrl
            costume.copy(imageUrl = img)
        }
        val filtered = allWithPortraits.filter { costume ->
            val eraOk = state.selectedEra == null || costume.era == state.selectedEra
            val charOk = state.selectedCharacterFilter == "All" ||
                costume.characterName.equals(state.selectedCharacterFilter, ignoreCase = true)
            val textOk = state.searchText.isBlank() ||
                costume.name.contains(state.searchText, ignoreCase = true) ||
                costume.characterName.contains(state.searchText, ignoreCase = true) ||
                costume.description.contains(state.searchText, ignoreCase = true) ||
                costume.firstAppearance.contains(state.searchText, ignoreCase = true)
            eraOk && charOk && textOk
        }
        _costumeState.update { it.copy(costumes = filtered) }
    }

    fun loadCharacterDossier(idOrWikiTitle: String) {
        _detailState.value = DetailUiState.Loading
        viewModelScope.launch {
            val dossier = repository.loadCharacterDossier(idOrWikiTitle)
            _detailState.value = DetailUiState.Ready(dossier)
            repository.recordRecentVisit(dossier.character)
        }
    }

    fun observeIsCharacterSaved(id: String): StateFlow<Boolean> {
        return repository.observeIsCharacterSaved(id)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    }

    fun observeIsCostumeSaved(id: String): StateFlow<Boolean> {
        return repository.observeIsCostumeSaved(id)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    }

    fun toggleSaveCharacter(character: DcCharacter, currentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSaveCharacter(character, currentlySaved)
        }
    }

    fun toggleSaveCostume(costume: DcCostume, currentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSaveCostume(costume, currentlySaved)
        }
    }

    fun removeSavedCharacter(id: String) {
        viewModelScope.launch { repository.removeSavedCharacter(id) }
    }

    fun removeSavedCostume(id: String) {
        viewModelScope.launch { repository.removeSavedCostume(id) }
    }

    fun clearRecentHistory() {
        viewModelScope.launch { repository.clearRecent() }
    }
}
