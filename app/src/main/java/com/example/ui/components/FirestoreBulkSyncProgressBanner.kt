package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.ui.theme.*
import com.example.viewmodel.BulkSyncBannerState
import com.example.viewmodel.BulkSyncPhase

/**
 * Animated top-of-app Cloud Firestore bulk synchronization progress banner.
 * Appears automatically with smooth vertical expansion, rotating sync icon, shimmering gold sweep,
 * and determinate/indeterminate progress bar whenever bulk Firestore operations are running.
 */
@Composable
fun FirestoreBulkSyncProgressBanner(
    banner: BulkSyncBannerState,
    language: AppLanguage,
    onOpenSyncCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = banner.phase == BulkSyncPhase.ACTIVE
    val isCompleted = banner.phase == BulkSyncPhase.COMPLETED
    val isWarning = banner.phase == BulkSyncPhase.WARNING

    val infiniteTransition = rememberInfiniteTransition(label = "bulk_sync_banner_anim")
    val spinDegrees by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sync_icon_spin"
    )
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 1100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = if (isCompleted) 1f else banner.progressFraction,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "bulk_sync_progress_fraction"
    )

    val accentColor = when {
        isCompleted -> EmeraldOperational
        isWarning -> AmberWarning
        else -> SovereignGoldBright
    }

    AnimatedVisibility(
        visible = banner.isVisible,
        enter = expandVertically(animationSpec = tween(240, easing = FastOutSlowInEasing)) + fadeIn(tween(200)),
        exit = shrinkVertically(animationSpec = tween(220, easing = FastOutSlowInEasing)) + fadeOut(tween(180)),
        modifier = modifier
    ) {
        val backgroundBrush = if (isActive) {
            Brush.linearGradient(
                colors = listOf(
                    SovereignNavyDeep,
                    SovereignNavyLight,
                    SovereignNavyDeep
                ),
                start = Offset(shimmerOffset - 260f, 0f),
                end = Offset(shimmerOffset + 260f, 0f)
            )
        } else {
            Brush.horizontalGradient(
                colors = listOf(
                    SovereignNavyDeep,
                    if (isCompleted) Color(0xFF0E3A2F) else Color(0xFF3E2B0D)
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundBrush)
                .clickable(onClick = onOpenSyncCenter)
                .testTag("bulk_sync_progress_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.18f),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                isCompleted -> Icons.Filled.CheckCircle
                                isWarning -> Icons.Filled.WarningAmber
                                else -> Icons.Filled.Sync
                            },
                            contentDescription = "Firestore Bulk Sync Status",
                            tint = accentColor,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer {
                                    rotationZ = if (isActive) spinDegrees else 0f
                                }
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.LO) banner.titleLo else banner.titleEn,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (banner.currentTarget.isNotBlank()) {
                        Text(
                            text = banner.currentTarget,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                            fontFamily = MonoFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (banner.isDeterminate) {
                    val pct = (animatedProgress * 100f).toInt().coerceIn(0, 100)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accentColor.copy(alpha = 0.2f),
                        modifier = Modifier.testTag("bulk_sync_progress_counter")
                    ) {
                        Text(
                            text = "${banner.completedSteps}/${banner.totalSteps} • $pct%",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accentColor.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (isCompleted) "DONE" else "SYNCING",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Bottom edge progress bar (determinate or indeterminate)
            if (isActive && !banner.isDeterminate) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(0.dp)),
                    color = accentColor,
                    trackColor = Color.White.copy(alpha = 0.14f)
                )
            } else {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(0.dp)),
                    color = accentColor,
                    trackColor = Color.White.copy(alpha = 0.14f)
                )
            }
        }
    }
}
