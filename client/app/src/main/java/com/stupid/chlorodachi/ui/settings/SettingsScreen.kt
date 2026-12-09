package com.stupid.chlorodachi.ui.settings

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.stupid.chlorodachi.R
import com.stupid.chlorodachi.ui.components.ScreenBackTopBar
import com.stupid.chlorodachi.ui.theme.ChlorodachiTheme

private data class SettingsSection(
    val id: String,
    val title: Int,
    val description: Int,
    @DrawableRes val icon: Int,
    val children: List<Int>
)

private val settingsSections = listOf(
    SettingsSection(
        id = "appearance",
        title = R.string.settings_appearance_title,
        description = R.string.settings_appearance_description,
        icon = R.drawable.ic_palette,
        children = listOf(
            R.string.settings_appearance_theme,
            R.string.settings_appearance_font,
            R.string.settings_appearance_colors
        )
    ),
    SettingsSection(
        id = "notifications",
        title = R.string.settings_notifications_title,
        description = R.string.settings_notifications_description,
        icon = R.drawable.ic_notifications,
        children = listOf(
            R.string.settings_notifications_alerts,
            R.string.settings_notifications_priority
        )
    ),
    SettingsSection(
        id = "connection",
        title = R.string.settings_connection_title,
        description = R.string.settings_connection_description,
        icon = R.drawable.ic_lan,
        children = listOf(
            R.string.settings_connection_server,
            R.string.settings_connection_username
        )
    ),
    SettingsSection(
        id = "developer",
        title = R.string.settings_developer_title,
        description = R.string.settings_developer_description,
        icon = R.drawable.ic_code,
        children = listOf(
            R.string.settings_developer_event_log,
            R.string.settings_developer_debug_mode
        )
    ),
    SettingsSection(
        id = "about",
        title = R.string.settings_about_title,
        description = R.string.settings_about_description,
        icon = R.drawable.ic_info,
        children = listOf(
            R.string.settings_about_version,
            R.string.settings_about_licenses,
            R.string.settings_about_authors
        )
    )
)

@Composable
fun SettingsRoute(
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    SettingsScreen(
        onBackClick = onBackClick,
        onSearchClick = onSearchClick,
        onLogoutClick = onLogoutClick,
    )
}

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onLogoutClick: () -> Unit = {},
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                ScreenBackTopBar(
                    title = stringResource(R.string.settings_screen_title),
                    onBackClick = onBackClick,
                    onSearchClick = onSearchClick,
                    scrollBehavior = scrollBehavior
                )
            }
        ) { innerPadding ->
            SettingsContents(
                onLogoutClick = onLogoutClick,
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            )
        }
    }
}

@Composable
private fun SettingsContents(
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedSections by rememberSaveable { mutableStateOf(emptySet<String>()) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(settingsSections, key = SettingsSection::id) { section ->
            val isExpanded = section.id in expandedSections

            Column {
                SettingsSectionHeader(
                    section = section,
                    isExpanded = isExpanded,
                    onClick = {
                        expandedSections = if (isExpanded) {
                            expandedSections - section.id
                        } else {
                            expandedSections + section.id
                        }
                    }
                )

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.padding(start = 64.dp, top = 4.dp)) {
                        section.children.forEachIndexed { index, child ->
                            Text(
                                text = stringResource(child),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 14.dp)
                            )

                            if (index < section.children.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 8.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                        }
                    }

                }
            }
        }

        item(key = "logout") {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = stringResource(R.string.settings_logout),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onLogoutClick)
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    section: SettingsSection,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary
        ) {
            Icon(
                painter = painterResource(section.icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(8.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(section.title),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stringResource(section.description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            painter = painterResource(
                if (isExpanded) R.drawable.ic_arrow_drop_up else R.drawable.ic_arrow_drop_down
            ),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    ChlorodachiTheme {
        SettingsScreen(
            onBackClick = {},
            onSearchClick = {}
        )
    }
}
