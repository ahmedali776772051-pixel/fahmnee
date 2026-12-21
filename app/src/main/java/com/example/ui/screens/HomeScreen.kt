package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.Flashcard
import com.example.data.QuizRecord
import com.example.data.StudyPlan
import com.example.data.ThemeMode
import com.example.data.UserProfile
import com.example.ui.components.DailyQuotaCard
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalSemanticColors

@Composable
fun HomeScreen(
    profile: UserProfile?,
    themeMode: ThemeMode,
    activities: List<ActivityEntry>,
    quizzes: List<QuizRecord>,
    flashcards: List<Flashcard>,
    studyPlans: List<StudyPlan>,
    onToggleTheme: () -> Unit,
    onQuickAsk: (String) -> Unit,
    onOpenTutor: () -> Unit,
    onOpenCameraAnalysis: () -> Unit,
    onOpenPdfAnalysis: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenStudyPlan: () -> Unit,
    onOpenProSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var quickQuestion by remember { mutableStateOf("") }
    val userName = profile?.displayName?.takeIf { it.isNotBlank() }?.substringBefore(" ") ?: "متعلّم"
    val activePlan = studyPlans.firstOrNull()
    val avgQuiz = remember(quizzes) {
        val finished = quizzes.filter { it.finished }
        if (finished.isEmpty()) 0 else finished.map { it.percentage }.average().toInt()
    }
    val dueFlashcards = remember(flashcards) {
        val now = System.currentTimeMillis()
        flashcards.count { it.dueDateMillis <= now }
    }
    val semantic = LocalSemanticColors.current

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            // 1. Greeting Hero Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_home_banner_1797804615568),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Color(0xFF0A1933).copy(alpha = 0.42f))
                        )
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (!profile?.photoUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = profile?.photoUrl,
                                            contentDescription = userName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.2f))
                                        )
                                    } else {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.18f))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.School,
                                                contentDescription = null,
                                                tint = Color.White
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "مرحباً يا $userName 👋",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = stringResource(R.string.brand_tagline),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onToggleTheme,
                                    modifier = Modifier.testTag("toggle_theme_button")
                                ) {
                                    Icon(
                                        imageVector = if (semantic.isDark || themeMode == ThemeMode.DARK)
                                            Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                        contentDescription = "تبديل الوضع الليلي والنهاري",
                                        tint = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // 2. Quick Ask AI Box
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    OutlinedTextField(
                                        value = quickQuestion,
                                        onValueChange = { quickQuestion = it },
                                        placeholder = {
                                            Text(
                                                text = stringResource(R.string.home_quick_ask_hint),
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color.Transparent,
                                            unfocusedBorderColor = Color.Transparent
                                        ),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                        keyboardActions = KeyboardActions(
                                            onSend = {
                                                val q = quickQuestion.trim()
                                                if (q.isNotEmpty()) {
                                                    quickQuestion = ""
                                                    onQuickAsk(q)
                                                }
                                            }
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("home_quick_ask_input")
                                    )
                                    IconButton(
                                        onClick = {
                                            val q = quickQuestion.trim()
                                            if (q.isNotEmpty()) {
                                                quickQuestion = ""
                                                onQuickAsk(q)
                                            } else {
                                                onOpenTutor()
                                            }
                                        },
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.secondary)
                                            .testTag("home_quick_ask_send")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = stringResource(R.string.home_quick_ask_send),
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Quota & Pro Upgrade Card (User Confirmed Choice)
            item {
                DailyQuotaCard(
                    profile = profile,
                    onOpenProSheet = onOpenProSheet
                )
            }

            // 3–7. Quick Action Tools Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "أدوات التعلّم الذكي")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuickActionTile(
                            title = stringResource(R.string.home_action_tutor),
                            subtitle = "شرح خطوة بخطوة",
                            icon = Icons.Rounded.AutoAwesome,
                            tint = MaterialTheme.colorScheme.secondary,
                            bg = MaterialTheme.colorScheme.secondaryContainer,
                            onClick = onOpenTutor,
                            testTag = "home_btn_tutor",
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            title = stringResource(R.string.home_action_camera),
                            subtitle = "التقط صفحة درس",
                            icon = Icons.Rounded.CameraAlt,
                            tint = MaterialTheme.colorScheme.primary,
                            bg = MaterialTheme.colorScheme.primaryContainer,
                            onClick = onOpenCameraAnalysis,
                            testTag = "home_btn_camera",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuickActionTile(
                            title = stringResource(R.string.home_action_pdf),
                            subtitle = "لخّص وحلل الملف",
                            icon = Icons.Rounded.PictureAsPdf,
                            tint = MaterialTheme.colorScheme.tertiary,
                            bg = MaterialTheme.colorScheme.tertiaryContainer,
                            onClick = onOpenPdfAnalysis,
                            testTag = "home_btn_pdf",
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            title = stringResource(R.string.home_action_quiz),
                            subtitle = "اختبر فهمك فوراً",
                            icon = Icons.Rounded.Quiz,
                            tint = semantic.success,
                            bg = semantic.successContainer,
                            onClick = onOpenQuiz,
                            testTag = "home_btn_quiz",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuickActionTile(
                            title = stringResource(R.string.home_action_flashcards),
                            subtitle = if (dueFlashcards > 0) "$dueFlashcards بطاقة للمراجعة" else "تكرار متباعد",
                            icon = Icons.Rounded.Style,
                            tint = semantic.warning,
                            bg = semantic.warningContainer,
                            onClick = onOpenFlashcards,
                            testTag = "home_btn_flashcards",
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            title = stringResource(R.string.home_action_plan),
                            subtitle = "جدول يومي ذكي",
                            icon = Icons.Rounded.CalendarMonth,
                            tint = MaterialTheme.colorScheme.secondary,
                            bg = MaterialTheme.colorScheme.secondaryContainer,
                            onClick = onOpenStudyPlan,
                            testTag = "home_btn_plan",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 8. Daily Study Plan Summary
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionHeader(
                            title = stringResource(R.string.home_daily_plan_title),
                            actionLabel = if (activePlan != null) "عرض الكل" else "إنشاء خطة",
                            onAction = onOpenStudyPlan
                        )
                        if (activePlan == null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "لم تنشئ خطة دراسية بعد. دع فَهِّمْني يرتب موادك ووقتك اليومي في جدول عملي.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = onOpenStudyPlan,
                                shape = MaterialTheme.shapes.small,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("أعدّ خطتي الآن")
                            }
                        } else {
                            val progress = if (activePlan.totalCount > 0) {
                                activePlan.completedCount.toFloat() / activePlan.totalCount.toFloat()
                            } else 0f
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = activePlan.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress.coerceIn(0f, 1f) },
                                color = semantic.success,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "أنجزت ${activePlan.completedCount} من أصل ${activePlan.totalCount} مهمة · ${activePlan.dailyMinutes} دقيقة يومياً",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 9. Progress Stats
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.home_stats_title))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatMetricCard(
                            label = "دروس مكتملة",
                            value = "${profile?.completedLessonsCount ?: 0}",
                            icon = Icons.Rounded.School,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricCard(
                            label = "متوسط الاختبارات",
                            value = "$avgQuiz%",
                            icon = Icons.Rounded.TrendingUp,
                            tint = semantic.success,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricCard(
                            label = "بطاقات للمراجعة",
                            value = "$dueFlashcards",
                            icon = Icons.Rounded.Style,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 10. Recent Activities
            item {
                SectionHeader(title = stringResource(R.string.home_recent_activity))
            }

            if (activities.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        EmptyStudyState(
                            title = "رحلتك التعليمية تبدأ هنا",
                            subtitle = "اسأل المعلم الذكي أو صوّر درساً أو أنشئ اختبارك الأول لتظهر أنشطتك هنا."
                        )
                    }
                }
            } else {
                items(activities.take(6), key = { it.id.ifBlank { it.title + it.subtitle } }) { act ->
                    ActivityRowCard(act)
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StatMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ActivityRowCard(entry: ActivityEntry) {
    val icon = when (entry.kind) {
        "document" -> Icons.Rounded.Description
        "quiz" -> Icons.Rounded.Quiz
        "flashcard" -> Icons.Rounded.Style
        "plan" -> Icons.Rounded.CalendarMonth
        else -> Icons.Rounded.AutoAwesome
    }
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (entry.subtitle.isNotBlank()) {
                    Text(
                        text = entry.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
