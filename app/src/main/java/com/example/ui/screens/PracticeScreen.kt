package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Flashcard
import com.example.data.QuizRecord
import com.example.data.UiState

@Composable
fun PracticeScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    savedQuizzes: List<QuizRecord>,
    activeQuizState: UiState<QuizRecord>?,
    gradingInProgress: Boolean,
    onGenerateQuiz: (String, String, String, Int, List<String>) -> Unit,
    onSubmitQuiz: (QuizRecord, List<String>) -> Unit,
    onClearActiveQuiz: () -> Unit,
    onOpenSavedQuiz: (QuizRecord) -> Unit,
    onDeleteQuiz: (String) -> Unit,
    flashcards: List<Flashcard>,
    flashcardGenState: UiState<Int>?,
    onClearFlashcardGenState: () -> Unit,
    onAddManualFlashcard: (String, String, String) -> Unit,
    onGenerateFlashcardsFromText: (String, String, String) -> Unit,
    onReviewFlashcard: (Flashcard, Int) -> Unit,
    onDeleteFlashcard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            SecondaryTabRow(
                selectedTabIndex = selectedTab.coerceIn(0, 1),
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { onSelectTab(0) },
                    text = { Text("الاختبارات الذكية") },
                    modifier = Modifier.testTag("practice_tab_quizzes")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { onSelectTab(1) },
                    text = { Text("بطاقات المراجعة") },
                    modifier = Modifier.testTag("practice_tab_flashcards")
                )
            }

            if (selectedTab == 0) {
                QuizSection(
                    savedQuizzes = savedQuizzes,
                    activeQuizState = activeQuizState,
                    gradingInProgress = gradingInProgress,
                    onGenerateQuiz = onGenerateQuiz,
                    onSubmitQuiz = onSubmitQuiz,
                    onClearActiveQuiz = onClearActiveQuiz,
                    onOpenSavedQuiz = onOpenSavedQuiz,
                    onDeleteQuiz = onDeleteQuiz,
                    modifier = Modifier.weight(1f)
                )
            } else {
                FlashcardsSection(
                    flashcards = flashcards,
                    genState = flashcardGenState,
                    onClearGenState = onClearFlashcardGenState,
                    onAddManual = onAddManualFlashcard,
                    onGenerateFromText = onGenerateFlashcardsFromText,
                    onReviewCard = onReviewFlashcard,
                    onDeleteCard = onDeleteFlashcard,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
