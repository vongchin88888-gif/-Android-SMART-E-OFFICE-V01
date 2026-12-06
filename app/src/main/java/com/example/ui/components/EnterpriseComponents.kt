package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun DemoDataBanner(
    lang: AppLanguage,
    role: RbacRole,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Science,
                contentDescription = "Demo Data Indicator",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (lang == AppLanguage.LO)
                        "ຂໍ້ມູນທົດລອງ (DEMO DATA) • PHASE 0 PROTOTYPE"
                    else
                        "DEMO DATA ONLY • PHASE 0 INTERACTIVE PROTOTYPE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (lang == AppLanguage.LO)
                        "ສິດທິປັດຈຸບັນ: ${role.title.lo} • ຂອບເຂດ Backend: ${role.defaultScope.code}"
                    else
                        "Active Role: ${role.title.en} • Backend Scope: ${role.defaultScope.code} (Sample records are not official LHSE data)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTag: String = "section_action_button"
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            FilledTonalButton(
                onClick = onActionClick,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(actionTag),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun KpiMetricCard(
    label: String,
    value: String,
    delta: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                StatusBadge(text = delta, toneColor = accentColor)
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    toneColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = toneColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, toneColor.copy(alpha = 0.35f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = toneColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CodeSpecBlock(
    title: String,
    code: String,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SovereignNavyDeep,
        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.4f))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SovereignNavy)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = SovereignGoldBright,
                    fontFamily = MonoFontFamily
                )
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    },
                    modifier = Modifier.testTag("copy_code_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Copy specification code",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (copied) "Copied" else "Copy",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                Text(
                    text = code,
                    fontFamily = MonoFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp,
                    color = Color(0xFFE2E8F0)
                )
            }
        }
    }
}

@Composable
fun BudgetUtilizationCanvas(
    lines: List<DemoBudgetLine>,
    modifier: Modifier = Modifier
) {
    val primaryBar = MaterialTheme.colorScheme.primary
    val goldBar = SovereignGold
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        lines.forEach { line ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${line.departmentCode} • ${line.category}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${(line.utilizationPct * 100).toInt()}% (${"%.0f".format(line.remainingMlak)}M rem)",
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                        fontFamily = MonoFontFamily
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val radius = CornerRadius(h / 2f, h / 2f)
                    drawRoundRect(color = trackColor, size = Size(w, h), cornerRadius = radius)
                    val actualFrac = (line.actualMlak / line.allocatedMlak).toFloat().coerceIn(0f, 1f)
                    val resFrac = ((line.actualMlak + line.reservedMlak) / line.allocatedMlak).toFloat().coerceIn(0f, 1f)
                    drawRoundRect(color = goldBar, size = Size(w * resFrac, h), cornerRadius = radius)
                    drawRoundRect(color = primaryBar, size = Size(w * actualFrac, h), cornerRadius = radius)
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = primaryBar, label = "Actual Expenditure")
            LegendDot(color = goldBar, label = "Reserved (Locked)")
            LegendDot(color = trackColor, label = "Remaining")
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
                .border(0.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * SweetAlert2-modeled enterprise dialog supporting all 8 required states:
 * Success, Error, Warning, Confirmation, Approval, Rejection, Return for Correction, Delete Confirmation.
 */
@Composable
fun SweetAlertDialog(
    state: SweetAlertState,
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    var comment by remember(state) { mutableStateOf("") }
    var validationError by remember(state) { mutableStateOf(false) }

    val (icon, accentColor, badgeText) = when (state.type) {
        SweetAlertType.SUCCESS -> Triple(Icons.Filled.CheckCircle, EmeraldOperational, "SUCCESS")
        SweetAlertType.ERROR -> Triple(Icons.Filled.Error, CrimsonAlert, "ERROR")
        SweetAlertType.WARNING -> Triple(Icons.Filled.Warning, AmberWarning, "WARNING")
        SweetAlertType.CONFIRMATION -> Triple(Icons.Filled.Help, SovereignNavy, "CONFIRMATION")
        SweetAlertType.APPROVAL -> Triple(Icons.Filled.Verified, EmeraldOperational, "APPROVAL")
        SweetAlertType.REJECTION -> Triple(Icons.Filled.Cancel, CrimsonAlert, "REJECTION")
        SweetAlertType.RETURN_CORRECTION -> Triple(Icons.Filled.Replay, AmberWarning, "RETURN FOR CORRECTION")
        SweetAlertType.DELETE_CONFIRM -> Triple(Icons.Filled.DeleteForever, CrimsonAlert, "SOFT DELETE GUARD")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = badgeText,
                        tint = accentColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
                StatusBadge(text = "SweetAlert2 • $badgeText", toneColor = accentColor)
            }
        },
        title = {
            Text(
                text = state.title.get(lang),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = state.message.get(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (state.requireComment) {
                    OutlinedTextField(
                        value = comment,
                        onValueChange = {
                            comment = it
                            validationError = false
                        },
                        label = { Text(state.commentPlaceholder.get(lang)) },
                        isError = validationError,
                        supportingText = {
                            if (validationError) {
                                Text(
                                    if (lang == AppLanguage.LO) "ກະລຸນາປ້ອນເຫດຜົນກ່ອນຢືນຢັນ"
                                    else "Official audit remark is required before proceeding."
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sweetalert_comment_input"),
                        minLines = 2
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (state.requireComment && comment.isBlank()) {
                        validationError = true
                        return@Button
                    }
                    onDismiss()
                    state.onConfirm(comment.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.White),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("sweetalert_confirm_button")
            ) {
                Text(state.confirmLabel.get(lang))
            }
        },
        dismissButton = state.cancelLabel?.let { cancelText ->
            {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sweetalert_cancel_button")
                ) {
                    Text(cancelText.get(lang))
                }
            }
        }
    )
}
