package com.example.forsati.layouts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.forsati.components.DemoChip
import com.example.forsati.components.ForsatiBrandLogo
import com.example.forsati.components.ForsatiLogoMark
import com.example.forsati.theme.ForsatiTheme
import com.example.forsati.utils.ForsatiRoutes

data class ForsatiNavDestination(
    val route: String,
    val label: String,
    val shortLabel: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val showOnBottomBar: Boolean = false
)

val ForsatiDestinations = listOf(
    ForsatiNavDestination(
        route = ForsatiRoutes.HOME,
        label = "الرئيسية",
        shortLabel = "الرئيسية",
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Rounded.Home,
        showOnBottomBar = true
    ),
    ForsatiNavDestination(
        route = ForsatiRoutes.DISCOVER,
        label = "اكتشاف الفرص",
        shortLabel = "اكتشاف",
        icon = Icons.Outlined.Explore,
        selectedIcon = Icons.Rounded.Explore,
        showOnBottomBar = true
    ),
    ForsatiNavDestination(
        route = ForsatiRoutes.AGENT,
        label = "الوكيل الذكي",
        shortLabel = "الوكيل",
        icon = Icons.Outlined.SmartToy,
        selectedIcon = Icons.Rounded.SmartToy,
        showOnBottomBar = true
    ),
    ForsatiNavDestination(
        route = ForsatiRoutes.SAVED,
        label = "الفرص المحفوظة",
        shortLabel = "المحفوظة",
        icon = Icons.Outlined.BookmarkBorder,
        selectedIcon = Icons.Rounded.Bookmark,
        showOnBottomBar = true
    ),
    ForsatiNavDestination(
        route = ForsatiRoutes.APPLICATIONS,
        label = "متابعة الطلبات",
        shortLabel = "الطلبات",
        icon = Icons.Outlined.TrackChanges,
        selectedIcon = Icons.Rounded.TrackChanges,
        showOnBottomBar = true
    ),
    ForsatiNavDestination(
        route = ForsatiRoutes.CV_ASSISTANT,
        label = "مساعد السيرة الذاتية",
        shortLabel = "السيرة",
        icon = Icons.Outlined.Description,
        selectedIcon = Icons.Rounded.Description
    ),
    ForsatiNavDestination(
        route = ForsatiRoutes.PROFILE,
        label = "الملف الشخصي",
        shortLabel = "ملفي",
        icon = Icons.Outlined.Person,
        selectedIcon = Icons.Rounded.Person
    ),
    ForsatiNavDestination(
        route = ForsatiRoutes.SETTINGS,
        label = "الإعدادات",
        shortLabel = "الإعدادات",
        icon = Icons.Outlined.Settings,
        selectedIcon = Icons.Rounded.Settings
    )
)

@Composable
fun ForsatiAdaptiveScaffold(
    currentRoute: String,
    snackbarHostState: SnackbarHostState,
    onNavigate: (String) -> Unit,
    content: @Composable () -> Unit
) {
    val isDetailRoute = currentRoute.startsWith("forsati_detail")
    val bottomDestinations = ForsatiDestinations.filter { it.showOnBottomBar }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpanded = maxWidth >= 840.dp
        val isMedium = maxWidth in 600.dp..839.dp

        when {
            isExpanded && !isDetailRoute -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    ForsatiDesktopSidebar(
                        currentRoute = currentRoute,
                        onNavigate = onNavigate
                    )
                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets(0, 0, 0, 0)
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            content()
                        }
                    }
                }
            }
            isMedium && !isDetailRoute -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    ForsatiTabletRail(
                        currentRoute = currentRoute,
                        onNavigate = onNavigate
                    )
                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets(0, 0, 0, 0)
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            content()
                        }
                    }
                }
            }
            else -> {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!isDetailRoute) {
                            ForsatiBottomBar(
                                destinations = bottomDestinations,
                                currentRoute = currentRoute,
                                onNavigate = onNavigate
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
private fun ForsatiBottomBar(
    destinations: List<ForsatiNavDestination>,
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val ext = ForsatiTheme.colors
    Surface(
        color = ext.cardElevated,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp
    ) {
        NavigationBar(
            containerColor = ext.cardElevated,
            windowInsets = WindowInsets.navigationBars,
            tonalElevation = 0.dp
        ) {
            destinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onNavigate(dest.route) },
                    modifier = Modifier.testTag("bottom_nav_${dest.route}"),
                    icon = {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.icon,
                            contentDescription = dest.label,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = dest.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.secondary,
                        selectedTextColor = MaterialTheme.colorScheme.secondary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun ForsatiTabletRail(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val ext = ForsatiTheme.colors
    Surface(
        color = ext.cardElevated,
        tonalElevation = 2.dp
    ) {
        NavigationRail(
            modifier = Modifier
                .fillMaxHeight()
                .windowInsetsPadding(WindowInsets.navigationBars),
            containerColor = ext.cardElevated,
            header = {
                ForsatiLogoMark(
                    size = 38.dp,
                    modifier = Modifier.padding(top = 12.dp, bottom = 10.dp)
                )
            }
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ForsatiDestinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    NavigationRailItem(
                        selected = selected,
                        onClick = { onNavigate(dest.route) },
                        modifier = Modifier.testTag("rail_nav_${dest.route}"),
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.icon,
                                contentDescription = dest.label
                            )
                        },
                        label = {
                            Text(
                                text = dest.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.secondary,
                            selectedTextColor = MaterialTheme.colorScheme.secondary,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ForsatiDesktopSidebar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val ext = ForsatiTheme.colors
    Surface(
        modifier = Modifier
            .width(248.dp)
            .fillMaxHeight(),
        color = ext.cardElevated,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            ForsatiBrandLogo(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DemoChip()
                Text(
                    text = "المرحلة الأولى",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedText
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = ext.subtleBorder)
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ForsatiDestinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    val bgColor = if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        Color.Transparent
                    }
                    val fgColor = if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sidebar_nav_${dest.route}")
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .clickable { onNavigate(dest.route) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.icon,
                            contentDescription = dest.label,
                            tint = fgColor,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = fgColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "وضع العرض المحلي",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "بدون Backend أو مفاتيح API في هذه المرحلة.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
