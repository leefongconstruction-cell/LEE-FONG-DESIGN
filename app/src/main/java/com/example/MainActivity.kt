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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Collections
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.ui.screens.BundleScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.HuanShiTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.HuanShiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Initialize Firebase App Check with launch intent before UI or ViewModels.
        configureAppCheck(this, intent)

        // STEP 2: Full-bleed edge-to-edge UI
        enableEdgeToEdge()

        setContent {
            HuanShiTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }
                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(durationMillis = 500),
                    label = "splash_crossfade"
                ) { isSplash ->
                    if (isSplash) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else {
                        HuanShiApp()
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
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Back gesture returns secondary tabs cleanly to Studio.
    BackHandler(enabled = uiState.activeTab != AppTab.STUDIO) {
        viewModel.selectTab(AppTab.STUDIO)
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearSnackbar()
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onRoomPhotoSelected(uri)
        }
    }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val captured = pendingCameraUri
        pendingCameraUri = null
        if (success && captured != null) {
            viewModel.onRoomPhotoSelected(captured)
        }
    }

    val openPhotoPicker: () -> Unit = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val openCamera: () -> Unit = {
        val uri = ImageStorage.createCameraCaptureUri(context)
        pendingCameraUri = uri
        cameraLauncher.launch(uri)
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
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    TabIcon(
                                        tab = tab,
                                        selected = selected,
                                        bundleCount = uiState.pricing.totalCount
                                    )
                                },
                                label = { Text(tab.label) },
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
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    TabIcon(
                                        tab = tab,
                                        selected = selected,
                                        bundleCount = uiState.pricing.totalCount
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (uiState.activeTab) {
                        AppTab.STUDIO -> StudioScreen(
                            uiState = uiState,
                            onUploadPhotoClick = openPhotoPicker,
                            onTakePhotoClick = openCamera,
                            onRetryClear = { viewModel.retryClearRoom(it) },
                            onRenameProject = { id, name -> viewModel.renameProject(id, name) },
                            onGoCatalog = { viewModel.selectTab(AppTab.CATALOG) },
                            onGoBundle = { viewModel.selectTab(AppTab.BUNDLE) },
                            onApplyPreset = { viewModel.applyPresetBundle(it) },
                            onSaveStaged = { path -> viewModel.saveImageToGallery(path, "huanshi_staged") }
                        )

                        AppTab.CATALOG -> CatalogScreen(
                            uiState = uiState,
                            onSelectTier = { viewModel.selectTier(it) },
                            onSelectCategory = { viewModel.selectCategory(it) },
                            onAddItem = { item, finish, qty -> viewModel.addOrUpdateItem(item, finish, qty) },
                            onApplyTierPackage = { viewModel.applyTierPackage(it) },
                            onOpenBundle = { viewModel.selectTab(AppTab.BUNDLE) }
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
                            onGoStudio = { viewModel.selectTab(AppTab.STUDIO) },
                            onGoCatalog = { viewModel.selectTab(AppTab.CATALOG) }
                        )

                        AppTab.PROJECTS -> ProjectsScreen(
                            uiState = uiState,
                            onSelectProject = { viewModel.selectProject(it, goToStudio = true) },
                            onDeleteProject = { viewModel.deleteProject(it) },
                            onUploadNewRoom = openPhotoPicker
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean, bundleCount: Int) {
    val icon = when (tab) {
        AppTab.STUDIO -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
        AppTab.CATALOG -> if (selected) Icons.Filled.Weekend else Icons.Outlined.Weekend
        AppTab.BUNDLE -> if (selected) Icons.Filled.ShoppingBag else Icons.Outlined.ShoppingBag
        AppTab.PROJECTS -> if (selected) Icons.Filled.Collections else Icons.Outlined.Collections
    }
    if (tab == AppTab.BUNDLE && bundleCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(if (bundleCount > 99) "99+" else bundleCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
