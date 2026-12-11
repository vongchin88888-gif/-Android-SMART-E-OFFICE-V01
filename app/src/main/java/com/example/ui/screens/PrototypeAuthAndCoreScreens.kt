package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DemoRepository
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel
import kotlin.math.roundToInt

// 1. Login Page Wireframe
@Composable
fun LoginWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    var username by remember { mutableStateOf("executive.demo@lhse.la") }
    var password by remember { mutableStateOf("••••••••••••") }
    val lang = state.language

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            DemoDataBanner(lang = lang, role = state.currentRole)
        }
        item {
            Card(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.7f)),
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(84.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_lhse_official_logo_1796970305696),
                            contentDescription = stringResource(R.string.cd_lhse_emblem),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Text(
                        text = "SMART-OFFICE-COMPLEX",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ລັດວິສາຫະກິດຖືຮຸ້ນລາວ (LHSE) • ເຂົ້າສູ່ລະບົບ"
                        else "Lao Holding State Enterprise (LHSE) • Enterprise Sign-In",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text(if (lang == AppLanguage.LO) "ອີເມວ / ຊື່ຜູ້ໃຊ້" else "Corporate Email / Username") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("login_username_input")
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (lang == AppLanguage.LO) "ລະຫັດຜ່ານ" else "Password (Argon2id + TLS 1.3)") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                    )
                    Button(
                        onClick = { vm.performDemoLogin(username) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("login_submit_button")
                    ) {
                        Icon(Icons.Filled.Login, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (lang == AppLanguage.LO) "ດຳເນີນຕໍ່ໄປຢືນຢັນ MFA" else "Sign In & Proceed to MFA")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusBadge(text = "RBAC + MFA Mandatory", toneColor = EmeraldOperational)
                        StatusBadge(text = "Rate Limit: 10/min", toneColor = SovereignGold)
                    }
                }
            }
        }
    }
}

// 2. MFA Verification Wireframe
@Composable
fun MfaWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    var totpCode by remember { mutableStateOf("482910") }
    val lang = state.language

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }
        item {
            Card(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(SovereignGold.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = "MFA Shield",
                            tint = SovereignGold,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Text(
                        text = if (lang == AppLanguage.LO) "ຢືນຢັນຕົວຕົນ 2 ຂັ້ນຕອນ (MFA)" else "Multi-Factor Verification (TOTP)",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = if (lang == AppLanguage.LO)
                            "ປ້ອນລະຫັດ 6 ໂຕເລກຈາກແອັບ Authenticator ເພື່ອເຂົ້າເຖິງສິດທິ ${state.currentRole.title.lo}"
                        else
                            "Enter the 6-digit authenticator code to establish your ${state.currentRole.defaultScope.code}-scoped JWT session.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = totpCode,
                        onValueChange = { if (it.length <= 6) totpCode = it },
                        label = { Text("6-Digit TOTP Code") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("mfa_code_input")
                    )
                    Button(
                        onClick = { vm.performMfaVerify(totpCode) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("mfa_verify_button")
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (lang == AppLanguage.LO) "ຢືນຢັນລະຫັດ MFA" else "Verify & Issue Session")
                    }
                    TextButton(
                        onClick = { vm.navigateTo(WireframeRoute.LOGIN) },
                        modifier = Modifier.testTag("mfa_back_login_button")
                    ) {
                        Text(if (lang == AppLanguage.LO) "ກັບຄືນໜ້າເຂົ້າສູ່ລະບົບ" else "Back to Login")
                    }
                }
            }
        }
    }
}

// 4. Organization Management (Module 02)
@Composable
fun OrganizationWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }
        item {
            SectionHeaderRow(
                title = if (lang == AppLanguage.LO) "ໂຄງສ້າງ 5 ພະແນກຫຼັກ LHSE" else "LHSE 5-Department Structure",
                subtitle = "Central org_departments & org_cost_centers shared by all 19 modules",
                actionLabel = if (lang == AppLanguage.LO) "ກວດສອບນະໂຍບາຍ" else "Policy SOP",
                onActionClick = {
                    vm.showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.CONFIRMATION,
                            title = BiText("Organization Charter (DEMO)", "ລະບຽບໂຄງສ້າງອົງກອນ"),
                            message = BiText("All 5 departments enforce strict department_id isolation in backend API queries.", "ທັງ 5 ພະແນກໃຊ້ການແຍກສິດຂໍ້ມູນຕາມ department_id ຢູ່ Backend."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                },
                actionTag = "org_policy_button"
            )
        }
        items(DemoRepository.departments) { dept ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(text = "${dept.code} • ${dept.costCenter}", toneColor = SovereignNavy)
                        StatusBadge(text = "Budget: ${"%.0f".format(dept.budgetAllocatedMlak)}M LAK", toneColor = SovereignGold)
                    }
                    Text(
                        text = if (lang == AppLanguage.LO) dept.nameLo else dept.nameEn,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Head: ${dept.headName} • Demo Sample Staff: ${dept.demoStaffCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ApprovalQuickCard(
    item: DemoApprovalItem,
    lang: AppLanguage,
    vm: SmartOfficeViewModel
) {
    val statusTone = when (item.status) {
        "Approved" -> EmeraldOperational
        "Rejected" -> CrimsonAlert
        "Returned" -> AmberWarning
        else -> SovereignGold
    }
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = item.refCode, toneColor = SovereignNavy)
                    StatusBadge(text = item.routingMode, toneColor = SapphireInfo)
                }
                StatusBadge(text = item.status, toneColor = statusTone)
            }
            Text(item.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${item.moduleName} • ${item.requester} (${item.departmentCode})" +
                    (item.amountLabel?.let { " • $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Current: ${item.currentStep}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            if (item.status == "Pending") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { vm.requestApprovalAction(item, SweetAlertType.APPROVAL) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOperational),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("approve_btn_${item.id}")
                    ) { Text(if (lang == AppLanguage.LO) "ອະນຸມັດ" else "Approve") }
                    OutlinedButton(
                        onClick = { vm.requestApprovalAction(item, SweetAlertType.RETURN_CORRECTION) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("return_btn_${item.id}")
                    ) { Text(if (lang == AppLanguage.LO) "ສົ່ງແກ້ໄຂ" else "Return") }
                    OutlinedButton(
                        onClick = { vm.requestApprovalAction(item, SweetAlertType.REJECTION) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("reject_btn_${item.id}")
                    ) { Text(if (lang == AppLanguage.LO) "ປະຕິເສດ" else "Reject") }
                }
            }
        }
    }
}
