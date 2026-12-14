package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CloudflareEdgeConnectionStatus
import com.example.data.EnterpriseModuleKey
import com.example.model.BiText
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private val EDGE_TTL_OPTIONS = listOf(60, 120, 300, 600)
private const val WRANGLER_DEPLOY_CMD = "cd cloudflare-worker && npm install && npx wrangler deploy"

/**
 * Interactive Cloudflare Workers Edge Caching & Firebase Auth Proxy Control Center.
 * Operates alongside Cloud Firestore without storing static API keys in the APK;
 * authenticates every request using real short-lived Firebase Auth RS256 ID tokens.
 */
@Composable
fun CloudflareEdgeGatewaySection(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    val edge = state.cloudflareEdge
    val clipboard = LocalClipboardManager.current
    var copiedCommand by remember { mutableStateOf(false) }
    var selectedModule by remember { mutableStateOf(EnterpriseModuleKey.entries.first()) }

    val (statusLabel, statusTone) = when (edge.connectionStatus) {
        CloudflareEdgeConnectionStatus.AUTH_VERIFIED ->
            BiText("AUTH VERIFIED", "ຢືນຢັນສິດແລ້ວ").get(lang) to EmeraldOperational
        CloudflareEdgeConnectionStatus.CONNECTED ->
            BiText("EDGE CONNECTED", "ເຊື່ອມຕໍ່ EDGE ແລ້ວ").get(lang) to SapphireInfo
        CloudflareEdgeConnectionStatus.CHECKING ->
            BiText("PROBING...", "ກຳລັງກວດສອບ...").get(lang) to AmberWarning
        CloudflareEdgeConnectionStatus.ERROR ->
            BiText("EDGE ERROR", "ຂັດຂ້ອງ EDGE").get(lang) to CrimsonAlert
        CloudflareEdgeConnectionStatus.UNCONFIGURED ->
            BiText("SETUP REQUIRED", "ຕ້ອງຕັ້ງຄ່າ").get(lang) to AmberWarning
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cloudflare_edge_gateway_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Edge Gateway Hero Telemetry Card
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = SovereignNavyDeep),
            border = BorderStroke(1.dp, statusTone.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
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
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = SovereignGoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = BiText(
                                    "Cloudflare Workers Edge Layer",
                                    "ຊັ້ນ Edge Cloudflare Workers"
                                ).get(lang),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = BiText(
                                    "RS256 Auth Proxy + Per-User Read-Through Cache",
                                    "ຕົວກາງຢືນຢັນ RS256 + ແຄຊ໌ແຍກຕາມຜູ້ໃຊ້"
                                ).get(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.74f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusBadge(
                        text = statusLabel,
                        toneColor = statusTone
                    )
                }

                // Telemetry Metrics Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EdgeMetricChip(
                        modifier = Modifier.weight(1f),
                        value = if (edge.edgeColo != "--") "${edge.edgeColo} (${edge.edgeCountry})" else "--",
                        label = BiText("Edge PoP", "ຈຸດ PoP").get(lang),
                        accent = SovereignGoldBright
                    )
                    EdgeMetricChip(
                        modifier = Modifier.weight(1f),
                        value = edge.lastLatencyMs?.let { "${it} ms" } ?: "--",
                        label = BiText("Latency", "ຄວາມໄວ").get(lang),
                        accent = SapphireInfo
                    )
                    EdgeMetricChip(
                        modifier = Modifier.weight(1f),
                        value = "${edge.cacheHitCount} / ${edge.cacheMissCount}",
                        label = BiText("HIT / MISS", "HIT / MISS").get(lang),
                        accent = EmeraldOperational
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CF-Ray: ${edge.lastCfRay}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        fontFamily = MonoFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (edge.kvBound) "KV: BOUND" else "CACHE API ONLY",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (edge.kvBound) EmeraldOperational else SovereignGoldBright,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Probe Health Action
                Button(
                    onClick = { vm.probeCloudflareEdgeHealth() },
                    enabled = !edge.isBusy && edge.isEndpointConfigured,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("cf_probe_health_btn")
                ) {
                    if (edge.isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = SovereignNavyDeep
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = BiText("Contacting Cloudflare Edge...", "ກຳລັງຕິດຕໍ່ Cloudflare Edge...").get(lang),
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(Icons.Filled.NetworkCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = BiText("Probe Cloudflare Worker Health", "ກວດສອບສະຖານະ Cloudflare Worker").get(lang),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Feedback / Error Banner
        val feedbackMsg = edge.lastErrorMessage ?: edge.lastActionMessage
        if (!feedbackMsg.isNullOrBlank()) {
            val isError = edge.lastErrorMessage != null
            val bannerColor = if (isError) CrimsonAlert else EmeraldOperational
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = bannerColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cf_feedback_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircleOutline,
                            contentDescription = null,
                            tint = bannerColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = feedbackMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { vm.clearCloudflareEdgeFeedback() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("cf_dismiss_feedback_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss Cloudflare status message",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 3. Endpoint Status & Wrangler Deployment Card (No runtime secret TextFields)
        Card(
            shape = MaterialTheme.shapes.small,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(
                1.dp,
                if (edge.isEndpointConfigured) EmeraldOperational.copy(alpha = 0.4f)
                else AmberWarning.copy(alpha = 0.65f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = BiText("Worker Endpoint & Deployment", "ປາຍທາງ Worker & ການຕິດຕັ້ງ").get(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    StatusBadge(
                        text = if (edge.isEndpointConfigured) "HTTPS READY" else "CONFIGURE",
                        toneColor = if (edge.isEndpointConfigured) EmeraldOperational else AmberWarning
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = edge.endpointUrl.ifBlank { "CLOUDFLARE_WORKER_BASE_URL not configured" },
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!edge.isEndpointConfigured) {
                    Text(
                        text = BiText(
                            "1. Deploy the included Cloudflare Worker project with Wrangler.\n" +
                                "2. Copy your HTTPS *.workers.dev URL.\n" +
                                "3. Save it as CLOUDFLARE_WORKER_BASE_URL in the AI Studio Secrets panel.",
                            "1. ຕິດຕັ້ງໂປຣເຈັກ Cloudflare Worker ດ້ວຍ Wrangler.\n" +
                                "2. ຄັດລອກ URL HTTPS *.workers.dev ຂອງທ່ານ.\n" +
                                "3. ບັນທຶກເປັນ CLOUDFLARE_WORKER_BASE_URL ໃນແຜງ Secrets ຂອງ AI Studio."
                        ).get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(WRANGLER_DEPLOY_CMD))
                        copiedCommand = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("cf_copy_wrangler_cmd_btn")
                ) {
                    Icon(
                        imageVector = if (copiedCommand) Icons.Filled.Check else Icons.Filled.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (copiedCommand) {
                            BiText("Wrangler Deploy Command Copied", "ຄັດລອກຄຳສັ່ງ Wrangler ແລ້ວ").get(lang)
                        } else {
                            BiText("Copy Wrangler Deploy Command", "ຄັດລອກຄຳສັ່ງຕິດຕັ້ງ Wrangler").get(lang)
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 4. Firebase Auth Proxy Verification Card
        Card(
            shape = MaterialTheme.shapes.small,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BiText("Firebase Auth Proxy (RS256 JWKS)", "ຕົວກາງຢືນຢັນ Firebase (RS256)").get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = BiText(
                                "Verifies Firebase ID tokens at the Cloudflare edge before proxying Firestore",
                                "ກວດສອບໂທເຄັນ Firebase ທີ່ Cloudflare Edge ກ່ອນສົ່ງຕໍ່ Firestore"
                            ).get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = edge.authProxyEnabled,
                        onCheckedChange = { vm.toggleCloudflareAuthProxy(it) },
                        modifier = Modifier.testTag("cf_auth_proxy_switch")
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "UID: ${edge.lastVerifiedUid ?: "--"}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Identity: ${edge.lastVerifiedEmail ?: BiText("Not verified via edge yet", "ຍັງບໍ່ໄດ້ຢືນຢັນຜ່ານ Edge").get(lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Verified At: ${edge.lastVerifiedAtLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { vm.verifyFirebaseSessionViaCloudflareProxy(forceRefreshToken = false) },
                        enabled = !edge.isBusy && edge.isEndpointConfigured && edge.authProxyEnabled,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cf_verify_session_btn")
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = BiText("Verify Token", "ຢືນຢັນໂທເຄັນ").get(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { vm.verifyFirebaseSessionViaCloudflareProxy(forceRefreshToken = true) },
                        enabled = !edge.isBusy && edge.isEndpointConfigured && edge.authProxyEnabled,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cf_refresh_verify_session_btn")
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = BiText("Refresh JWT", "ໂຫຼດ JWT ໃໝ່").get(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 5. Edge Cache Policy & 19-Module Inspector Card
        Card(
            shape = MaterialTheme.shapes.small,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BiText("19-Module Edge Cache & Purge", "ແຄຊ໌ Edge 19 ໂມດູນ & ລ້າງແຄຊ໌").get(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = BiText(
                                "Per-UID isolated read-through cache with automatic warm on sync",
                                "ແຄຊ໌ແຍກຕາມ UID ພ້ອມອັບເດດອັດຕະໂນມັດເມື່ອຊິງຄ໌"
                            ).get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = edge.edgeCacheEnabled,
                        onCheckedChange = { vm.toggleCloudflareEdgeCache(it) },
                        modifier = Modifier.testTag("cf_edge_cache_switch")
                    )
                }

                // TTL Selector Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TTL:",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    EDGE_TTL_OPTIONS.forEach { ttl ->
                        FilterChip(
                            selected = edge.edgeTtlSeconds == ttl,
                            onClick = { vm.setCloudflareEdgeTtl(ttl) },
                            label = {
                                Text(
                                    text = "${ttl}s",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("cf_ttl_chip_${ttl}s")
                        )
                    }
                }

                // Scrollable 19-module selector with live HIT/MISS/WARMED/PURGED badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EnterpriseModuleKey.entries.forEach { moduleKey ->
                        val isSelected = selectedModule == moduleKey
                        val badge = edge.moduleCacheBadges[moduleKey]
                        val dotColor = when {
                            badge == null -> MaterialTheme.colorScheme.outline
                            badge.startsWith("HIT", ignoreCase = true) -> EmeraldOperational
                            badge.equals("WARMED", ignoreCase = true) -> SapphireInfo
                            badge.equals("PURGED", ignoreCase = true) -> CrimsonAlert
                            else -> AmberWarning
                        }
                        Surface(
                            onClick = { selectedModule = moduleKey },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) SovereignNavy else MaterialTheme.colorScheme.surfaceContainerHighest,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) SovereignGold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("cf_module_select_${moduleKey.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Column {
                                    Text(
                                        text = "M${moduleKey.moduleNumber.toString().padStart(2, '0')}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = badge ?: "IDLE",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = MonoFontFamily,
                                        color = if (isSelected) SovereignGoldBright else dotColor
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "M${selectedModule.moduleNumber.toString().padStart(2, '0')} • ${selectedModule.title(lang)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Read-Through GET & Bypass actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { vm.fetchModuleThroughCloudflareEdge(selectedModule, bypassCache = false) },
                        enabled = !edge.isBusy && edge.isEndpointConfigured && edge.edgeCacheEnabled,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cf_edge_get_module_btn")
                    ) {
                        Icon(Icons.Filled.Cached, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = BiText("Edge GET", "ອ່ານ Edge").get(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { vm.fetchModuleThroughCloudflareEdge(selectedModule, bypassCache = true) },
                        enabled = !edge.isBusy && edge.isEndpointConfigured,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cf_edge_bypass_module_btn")
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = BiText("Origin Bypass", "ອ່ານຕົ້ນທາງ").get(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Purge Selected or Purge All 19 Modules
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { vm.purgeCloudflareEdgeCache(selectedModule) },
                        enabled = !edge.isBusy && edge.isEndpointConfigured,
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cf_purge_single_module_btn")
                    ) {
                        Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = BiText(
                                "Purge M${selectedModule.moduleNumber.toString().padStart(2, '0')}",
                                "ລ້າງ M${selectedModule.moduleNumber.toString().padStart(2, '0')}"
                            ).get(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { vm.purgeCloudflareEdgeCache(null) },
                        enabled = !edge.isBusy && edge.isEndpointConfigured,
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cf_purge_all_modules_btn")
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = BiText("Purge All 19", "ລ້າງທັງ 19").get(lang),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EdgeMetricChip(
    modifier: Modifier,
    value: String,
    label: String,
    accent: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.74f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
