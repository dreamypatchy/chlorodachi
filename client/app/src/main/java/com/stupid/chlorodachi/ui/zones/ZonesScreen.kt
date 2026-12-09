package com.stupid.chlorodachi.ui.zones

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stupid.chlorodachi.R
import com.stupid.chlorodachi.data.ChlorodachiRepository
import com.stupid.chlorodachi.data.Datasource
import com.stupid.chlorodachi.model.Zone
import com.stupid.chlorodachi.ui.components.ScreenBackTopBar
import com.stupid.chlorodachi.ui.common.repositoryViewModel
import com.stupid.chlorodachi.ui.theme.ChlorodachiTheme
import com.stupid.chlorodachi.ui.zone.ZoneCard
import com.stupid.chlorodachi.ui.zone.ZoneUiModel
import com.stupid.chlorodachi.ui.zone.toUiModel
import com.stupid.chlorodachi.ui.zones.form.ZoneEditViewModel
import com.stupid.chlorodachi.ui.zones.form.ZoneFormActions
import com.stupid.chlorodachi.ui.zones.form.ZoneFormContent
import com.stupid.chlorodachi.ui.zones.form.ZoneFormSheet
import com.stupid.chlorodachi.ui.zones.form.ZoneFormUiState
import com.stupid.chlorodachi.ui.zones.form.ZoneFormViewModel
import com.stupid.chlorodachi.ui.zones.form.toFormState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.IOException

private fun ZoneFormViewModel.actions() = ZoneFormActions(
    onNameChange = ::onNameChange,
    onPlantChange = ::onPlantChange,
    onXChange = ::onXChange,
    onYChange = ::onYChange,
    onWChange = ::onWChange,
    onHChange = ::onHChange,
    onMinIlluminanceChange = ::onMinIlluminanceChange,
    onMaxIlluminanceChange = ::onMaxIlluminanceChange,
    onValidTemperatureChange = ::onValidTemperatureChange,
    onValidHumidityChange = ::onValidHumidityChange,
    onValidMoistureChange = ::onValidMoistureChange,
)

@Composable
fun ZonesRoute(
    repository: ChlorodachiRepository,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    addViewModel: ZoneFormViewModel = viewModel(),
    editViewModel: ZoneEditViewModel = viewModel(),
) {
    val viewModel = repositoryViewModel(repository) { ZonesViewModel(repository) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val zoneImages by repository.zoneImages.collectAsStateWithLifecycle()
    val addUiState by addViewModel.uiState.collectAsStateWithLifecycle()
    val editUiState by editViewModel.uiState.collectAsStateWithLifecycle()
    val editingZoneId by editViewModel.editingZoneId.collectAsStateWithLifecycle()

    val addActions = remember(addViewModel) { addViewModel.actions() }
    val editActions = remember(editViewModel) { editViewModel.actions() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val loadZoneImage = remember(repository) { repository::loadZoneImage }
    var imageZoneId by remember { mutableStateOf<String?>(null) }
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        val targetZoneId = imageZoneId
        imageZoneId = null
        if (uri != null && targetZoneId != null) {
            scope.launch {
                try {
                    if (context.contentResolver.getType(uri) != "image/png") {
                        throw IllegalArgumentException(
                            context.getString(R.string.zone_image_png_required)
                        )
                    }
                    val imageBytes = context.contentResolver.openInputStream(uri)?.use {
                        readImageBytes(it)
                    } ?: throw IOException(context.getString(R.string.zone_image_read_failed))
                    repository.uploadZoneImage(targetZoneId, imageBytes)
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.zone_image_upload_success)
                    )
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    snackbarHostState.showSnackbar(
                        exception.localizedMessage
                            ?: context.getString(R.string.zone_image_upload_failed)
                    )
                }
            }
        }
    }

    ZonesScreen(
        uiState = uiState,
        zoneImages = zoneImages,
        loadZoneImage = loadZoneImage,
        addUiState = addUiState,
        addActions = addActions,
        editUiState = editUiState,
        editActions = editActions,
        editingZoneId = editingZoneId,
        onBackClick = onBackClick,
        onSearchClick = onSearchClick,
        onZoneImageClick = { zoneId ->
            imageZoneId = zoneId
            imagePicker.launch("image/png")
        },
        snackbarHostState = snackbarHostState,
        onAddConfirm = {},
        onZoneClick = { zoneId ->
            viewModel.formStateFor(zoneId)?.let { editViewModel.start(zoneId, it) }
        },
        onEditDismiss = editViewModel::stop,
        onEditConfirm = editViewModel::stop,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZonesScreen(
    uiState: ZonesUiState,
    addUiState: ZoneFormUiState,
    addActions: ZoneFormActions,
    editUiState: ZoneFormUiState,
    editActions: ZoneFormActions,
    editingZoneId: String?,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAddConfirm: () -> Unit,
    onZoneClick: (String) -> Unit,
    onEditDismiss: () -> Unit,
    onEditConfirm: () -> Unit,
    zoneImages: Map<String, ByteArray> = emptyMap(),
    loadZoneImage: (suspend (String) -> Unit)? = null,
    onZoneImageClick: ((String) -> Unit)? = null,
    snackbarHostState: SnackbarHostState,
) {
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
        val listState = rememberLazyListState()
        var showAddSheet by rememberSaveable { mutableStateOf(false) }

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                ScreenBackTopBar(
                    title = stringResource(R.string.zones_screen_title),
                    onBackClick = onBackClick,
                    onSearchClick = onSearchClick,
                    scrollBehavior = scrollBehavior
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = !uiState.isLoading && listState.isScrollingUp(),
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    MediumFloatingActionButton(
                        onClick = { showAddSheet = true }
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_add),
                            contentDescription = stringResource(R.string.zones_screen_zone_add_dialog),
                            modifier = Modifier.size(FloatingActionButtonDefaults.MediumIconSize)
                        )
                    }
                }
            }
        ) { innerPadding ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                ZonesContents(
                    zones = uiState.zones,
                    zoneImages = zoneImages,
                    loadZoneImage = loadZoneImage,
                    listState = listState,
                    onZoneClick = onZoneClick,
                    onZoneImageClick = onZoneImageClick,
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                )
            }
        }

        if (showAddSheet) {
            ZoneFormSheet(
                state = addUiState,
                actions = addActions,
                confirmText = stringResource(R.string.zones_screen_zone_dialog_add),
                onDismiss = { showAddSheet = false },
                onConfirm = {
                    showAddSheet = false
                    onAddConfirm()
                },
            )
        }

        if (editingZoneId != null) {
            key(editingZoneId) {
                ZoneFormSheet(
                    state = editUiState,
                    actions = editActions,
                    confirmText = stringResource(R.string.zones_screen_zone_dialog_save),
                    onDismiss = onEditDismiss,
                    onConfirm = onEditConfirm,
                )
            }
        }
    }
}

