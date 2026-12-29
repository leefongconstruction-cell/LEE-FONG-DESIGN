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
import com.example.data.HuanShiDatabase
import com.example.data.ImageStorage
import com.example.data.InteriorStyle
import com.example.data.PackageTier
import com.example.data.RoomProjectEntity
import com.example.data.RoomStatus
import com.example.data.SelectedBundleItem
import com.example.data.StylistAdvice
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "HuanShiViewModel"

enum class AppTab(val label: String) {
    STUDIO("工作台"),
    CATALOG("选家具"),
    BUNDLE("我的配套"),
    PROJECTS("方案册")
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
    val activeTab: AppTab = AppTab.STUDIO,
    val projects: List<RoomProjectEntity> = emptyList(),
    val activeProject: RoomProjectEntity? = null,
    val bundleItems: List<SelectedBundleItem> = emptyList(),
    val pricing: BundlePricing = BundlePricing(0, null, "尚未选择配套"),
    val selectedTier: PackageTier = PackageTier.RM_30K,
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

    val uiState: StateFlow<MainUiState> = combine(
        combine(
            _activeTab,
            projectsFlow,
            _activeProjectId,
            _draftBundle,
            _draftNotes
        ) { tab, projects, activeId, draftBundle, draftNotes ->
            Quint(tab, projects, activeId, draftBundle, draftNotes)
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
        val activeProject = first.b.firstOrNull { it.id == first.c } ?: first.b.firstOrNull()
        val bundle = if (activeProject != null) {
            BundleSerializer.decode(activeProject.selectedBundleJson)
        } else {
            first.d
        }
        val notes = activeProject?.placementNotes ?: first.e
        MainUiState(
            activeTab = first.a,
            projects = first.b,
            activeProject = activeProject,
            bundleItems = bundle,
            pricing = computePricing(bundle),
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
        initialValue = MainUiState()
    )

    private data class Quint<A, B, C, D, E>(
        val a: A,
        val b: B,
        val c: C,
        val d: D,
        val e: E
    )

    private data class Hex<A, B, C, D, E, F>(
        val a: A,
        val b: B,
        val c: C,
        val d: D,
        val e: E,
        val f: F
    )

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

    fun selectProject(projectId: Long, goToStudio: Boolean = true) {
        _activeProjectId.value = projectId
        _stylistState.value = StylistUiState.Idle
        if (goToStudio) {
            _activeTab.value = AppTab.STUDIO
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
            _snackbarMessage.value = "已更新空间名称：$trimmed"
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
            _snackbarMessage.value = "已删除方案「${project.name}」"
        }
    }

    fun onRoomPhotoSelected(uri: Uri) {
        viewModelScope.launch {
            _isImportingPhoto.value = true
            try {
                val context = getApplication<Application>()
                val originalPath = ImageStorage.importRoomPhoto(context, uri)
                val existingCount = uiState.value.projects.size
                val defaultName = when (existingCount) {
                    0 -> "我家客厅空间"
                    1 -> "主卧改造方案"
                    2 -> "餐厅空间方案"
                    else -> "空间方案 #${existingCount + 1}"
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
                _activeTab.value = AppTab.STUDIO
                _stylistState.value = StylistUiState.Idle
                // Mandatory prerequisite: immediately trigger AI furniture removal upon upload.
                runClearFurniture(insertedId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to import room photo", e)
                _snackbarMessage.value = e.localizedMessage ?: "读取照片失败，请重试。"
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
                ?: throw IllegalStateException("找不到已上传的原始照片。")
            val clearedBitmap = try {
                aiService.clearFurnitureFromRoom(originalBitmap)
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
            _snackbarMessage.value = "AI 已清空旧家具！现在可以挑选 RM 30k / 50k / 100k 配套。"
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI room clearing failed for project=$projectId", e)
            val latest = dao.getProjectById(projectId) ?: return
            dao.updateProject(
                latest.copy(
                    status = RoomStatus.CLEAR_FAILED.name,
                    lastError = e.localizedMessage ?: "AI 清空旧家具失败，请重试。",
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
        _snackbarMessage.value = "已加入配套：${item.name}（${finish.name}）"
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
        _snackbarMessage.value = "已清空当前配套清单"
    }

    fun applyPresetBundle(preset: BundlePreset) {
        val items = preset.itemIds.mapNotNull { id ->
            val item = FurnitureCatalog.findById(id) ?: return@mapNotNull null
            SelectedBundleItem(item = item, finish = item.finishes.first(), quantity = 1)
        }
        _selectedTier.value = preset.tier
        persistBundle(items)
        _stylistState.value = StylistUiState.Idle
        _snackbarMessage.value = "已套用「${preset.title}」"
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
            _snackbarMessage.value = "请先挑选至少一件家具，再请 AI 顾问点评。"
            return
        }
        val active = uiState.value.activeProject
        val notes = uiState.value.placementNotes
        viewModelScope.launch {
            _stylistState.value = StylistUiState.Loading
            val clearedBitmap = active?.clearedImagePath?.let { ImageStorage.loadBitmap(it) }
            try {
                val advice = aiService.analyzeBundleForRoom(clearedBitmap, bundle, notes)
                _stylistState.value = StylistUiState.Success(advice)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI stylist advice failed", e)
                _stylistState.value = StylistUiState.Error(
                    e.localizedMessage ?: "获取 AI 搭配建议失败，请重试。"
                )
            } finally {
                clearedBitmap?.recycle()
            }
        }
    }

    fun generateStagedRoom() {
        val active = uiState.value.activeProject
        if (active == null || !active.isCleared || active.clearedImagePath.isNullOrBlank()) {
            _snackbarMessage.value = "请先上传房间照片并完成 AI 清空旧家具，再生成搭配预览。"
            return
        }
        val bundle = BundleSerializer.decode(active.selectedBundleJson)
        if (bundle.isEmpty()) {
            _snackbarMessage.value = "请先在「选家具」中加入至少一件喜欢的家具。"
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
                    ?: throw IllegalStateException("找不到 AI 已清空的房间照片，请重新清空。")
                val stagedBitmap = try {
                    aiService.stageFurnitureBundle(clearedBitmap, bundle, notes)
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
                _snackbarMessage.value = "实景搭配预览已生成！可左右拖动对比前后效果。"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI room staging failed", e)
                val latest = dao.getProjectById(active.id) ?: return@launch
                dao.updateProject(
                    latest.copy(
                        status = RoomStatus.CLEARED.name,
                        lastError = e.localizedMessage ?: "AI 生成实景搭配失败，请重试。",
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
            _snackbarMessage.value = if (ok) {
                "已保存到系统相册（Pictures/HuanShi）"
            } else {
                "保存失败，请稍后重试。"
            }
        }
    }

    private fun computePricing(items: List<SelectedBundleItem>): BundlePricing {
        val totalCount = items.sumOf { it.quantity }
        if (items.isEmpty()) {
            return BundlePricing(0, null, "尚未选择配套")
        }
        val matchedTier = PackageTier.entries.firstOrNull { tier ->
            val tierIds = FurnitureCatalog.itemsForTier(tier).map { it.id }.toSet()
            val selectedIds = items.map { it.item.id }.toSet()
            selectedIds == tierIds && items.all { it.quantity == 1 }
        }
        val distinctTiers = items.map { it.item.tier }.distinct()
        val label = when {
            matchedTier != null -> "整套 ${matchedTier.shortLabel} 配套"
            distinctTiers.size == 1 -> "选自 ${distinctTiers.first().shortLabel} 配套（已自定义）"
            else -> "跨档位自定义组合"
        }
        return BundlePricing(
            totalCount = totalCount,
            matchedTier = matchedTier,
            packageSummaryLabel = label
        )
    }
}
