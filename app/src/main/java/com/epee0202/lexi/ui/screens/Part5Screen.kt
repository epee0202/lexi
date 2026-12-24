package com.epee0202.lexi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.epee0202.lexi.data.model.AppSettings
import com.epee0202.lexi.ui.components.ChoiceOptionCard
import com.epee0202.lexi.ui.components.ExplanationCard
import com.epee0202.lexi.ui.viewmodel.Part5Phase
import com.epee0202.lexi.ui.viewmodel.Part5UiState
import com.epee0202.lexi.ui.viewmodel.Part5ViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Part5Screen(
    viewModel: Part5ViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val settings by viewModel.settings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Part 5 ドリル") },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.returnToReady()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る")
                    }
                }
            )
        }
    ) { innerPadding ->
        when (uiState.phase) {
            Part5Phase.READY -> Part5ReadyView(
                categories = viewModel.categories,
                selectedCategory = uiState.selectedCategory,
                selectedSize = uiState.selectedSessionSize,
                maxSize = viewModel.availableCountFor(uiState.selectedCategory),
                timerSeconds = settings.part5TimerSeconds,
                onSelectCategory = viewModel::selectCategory,
                onSelectSize = viewModel::setSessionSize,
                onSelectTimer = viewModel::setTimerSeconds,
                onStart = viewModel::startDrill,
                modifier = Modifier.padding(innerPadding)
            )

            Part5Phase.ACTIVE -> Part5ActiveView(
                state = uiState,
                onSelectChoice = viewModel::selectChoice,
                onNext = viewModel::nextQuestion,
                onSpeakSentence = viewModel::speakCompletedSentence,
                modifier = Modifier.padding(innerPadding)
            )

            Part5Phase.SUMMARY -> Part5SummaryView(
                state = uiState,
                onRetry = viewModel::startDrill,
                onBackToReady = viewModel::returnToReady,
                onBackHome = onBack,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun Part5ReadyView(
    categories: List<String>,
    selectedCategory: String?,
    selectedSize: Int,
    maxSize: Int,
    timerSeconds: Int,
    onSelectCategory: (String?) -> Unit,
    onSelectSize: (Int) -> Unit,
    onSelectTimer: (Int) -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sizeOptions = listOf(5, 10, 20, maxSize).distinct().filter { it in 1..maxSize }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                    text = "短文穴埋め（4択）スピード演習",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "TOEIC Part 5 の全10ジャンル（計100問）をランダムまたは苦手ジャンル別に演習できます。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "出題ジャンル",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("全ジャンル") }
                    )
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat) }
                        )
                    }
                }

                Text(
                    text = "出題数（該当 ${maxSize}問）",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sizeOptions.forEach { count ->
                        FilterChip(
                            selected = selectedSize == count,
                            onClick = { onSelectSize(count) },
                            label = { Text(if (count == maxSize) "全${count}問" else "${count}問") }
                        )
                    }
                }

                Text(
                    text = "1問あたりの制限時間",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = timerSeconds == AppSettings.DEFAULT_PART5_SECONDS,
                        onClick = { onSelectTimer(AppSettings.DEFAULT_PART5_SECONDS) },
                        label = { Text("30秒（標準）") }
                    )
                    FilterChip(
                        selected = timerSeconds == AppSettings.FAST_PART5_SECONDS,
                        onClick = { onSelectTimer(AppSettings.FAST_PART5_SECONDS) },
                        label = { Text("20秒（本番ペース）") }
                    )
                }
            }
        }

        Button(
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("ドリルを開始する（${selectedSize}問）", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Part5ActiveView(
    state: Part5UiState,
    onSelectChoice: (Int) -> Unit,
    onNext: () -> Unit,
    onSpeakSentence: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = state.currentQuestion ?: return
    val timerRatio = if (state.totalSecondsPerQuestion > 0) {
        state.remainingSeconds.toFloat() / state.totalSecondsPerQuestion.toFloat()
    } else {
        0f
    }
    val timerColor = when {
        state.remainingSeconds <= 5 -> MaterialTheme.colorScheme.error
        state.remainingSeconds <= 10 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Q${state.currentIndex + 1} / ${state.questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = question.category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = timerColor.copy(alpha = 0.14f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "残り時間",
                        tint = timerColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${state.remainingSeconds}秒",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = timerColor
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { timerRatio.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = timerColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Text(
                text = question.sentence,
                modifier = Modifier.padding(20.dp),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        question.choices.forEachIndexed { idx, choice ->
            ChoiceOptionCard(
                index = idx,
                text = choice,
                isAnswered = state.isAnswered,
                isSelected = state.selectedChoiceIndex == idx,
                isCorrectChoice = idx == question.correctIndex,
                onClick = { onSelectChoice(idx) }
            )
        }

        if (state.isAnswered) {
            ExplanationCard(
                isCorrect = state.selectedChoiceIndex == question.correctIndex,
                isTimedOut = state.isTimedOut,
                explanationJa = question.explanationJa,
                translationJa = question.translationJa,
                onSpeakSentence = onSpeakSentence
            )

            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    if (state.currentIndex == state.questions.lastIndex) "結果を見る" else "次の問題へ",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun Part5SummaryView(
    state: Part5UiState,
    onRetry: () -> Unit,
    onBackToReady: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = state.questions.size.coerceAtLeast(1)
    val rate = (state.correctCount * 100) / total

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
        Text(text = "Part 5 ドリル完了！", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${state.correctCount} / $total 問正解（正答率 $rate%）",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (state.wrongCount > 0) {
                "間違えた ${state.wrongCount} 問は「弱点復習」に追加されました。"
            } else {
                "全問正解です！制限時間20秒の本番ペースや別ジャンルにも挑戦してみましょう。"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("同じ設定でもう一度挑戦")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onBackToReady,
                modifier = Modifier.weight(1f)
            ) {
                Text("設定を変更")
            }
            OutlinedButton(
                onClick = onBackHome,
                modifier = Modifier.weight(1f)
            ) {
                Text("ホームへ")
            }
        }
    }
}
