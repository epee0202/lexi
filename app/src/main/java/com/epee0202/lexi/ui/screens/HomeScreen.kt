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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.epee0202.lexi.data.model.AppSettings
import com.epee0202.lexi.data.model.HomeDashboardStats
import com.epee0202.lexi.data.model.TtsAccent
import com.epee0202.lexi.ui.components.TtsAccentToggle
import com.epee0202.lexi.ui.viewmodel.HomeViewModel

private const val DAILY_GOAL_COUNT = 10

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenGrammar: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenPart5: () -> Unit,
    onOpenPart6: () -> Unit,
    onOpenPart7: () -> Unit,
    onOpenWeaknessReview: () -> Unit
) {
    val stats by viewModel.dashboardStats.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val ttsMessage by viewModel.ttsStatusMessage.collectAsState()

    var showSettingsDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Lexi",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "ゼロから目指す TOEIC 700（全範囲対応）",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    TtsAccentToggle(
                        currentAccent = settings.ttsAccent,
                        onSelect = viewModel::setTtsAccent
                    )
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "設定"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                StatsSummaryCard(stats = stats)
            }

            item {
                Text(
                    text = "基礎固め",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                LearningModeCard(
                    title = "基礎文法",
                    subtitle = "品詞・文型・時制・受動態・関係詞・仮定法まで全${stats.totalGrammarUnits}単元（${viewModel.totalGrammarQuestions}問）",
                    badgeText = "${stats.completedGrammarUnits}/${stats.totalGrammarUnits} 単元クリア",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    accentColor = MaterialTheme.colorScheme.primary,
                    accentContainer = MaterialTheme.colorScheme.primaryContainer,
                    onClick = onOpenGrammar
                )
            }

            item {
                LearningModeCard(
                    title = "単語カード",
                    subtitle = "TOEIC頻出10カテゴリ・全${stats.totalVocabCount}語。発音(TTS)・例文つき",
                    badgeText = "覚えた ${stats.masteredVocabCount}/${stats.totalVocabCount} 語",
                    icon = Icons.Default.Style,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    accentContainer = MaterialTheme.colorScheme.secondaryContainer,
                    onClick = onOpenFlashcards
                )
            }

            item {
                Text(
                    text = "TOEIC リーディング実践（Part 5〜7）",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                LearningModeCard(
                    title = "Part 5 ドリル（短文穴埋め）",
                    subtitle = "10ジャンル全${viewModel.totalPart5Count}問。カテゴリ別演習・タイマー・文法解説つき",
                    badgeText = "制限時間 ${settings.part5TimerSeconds}秒 / 問・全${viewModel.totalPart5Count}問",
                    icon = Icons.Default.Timer,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    accentContainer = MaterialTheme.colorScheme.tertiaryContainer,
                    onClick = onOpenPart5
                )
            }

            item {
                LearningModeCard(
                    title = "Part 6 長文穴埋め",
                    subtitle = "メール・案内文・社内メモなど全${stats.totalPart6Passages}文書（${viewModel.totalPart6Questions}問・文挿入問題あり）",
                    badgeText = "${stats.completedPart6Passages}/${stats.totalPart6Passages} 文書クリア",
                    icon = Icons.Default.Description,
                    accentColor = Color(0xFF7C3AED),
                    accentContainer = Color(0xFFEDE9FE),
                    onClick = onOpenPart6
                )
            }

            item {
                LearningModeCard(
                    title = "Part 7 読解",
                    subtitle = "チャット・広告・請求書・2文書問題まで全${stats.totalPart7Passages}題（${viewModel.totalPart7Questions}問）",
                    badgeText = "${stats.completedPart7Passages}/${stats.totalPart7Passages} 文書クリア",
                    icon = Icons.AutoMirrored.Filled.Article,
                    accentColor = Color(0xFF0284C7),
                    accentContainer = Color(0xFFE0F2FE),
                    onClick = onOpenPart7
                )
            }

            item {
                Text(
                    text = "弱点克服",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                LearningModeCard(
                    title = "弱点復習",
                    subtitle = "全パートで間違えた問題と「まだ」の単語だけをまとめて集中復習",
                    badgeText = if (stats.totalWeakCount > 0) {
                        "要復習 ${stats.totalWeakCount} 件（問題${stats.weakQuestionCount}・単語${stats.weakVocabCount}）"
                    } else {
                        "要復習 0 件"
                    },
                    icon = Icons.Default.Refresh,
                    accentColor = if (stats.totalWeakCount > 0) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    accentContainer = if (stats.totalWeakCount > 0) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    onClick = onOpenWeaknessReview
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showSettingsDialog) {
        SettingsDialog(
            settings = settings,
            ttsMessage = ttsMessage,
            grammarSummary = "${stats.totalGrammarUnits}単元(${viewModel.totalGrammarQuestions}問)",
            vocabCount = stats.totalVocabCount,
            part5Count = viewModel.totalPart5Count,
            part6Summary = "${stats.totalPart6Passages}文書(${viewModel.totalPart6Questions}問)",
            part7Summary = "${stats.totalPart7Passages}文書(${viewModel.totalPart7Questions}問)",
            onSelectAccent = viewModel::setTtsAccent,
            onSelectPart5Seconds = viewModel::setPart5TimerSeconds,
            onTestVoice = viewModel::testTtsVoice,
            onResetProgress = {
                viewModel.resetAllProgress()
                showSettingsDialog = false
            },
            onDismiss = {
                viewModel.clearTtsMessage()
                showSettingsDialog = false
            }
        )
    }
}

@Composable
private fun StatsSummaryCard(stats: HomeDashboardStats) {
    val goalProgress = (stats.todayAnswerCount.toFloat() / DAILY_GOAL_COUNT.toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "学習サマリー",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${stats.streakDays}日連続",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "今日の解答数",
                    value = "${stats.todayAnswerCount}",
                    unit = "回",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "連続学習日数",
                    value = "${stats.streakDays}",
                    unit = "日",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "正答率",
                    value = stats.accuracyPercent?.toString() ?: "--",
                    unit = if (stats.accuracyPercent != null) "%" else "",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "今日の目標（${DAILY_GOAL_COUNT}回）",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (stats.todayAnswerCount >= DAILY_GOAL_COUNT) {
                        "目標達成！"
                    } else {
                        "あと ${DAILY_GOAL_COUNT - stats.todayAnswerCount} 回"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (stats.todayAnswerCount >= DAILY_GOAL_COUNT) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { goalProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = if (stats.todayAnswerCount >= DAILY_GOAL_COUNT) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (unit.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LearningModeCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    accentContainer: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accentContainer,
                modifier = Modifier.size(50.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentContainer
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = accentColor
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsDialog(
    settings: AppSettings,
    ttsMessage: String?,
    grammarSummary: String,
    vocabCount: Int,
    part5Count: Int,
    part6Summary: String,
    part7Summary: String,
    onSelectAccent: (TtsAccent) -> Unit,
    onSelectPart5Seconds: (Int) -> Unit,
    onTestVoice: () -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "学習設定", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "英語発音（TextToSpeech）",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TtsAccent.entries.forEach { accent ->
                        FilterChip(
                            selected = settings.ttsAccent == accent,
                            onClick = { onSelectAccent(accent) },
                            label = { Text(accent.shortLabel + " (" + accent.code + ")") }
                        )
                    }
                }
                OutlinedButton(
                    onClick = onTestVoice,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("音声をテスト再生")
                }
                if (!ttsMessage.isNullOrBlank()) {
                    Text(
                        text = ttsMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                HorizontalDivider()

                Text(
                    text = "Part 5 制限時間（1問あたり）",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.part5TimerSeconds == AppSettings.DEFAULT_PART5_SECONDS,
                        onClick = { onSelectPart5Seconds(AppSettings.DEFAULT_PART5_SECONDS) },
                        label = { Text("30秒（標準）") }
                    )
                    FilterChip(
                        selected = settings.part5TimerSeconds == AppSettings.FAST_PART5_SECONDS,
                        onClick = { onSelectPart5Seconds(AppSettings.FAST_PART5_SECONDS) },
                        label = { Text("20秒（本番ペース）") }
                    )
                }

                HorizontalDivider()

                Text(
                    text = "収録データ（完全オフラインJSON）\n" +
                        "・基礎文法: $grammarSummary\n" +
                        "・単語カード: ${vocabCount}語\n" +
                        "・Part 5: ${part5Count}問 / Part 6: $part6Summary / Part 7: $part7Summary",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!confirmReset) {
                    TextButton(
                        onClick = { confirmReset = true },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "学習履歴をすべてリセットする",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "本当に削除しますか？",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        Row {
                            TextButton(onClick = { confirmReset = false }) {
                                Text("キャンセル")
                            }
                            TextButton(onClick = onResetProgress) {
                                Text("削除", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("閉じる")
            }
        }
    )
}
