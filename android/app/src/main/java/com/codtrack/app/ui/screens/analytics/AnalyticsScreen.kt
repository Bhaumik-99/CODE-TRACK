package com.codtrack.app.ui.screens.analytics

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codtrack.app.data.remote.dto.DailyActivityDto
import com.codtrack.app.data.remote.dto.DifficultyStatDto
import com.codtrack.app.data.remote.dto.TopicStatDto
import com.codtrack.app.ui.components.ProgressRing
import com.codtrack.app.ui.components.StatCard
import com.codtrack.app.ui.components.StreakCounter
import com.codtrack.app.ui.components.getTopicIcon
import com.codtrack.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadAnalytics()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Progress & Analytics",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.loadAnalytics() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Analytics",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (uiState.isLoading && uiState.overview == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
            ) {
                // 1. Streak
                item {
                    StreakCounter(streakDays = uiState.overview?.streak ?: 0)
                }

                // 2. Metrics Grid
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            label = "Total Solved",
                            value = "${uiState.overview?.solved ?: 0}",
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.CheckCircle,
                            accentColor = DifficultyEasy
                        )
                        StatCard(
                            label = "Attempted",
                            value = "${uiState.overview?.attempted ?: 0}",
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Code,
                            accentColor = SecondaryTeal
                        )
                        StatCard(
                            label = "Curated Total",
                            value = "${uiState.overview?.total_problems ?: 75}",
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.LibraryBooks,
                            accentColor = PrimaryIndigo
                        )
                    }
                }

                // 3. Difficulty Breakdown Card
                item {
                    val diffs = uiState.difficultyStats
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Difficulty Distribution",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            DifficultyProgressBar(
                                label = "Easy",
                                stat = diffs?.easy ?: DifficultyStatDto(0, 23),
                                color = DifficultyEasy
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            DifficultyProgressBar(
                                label = "Medium",
                                stat = diffs?.medium ?: DifficultyStatDto(0, 32),
                                color = DifficultyMedium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            DifficultyProgressBar(
                                label = "Hard",
                                stat = diffs?.hard ?: DifficultyStatDto(0, 20),
                                color = DifficultyHard
                            )
                        }
                    }
                }

                // 4. Weekly Activity Heatmap
                item {
                    val activities = uiState.weeklyActivity?.activities ?: emptyList()
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Weekly Activity (Last 7 Days)",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Problems solved & revisions completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                if (activities.isEmpty()) {
                                    Text(
                                        text = "No recent activity recorded",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    val maxCount = (activities.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
                                    activities.forEach { act ->
                                        WeeklyBarColumn(
                                            activity = act,
                                            maxCount = maxCount
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Problems Solved By Topic Breakdown
                item {
                    Text(
                        text = "Topic Mastery",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                items(uiState.topicStats.size) { index ->
                    val topic = uiState.topicStats[index]
                    TopicProgressItem(topic = topic)
                }
            }
        }
    }
}

@Composable
fun DifficultyProgressBar(
    label: String,
    stat: DifficultyStatDto,
    color: Color
) {
    val ratio = if (stat.total > 0) stat.solved.toFloat() / stat.total.toFloat() else 0f
    val animatedRatio by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "diffProgress"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
            Text(
                text = "${stat.solved} / ${stat.total}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { animatedRatio },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun WeeklyBarColumn(
    activity: DailyActivityDto,
    maxCount: Int
) {
    val heightRatio = (activity.count.toFloat() / maxCount.toFloat()).coerceIn(0.12f, 1f)
    val dayLabel = try {
        activity.date.takeLast(2)
    } catch (e: Exception) {
        "·"
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        if (activity.count > 0) {
            Text(
                text = "${activity.count}",
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryIndigo,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        Box(
            modifier = Modifier
                .width(28.dp)
                .height((80 * heightRatio).dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (activity.count > 0) PrimaryIndigo
                    else MaterialTheme.colorScheme.surface
                )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = dayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TopicProgressItem(topic: TopicStatDto) {
    val ratio = if (topic.total > 0) topic.solved.toFloat() / topic.total.toFloat() else 0f
    val animatedRatio by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "topicProgress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getTopicIcon(topic.topic),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = topic.topic,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${topic.solved}/${topic.total}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { animatedRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = PrimaryIndigo,
                    trackColor = MaterialTheme.colorScheme.surface
                )
            }
        }
    }
}
