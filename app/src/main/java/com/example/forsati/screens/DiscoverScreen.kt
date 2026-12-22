package com.example.forsati.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.forsati.components.DemoChip
import com.example.forsati.components.ForsatiEmptyState
import com.example.forsati.components.OpportunityCard
import com.example.forsati.state.ForsatiUiState
import com.example.forsati.theme.ForsatiTheme
import com.example.forsati.types.OpportunityCategory
import com.example.forsati.utils.ForsatiFormatters

@Composable
fun DiscoverScreen(
    uiState: ForsatiUiState,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (OpportunityCategory?) -> Unit,
    onToggleRemoteOnly: () -> Unit,
    onClearFilters: () -> Unit,
    onOpenOpportunity: (String) -> Unit,
    onToggleSave: (String) -> Unit
) {
    val ext = ForsatiTheme.colors
    val filtered = remember(
        uiState.opportunities,
        uiState.discoverQuery,
        uiState.discoverCategory,
        uiState.discoverRemoteOnly
    ) {
        ForsatiFormatters.filterOpportunities(
            items = uiState.opportunities,
            query = uiState.discoverQuery,
            category = uiState.discoverCategory,
            remoteOnly = uiState.discoverRemoteOnly
        )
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
                            text = "اكتشاف الفرص",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "تصفية ذكية للمنح والوظائف والتدريب والعمل عن بُعد",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DemoChip()
                }

                // Search bar
                OutlinedTextField(
                    value = uiState.discoverQuery,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discover_search_input"),
                    placeholder = {
                        Text(
                            text = "ابحث بالمسمى، الجهة، الدولة، أو المهارة…",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "بحث",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    },
                    trailingIcon = {
                        if (uiState.discoverQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "مسح البحث"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ext.cardElevated,
                        unfocusedContainerColor = ext.cardElevated,
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = ext.subtleBorder
                    )
                )

                // Filter chips row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = uiState.discoverCategory == null,
                        onClick = { onSelectCategory(null) },
                        modifier = Modifier.testTag("filter_all"),
                        label = { Text("الكل") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                    OpportunityCategory.entries.forEach { category ->
                        FilterChip(
                            selected = uiState.discoverCategory == category,
                            onClick = {
                                onSelectCategory(
                                    if (uiState.discoverCategory == category) null else category
                                )
                            },
                            modifier = Modifier.testTag("filter_${category.name.lowercase()}"),
                            label = { Text(category.labelAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                    FilterChip(
                        selected = uiState.discoverRemoteOnly,
                        onClick = onToggleRemoteOnly,
                        modifier = Modifier.testTag("filter_remote_only"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.LaptopMac,
                                contentDescription = null
                            )
                        },
                        label = { Text("عن بُعد فقط") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }

                // Result summary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "النتائج المعروضة: ${filtered.size} نموذج تجريبي",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (uiState.discoverQuery.isNotEmpty() || uiState.discoverCategory != null || uiState.discoverRemoteOnly) {
                        FilterChip(
                            selected = false,
                            onClick = onClearFilters,
                            label = { Text("إعادة ضبط") }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
                ) {
                    ForsatiEmptyState(
                        icon = Icons.Outlined.SearchOff,
                        title = "لا توجد نتائج مطابقة",
                        description = "جرّب تعديل كلمات البحث أو إزالة بعض الفلاتر لعرض جميع النماذج التجريبية المتاحة.",
                        actionLabel = "إعادة ضبط الفلاتر",
                        onAction = onClearFilters
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { opportunity ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
                ) {
                    OpportunityCard(
                        opportunity = opportunity,
                        isSaved = uiState.savedIds.contains(opportunity.id),
                        showDemoBadge = uiState.settings.showDemoBadges,
                        compact = uiState.settings.compactCards,
                        onOpen = { onOpenOpportunity(opportunity.id) },
                        onToggleSave = { onToggleSave(opportunity.id) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
