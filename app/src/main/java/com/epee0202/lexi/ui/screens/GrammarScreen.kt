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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.epee0202.lexi.data.model.GrammarUnitProgress
import com.epee0202.lexi.ui.components.ChoiceOptionCard
import com.epee0202.lexi.ui.components.ExplanationCard
import com.epee0202.lexi.ui.viewmodel.GrammarStudyUiState
import com.epee0202.lexi.ui.viewmodel.GrammarUnitPhase
import com.epee0202.lexi.ui.viewmodel.GrammarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarListScreen(
    viewModel: GrammarViewModel,
    onSelectUnit: (String) -> Unit,
    onBack: () -> Unit
) {
    val units by viewModel.unitsWithProgress.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("基礎文法（全${units.size}単元）") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "中学英文法〜TOEIC頻出の土台を、短い解説カードと確認3問クイズでステップアップしましょう。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(units, key = { it.unit.id }) { item ->
                GrammarUnitItemCard(
                    progress = item,
                    onClick = { onSelectUnit(item.unit.id) }
                )
            }
        }
    }
}

@Composable
private fun GrammarUnitItemCard(
    progress: GrammarUnitProgress,
    onClick: () -> Unit
) {
    val unit = progress.unit
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (progress.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (progress.isCompleted) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                modifier = Modifier.size(44.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (progress.isCompleted) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "クリア済み",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        Text(
                            text = "${unit.order}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = unit.levelTag,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "クイズ ${progress.masteredCount}/${progress.totalQuestions} 正解",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (progress.isCompleted) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = unit.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = unit.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarUnitStudyScreen(
    unitId: String,
    viewModel: GrammarViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(unitId) {
        viewModel.openUnit(unitId)
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.stopSpeaking() }
    }

    val state by viewModel.studyState.collectAsState()
    val unit = state.unit

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(unit?.title ?: "基礎文法") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (unit == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("単元が見つかりませんでした。")
            }
            return@Scaffold
        }

        when (state.phase) {
            GrammarUnitPhase.CARDS -> GrammarCardsView(
                state = state,
                onSpeak = viewModel::speakExample,
                onPrevious = viewModel::previousCard,
                onNext = viewModel::nextCard,
                onSkipToQuiz = viewModel::startQuiz,
                modifier = Modifier.padding(innerPadding)
            )

            GrammarUnitPhase.QUIZ -> GrammarQuizView(
                state = state,
                onSelectChoice = viewModel::selectChoice,
                onNextQuestion = viewModel::nextQuestion,
                onSpeakSentence = { text -> viewModel.speakExample(text) },
                modifier = Modifier.padding(innerPadding)
            )

            GrammarUnitPhase.SUMMARY -> GrammarSummaryView(
                state = state,
                onRestartCards = viewModel::restartCards,
                onRetryQuiz = viewModel::startQuiz,
                onBackToList = onBack,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun GrammarCardsView(
    state: GrammarStudyUiState,
    onSpeak: (String) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSkipToQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unit = state.unit ?: return
    val card = unit.cards.getOrNull(state.cardIndex) ?: return
    val progress = (state.cardIndex + 1).toFloat() / unit.cards.size.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "解説カード ${state.cardIndex + 1} / ${unit.cards.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedButton(onClick = onSkipToQuiz) {
                Text("クイズへスキップ")
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = card.heading,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = card.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "例文",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = card.exampleEn,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = card.exampleJa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalIconButton(onClick = { onSpeak(card.exampleEn) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "例文を発音"
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = card.tip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPrevious,
                enabled = state.cardIndex > 0,
                modifier = Modifier.weight(1f)
            ) {
                Text("前のカード")
            }
            Button(
                onClick = onNext,
                modifier = Modifier.weight(1.4f)
            ) {
                Text(
                    if (state.cardIndex == unit.cards.lastIndex) {
                        "確認クイズへ（${unit.questions.size}問）"
                    } else {
                        "次のカード"
                    }
                )
            }
        }
    }
}

@Composable
private fun GrammarQuizView(
    state: GrammarStudyUiState,
    onSelectChoice: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onSpeakSentence: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val unit = state.unit ?: return
    val question = unit.questions.getOrNull(state.questionIndex) ?: return
    val isAnswered = state.selectedChoiceIndex != null
    val progress = (state.questionIndex + 1).toFloat() / unit.questions.size.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "確認クイズ ${state.questionIndex + 1} / ${unit.questions.size}",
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

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Text(
                text = question.prompt,
                modifier = Modifier.padding(20.dp),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        question.choices.forEachIndexed { idx, choice ->
            ChoiceOptionCard(
                index = idx,
                text = choice,
                isAnswered = isAnswered,
                isSelected = state.selectedChoiceIndex == idx,
                isCorrectChoice = idx == question.correctIndex,
                onClick = { onSelectChoice(idx) }
            )
        }

        if (isAnswered) {
            val completed = question.prompt.replace(
                "_______",
                question.choices.getOrElse(question.correctIndex) { "" }
            )
            ExplanationCard(
                isCorrect = state.selectedChoiceIndex == question.correctIndex,
                explanationJa = question.explanationJa,
                onSpeakSentence = { onSpeakSentence(completed) }
            )

            Button(
                onClick = onNextQuestion,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    if (state.questionIndex == unit.questions.lastIndex) "結果を見る" else "次の問題へ"
                )
            }
        }
    }
}

@Composable
private fun GrammarSummaryView(
    state: GrammarStudyUiState,
    onRestartCards: () -> Unit,
    onRetryQuiz: () -> Unit,
    onBackToList: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unit = state.unit ?: return
    val total = unit.questions.size
    val perfect = state.correctCount == total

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
            tint = if (perfect) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (perfect) "単元クリア！" else "確認クイズ完了",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${state.correctCount} / $total 問正解",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (perfect) {
                "素晴らしいです！「${unit.title}」の基本がしっかり定着しています。"
            } else {
                "間違えた問題は「弱点復習」に自動で追加されました。解説を見直して再挑戦してみましょう。"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onBackToList,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("単元一覧へ戻る")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRestartCards,
                modifier = Modifier.weight(1f)
            ) {
                Text("解説を見直す")
            }
            OutlinedButton(
                onClick = onRetryQuiz,
                modifier = Modifier.weight(1f)
            ) {
                Text("クイズ再挑戦")
            }
        }
    }
}
