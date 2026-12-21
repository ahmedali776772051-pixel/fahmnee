package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DefaultSubjects
import com.example.data.StudyPlan
import com.example.data.StudyTaskItem
import com.example.data.UiState
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalSemanticColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyPlanScreen(
    studyPlans: List<StudyPlan>,
    genState: UiState<String>?,
    onClearGenState: () -> Unit,
    onGeneratePlan: (subjects: List<String>, dailyMinutes: Int, level: String, examDateText: String) -> Unit,
    onToggleTask: (StudyPlan, String) -> Unit,
    onEditTask: (StudyPlan, StudyTaskItem) -> Unit,
    onDeletePlan: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val selectedSubjects = remember { mutableStateListOf("الرياضيات", "الفيزياء") }
    var minutesSlider by remember { mutableFloatStateOf(60f) }
    var level by remember { mutableStateOf("متوسط") }
    var examDate by remember { mutableStateOf("") }
    var editingPair by remember { mutableStateOf<Pair<StudyPlan, StudyTaskItem>?>(null) }
    val semantic = LocalSemanticColors.current

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                    Text(
                        text = "خطة الدراسة الذكية",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "أعدّ جدولاً يناسب وقتك",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Text("المواد التي تريد تعلمها:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                DefaultSubjects.forEach { subj ->
                                    val sel = subj in selectedSubjects
                                    FilterChip(
                                        selected = sel,
                                        onClick = {
                                            if (sel) selectedSubjects.remove(subj) else selectedSubjects.add(subj)
                                        },
                                        label = { Text(subj) }
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = "الوقت المتاح يومياً: ${minutesSlider.roundToInt()} دقيقة",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Slider(
                                    value = minutesSlider,
                                    onValueChange = { minutesSlider = it },
                                    valueRange = 20f..240f,
                                    steps = 21
                                )
                            }

                            Text("المستوى الحالي:", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("مبتدئ", "متوسط", "متقدم").forEach { lv ->
                                    FilterChip(
                                        selected = level == lv,
                                        onClick = { level = lv },
                                        label = { Text(lv) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = examDate,
                                onValueChange = { examDate = it },
                                label = { Text("تاريخ الاختبار (اختياري)") },
                                placeholder = { Text("مثال: 2027-01-20") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    onGeneratePlan(
                                        selectedSubjects.toList(),
                                        minutesSlider.roundToInt(),
                                        level,
                                        examDate.trim()
                                    )
                                },
                                enabled = selectedSubjects.isNotEmpty() && genState !is UiState.Loading,
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("generate_study_plan_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("إنشاء خطة دراسة بالذكاء الاصطناعي")
                            }
                        }
                    }
                }

                if (genState is UiState.Loading) {
                    item { LoadingStateCard(label = "جارٍ توزيع موادك في خطة ذكية متوازنة…") }
                } else if (genState is UiState.Error) {
                    item { ErrorBannerCard(message = genState.message, onDismiss = onClearGenState) }
                }

                item {
                    SectionHeader(title = "خططك الحالية")
                }

                if (studyPlans.isEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            EmptyStudyState(
                                title = "لا توجد خطة دراسة بعد",
                                subtitle = "اختر موادك ووقتك اليومي أعلاه لتبدأ خطتك الذكية."
                            )
                        }
                    }
                } else {
                    items(studyPlans, key = { it.id }) { plan ->
                        val progress = if (plan.totalCount > 0) {
                            plan.completedCount.toFloat() / plan.totalCount.toFloat()
                        } else 0f
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(plan.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "${plan.completedCount}/${plan.totalCount} منجز · ${plan.dailyMinutes} د/يوم · ${plan.currentLevel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeletePlan(plan.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "حذف الخطة",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { progress.coerceIn(0f, 1f) },
                                    color = semantic.success,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape)
                                )

                                plan.tasks.forEach { task ->
                                    Surface(
                                        color = if (task.completed)
                                            semantic.successContainer.copy(alpha = 0.4f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                        ) {
                                            Checkbox(
                                                checked = task.completed,
                                                onCheckedChange = { onToggleTask(plan, task.id) }
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = task.title,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Schedule,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "${task.dayLabel} · ${task.subject} · ${task.durationMinutes} د",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            IconButton(onClick = { editingPair = plan to task }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "تعديل المهمة",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingPair?.let { (plan, task) ->
        var newTitle by remember(task.id) { mutableStateOf(task.title) }
        var newMinutes by remember(task.id) { mutableStateOf(task.durationMinutes.toString()) }
        AlertDialog(
            onDismissRequest = { editingPair = null },
            title = { Text("تعديل المهمة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("عنوان المهمة") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newMinutes,
                        onValueChange = { newMinutes = it.filter { ch -> ch.isDigit() } },
                        label = { Text("المدة بالدقائق") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mins = newMinutes.toLongOrNull()?.coerceIn(5L, 480L) ?: task.durationMinutes
                        onEditTask(plan, task.copy(title = newTitle.trim().ifEmpty { task.title }, durationMinutes = mins))
                        editingPair = null
                    }
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { editingPair = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
