package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.ImageStorage
import com.example.data.ProjectCatalog
import com.example.data.UnitPhotoRecord
import com.example.data.UnitPhotoStorage
import com.example.data.UnitPhotoSummary
import com.example.i18n.AppStrings
import com.example.i18n.LanguagePrefs
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.stringsFor
import com.example.ui.components.LanguageSettingsSheet
import com.example.ui.screens.BundleScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ProjectPickerScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.HuanShiTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.HuanShiViewModel
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Initialize Firebase App Check with launch intent before UI or ViewModels.
        configureAppCheck(this, intent)

        // STEP 2: Full-bleed edge-to-edge UI
        enableEdgeToEdge()

        val initialLanguage = LanguagePrefs.load(this)

        setContent {
            HuanShiTheme {
                val appViewModel: HuanShiViewModel = viewModel()
                val uiState by appViewModel.uiState.collectAsStateWithLifecycle()
                val currentLang = uiState.language
                var showSplash by rememberSaveable { mutableStateOf(true) }

                CompositionLocalProvider(
                    LocalAppLanguage provides currentLang,
                    LocalStrings provides stringsFor(currentLang)
                ) {
                    Crossfade(
                        targetState = showSplash,
                        animationSpec = tween(durationMillis = 500),
                        label = "splash_crossfade"
                    ) { isSplash ->
                        if (isSplash) {
                            CompositionLocalProvider(
                                LocalAppLanguage provides initialLanguage,
                                LocalStrings provides stringsFor(initialLanguage)
                            ) {
                                SplashScreen(onFinished = { showSplash = false })
                            }
                        } else {
                            HuanShiApp(viewModel = appViewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HuanShiApp(
    viewModel: HuanShiViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val s = LocalStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showProjectPicker by rememberSaveable { mutableStateOf(false) }
    var activePropertyProjectId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeUnitId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingProjectNamePrefix by rememberSaveable { mutableStateOf<String?>(null) }

    var unitPhotoSummaries by remember { mutableStateOf<Map<String, UnitPhotoSummary>>(emptyMap()) }
    var selectedUnitPhotos by remember { mutableStateOf<List<UnitPhotoRecord>>(emptyList()) }
    var pendingUnitPhotoId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingUnitCameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingUnitDesignAfterSave by rememberSaveable { mutableStateOf(false) }
    var pendingAiCameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    var startAiDesignInAdjustMode by rememberSaveable { mutableStateOf(false) }

    val refreshUnitSummaries: () -> Unit = {
        scope.launch {
            unitPhotoSummaries = UnitPhotoStorage.loadAllSummaries(context)
        }
    }

    val refreshUnitPhotos: (String) -> Unit = { unitId ->
        scope.launch {
            selectedUnitPhotos = UnitPhotoStorage.listPhotos(context, unitId)
            unitPhotoSummaries = UnitPhotoStorage.loadAllSummaries(context)
        }
    }

    LaunchedEffect(showProjectPicker, activePropertyProjectId) {
        if (showProjectPicker) {
            unitPhotoSummaries = UnitPhotoStorage.loadAllSummaries(context)
        }
    }

    LaunchedEffect(activeUnitId) {
        val unitId = activeUnitId
        selectedUnitPhotos = if (unitId != null) {
            UnitPhotoStorage.listPhotos(context, unitId)
        } else {
            emptyList()
        }
    }

    if (showLanguageSheet) {
        LanguageSettingsSheet(
            currentLanguage = uiState.language,
            onSelectLanguage = { lang ->
                viewModel.setLanguage(lang)
                showLanguageSheet = false
            },
            onDismiss = { showLanguageSheet = false }
        )
    }

    // Back gesture returns unit detail -> ONYX unit list -> project picker -> Studio cleanly.
    BackHandler(
        enabled = activeUnitId != null ||
            activePropertyProjectId != null ||
            showProjectPicker ||
            uiState.activeTab != AppTab.STUDIO
    ) {
        when {
            activeUnitId != null -> {
                activeUnitId = null
                refreshUnitSummaries()
            }
            activePropertyProjectId != null -> activePropertyProjectId = null
            showProjectPicker -> showProjectPicker = false
            else -> viewModel.selectTab(AppTab.STUDIO)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearSnackbar()
    }

    // Zero-permission Android Photo Picker for AI Design
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val projectPrefix = pendingProjectNamePrefix
        pendingProjectNamePrefix = null
        if (uri != null) {
            showProjectPicker = false
            activePropertyProjectId = null
            activeUnitId = null
            viewModel.onRoomPhotoSelected(uri, projectNamePrefix = projectPrefix)
        }
    }

    val openPhotoPickerFor: (String?) -> Unit = { prefix ->
        pendingProjectNamePrefix = prefix
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val openPhotoPicker: () -> Unit = { openPhotoPickerFor(null) }

    // Camera capture launcher dedicated to AI Design tab
    val aiDesignCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val capturedUri = pendingAiCameraUri?.let { Uri.parse(it) }
        pendingAiCameraUri = null
        if (success && capturedUri != null) {
            viewModel.onRoomPhotoSelected(capturedUri)
        }
    }

    val openAiDesignCamera: () -> Unit = {
        val captureUri = ImageStorage.createCameraCaptureUri(context)
        pendingAiCameraUri = captureUri.toString()
        aiDesignCameraLauncher.launch(captureUri)
    }

    // Camera capture launcher dedicated to saving photos inside ONYX unit types
    val unitCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val unitId = pendingUnitPhotoId
        val capturedUri = pendingUnitCameraUri?.let { Uri.parse(it) }
        val goDesignAfter = pendingUnitDesignAfterSave
        pendingUnitPhotoId = null
        pendingUnitCameraUri = null
        pendingUnitDesignAfterSave = false
        if (success && unitId != null && capturedUri != null) {
            scope.launch {
                runCatching {
                    UnitPhotoStorage.saveUnitPhoto(context, unitId, capturedUri)
                }.onSuccess { saved ->
                    if (activeUnitId == unitId) {
                        selectedUnitPhotos = UnitPhotoStorage.listPhotos(context, unitId)
                    }
                    unitPhotoSummaries = UnitPhotoStorage.loadAllSummaries(context)
                    if (goDesignAfter) {
                        val unitName = ProjectCatalog.findUnitById(unitId)?.displayName ?: unitId
                        showProjectPicker = false
                        activePropertyProjectId = null
                        activeUnitId = null
                        viewModel.onRoomPhotoSelected(
                            uri = Uri.fromFile(File(saved.path)),
                            projectNamePrefix = "ONYX · $unitName",
                            openTabAfter = AppTab.CATALOG
                        )
                    } else {
                        snackbarHostState.showSnackbar(s.unitPhotoSavedSnack)
                    }
                }.onFailure {
                    snackbarHostState.showSnackbar(s.snackImportFailed)
                }
            }
        }
    }

    // Zero-permission gallery picker dedicated to saving photos inside ONYX unit types
    val unitGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val unitId = pendingUnitPhotoId
        val goDesignAfter = pendingUnitDesignAfterSave
        pendingUnitPhotoId = null
        pendingUnitDesignAfterSave = false
        if (uri != null && unitId != null) {
            scope.launch {
                runCatching {
                    UnitPhotoStorage.saveUnitPhoto(context, unitId, uri)
                }.onSuccess { saved ->
                    if (activeUnitId == unitId) {
                        selectedUnitPhotos = UnitPhotoStorage.listPhotos(context, unitId)
                    }
                    unitPhotoSummaries = UnitPhotoStorage.loadAllSummaries(context)
                    if (goDesignAfter) {
                        val unitName = ProjectCatalog.findUnitById(unitId)?.displayName ?: unitId
                        showProjectPicker = false
                        activePropertyProjectId = null
                        activeUnitId = null
                        viewModel.onRoomPhotoSelected(
                            uri = Uri.fromFile(File(saved.path)),
                            projectNamePrefix = "ONYX · $unitName",
                            openTabAfter = AppTab.CATALOG
                        )
                    } else {
                        snackbarHostState.showSnackbar(s.unitPhotoSavedSnack)
                    }
                }.onFailure {
                    snackbarHostState.showSnackbar(s.snackImportFailed)
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            val label = tab.localizedLabel(s)
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    showProjectPicker = false
                                    activePropertyProjectId = null
                                    activeUnitId = null
                                    viewModel.selectTab(tab)
                                },
                                icon = {
                                    TabIcon(
                                        tab = tab,
                                        selected = selected,
                                        bundleCount = uiState.pricing.totalCount,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            val label = tab.localizedLabel(s)
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    showProjectPicker = false
                                    activePropertyProjectId = null
                                    activeUnitId = null
                                    viewModel.selectTab(tab)
                                },
                                icon = {
                                    TabIcon(
                                        tab = tab,
                                        selected = selected,
                                        bundleCount = uiState.pricing.totalCount,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (uiState.activeTab) {
                        AppTab.STUDIO -> if (showProjectPicker) {
                            ProjectPickerScreen(
                                selectedProject = ProjectCatalog.findById(activePropertyProjectId),
                                selectedUnit = ProjectCatalog.findUnitById(activeUnitId),
                                photoSummaries = unitPhotoSummaries,
                                selectedUnitPhotos = selectedUnitPhotos,
                                onBack = {
                                    when {
                                        activeUnitId != null -> {
                                            activeUnitId = null
                                            refreshUnitSummaries()
                                        }
                                        activePropertyProjectId != null -> activePropertyProjectId = null
                                        else -> showProjectPicker = false
                                    }
                                },
                                onSelectProject = { project ->
                                    activePropertyProjectId = project.id
                                    activeUnitId = null
                                },
                                onSelectUnit = { unit ->
                                    activeUnitId = unit.id
                                },
                                onTakeUnitPhoto = { unit ->
                                    val captureUri = ImageStorage.createCameraCaptureUri(context)
                                    pendingUnitPhotoId = unit.id
                                    pendingUnitCameraUri = captureUri.toString()
                                    pendingUnitDesignAfterSave = false
                                    unitCameraLauncher.launch(captureUri)
                                },
                                onAddUnitPhotoFromGallery = { unit ->
                                    pendingUnitPhotoId = unit.id
                                    pendingUnitDesignAfterSave = false
                                    unitGalleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onSaveUnitPhotoToGallery = { photo ->
                                    viewModel.saveImageToGallery(photo.path, "leefong_onyx_${photo.capturedAtMillis}")
                                },
                                onUseUnitPhotoInStudio = { unit, photo ->
                                    showProjectPicker = false
                                    activePropertyProjectId = null
                                    activeUnitId = null
                                    viewModel.onRoomPhotoSelected(
                                        Uri.fromFile(File(photo.path)),
                                        projectNamePrefix = "ONYX · ${unit.displayName}",
                                        openTabAfter = AppTab.CATALOG
                                    )
                                },
                                onTakeUnitPhotoAndDesign = { unit ->
                                    val captureUri = ImageStorage.createCameraCaptureUri(context)
                                    pendingUnitPhotoId = unit.id
                                    pendingUnitCameraUri = captureUri.toString()
                                    pendingUnitDesignAfterSave = true
                                    unitCameraLauncher.launch(captureUri)
                                },
                                onAddUnitGalleryAndDesign = { unit ->
                                    pendingUnitPhotoId = unit.id
                                    pendingUnitDesignAfterSave = true
                                    unitGalleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onDeleteUnitPhoto = { photo ->
                                    val currentUnitId = activeUnitId
                                    scope.launch {
                                        UnitPhotoStorage.deletePhoto(photo.path)
                                        if (currentUnitId != null) {
                                            refreshUnitPhotos(currentUnitId)
                                        } else {
                                            refreshUnitSummaries()
                                        }
                                        snackbarHostState.showSnackbar(s.unitPhotoDeletedSnack)
                                    }
                                },
                                onOpenLanguageSettings = { showLanguageSheet = true }
                            )
                        } else {
                            StudioScreen(
                                onChooseProjectClick = {
                                    activePropertyProjectId = null
                                    activeUnitId = null
                                    showProjectPicker = true
                                },
                                onGoCatalog = { viewModel.selectTab(AppTab.CATALOG) },
                                onGoBundle = { viewModel.selectTab(AppTab.BUNDLE) },
                                onApplyPreset = { viewModel.applyPresetBundle(it) },
                                onOpenLanguageSettings = { showLanguageSheet = true }
                            )
                        }

                        AppTab.CATALOG -> CatalogScreen(
                            uiState = uiState,
                            onSelectTier = { viewModel.selectTier(it) },
                            onSelectCategory = { viewModel.selectCategory(it) },
                            onAddItem = { item, finish, qty -> viewModel.addOrUpdateItem(item, finish, qty) },
                            onApplyTierPackage = { viewModel.applyTierPackage(it) },
                            onOpenBundle = { viewModel.selectTab(AppTab.BUNDLE) },
                            onOpenAiDesign = {
                                startAiDesignInAdjustMode = true
                                viewModel.selectTab(AppTab.PROJECTS)
                            },
                            onOpenLanguageSettings = { showLanguageSheet = true }
                        )

                        AppTab.BUNDLE -> BundleScreen(
                            uiState = uiState,
                            onUpdateQuantity = { itemId, finishId, qty ->
                                viewModel.updateBundleItemQuantity(itemId, finishId, qty)
                            },
                            onRemoveItem = { itemId, finishId ->
                                viewModel.removeBundleItem(itemId, finishId)
                            },
                            onClearBundle = { viewModel.clearBundle() },
                            onNotesChanged = { viewModel.updatePlacementNotes(it) },
                            onAskStylist = { viewModel.requestStylistAdvice() },
                            onGenerateStaging = { viewModel.generateStagedRoom() },
                            onGoStudio = { viewModel.selectTab(AppTab.PROJECTS) },
                            onGoCatalog = { viewModel.selectTab(AppTab.CATALOG) }
                        )

                        AppTab.PROJECTS -> ProjectsScreen(
                            uiState = uiState,
                            onSelectProject = { viewModel.selectProject(it, goToAiDesign = true) },
                            onDeleteProject = { viewModel.deleteProject(it) },
                            onUploadNewRoom = openPhotoPicker,
                            onTakeNewRoomPhoto = openAiDesignCamera,
                            onRetryClear = { viewModel.retryClearRoom(it) },
                            onRenameProject = { id, name -> viewModel.renameProject(id, name) },
                            onGoCatalog = { viewModel.selectTab(AppTab.CATALOG) },
                            onGoBundle = { viewModel.selectTab(AppTab.BUNDLE) },
                            onSaveStaged = { path -> viewModel.saveImageToGallery(path, "leefong_design_staged") },
                            onUpdatePlacement = { itemId, finishId, placement ->
                                viewModel.updateItemPlacement(itemId, finishId, placement)
                            },
                            onResetPlacements = { viewModel.resetAllPlacements() },
                            onGenerateStaging = { viewModel.generateStagedRoom() },
                            onOpenLanguageSettings = { showLanguageSheet = true },
                            startInAdjustMode = startAiDesignInAdjustMode,
                            onConsumeStartInAdjustMode = { startAiDesignInAdjustMode = false }
                        )
                    }
                }
            }
        }
    }
}

private fun AppTab.localizedLabel(s: AppStrings): String = when (this) {
    AppTab.STUDIO -> s.navStudio
    AppTab.CATALOG -> s.navCatalog
    AppTab.BUNDLE -> s.navBundle
    AppTab.PROJECTS -> s.navProjects
}

@Composable
private fun TabIcon(
    tab: AppTab,
    selected: Boolean,
    bundleCount: Int,
    contentDescription: String
) {
    val icon = when (tab) {
        AppTab.STUDIO -> if (selected) Icons.Filled.Apartment else Icons.Outlined.Apartment
        AppTab.CATALOG -> if (selected) Icons.Filled.Weekend else Icons.Outlined.Weekend
        AppTab.BUNDLE -> if (selected) Icons.Filled.ShoppingBag else Icons.Outlined.ShoppingBag
        AppTab.PROJECTS -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    }
    if (tab == AppTab.BUNDLE && bundleCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(if (bundleCount > 99) "99+" else bundleCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription)
        }
    } else {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}
