package com.epee0202.lexi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.epee0202.lexi.data.model.ReviewQuestionItem
import com.epee0202.lexi.data.model.TtsAccent
import com.epee0202.lexi.data.model.VocabCardWithProgress
import com.epee0202.lexi.data.model.VocabStatus
import com.epee0202.lexi.ui.components.ChoiceOptionCard
import com.epee0202.lexi.ui.components.ExplanationCard
import com.epee0202.lexi.ui.viewmodel.ReviewSessionMode
import com.epee0202.lexi.ui.viewmodel.ReviewTab
import com.epee0202.lexi.ui.viewmodel.WeaknessReviewUiState
import com.epee0202.lexi.ui.viewmodel.WeaknessReviewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeaknessReviewScreen(
    viewModel: WeaknessReviewViewModel,
    currentAccent: TtsAccent,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val weakQuestions by viewModel.weakQuestions.collectAsState()
    val weakVocab by viewModel.weakVocabCards.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("弱点復習") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (uiState.sessionMode != ReviewSessionMode.OVERVIEW) {
                            viewModel.backToOverview()
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る")
                    }
                }
            )
        }
    ) { innerPadding ->
        when (uiState.sessionMode) {
            ReviewSessionMode.OVERVIEW -> ReviewOverview(
                selectedTab = uiState.selectedTab,
                weakQuestions = weakQuestions,
                weakVocab = weakVocab,
                onSelectTab = viewModel::selectTab,
                onStartQuestions = viewModel::startQuestionReview,
                onStartVocab = viewModel::startVocabReview,
                modifier = Modifier.padding(innerPadding)
            )

            ReviewSessionMode.QUESTION_DRILL -> ReviewQuestionDrill(
                state = uiState,
                onSelectChoice = viewModel::selectQuestionChoice,
                onNext = viewModel::nextReviewQuestion,
                onSpeak = viewModel::speak,
                modifier = Modifier.padding(innerPadding)
            )

            ReviewSessionMode.VOCAB_DRILL -> ReviewVocabDrill(
                state = uiState,
                accent = currentAccent,
                onToggleReveal = viewModel::toggleVocabReveal,
                onMark = viewModel::markReviewVocab,
                onSpeak = viewModel::speak,
                modifier = Modifier.padding(innerPadding)
            )

            ReviewSessionMode.SUMMARY -> ReviewSummaryView(
                state = uiState,
                onBackToOverview = viewModel::backToOverview,
                onBackHome = onBack,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun ReviewOverview(
    selectedTab: ReviewTab,
    weakQuestions: List<ReviewQuestionItem>,
    weakVocab: List<VocabCardWithProgress>,
    onSelectTab: (ReviewTab) -> Unit,
    onStartQuestions: () -> Unit,
    onStartVocab: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab.ordinal) {
            Tab(
                selected = selectedTab == ReviewTab.QUESTIONS,
                onClick = { onSelectTab(ReviewTab.QUESTIONS) },
                text = { Text("間違えた問題 (${weakQuestions.size})") }
            )
            Tab(
                selected = selectedTab == ReviewTab.VOCAB,
                onClick = { onSelectTab(ReviewTab.VOCAB) },
                text = { Text("「まだ」の単語 (${weakVocab.size})") }
            )
        }

        when (selectedTab) {
            ReviewTab.QUESTIONS -> {
                if (weakQuestions.isEmpty()) {
                    EmptyWeaknessView(
                        message = "現在、復習が必要な問題はありません！\n基礎文法や Part 5 で間違えた問題が自動でここに溜まります。"
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Button(
                            onClick = onStartQuestions,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("間違えた ${weakQuestions.size} 問を復習する")
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(weakQuestions, key = { it.questionId }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = item.categoryLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "誤答 ${item.wrongCount} 回",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = item.prompt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ReviewTab.VOCAB -> {
                if (weakVocab.isEmpty()) {
                    EmptyWeaknessView(
                        message = "「まだ」の単語はありません！\n単語カードで「まだ」を選んだ単語がここに集まります。"
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Button(
                            onClick = onStartVocab,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("「まだ」の ${weakVocab.size} 語をカード復習する")
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(weakVocab, key = { it.card.id }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.card.word,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${item.card.partOfSpeech}・${item.card.meaningJa}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.tertiaryContainer
                                        ) {
                                            Text(
                                                text = "まだ",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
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

@Composable
private fun EmptyWeaknessView(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ReviewQuestionDrill(
    state: WeaknessReviewUiState,
    onSelectChoice: (Int) -> Unit,
    onNext: () -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val item = state.currentQuestion ?: return
    val isAnswered = state.selectedChoiceIndex != null
    val progress = (state.questionIndex + 1).toFloat() / state.questionQueue.size.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "弱点問題 ${state.questionIndex + 1} / ${state.questionQueue.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = item.categoryLabel,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
        )

        if (!item.passageBody.isNullOrBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (!item.passageTitle.isNullOrBlank()) {
                        Text(
                            text = item.passageTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = item.passageBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Text(
                text = item.prompt,
                modifier = Modifier.padding(20.dp),
                style = MaterialTheme.typography.titleLarge
            )
        }

        item.choices.forEachIndexed { idx, choice ->
            ChoiceOptionCard(
                index = idx,
                text = choice,
                isAnswered = isAnswered,
                isSelected = state.selectedChoiceIndex == idx,
                isCorrectChoice = idx == item.correctIndex,
                onClick = { onSelectChoice(idx) }
            )
        }

        if (isAnswered) {
            ExplanationCard(
                isCorrect = state.selectedChoiceIndex == item.correctIndex,
                explanationJa = item.explanationJa,
                translationJa = item.translationJa,
                onSpeakSentence = { onSpeak(item.speakableText()) }
            )

            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    if (state.questionIndex == state.questionQueue.lastIndex) "復習結果を見る" else "次の問題へ"
                )
            }
        }
    }
}

@Composable
private fun ReviewVocabDrill(
    state: WeaknessReviewUiState,
    accent: TtsAccent,
    onToggleReveal: () -> Unit,
    onMark: (VocabStatus) -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val item = state.currentVocab ?: return
    val progress = (state.vocabIndex + 1).toFloat() / state.vocabQueue.size.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "弱点単語 ${state.vocabIndex + 1} / ${state.vocabQueue.size}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
        )

        FlashcardBody(
            item = item,
            accent = accent,
            isRevealed = state.isVocabRevealed,
            onToggleReveal = onToggleReveal,
            onSpeak = onSpeak,
            modifier = Modifier.weight(1f)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { onMark(VocabStatus.LEARNING) },
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.tertiary
                )
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("まだ", style = MaterialTheme.typography.titleMedium)
            }
            Button(
                onClick = { onMark(VocabStatus.MASTERED) },
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("覚えた", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun ReviewSummaryView(
    state: WeaknessReviewUiState,
    onBackToOverview: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = state.summaryTitle,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "克服: ${state.clearedCount} 件 / もう一度: ${state.remainingAgainCount} 件",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onBackToOverview,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("弱点リストへ戻る")
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onBackHome,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("ホームへ戻る")
        }
    }
}
