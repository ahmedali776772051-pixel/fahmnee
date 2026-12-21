package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DefaultSubjects
import com.example.data.QuizRecord
import com.example.data.UiState
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalSemanticColors
import kotlin.math.roundToInt

@Composable
fun QuizSection(
    savedQuizzes: List<QuizRecord>,
    activeQuizState: UiState<QuizRecord>?,
    gradingInProgress: Boolean,
    onGenerateQuiz: (subject: String, topic: String, difficulty: String, count: Int, types: List<String>) -> Unit,
    onSubmitQuiz: (QuizRecord, List<String>) -> Unit,
    onClearActiveQuiz: () -> Unit,
    onOpenSavedQuiz: (QuizRecord) -> Unit,
    onDeleteQuiz: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (activeQuizState) {
        is UiState.Loading -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                LoadingStateCard(label = "جارٍ إعداد أسئلة الاختبار الذكي…")
            }
        }
        is UiState.Success -> {
            BackHandler { onClearActiveQuiz() }
            if (activeQuizState.data.finished) {
                QuizResultsView(
                    quiz = activeQuizState.data,
                    onClose = onClearActiveQuiz,
                    modifier = modifier
                )
            } else {
                ActiveQuizView(
                    quiz = activeQuizState.data,
                    gradingInProgress = gradingInProgress,
                    onSubmit = { answers -> onSubmitQuiz(activeQuizState.data, answers) },
                    onExit = onClearActiveQuiz,
                    modifier = modifier
                )
            }
        }
        else -> {
            QuizBuilderAndHistory(
                savedQuizzes = savedQuizzes,
                errorMessage = (activeQuizState as? UiState.Error)?.message,
                onDismissError = onClearActiveQuiz,
                onGenerateQuiz = onGenerateQuiz,
                onOpenSavedQuiz = onOpenSavedQuiz,
                onDeleteQuiz = onDeleteQuiz,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun QuizBuilderAndHistory(
    savedQuizzes: List<QuizRecord>,
    errorMessage: String?,
    onDismissError: () -> Unit,
    onGenerateQuiz: (String, String, String, Int, List<String>) -> Unit,
    onOpenSavedQuiz: (QuizRecord) -> Unit,
    onDeleteQuiz: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubject by remember { mutableStateOf(DefaultSubjects.first()) }
    var topic by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("medium") }
    var countSlider by remember { mutableFloatStateOf(5f) }
    var useMcq by remember { mutableStateOf(true) }
    var useTf by remember { mutableStateOf(true) }
    var useShort by remember { mutableStateOf(false) }

    val selectedTypes = buildList {
        if (useMcq) add("mcq")
        if (useTf) add("tf")
        if (useShort) add("short")
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        if (errorMessage != null) {
            item {
                ErrorBannerCard(message = errorMessage, onDismiss = onDismissError)
            }
        }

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
                        text = "إنشاء اختبار ذكي جديد",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text("المادة الدراسية", style = MaterialTheme.typography.labelLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        DefaultSubjects.forEach { subj ->
                            FilterChip(
                                selected = selectedSubject == subj,
                                onClick = { selectedSubject = subj },
                                label = { Text(subj) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("الموضوع أو اسم الدرس") },
                        placeholder = { Text("مثال: قوانين نيوتن، التفاضل، الحرب العالمية") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_topic_input")
                    )

                    Text("مستوى الصعوبة", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("easy" to "سهل", "medium" to "متوسط", "hard" to "صعب").forEach { (k, lbl) ->
                            FilterChip(
                                selected = difficulty == k,
                                onClick = { difficulty = k },
                                label = { Text(lbl) }
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "عدد الأسئلة: ${countSlider.roundToInt()}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = countSlider,
                            onValueChange = { countSlider = it },
                            valueRange = 3f..12f,
                            steps = 8
                        )
                    }

                    Text("أنواع الأسئلة", style = MaterialTheme.typography.labelLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        FilterChip(
                            selected = useMcq,
                            onClick = { useMcq = !useMcq },
                            label = { Text("اختيار من متعدد") }
                        )
                        FilterChip(
                            selected = useTf,
                            onClick = { useTf = !useTf },
                            label = { Text("صح أو خطأ") }
                        )
                        FilterChip(
                            selected = useShort,
                            onClick = { useShort = !useShort },
                            label = { Text("أسئلة قصيرة") }
                        )
                    }

                    Button(
                        onClick = {
                            onGenerateQuiz(
                                selectedSubject,
                                topic,
                                difficulty,
                                countSlider.roundToInt(),
                                selectedTypes
                            )
                        },
                        enabled = topic.isNotBlank() && selectedTypes.isNotEmpty(),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_quiz_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إنشاء الاختبار الآن")
                    }
                }
            }
        }

        item {
            SectionHeader(title = "نتائج الاختبارات السابقة")
        }

        if (savedQuizzes.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    EmptyStudyState(
                        title = "لا توجد اختبارات محفوظة بعد",
                        subtitle = "أنشئ اختبارك الأول أعلاه لاختبار فهمك وتصحيح إجاباتك مع شرح الأخطاء."
                    )
                }
            }
        } else {
            items(savedQuizzes, key = { it.id }) { quiz ->
                val semantic = LocalSemanticColors.current
                val badgeColor = when {
                    quiz.percentage >= 80 -> semantic.success
                    quiz.percentage >= 55 -> semantic.warning
                    else -> MaterialTheme.colorScheme.error
                }
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    onClick = { onOpenSavedQuiz(quiz) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(badgeColor.copy(alpha = 0.14f))
                        ) {
                            Text(
                                text = "${quiz.percentage}%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quiz.topic,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${quiz.subject} · ${quiz.score}/${quiz.questionCount} · ${quiz.levelLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteQuiz(quiz.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "حذف الاختبار",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveQuizView(
    quiz: QuizRecord,
    gradingInProgress: Boolean,
    onSubmit: (List<String>) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val answers = remember(quiz.questions.size) {
        mutableStateListOf<String>().apply { repeat(quiz.questions.size) { add("") } }
    }
    val answeredCount = answers.count { it.isNotBlank() }
    val progress = if (quiz.questions.isNotEmpty()) answeredCount.toFloat() / quiz.questions.size else 0f

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = onExit) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = quiz.topic,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "أجبت على $answeredCount من ${quiz.questions.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(48.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(quiz.questions.size) { idx ->
                val q = quiz.questions[idx]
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "سؤال ${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (q.type) {
                                    "tf" -> "صح أو خطأ"
                                    "short" -> "إجابة قصيرة"
                                    else -> "اختيار من متعدد"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(text = q.prompt, style = MaterialTheme.typography.titleMedium)

                        if (q.type == "short") {
                            OutlinedTextField(
                                value = answers[idx],
                                onValueChange = { answers[idx] = it },
                                label = { Text("اكتب إجابتك هنا") },
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            val opts = if (q.options.isNotEmpty()) q.options else listOf("صح", "خطأ")
                            opts.forEach { opt ->
                                val selected = answers[idx] == opt
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { answers[idx] = opt }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { answers[idx] = opt }
                                        )
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { onSubmit(answers.toList()) },
                    enabled = !gradingInProgress,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_quiz_button")
                ) {
                    if (gradingInProgress) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("جارٍ تصحيح إجاباتك وتحليلها…")
                    } else {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إنهاء الاختبار وعرض النتيجة")
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizResultsView(
    quiz: QuizRecord,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${quiz.percentage}%",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "المستوى: ${quiz.levelLabel}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )
                    Text(
                        text = "أجبت بشكل صحيح على ${quiz.score} من ${quiz.questionCount} سؤال",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }
            }
        }

        items(quiz.questions.size) { idx ->
            val q = quiz.questions[idx]
            val userAns = quiz.userAnswers.getOrNull(idx).orEmpty()
            val isCorrect = if (q.type == "short") {
                q.aiFeedback.contains("موفقة") || q.aiFeedback.contains("صحيحة")
            } else {
                userAns.equals(q.correctAnswer.trim(), ignoreCase = true)
            }
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (isCorrect) semantic.success.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = if (isCorrect) semantic.success else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "سؤال ${idx + 1}: ${q.prompt}",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "إجابتك: ${userAns.ifBlank { "لم تُجب" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "الإجابة الصحيحة: ${q.correctAnswer}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = semantic.success
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = if (q.aiFeedback.isNotBlank()) q.aiFeedback else q.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onClose,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("العودة إلى الاختبارات")
            }
        }
    }
}
