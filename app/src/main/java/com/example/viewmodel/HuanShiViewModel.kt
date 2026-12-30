package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.RoomAiService
import com.example.data.BundlePreset
import com.example.data.BundleSerializer
import com.example.data.FinishOption
import com.example.data.FurnitureCatalog
import com.example.data.FurnitureCategory
import com.example.data.FurnitureItem
import com.example.data.FurniturePlacement
import com.example.data.HuanShiDatabase
import com.example.data.ImageStorage
import com.example.data.InteriorStyle
import com.example.data.PackageTier
import com.example.data.RoomProjectEntity
import com.example.data.RoomStatus
import com.example.data.SelectedBundleItem
import com.example.data.StylistAdvice
import com.example.i18n.AppLanguage
import com.example.i18n.CatalogLocalizer
import com.example.i18n.LanguagePrefs
import com.example.i18n.stringsFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "HuanShiViewModel"

enum class AppTab {
    STUDIO,
    CATALOG,
    BUNDLE,
    PROJECTS
}

sealed interface StylistUiState {
    data object Idle : StylistUiState
    data object Loading : StylistUiState
    data class Success(val advice: StylistAdvice) : StylistUiState
    data class Error(val message: String) : StylistUiState
}

data class BundlePricing(
    val totalCount: Int,
    val matchedTier: PackageTier?,
    val packageSummaryLabel: String
)

data class MainUiState(
    val language: AppLanguage = AppLanguage.EN_GB,
    val activeTab: AppTab = AppTab.STUDIO,
    val projects: List<RoomProjectEntity> = emptyList(),
    val activeProject: RoomProjectEntity? = null,
    val bundleItems: List<SelectedBundleItem> = emptyList(),
    val pricing: BundlePricing = BundlePricing(0, null, stringsFor(AppLanguage.EN_GB).summaryNone),
    val selectedTier: PackageTier = PackageTier.RM_50K,
    val selectedCategory: FurnitureCategory = FurnitureCategory.ALL,
    val selectedStyle: InteriorStyle = InteriorStyle.ALL,
    val placementNotes: String = "",
    val isImportingPhoto: Boolean = false,
    val stylistState: StylistUiState = StylistUiState.Idle,
    val snackbarMessage: String? = null
)

class HuanShiViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = HuanShiDatabase.getInstance(application).roomProjectDao()
    private val aiService = RoomAiService()

    private val _language = MutableStateFlow(LanguagePrefs.load(application))
    private val _activeTab = MutableStateFlow(AppTab.STUDIO)
    private val _activeProjectId = MutableStateFlow<Long?>(null)
    private val _draftBundle = MutableStateFlow<List<SelectedBundleItem>>(emptyList())
    private val _draftNotes = MutableStateFlow("")
    private val _selectedTier = MutableStateFlow(PackageTier.RM_50K)
    private val _selectedCategory = MutableStateFlow(FurnitureCategory.ALL)
    private val _selectedStyle = MutableStateFlow(InteriorStyle.ALL)
    private val _isImportingPhoto = MutableStateFlow(false)
    private val _stylistState = MutableStateFlow<StylistUiState>(StylistUiState.Idle)
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    private val projectsFlow = dao.observeAllProjects()

    private fun currentStrings() = stringsFor(_language.value)

    val uiState: StateFlow<MainUiState> = combine(
        combine(
            _language,
            _activeTab,
            projectsFlow,
            _activeProjectId,
            _draftBundle,
            _draftNotes
        ) { array ->
            val lang = array[0] as AppLanguage
            val tab = array[1] as AppTab
            @Suppress("UNCHECKED_CAST")
            val projects = array[2] as List<RoomProjectEntity>
            val activeId = array[3] as Long?
            @Suppress("UNCHECKED_CAST")
            val draftBundle = array[4] as List<SelectedBundleItem>
            val draftNotes = array[5] as String
            Hex(lang, tab, projects, activeId, draftBundle, draftNotes)
        },
        combine(
            _selectedTier,
            _selectedCategory,
            _selectedStyle,
            _isImportingPhoto,
            _stylistState,
            _snackbarMessage
        ) { array ->
            val tier = array[0] as PackageTier
            val category = array[1] as FurnitureCategory
            val style = array[2] as InteriorStyle
            val isImporting = array[3] as Boolean
            val stylist = array[4] as StylistUiState
            val snackbar = array[5] as String?
            Hex(tier, category, style, isImporting, stylist, snackbar)
        }
    ) { first, second ->
        val activeProject = first.c.firstOrNull { it.id == first.d } ?: first.c.firstOrNull()
        val bundle = if (activeProject != null) {
            BundleSerializer.decode(activeProject.selectedBundleJson)
        } else {
            first.e
        }
        val notes = activeProject?.placementNotes ?: first.f
        MainUiState(
            language = first.a,
            activeTab = first.b,
            projects = first.c,
            activeProject = activeProject,
            bundleItems = bundle,
            pricing = computePricing(bundle, first.a),
            selectedTier = second.a,
            selectedCategory = second.b,
            selectedStyle = second.c,
            placementNotes = notes,
            isImportingPhoto = second.d,
            stylistState = second.e,
            snackbarMessage = second.f
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(
            language = _language.value,
            pricing = BundlePricing(0, null, stringsFor(_language.value).summaryNone)
        )
    )

    private data class Hex<A, B, C, D, E, F>(
        val a: A,
        val b: B,
        val c: C,
        val d: D,
        val e: E,
        val f: F
    )

    fun setLanguage(language: AppLanguage) {
        if (_language.value == language) return
        _language.value = language
        LanguagePrefs.save(getApplication(), language)
        _snackbarMessage.value = stringsFor(language).snackLanguageChanged(language.nativeLabel)
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectTier(tier: PackageTier) {
        _selectedTier.value = tier
        _selectedCategory.value = FurnitureCategory.ALL
    }

    fun selectCategory(category: FurnitureCategory) {
        _selectedCategory.value = category
    }

    fun selectStyle(style: InteriorStyle) {
        _selectedStyle.value = style
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun selectProject(projectId: Long, goToAiDesign: Boolean = true) {
        _activeProjectId.value = projectId
        _stylistState.value = StylistUiState.Idle
        if (goToAiDesign) {
            _activeTab.value = AppTab.PROJECTS
        }
    }

    fun renameProject(projectId: Long, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val current = dao.getProjectById(projectId) ?: return@launch
            dao.updateProject(
                current.copy(
                    name = trimmed,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            _snackbarMessage.value = currentStrings().snackRenamed(trimmed)
        }
    }

    fun deleteProject(project: RoomProjectEntity) {
        viewModelScope.launch {
            dao.deleteProject(project)
            ImageStorage.deleteFileQuietly(project.originalImagePath)
            ImageStorage.deleteFileQuietly(project.clearedImagePath)
            ImageStorage.deleteFileQuietly(project.stagedImagePath)
            if (_activeProjectId.value == project.id) {
                _activeProjectId.value = null
            }
            _stylistState.value = StylistUiState.Idle
            _snackbarMessage.value = currentStrings().snackDeleted(project.name)
        }
    }

    fun onRoomPhotoSelected(
        uri: Uri,
        projectNamePrefix: String? = null,
        openTabAfter: AppTab = AppTab.PROJECTS
    ) {
        viewModelScope.launch {
            _isImportingPhoto.value = true
            try {
                val context = getApplication<Application>()
                val originalPath = ImageStorage.importRoomPhoto(context, uri)
                val existingProjects = uiState.value.projects
                val defaultName = if (!projectNamePrefix.isNullOrBlank()) {
                    val matchingCount = existingProjects.count {
                        it.name == projectNamePrefix || it.name.startsWith("$projectNamePrefix #")
                    }
                    if (matchingCount == 0) projectNamePrefix else "$projectNamePrefix #${matchingCount + 1}"
                } else {
                    currentStrings().defaultRoomName(existingProjects.size)
                }
                val initialBundle = if (uiState.value.activeProject == null) {
                    BundleSerializer.encode(_draftBundle.value)
                } else {
                    "[]"
                }
                val initialNotes = if (uiState.value.activeProject == null) {
                    _draftNotes.value
                } else {
                    ""
                }
                val entity = RoomProjectEntity(
                    name = defaultName,
                    originalImagePath = originalPath,
                    status = RoomStatus.CLEARING.name,
                    selectedBundleJson = initialBundle,
                    placementNotes = initialNotes,
                    updatedAtMillis = System.currentTimeMillis()
                )
                val insertedId = dao.insertProject(entity)
                _activeProjectId.value = insertedId
                _activeTab.value = openTabAfter
                _stylistState.value = StylistUiState.Idle
                // Mandatory prerequisite: immediately trigger AI furniture removal upon upload.
                runClearFurniture(insertedId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to import room photo", e)
                _snackbarMessage.value = e.localizedMessage ?: currentStrings().snackImportFailed
            } finally {
                _isImportingPhoto.value = false
            }
        }
    }

    fun retryClearRoom(projectId: Long) {
        viewModelScope.launch {
            runClearFurniture(projectId)
        }
    }

    private suspend fun runClearFurniture(projectId: Long) {
        val s = currentStrings()
        val lang = _language.value
        val current = dao.getProjectById(projectId) ?: return
        dao.updateProject(
            current.copy(
                status = RoomStatus.CLEARING.name,
                lastError = null,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        try {
            val originalBitmap = ImageStorage.loadBitmap(current.originalImagePath)
                ?: throw IllegalStateException(s.errMissingOriginal)
            val clearedBitmap = try {
                aiService.clearFurnitureFromRoom(originalBitmap, lang)
            } finally {
                originalBitmap.recycle()
            }
            val clearedPath = ImageStorage.saveGeneratedBitmap(
                context = getApplication(),
                bitmap = clearedBitmap,
                tag = "cleared"
            )
            clearedBitmap.recycle()
            val oldCleared = current.clearedImagePath
            val latest = dao.getProjectById(projectId) ?: return
            dao.updateProject(
                latest.copy(
                    clearedImagePath = clearedPath,
                    stagedImagePath = null,
                    status = RoomStatus.CLEARED.name,
                    lastError = null,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            if (oldCleared != null && oldCleared != clearedPath) {
                ImageStorage.deleteFileQuietly(oldCleared)
            }
            ImageStorage.deleteFileQuietly(current.stagedImagePath)
            _snackbarMessage.value = currentStrings().snackClearedSuccess
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI room clearing failed for project=$projectId", e)
            val latest = dao.getProjectById(projectId) ?: return
            dao.updateProject(
                latest.copy(
                    status = RoomStatus.CLEAR_FAILED.name,
                    lastError = e.localizedMessage ?: currentStrings().errClearFailedPrefix,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun addOrUpdateItem(item: FurnitureItem, finish: FinishOption, quantityDelta: Int = 1) {
        val currentBundle = uiState.value.bundleItems.toMutableList()
        val index = currentBundle.indexOfFirst { it.item.id == item.id && it.finish.id == finish.id }
        if (index >= 0) {
            val nextQty = currentBundle[index].quantity + quantityDelta
            if (nextQty <= 0) {
                currentBundle.removeAt(index)
            } else {
                currentBundle[index] = currentBundle[index].copy(quantity = nextQty.coerceAtMost(9))
            }
        } else if (quantityDelta > 0) {
            currentBundle.add(
                SelectedBundleItem(
                    item = item,
                    finish = finish,
                    quantity = quantityDelta.coerceAtMost(9)
                )
            )
        }
        persistBundle(currentBundle)
        val lang = _language.value
        _snackbarMessage.value = stringsFor(lang).snackAddedItem(
            CatalogLocalizer.itemName(item, lang),
            CatalogLocalizer.finishName(finish, lang)
        )
    }

    fun updateBundleItemQuantity(itemId: String, finishId: String, newQuantity: Int) {
        val currentBundle = uiState.value.bundleItems.toMutableList()
        val index = currentBundle.indexOfFirst { it.item.id == itemId && it.finish.id == finishId }
        if (index < 0) return
        if (newQuantity <= 0) {
            currentBundle.removeAt(index)
        } else {
            currentBundle[index] = currentBundle[index].copy(quantity = newQuantity.coerceAtMost(9))
        }
        persistBundle(currentBundle)
    }

    fun removeBundleItem(itemId: String, finishId: String) {
        val next = uiState.value.bundleItems.filterNot {
            it.item.id == itemId && it.finish.id == finishId
        }
        persistBundle(next)
    }

    fun clearBundle() {
        persistBundle(emptyList())
        _stylistState.value = StylistUiState.Idle
        _snackbarMessage.value = currentStrings().snackClearedList
    }

    fun updateItemPlacement(itemId: String, finishId: String, placement: FurniturePlacement) {
        val currentBundle = uiState.value.bundleItems.toMutableList()
        val index = currentBundle.indexOfFirst { it.item.id == itemId && it.finish.id == finishId }
        if (index < 0) return
        currentBundle[index] = currentBundle[index].copy(placement = placement.clamped())
        persistBundle(currentBundle)
    }

    fun resetAllPlacements() {
        val currentBundle = uiState.value.bundleItems
        if (currentBundle.isEmpty()) return
        val reset = currentBundle.mapIndexed { idx, entry ->
            entry.copy(placement = FurniturePlacement.defaultFor(entry.item.category, idx))
        }
        persistBundle(reset)
        _snackbarMessage.value = currentStrings().layoutResetSnack
    }

    fun applyPresetBundle(preset: BundlePreset) {
        val items = preset.itemIds.mapNotNull { id ->
            val item = FurnitureCatalog.findById(id) ?: return@mapNotNull null
            SelectedBundleItem(item = item, finish = item.finishes.first(), quantity = 1)
        }
        _selectedTier.value = preset.tier
        persistBundle(items)
        _stylistState.value = StylistUiState.Idle
        val lang = _language.value
        _snackbarMessage.value = stringsFor(lang).snackAppliedPreset(
            CatalogLocalizer.tierTitle(preset.tier, lang)
        )
    }

    fun applyTierPackage(tier: PackageTier) {
        val preset = FurnitureCatalog.presets.firstOrNull { it.tier == tier } ?: return
        applyPresetBundle(preset)
    }

    fun updatePlacementNotes(notes: String) {
        val active = uiState.value.activeProject
        if (active == null) {
            _draftNotes.value = notes
            return
        }
        viewModelScope.launch {
            val latest = dao.getProjectById(active.id) ?: return@launch
            dao.updateProject(
                latest.copy(
                    placementNotes = notes,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    private fun persistBundle(items: List<SelectedBundleItem>) {
        val active = uiState.value.activeProject
        if (active == null) {
            _draftBundle.value = items
            return
        }
        viewModelScope.launch {
            val latest = dao.getProjectById(active.id) ?: return@launch
            dao.updateProject(
                latest.copy(
                    selectedBundleJson = BundleSerializer.encode(items),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun requestStylistAdvice() {
        val bundle = uiState.value.bundleItems
        if (bundle.isEmpty()) {
            _snackbarMessage.value = currentStrings().snackNeedItemsForStylist
            return
        }
        val active = uiState.value.activeProject
        val notes = uiState.value.placementNotes
        val lang = _language.value
        viewModelScope.launch {
            _stylistState.value = StylistUiState.Loading
            val clearedBitmap = active?.clearedImagePath?.let { ImageStorage.loadBitmap(it) }
            try {
                val advice = aiService.analyzeBundleForRoom(clearedBitmap, bundle, notes, lang)
                _stylistState.value = StylistUiState.Success(advice)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI stylist advice failed", e)
                _stylistState.value = StylistUiState.Error(
                    e.localizedMessage ?: currentStrings().errStylistFailed
                )
            } finally {
                clearedBitmap?.recycle()
            }
        }
    }

    fun generateStagedRoom() {
        val s = currentStrings()
        val lang = _language.value
        val active = uiState.value.activeProject
        if (active == null || !active.isCleared || active.clearedImagePath.isNullOrBlank()) {
            _snackbarMessage.value = s.snackNeedClearedFirst
            return
        }
        val bundle = BundleSerializer.decode(active.selectedBundleJson)
        if (bundle.isEmpty()) {
            _snackbarMessage.value = s.snackNeedItemsForStaging
            return
        }
        val clearedPath = active.clearedImagePath
        val notes = active.placementNotes

        viewModelScope.launch {
            val current = dao.getProjectById(active.id) ?: return@launch
            dao.updateProject(
                current.copy(
                    status = RoomStatus.STAGING.name,
                    lastError = null,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            try {
                val clearedBitmap = ImageStorage.loadBitmap(clearedPath)
                    ?: throw IllegalStateException(s.errMissingCleared)
                val stagedBitmap = try {
                    aiService.stageFurnitureBundle(clearedBitmap, bundle, notes, lang)
                } finally {
                    clearedBitmap.recycle()
                }
                val stagedPath = ImageStorage.saveGeneratedBitmap(
                    context = getApplication(),
                    bitmap = stagedBitmap,
                    tag = "staged"
                )
                stagedBitmap.recycle()
                val oldStaged = current.stagedImagePath
                val latest = dao.getProjectById(active.id) ?: return@launch
                dao.updateProject(
                    latest.copy(
                        stagedImagePath = stagedPath,
                        status = RoomStatus.STAGED.name,
                        lastError = null,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
                if (oldStaged != null && oldStaged != stagedPath) {
                    ImageStorage.deleteFileQuietly(oldStaged)
                }
                _snackbarMessage.value = currentStrings().snackStagedSuccess
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI room staging failed", e)
                val latest = dao.getProjectById(active.id) ?: return@launch
                dao.updateProject(
                    latest.copy(
                        status = RoomStatus.CLEARED.name,
                        lastError = e.localizedMessage ?: currentStrings().errStageFailedPrefix,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun saveImageToGallery(path: String?, namePrefix: String) {
        if (path.isNullOrBlank()) return
        viewModelScope.launch {
            val ok = ImageStorage.saveImageToGallery(
                context = getApplication(),
                sourcePath = path,
                displayName = "${namePrefix}_${System.currentTimeMillis()}"
            )
            val s = currentStrings()
            _snackbarMessage.value = if (ok) {
                s.snackSavedGallery
            } else {
                s.snackSaveGalleryFailed
            }
        }
    }

    private fun computePricing(items: List<SelectedBundleItem>, lang: AppLanguage): BundlePricing {
        val s = stringsFor(lang)
        val totalCount = items.sumOf { it.quantity }
        if (items.isEmpty()) {
            return BundlePricing(0, null, s.summaryNone)
        }
        val matchedTier = PackageTier.entries.firstOrNull { tier ->
            val tierIds = FurnitureCatalog.itemsForTier(tier).map { it.id }.toSet()
            val selectedIds = items.map { it.item.id }.toSet()
            selectedIds == tierIds && items.all { it.quantity == 1 }
        }
        val distinctTiers = items.map { it.item.tier }.distinct()
        val label = when {
            matchedTier != null -> s.summaryExactTier(matchedTier.shortLabel)
            distinctTiers.size == 1 -> s.summaryFromTier(distinctTiers.first().shortLabel)
            else -> s.summaryMixedCustom
        }
        return BundlePricing(
            totalCount = totalCount,
            matchedTier = matchedTier,
            packageSummaryLabel = label
        )
    }
}
