package com.example.forsati.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.forsati.components.DemoChip
import com.example.forsati.components.ForsatiEmptyState
import com.example.forsati.components.MetricPillCard
import com.example.forsati.state.ForsatiUiState
import com.example.forsati.theme.ForsatiTheme
import com.example.forsati.types.ApplicationItem
import com.example.forsati.types.ApplicationStatus

@Composable
fun ApplicationsScreen(
    uiState: ForsatiUiState,
    onOpenOpportunity: (String) -> Unit,
    onUpdateStatus: (String, ApplicationStatus) -> Unit,
    onUpdateNote: (String, String) -> Unit,
    onRemoveApplication: (String) -> Unit,
    onGoDiscover: () -> Unit
) {
    val ext = ForsatiTheme.colors
    var statusFilter by remember { mutableStateOf<ApplicationStatus?>(null) }
    var editingApp by remember { mutableStateOf<ApplicationItem?>(null) }

    val visibleApps = remember(uiState.applications, statusFilter) {
        uiState.applications.filter { statusFilter == null || it.status == statusFilter }
    }

    val totalCount = uiState.applications.size
    val preparingCount = uiState.applications.count { it.status == ApplicationStatus.PREPARING || it.status == ApplicationStatus.DRAFT }
    val submittedCount = uiState.applications.count { it.status == ApplicationStatus.SUBMITTED }
    val interviewCount = uiState.applications.count { it.status == ApplicationStatus.INTERVIEW || it.status == ApplicationStatus.ACCEPTED }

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
                            text = "متابعة الطلبات",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "نظّم مراحل تقديمك وملاحظاتك في مكان واحد (بيانات تجريبية)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DemoChip()
                }

                // Quick stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPillCard("الإجمالي", "$totalCount", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    MetricPillCard("تجهيز", "$preparingCount", ext.warningFg, Modifier.weight(1f))
                    MetricPillCard("مُرسَل", "$submittedCount", ext.infoFg, Modifier.weight(1f))
                    MetricPillCard("مقابلة+", "$interviewCount", ext.successFg, Modifier.weight(1f))
                }

                // Filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = statusFilter == null,
                        onClick = { statusFilter = null },
                        label = { Text("الكل") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                    ApplicationStatus.entries.forEach { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = if (statusFilter == st) null else st },
                            label = { Text(st.labelAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }
            }
        }

        if (visibleApps.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp)
                ) {
                    ForsatiEmptyState(
                        icon = Icons.Outlined.TrackChanges,
                        title = "لا توجد طلبات في هذه الحالة",
                        description = "افتح أي فرصة واضغط على «أضف لمتابعة الطلبات» للبدء في تتبع مراحل التقديم.",
                        actionLabel = "استكشاف الفرص",
                        onAction = onGoDiscover
                    )
                }
            }
        } else {
            items(visibleApps, key = { it.id }) { app ->
                val opp = uiState.opportunities.firstOrNull { it.id == app.opportunityId }
                if (opp != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 900.dp)
                    ) {
                        ApplicationTrackerCard(
                            item = app,
                            title = opp.title,
                            organization = opp.organization,
                            deadline = opp.deadline,
                            onOpenOpportunity = { onOpenOpportunity(opp.id) },
                            onUpdateStatus = { newStatus -> onUpdateStatus(app.id, newStatus) },
                            onEditNote = { editingApp = app },
                            onDelete = { onRemoveApplication(app.id) }
                        )
                    }
                }
            }
        }
    }

    editingApp?.let { target ->
        var noteDraft by remember(target.id) { mutableStateOf(target.note) }
        AlertDialog(
            onDismissRequest = { editingApp = null },
            title = { Text("تعديل ملاحظة الطلب") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("ملاحظاتك الشخصية") },
                    minLines = 3
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateNote(target.id, noteDraft)
                    editingApp = null
                }) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingApp = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ApplicationTrackerCard(
    item: ApplicationItem,
    title: String,
    organization: String,
    deadline: String,
    onOpenOpportunity: () -> Unit,
    onUpdateStatus: (ApplicationStatus) -> Unit,
    onEditNote: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = ForsatiTheme.colors
    val progressColor = when (item.status) {
        ApplicationStatus.ACCEPTED -> ext.successFg
        ApplicationStatus.REJECTED -> MaterialTheme.colorScheme.error
        ApplicationStatus.INTERVIEW -> MaterialTheme.colorScheme.secondary
        ApplicationStatus.SUBMITTED -> ext.infoFg
        else -> ext.warningFg
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ext.cardElevated,
        border = BorderStroke(1.dp, ext.subtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenOpportunity),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$organization • الموعد: $deadline",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText
                    )
                }

                Row {
                    IconButton(onClick = onEditNote) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = "تعديل الملاحظة",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "حذف الطلب",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Progress bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "الحالة: ${item.status.labelAr}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = progressColor
                    )
                    Text(
                        text = "تحديث: ${item.updatedAt}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText
                    )
                }
                LinearProgressIndicator(
                    progress = { item.status.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = progressColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
            }

            // Interactive status switcher chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ApplicationStatus.entries.forEach { statusOption ->
                    val selected = item.status == statusOption
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onUpdateStatus(statusOption) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) progressColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (selected) BorderStroke(1.dp, progressColor) else null
                    ) {
                        Text(
                            text = statusOption.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) progressColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            if (item.note.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ملاحظة: ${item.note}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
