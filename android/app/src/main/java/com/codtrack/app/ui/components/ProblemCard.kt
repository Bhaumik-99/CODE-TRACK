package com.codtrack.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codtrack.app.data.remote.dto.ProblemListItemDto
import com.codtrack.app.ui.theme.DifficultyEasy
import com.codtrack.app.ui.theme.TertiaryAmber

@Composable
fun ProblemCard(
    problem: ProblemListItemDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBookmarkToggle: (() -> Unit)? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 48dp Icon Container
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (problem.solved) DifficultyEasy.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (problem.solved) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Solved",
                        tint = DifficultyEasy,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = getTopicIcon(problem.topic),
                        contentDescription = problem.topic,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details Column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = problem.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = problem.topic,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    DifficultyBadge(difficulty = problem.difficulty)
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Bookmark icon if action provided or if bookmarked
            if (problem.bookmarked) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = "Bookmarked",
                    tint = TertiaryAmber,
                    modifier = Modifier
                        .size(22.dp)
                        .padding(end = 4.dp)
                )
            }

            // Chevron
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "View Details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun getTopicIcon(topic: String): ImageVector {
    return when (topic.lowercase()) {
        "arrays" -> Icons.Default.ViewArray
        "strings" -> Icons.Default.TextFields
        "binary search" -> Icons.Default.Search
        "linked list" -> Icons.Default.LinearScale
        "stack & queue" -> Icons.Default.Layers
        "trees" -> Icons.Default.AccountTree
        "graphs" -> Icons.Default.Hub
        "dynamic programming" -> Icons.Default.Memory
        else -> Icons.Default.Code
    }
}
