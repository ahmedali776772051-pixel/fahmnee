package com.example.forsati.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.forsati.components.DemoChip
import com.example.forsati.components.ForsatiEmptyState
import com.example.forsati.components.OpportunityCard
import com.example.forsati.state.ForsatiUiState
import com.example.forsati.types.OpportunityCategory

@Composable
fun SavedScreen(
    uiState: ForsatiUiState,
    onOpenOpportunity: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onGoDiscover: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<OpportunityCategory?>(null) }
    val savedItems = remember(uiState.opportunities, uiState.savedIds, selectedCategory) {
        uiState.opportunities
            .filter { uiState.savedIds.contains(it.id) }
            .filter { selectedCategory == null || it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "الفرص المحفوظة",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "لديك ${uiState.savedIds.size} فرصة محفوظة محلياً (تجريبي)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DemoChip()
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("الكل") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                    OpportunityCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = if (selectedCategory == category) null else category
                            },
                            label = { Text(category.labelAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }
            }
        }

        if (savedItems.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
                ) {
                    ForsatiEmptyState(
                        icon = Icons.Outlined.BookmarkBorder,
                        title = "لا توجد فرص محفوظة هنا",
                        description = "اضغط على أيقونة الحفظ في أي فرصة للرجوع إليها لاحقاً ومقارنتها قبل التقديم.",
                        actionLabel = "استكشاف الفرص",
                        onAction = onGoDiscover
                    )
                }
            }
        } else {
            items(savedItems, key = { it.id }) { opp ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
                ) {
                    OpportunityCard(
                        opportunity = opp,
                        isSaved = true,
                        showDemoBadge = uiState.settings.showDemoBadges,
                        compact = uiState.settings.compactCards,
                        onOpen = { onOpenOpportunity(opp.id) },
                        onToggleSave = { onToggleSave(opp.id) }
                    )
                }
            }
        }
    }
}