@Composable
fun ZonesContents(
    zones: List<ZoneUiModel>,
    listState: LazyListState,
    onZoneClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    zoneImages: Map<String, ByteArray> = emptyMap(),
    loadZoneImage: (suspend (String) -> Unit)? = null,
    onZoneImageClick: ((String) -> Unit)? = null
) {
    LazyColumn(
        state = listState,
        modifier = modifier.padding(horizontal = 8.dp),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        items(zones, key = { it.id }) { zone ->
            ZoneCard(
                zone = zone,
                zoneInfoType = "coordinates",
                imageBytes = zoneImages[zone.id],
                loadZoneImage = loadZoneImage,
                onImageClick = onZoneImageClick?.let { click -> { click(zone.id) } },
                onClick = { onZoneClick(zone.id) },
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            )
        }
    }
}

@Composable
private fun LazyListState.isScrollingUp(): Boolean {
    var previousIndex by remember(this) { mutableIntStateOf(firstVisibleItemIndex) }
    var previousOffset by remember(this) { mutableIntStateOf(firstVisibleItemScrollOffset) }
    return remember(this) {
        derivedStateOf {
            val up = if (previousIndex != firstVisibleItemIndex) {
                previousIndex > firstVisibleItemIndex
            } else {
                previousOffset >= firstVisibleItemScrollOffset
            }
            previousIndex = firstVisibleItemIndex
            previousOffset = firstVisibleItemScrollOffset
            up
        }
    }.value
}

@Preview(showBackground = true)
@Composable
fun ZonesScreenPreview() {
    ChlorodachiTheme {
        ZonesScreen(
            uiState = ZonesUiState(
                isLoading = false,
                zones = Datasource().loadDemoZones().map(Zone::toUiModel),
            ),
            addUiState = ZoneFormUiState(),
            addActions = ZoneFormActions(),
            editUiState = ZoneFormUiState(),
            editActions = ZoneFormActions(),
            editingZoneId = null,
            onBackClick = {},
            onSearchClick = {},
            onAddConfirm = {},
            onZoneClick = {},
            onEditDismiss = {},
            onEditConfirm = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

private fun readImageBytes(input: java.io.InputStream): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8_192)
    var totalBytes = 0
    while (true) {
        val bytesRead = input.read(buffer)
        if (bytesRead < 0) return output.toByteArray()
        totalBytes += bytesRead
        if (totalBytes >= 5_000_000) {
            throw IOException("Изображение должно быть меньше 5 МБ.")
        }
        output.write(buffer, 0, bytesRead)
    }
}

@Preview(showBackground = true, widthDp = 411)
@Composable
fun ZoneFormContentPreview() {
    ChlorodachiTheme {
        Surface {
            ZoneFormContent(
                state = Datasource().loadDemoZones().first().toFormState(),
                actions = ZoneFormActions(),
                confirmText = stringResource(R.string.zones_screen_zone_dialog_save),
                onConfirmClick = {},
            )
        }
    }
}