package com.stupid.chlorodachi.ui.devices

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stupid.chlorodachi.R
import com.stupid.chlorodachi.data.Datasource
import com.stupid.chlorodachi.model.Device
import com.stupid.chlorodachi.ui.components.ScreenTopBar
import com.stupid.chlorodachi.ui.components.SectionHeader
import com.stupid.chlorodachi.ui.theme.ChlorodachiTheme

@Composable
fun DevicesRoute(
    viewModel: DevicesViewModel = viewModel(factory = DevicesViewModel .Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DevicesScreen(
        uiState = uiState,
        onSeeAllClick = {},
        onNotificationsClick = {},
        onSettingsClick = {}
    )
}

@Composable
fun DevicesScreen(
    uiState: DevicesUiState,
    onSeeAllClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                ScreenTopBar(
                    title = stringResource(R.string.devices_screen_title),
                    onNotificationsClick = onNotificationsClick,
                    onSettingsClick = onSettingsClick,
                    scrollBehavior = scrollBehavior
                )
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
                DevicesContents(
                    devices = uiState.devices,
                    automations = uiState.automations,
                    onSeeAllClick = onSeeAllClick,
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun DevicesContents(
    devices: List<DeviceUiModel>,
    automations: List<AutomationUiModel>,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.padding(horizontal = 8.dp)) {
        item {
            DevicesHeader(
                onSeeAllClick = onSeeAllClick
            )
        }
        item {
            SegmentedListCarousel(
                items = devices,
                modifier = Modifier
            ) { device, shape ->
                DeviceListItem(
                    device = device,
                    shape = shape,
                    onClick = {}
                )
            }
        }
        item {
            AutomationHeader(
                onSeeAllClick = onSeeAllClick
            )
        }
        item {
            SegmentedListCarousel(
                items = automations,
                modifier = Modifier
            ) { automation, shape ->
                AutomationListItem(
                    automation = automation,
                    shape = shape,
                    onClick = {}
                )
            }
        }
    }
}

@Composable
fun DevicesHeader(
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionHeader(
        title = stringResource(R.string.devices_screen_devices_section_title),
        onSeeAllClick = onSeeAllClick,
        modifier = modifier.padding(horizontal = 8.dp)
    )
}

@Composable
fun AutomationHeader(
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionHeader(
        title = stringResource(R.string.devices_screen_automation_section_title),
        onSeeAllClick = onSeeAllClick,
        modifier = modifier.padding(horizontal = 8.dp)
    )
}

@Composable
fun <T> SegmentedListCarousel(
    items: List<T>,
    modifier: Modifier = Modifier,
    segmentSize: Int = 3,
    rowHeight: Dp = 80.dp,
    itemSpacing: Dp = 2.dp,
    pageSpacing: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    itemContent: @Composable (item: T, shape: Shape) -> Unit,
) {
    require(segmentSize > 0) { "segmentSize must be positive" }

    val segments = remember(items, segmentSize) { items.chunked(segmentSize) }
    if (segments.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { segments.size })

    val pagerHeight = rowHeight * segmentSize + itemSpacing * (segmentSize - 1)

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = contentPadding,
            pageSpacing = pageSpacing,
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .height(pagerHeight),
        ) { page ->
            val pageItems = segments[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(itemSpacing),
            ) {
                pageItems.forEachIndexed { index, item ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(rowHeight),
                    ) {
                        itemContent(item, segmentShape(index, pageItems.lastIndex))
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        PageIndicator(
            pageCount = segments.size,
            currentPage = pagerState.currentPage,
        )
    }
}

private fun segmentShape(index: Int, lastIndex: Int): Shape {
    val outer = 16.dp
    val inner = 4.dp
    return RoundedCornerShape(
        topStart = if (index == 0) outer else inner,
        topEnd = if (index == 0) outer else inner,
        bottomStart = if (index == lastIndex) outer else inner,
        bottomEnd = if (index == lastIndex) outer else inner,
    )
}

@Composable
private fun PageIndicator(pageCount: Int, currentPage: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val color =
                if (index == currentPage) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DevicesScreenPreview() {
    ChlorodachiTheme {
        DevicesScreen(
            uiState = DevicesUiState(
                isLoading = false,
                devices = Datasource().loadDemoDevices().toUiModels(Datasource().loadDemoZones()),
                automations = Datasource().loadDemoAutomations().toUiModels(Datasource().loadDemoZones())
            ),
            onSeeAllClick = {},
            onNotificationsClick = {},
            onSettingsClick = {}
        )
    }
}