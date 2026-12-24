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
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.epee0202.lexi.data.model.Part7PassageProgress
import com.epee0202.lexi.ui.components.ChoiceOptionCard
import com.epee0202.lexi.ui.components.ExplanationCard
import com.epee0202.lexi.ui.viewmodel.Part7ViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Part7ListScreen(
    viewModel: Part7ViewModel,
    onSelectPassage: (String) -> Unit,
    onBack: () -> Unit
) {
    val passages by viewModel.passagesWithProgress.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Part 7 読解（全${passages.size}文書）") },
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
                    text = "チャット・広告・社内通達・請求書・2文書照合（ダブルパッセージ）まで、TOEIC Part 7 の全形式を段階的に攻略します。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(passages, key = { it.passage.id }) { item ->
                Part7PassageListItem(
                    progress = item,
                    onClick = { onSelectPassage(item.passage.id) }
                )
            }
        }
    }
}

@Composable
private fun Part7PassageListItem(
    progress: Part7PassageProgress,
    onClick: () -> Unit
) {
    val passage = progress.passage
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
                color = if (progress.isCompleted) MaterialTheme.colorScheme.secondaryContainer else Color(0xFFE0F2FE),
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
                            text = "${passage.order}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF0284C7)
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
                            text = passage.levelTag,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${progress.masteredCount}/${progress.totalQuestions} 問正解",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (progress.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = passage.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${passage.documentType}・全${passage.questions.size}問",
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
fun Part7StudyScreen(
    passageId: String,
    viewModel: Part7ViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(passageId) {
        viewModel.openPassage(passageId)
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.stopSpeaking() }
    }

    val state by viewModel.studyState.collectAsState()
    val passage = state.passage

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(passage?.title ?: "Part 7 読解") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (passage == null) return@Scaffold

        if (state.isFinished) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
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
                Text("Part 7 読解完了！", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${state.correctCount} / ${passage.questions.size} 問正解",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "間違えた設問は「弱点復習」に自動保存されました。音声読み上げで音読復習するのも効果的です。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(20.dp))
                FilledTonalButton(
                    onClick = viewModel::speakPassage,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("本文を英語音声(TTS)で聞く")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("文書一覧へ戻る")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = viewModel::retryPassage,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("もう一度解く")
                }
            }
            return@Scaffold
        }

        val currentQuestion = state.currentQuestion ?: return@Scaffold
        val selected = state.selectedChoiceForCurrent
        val isAnswered = selected != null

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                passage.questions.forEachIndexed { idx, q ->
                    val answeredChoice = state.answers[q.id]
                    val marker = when {
                        answeredChoice == null -> ""
                        answeredChoice == q.correctIndex -> " ○"
                        else -> " ×"
                    }
                    FilterChip(
                        selected = idx == state.questionIndex,
                        onClick = { viewModel.jumpToQuestion(idx) },
                        label = { Text("Q${idx + 1}$marker") }
                    )
                }
            }

            // One or two documents (supports Double Passages!)
            passage.documents.forEachIndexed { docIdx, doc ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = doc.header,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF0284C7)
                            )
                            if (docIdx == 0) {
                                Row {
                                    IconButton(onClick = viewModel::speakPassage) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "本文を聞く",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = viewModel::toggleTranslation) {
                                        Icon(
                                            imageVector = Icons.Default.Translate,
                                            contentDescription = "和訳切替",
                                            tint = if (state.showTranslation) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = doc.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (state.showTranslation) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "全文和訳",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = passage.translationJa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "Q${state.questionIndex + 1}. ${currentQuestion.prompt}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            currentQuestion.choices.forEachIndexed { idx, choice ->
                ChoiceOptionCard(
                    index = idx,
                    text = choice,
                    isAnswered = isAnswered,
                    isSelected = selected == idx,
                    isCorrectChoice = idx == currentQuestion.correctIndex,
                    onClick = { viewModel.selectChoice(idx) }
                )
            }

            if (isAnswered) {
                ExplanationCard(
                    isCorrect = selected == currentQuestion.correctIndex,
                    explanationJa = currentQuestion.explanationJa
                )
                Button(
                    onClick = viewModel::nextQuestion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        if (state.questionIndex == passage.questions.lastIndex) "結果を見る" else "次の設問へ"
                    )
                }
            }
        }
    }
}
