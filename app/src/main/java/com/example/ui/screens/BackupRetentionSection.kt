package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CloudBackupSnapshot
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * LazyListScope extension rendering the full Automated Daily Cloud Backup Scheduling,
 * Enterprise Data Retention Policies, Legal Hold Governance, and Cloud Backup Snapshot Vault.
 */
fun LazyListScope.backupAndRetentionItems(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel,
    formatter: SimpleDateFormat
) {
    val lang = state.language
    val policy = state.backupRetentionPolicy
    val workInfo = state.workManagerScheduleInfo

    // Action Feedback Banner
    if (state.backupActionFeedback != null) {
        item(key = "backup_feedback_banner") {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldOperational.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("backup_feedback_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldOperational,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = state.backupActionFeedback,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { vm.clearBackupActionFeedback() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss notification",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    // 1. Automated Daily Cloud Backup Schedule Card (Android WorkManager)
    item(key = "daily_backup_schedule_card") {
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, SovereignNavy.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_backup_schedule_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = SovereignNavy
                        )
                        Column {
                            Text(
                                text = BiText(
                                    "Automated Daily Cloud Backup",
                                    "ຕາຕະລາງສຳຮອງຂໍ້ມູນ Cloud ອັດຕະໂນມັດລາຍວັນ"
                                ).get(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = BiText(
                                    "WorkManager 24h • Next: ${workInfo.nextRunLabel}",
                                    "WorkManager 24 ຊມ • ຄັ້ງຕໍ່ໄປ: ${workInfo.nextRunLabel}"
                                ).get(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = MonoFontFamily
                            )
                        }
                    }
                    StatusBadge(
                        text = if (policy.dailyBackupEnabled && workInfo.isScheduled) workInfo.stateLabel else "PAUSED",
                        toneColor = if (policy.dailyBackupEnabled && workInfo.isScheduled) EmeraldOperational else AmberWarning
                    )
                }

                // Enable / Disable Daily Schedule Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BiText(
                                "Daily Scheduled Backup (${policy.formattedScheduleTime})",
                                "ເປີດສຳຮອງຂໍ້ມູນອັດຕະໂນມັດ (${policy.formattedScheduleTime})"
                            ).get(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        val lastRun = policy.lastBackupRunAt?.toDate()?.let { formatter.format(it) }
                            ?: BiText("Not run yet", "ຍັງບໍ່ເຄີຍສຳຮອງ").get(lang)
                        Text(
                            text = BiText("Last snapshot: $lastRun", "ສຳຮອງຫຼ້າສຸດ: $lastRun").get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = MonoFontFamily
                        )
                    }
                    Switch(
                        checked = policy.dailyBackupEnabled,
                        onCheckedChange = { enabled ->
                            vm.saveBackupRetentionPolicy(policy.copy(dailyBackupEnabled = enabled))
                        },
                        modifier = Modifier.testTag("toggle_daily_backup_enabled")
                    )
                }

                // Daily Schedule Time Chips (00:00, 02:00, 04:00, 22:00)
                Text(
                    text = BiText("Daily Backup Window (Local Time)", "ເວລາສຳຮອງຂໍ້ມູນປະຈຳວັນ").get(lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val scheduleHours = listOf(0, 2, 4, 22)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    scheduleHours.forEach { hour ->
                        val label = String.format(Locale.US, "%02d:00", hour)
                        val selected = policy.scheduleHour == hour && policy.scheduleMinute == 0
                        FilterChip(
                            selected = selected,
                            onClick = {
                                vm.saveBackupRetentionPolicy(
                                    policy.copy(scheduleHour = hour, scheduleMinute = 0)
                                )
                            },
                            label = {
                                Text(label, fontFamily = MonoFontFamily, fontWeight = FontWeight.SemiBold)
                            },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Filled.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("schedule_hour_${hour}_chip")
                        )
                    }
                }

                // Network & Scope Constraint Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = policy.wifiOnly,
                        onClick = { vm.saveBackupRetentionPolicy(policy.copy(wifiOnly = !policy.wifiOnly)) },
                        label = {
                            Text(BiText("Wi-Fi Only", "ສະເພາະ Wi-Fi").get(lang))
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("toggle_backup_wifi_only")
                    )
                    FilterChip(
                        selected = policy.includeBlueprints,
                        onClick = {
                            vm.saveBackupRetentionPolicy(policy.copy(includeBlueprints = !policy.includeBlueprints))
                        },
                        label = {
                            Text(BiText("Include Phase 0 A–R", "ລວມແຜນແມ່ບົດ A–R").get(lang))
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Architecture, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("toggle_backup_include_blueprints")
                    )
                }

                // Primary Manual Backup Trigger CTA
                Button(
                    onClick = { vm.triggerManualCloudBackupNow() },
                    enabled = !state.isRunningBackup && state.cloudSyncConnected,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignNavy,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("run_manual_backup_now_btn")
                ) {
                    if (state.isRunningBackup) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = SovereignGoldBright
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = BiText("Creating SHA-256 Cloud Snapshot...", "ກຳລັງສ້າງສຳເນົາສຳຮອງ SHA-256...").get(lang),
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = BiText("Run Cloud Backup Snapshot Now", "ສຳຮອງຂໍ້ມູນຂຶ້ນ Cloud ດຽວນີ້").get(lang),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // 2. Enterprise Data Retention & Legal Hold Policy Card
    item(key = "enterprise_retention_policy_card") {
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(
                1.dp,
                if (policy.legalHoldEnabled) CrimsonAlert.copy(alpha = 0.65f) else SovereignGold.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("enterprise_retention_policy_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Policy,
                            contentDescription = null,
                            tint = SovereignGold
                        )
                        Text(
                            text = BiText(
                                "Enterprise Data Retention Policy",
                                "ນະໂຍບາຍເກັບຮັກສາຂໍ້ມູນລະດັບອົງກອນ"
                            ).get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusBadge(
                        text = policy.complianceTier,
                        toneColor = when (policy.complianceTier) {
                            "SOVEREIGN_7YR" -> SovereignGold
                            "ENTERPRISE_365D" -> SapphireInfo
                            else -> EmeraldOperational
                        }
                    )
                }

                // Compliance Tier One-Tap Presets
                Text(
                    text = BiText("Compliance Governance Tier", "ລະດັບມາດຕະຖານການເກັບຮັກສາ").get(lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val presets = listOf(
                    "STANDARD_30D" to BiText("Standard 30d", "ມາດຕະຖານ 30ວັນ").get(lang),
                    "ENTERPRISE_365D" to BiText("Enterprise 1yr", "ອົງກອນ 1ປີ").get(lang),
                    "SOVEREIGN_7YR" to BiText("Sovereign 7yr", "ລັດວິສາຫະກິດ 7ປີ").get(lang)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { (tierCode, label) ->
                        val selected = policy.complianceTier == tierCode
                        FilterChip(
                            selected = selected,
                            onClick = { vm.applyRetentionCompliancePreset(tierCode) },
                            label = { Text(label, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SovereignNavy,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("retention_preset_${tierCode.lowercase()}")
                        )
                    }
                }

                // Backup Snapshot Retention TTL Selector
                Text(
                    text = BiText(
                        "Backup Snapshots TTL: ${policy.backupRetentionDays} days (Max ${policy.maxSnapshotsRetained})",
                        "ອາຍຸສຳເນົາສຳຮອງ: ${policy.backupRetentionDays} ວັນ (ສູງສຸດ ${policy.maxSnapshotsRetained})"
                    ).get(lang),
                    style = MaterialTheme.typography.labelMedium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(7, 14, 30, 90, 365).forEach { days ->
                        val selected = policy.backupRetentionDays == days
                        FilterChip(
                            selected = selected,
                            onClick = {
                                vm.saveBackupRetentionPolicy(policy.copy(backupRetentionDays = days))
                            },
                            label = { Text("${days}d", fontFamily = MonoFontFamily) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("backup_ttl_${days}d_chip")
                        )
                    }
                }

                // Audit Log WORM Archive & Operational Record Windows
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RetentionMatrixRow(
                            label = BiText("Audit Logs (Immutable WORM)", "ບັນທຶກກວດສອບ (ຫ້າມລຶບ WORM)").get(lang),
                            value = "${policy.auditLogRetentionDays}d • LOCKED",
                            accent = EmeraldOperational
                        )
                        RetentionMatrixRow(
                            label = BiText("Finalized Approvals", "ປະຫວັດການອະນຸມັດ").get(lang),
                            value = "${policy.approvalRetentionDays}d",
                            accent = SapphireInfo
                        )
                        RetentionMatrixRow(
                            label = BiText("Completed Tasks", "ໜ້າວຽກທີ່ສຳເລັດ").get(lang),
                            value = "${policy.taskRetentionDays}d",
                            accent = SapphireInfo
                        )
                    }
                }

                // Auto-Purge Expired Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BiText("Auto-Purge Expired on Daily Run", "ລຶບຂໍ້ມູນໝົດອາຍຸອັດຕະໂນມັດລາຍວັນ").get(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = BiText(
                                "Prunes expired backups, completed tasks & old approvals",
                                "ກວາດລ້າງສຳເນົາໝົດອາຍຸ, ໜ້າວຽກສຳເລັດ ແລະ ອະນຸມັດເກົ່າ"
                            ).get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = policy.autoPurgeExpired,
                        onCheckedChange = { checked ->
                            vm.saveBackupRetentionPolicy(policy.copy(autoPurgeExpired = checked))
                        },
                        modifier = Modifier.testTag("toggle_auto_purge_expired")
                    )
                }

                // Enterprise Legal Hold Lock Toggle
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (policy.legalHoldEnabled) CrimsonAlert.copy(alpha = 0.12f)
                    else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (policy.legalHoldEnabled) CrimsonAlert.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (policy.legalHoldEnabled) Icons.Filled.Gavel else Icons.Filled.Shield,
                                contentDescription = null,
                                tint = if (policy.legalHoldEnabled) CrimsonAlert else SovereignNavy
                            )
                            Column {
                                Text(
                                    text = BiText("Enterprise Legal Hold Freeze", "ລະງັບການລຶບຂໍ້ມູນທາງກົດໝາຍ (Legal Hold)").get(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (policy.legalHoldEnabled) CrimsonAlert else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = BiText(
                                        "Halts all automated purges & locks new snapshots in Firestore rules",
                                        "ຢຸດການລຶບອັດຕະໂນມັດທັງໝົດ & ລັອກສຳເນົາໃໝ່ໃນກົດ Firestore"
                                    ).get(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = policy.legalHoldEnabled,
                            onCheckedChange = { held ->
                                vm.saveBackupRetentionPolicy(policy.copy(legalHoldEnabled = held))
                            },
                            modifier = Modifier.testTag("toggle_global_legal_hold")
                        )
                    }
                }

                // Last Retention Purge Summary
                Text(
                    text = policy.lastPurgeSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = MonoFontFamily
                )

                // Run Retention Audit & Purge Now CTA
                OutlinedButton(
                    onClick = { vm.runRetentionPolicyEnforcementNow() },
                    enabled = !state.isRunningRetentionPurge && state.cloudSyncConnected,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("run_retention_purge_btn")
                ) {
                    if (state.isRunningRetentionPurge) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(BiText("Enforcing Retention Policy...", "ກຳລັງບັງຄັບໃຊ້ນະໂຍບາຍເກັບຮັກສາ...").get(lang))
                    } else {
                        Icon(Icons.Filled.AutoDelete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = BiText("Enforce Retention & Purge Expired Now", "ກວດສອບ & ລຶບຂໍ້ມູນໝົດອາຍຸດຽວນີ້").get(lang),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    // 3. Cloud Backup Snapshots Vault Header
    item(key = "backup_vault_header") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = BiText(
                    "Cloud Backup Snapshot Vault (${state.cloudBackups.size})",
                    "ຄັງສຳເນົາສຳຮອງ Cloud (${state.cloudBackups.size})"
                ).get(lang),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "SHA-256",
                style = MaterialTheme.typography.labelSmall,
                color = SovereignGold,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            )
        }
    }

    if (state.cloudBackups.isEmpty()) {
        item(key = "backup_vault_empty") {
            Card(
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudQueue,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = BiText(
                            "No cloud backup snapshots yet",
                            "ຍັງບໍ່ມີສຳເນົາສຳຮອງຂໍ້ມູນເທື່ອ"
                        ).get(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = BiText(
                            "Tap 'Run Cloud Backup Snapshot Now' above to capture all 19 modules with SHA-256 verification.",
                            "ກົດ 'ສຳຮອງຂໍ້ມູນຂຶ້ນ Cloud ດຽວນີ້' ເພື່ອບັນທຶກທັງ 19 ໂມດູນພ້ອມລະຫັດກວດສອບ SHA-256"
                        ).get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    } else {
        items(state.cloudBackups, key = { it.id }) { snapshot ->
            BackupSnapshotVaultCard(
                snapshot = snapshot,
                lang = lang,
                formatter = formatter,
                isVerifying = state.verifyingBackupId == snapshot.id,
                onVerify = { vm.verifyBackupSnapshotIntegrity(snapshot.id) },
                onToggleHold = { vm.toggleBackupSnapshotLegalHold(snapshot.id, !snapshot.legalHold) },
                onDelete = { vm.deleteBackupSnapshot(snapshot.id) }
            )
        }
    }
}

@Composable
private fun RetentionMatrixRow(
    label: String,
    value: String,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun BackupSnapshotVaultCard(
    snapshot: CloudBackupSnapshot,
    lang: AppLanguage,
    formatter: SimpleDateFormat,
    isVerifying: Boolean,
    onVerify: () -> Unit,
    onToggleHold: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }
    val createdLabel = snapshot.createdAt?.toDate()?.let { formatter.format(it) } ?: "Syncing..."
    val expiresLabel = if (snapshot.expiresAtEpochMs > 0L) dateFmt.format(Date(snapshot.expiresAtEpochMs)) else "--"
    val sizeKb = ((snapshot.payloadSizeBytes + 1023) / 1024).coerceAtLeast(1)

    Card(
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            1.dp,
            if (snapshot.legalHold) CrimsonAlert.copy(alpha = 0.55f)
            else if (snapshot.status == "VERIFIED") EmeraldOperational.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("backup_snapshot_card_${snapshot.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (snapshot.legalHold) Icons.Filled.Lock else Icons.Filled.CloudDone,
                        contentDescription = null,
                        tint = if (snapshot.legalHold) CrimsonAlert else EmeraldOperational,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = snapshot.id,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusBadge(
                        text = if (snapshot.triggerType == "SCHEDULED_DAILY") "DAILY" else "MANUAL",
                        toneColor = if (snapshot.triggerType == "SCHEDULED_DAILY") SapphireInfo else SovereignNavy
                    )
                    StatusBadge(
                        text = snapshot.status,
                        toneColor = when (snapshot.status) {
                            "VERIFIED" -> EmeraldOperational
                            "FAILED" -> CrimsonAlert
                            else -> SovereignGold
                        }
                    )
                }
            }

            Text(
                text = "${snapshot.moduleCount}/19 mod • ${snapshot.blueprintCount}/18 A–R • ${snapshot.totalRecords} rec • ${sizeKb}KB",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = MonoFontFamily
            )
            Text(
                text = "SHA-256 #${snapshot.checksumSha256.take(14)} • $createdLabel • Exp: $expiresLabel",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = MonoFontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (snapshot.legalHold) {
                        BiText("LEGAL HOLD LOCKED", "ລັອກ Legal Hold ຫ້າມລຶບ").get(lang)
                    } else {
                        snapshot.notes
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (snapshot.legalHold) CrimsonAlert else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (snapshot.legalHold) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onVerify,
                        enabled = !isVerifying,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("verify_backup_btn_${snapshot.id}")
                    ) {
                        if (isVerifying) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = "Verify SHA-256 Integrity",
                                tint = EmeraldOperational
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleHold,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("legal_hold_backup_btn_${snapshot.id}")
                    ) {
                        Icon(
                            imageVector = if (snapshot.legalHold) Icons.Filled.Lock else Icons.Filled.LockOpen,
                            contentDescription = if (snapshot.legalHold) "Release Legal Hold" else "Enable Legal Hold",
                            tint = if (snapshot.legalHold) CrimsonAlert else SovereignNavy
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        enabled = !snapshot.legalHold,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_backup_btn_${snapshot.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete Snapshot",
                            tint = if (snapshot.legalHold) MaterialTheme.colorScheme.outlineVariant else CrimsonAlert
                        )
                    }
                }
            }
        }
    }
}
