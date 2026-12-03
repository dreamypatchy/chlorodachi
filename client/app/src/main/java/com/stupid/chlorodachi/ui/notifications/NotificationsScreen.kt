package com.stupid.chlorodachi.ui.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stupid.chlorodachi.R
import com.stupid.chlorodachi.data.ChlorodachiRepository
import com.stupid.chlorodachi.data.Datasource
import com.stupid.chlorodachi.ui.components.ScreenBackTopBar
import com.stupid.chlorodachi.ui.device.leadingIcon
import com.stupid.chlorodachi.ui.devices.leadingIcon
import com.stupid.chlorodachi.ui.devices.supportingText
import com.stupid.chlorodachi.ui.devices.toUiModels
import com.stupid.chlorodachi.ui.history.supportingText
import com.stupid.chlorodachi.ui.history.toUiModels
import com.stupid.chlorodachi.ui.common.repositoryViewModel
import com.stupid.chlorodachi.ui.theme.ChlorodachiTheme

@Composable
fun NotificationsRoute(
    repository: ChlorodachiRepository,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationClick: (NotificationUiModel) -> Unit,
) {
    val viewModel = repositoryViewModel(repository) {
        NotificationViewModel(repository, Datasource())
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotificationsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onSearchClick = onSearchClick,
        onNotificationClick = onNotificationClick
    )
}

@Composable
fun NotificationsScreen(
    uiState: NotificationsUiState,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationClick: (NotificationUiModel) -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                ScreenBackTopBar(
                    title = stringResource(R.string.notifications_screen_title),
                    onBackClick = onBackClick,
                    onSearchClick = onSearchClick,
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
                NotificationsContents(
                    notifications = uiState.notifications,
                    onNotificationClick = onNotificationClick,
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun NotificationsContents(
    notifications: List<NotificationUiModel>,
    onNotificationClick: (NotificationUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(notifications, key = NotificationUiModel::key) { notification ->
            NotificationListItem(
                notification = notification,
                onClick = { onNotificationClick(notification) }
            )
        }
    }
}

@Composable
private fun NotificationListItem(
    notification: NotificationUiModel,
    onClick: () -> Unit
) {
    val icon = when (notification) {
        is NotificationUiModel.BlockedAutomation -> notification.automation.leadingIcon()
        is NotificationUiModel.ErrorEvent -> notification.event.device.leadingIcon()
    }
    val supportingText = when (notification) {
        is NotificationUiModel.BlockedAutomation -> notification.automation.supportingText()
        is NotificationUiModel.ErrorEvent -> notification.event.supportingText()
    }
    val contentColor = MaterialTheme.colorScheme.onErrorContainer

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notification.zoneName ?: stringResource(R.string.no_data_long),
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor,
                    maxLines = 1
                )
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = contentColor,
                    maxLines = 1
                )
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor,
                    maxLines = 1
                )
            }

            Icon(
                painter = painterResource(R.drawable.ic_arrow_right),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationsScreenPreview() {
    val datasource = Datasource()
    val zones = datasource.loadDemoZones()
    val notifications =
        datasource.loadDemoAutomations()
            .toUiModels(zones)
            .toBlockedAutomationNotifications() +
            datasource.loadDemoEvents()
                .toUiModels()
                .toErrorEventNotifications()

    ChlorodachiTheme {
        NotificationsScreen(
            uiState = NotificationsUiState(
                isLoading = false,
                notifications = notifications
            ),
            onBackClick = {},
            onSearchClick = {},
            onNotificationClick = {}
        )
    }
}

