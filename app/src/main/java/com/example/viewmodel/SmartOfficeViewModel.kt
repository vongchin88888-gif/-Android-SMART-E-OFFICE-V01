package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.DemoRepository
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.*

data class SmartOfficeUiState(
    val language: AppLanguage = AppLanguage.EN,
    val darkMode: Boolean = false,
    val workspaceMode: WorkspaceMode = WorkspaceMode.PROTOTYPE,
    val currentWireframe: WireframeRoute = WireframeRoute.MASTER_DASHBOARD,
    val navigationStack: List<WireframeRoute> = emptyList(),
    val selectedDeliverable: DeliverableId = DeliverableId.A_SRS,
    val currentRole: RbacRole = RbacRole.EXECUTIVE,
    val isAuthenticatedDemo: Boolean = true,
    val mfaVerifiedDemo: Boolean = true,
    val selectedEmployeeId: String = "e1",
    val selectedDocumentId: String = "doc-1",
    val globalSearchOpen: Boolean = false,
    val globalSearchQuery: String = "",
    val notificationsSheetOpen: Boolean = false,
    val roleSwitcherSheetOpen: Boolean = false,
    val sweetAlert: SweetAlertState? = null,
    // Interactive DEMO state collections
    val employees: List<DemoEmployee> = DemoRepository.employees,
    val attendanceRecords: List<DemoAttendanceRecord> = DemoRepository.attendanceRecords,
    val leaveRequests: List<DemoLeaveRequest> = DemoRepository.leaveRequests,
    val documents: List<DemoDocument> = DemoRepository.documents,
    val approvals: List<DemoApprovalItem> = DemoRepository.approvalItems,
    val budgetLines: List<DemoBudgetLine> = DemoRepository.budgetLines,
    val procurements: List<DemoProcurementReq> = DemoRepository.procurementReqs,
    val vehicles: List<DemoVehicle> = DemoRepository.vehicles,
    val meetings: List<DemoMeetingBooking> = DemoRepository.meetingBookings,
    val assets: List<DemoAssetItem> = DemoRepository.assets,
    val tasks: List<DemoProjectTask> = DemoRepository.tasks,
    val aiSuggestions: List<DemoAiSuggestion> = DemoRepository.aiSuggestions,
    val auditLogs: List<DemoAuditLog> = DemoRepository.initialAuditLogs,
    val notifications: List<DemoNotification> = DemoRepository.initialNotifications,
    // Interactive simulation parameters
    val simulatedGpsLat: Double = DemoRepository.OFFICE_LATITUDE + 0.00012,
    val simulatedGpsLng: Double = DemoRepository.OFFICE_LONGITUDE + 0.00008,
    val zktecoAdapterMode: String = "CONFIGURABLE_ADMS_PUSH (Pending Firmware Audit)",
    val excelImportCountSimulated: Int = 0
)

class SmartOfficeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SmartOfficeUiState())
    val uiState: StateFlow<SmartOfficeUiState> = _uiState.asStateFlow()

    fun toggleLanguage() {
        _uiState.update {
            it.copy(language = if (it.language == AppLanguage.EN) AppLanguage.LO else AppLanguage.EN)
        }
    }

    fun toggleDarkMode() {
        _uiState.update { it.copy(darkMode = !it.darkMode) }
    }

    fun setWorkspaceMode(mode: WorkspaceMode) {
        _uiState.update { it.copy(workspaceMode = mode) }
    }

    fun selectDeliverable(id: DeliverableId) {
        _uiState.update {
            it.copy(workspaceMode = WorkspaceMode.BLUEPRINT, selectedDeliverable = id)
        }
    }

    fun navigateTo(route: WireframeRoute) {
        _uiState.update { state ->
            val updatedStack = if (state.currentWireframe != route) {
                (state.navigationStack + state.currentWireframe).takeLast(12)
            } else state.navigationStack
            state.copy(
                workspaceMode = WorkspaceMode.PROTOTYPE,
                currentWireframe = route,
                navigationStack = updatedStack
            )
        }
    }

    fun navigateBack(): Boolean {
        val state = _uiState.value
        if (state.globalSearchOpen) {
            _uiState.update { it.copy(globalSearchOpen = false) }
            return true
        }
        if (state.notificationsSheetOpen) {
            _uiState.update { it.copy(notificationsSheetOpen = false) }
            return true
        }
        if (state.roleSwitcherSheetOpen) {
            _uiState.update { it.copy(roleSwitcherSheetOpen = false) }
            return true
        }
        if (state.workspaceMode == WorkspaceMode.BLUEPRINT) {
            _uiState.update { it.copy(workspaceMode = WorkspaceMode.PROTOTYPE) }
            return true
        }
        if (state.navigationStack.isNotEmpty()) {
            val prev = state.navigationStack.last()
            _uiState.update {
                it.copy(
                    currentWireframe = prev,
                    navigationStack = it.navigationStack.dropLast(1)
                )
            }
            return true
        }
        if (state.currentWireframe != WireframeRoute.MASTER_DASHBOARD) {
            _uiState.update { it.copy(currentWireframe = WireframeRoute.MASTER_DASHBOARD) }
            return true
        }
        return false
    }

    fun switchRole(role: RbacRole) {
        _uiState.update {
            it.copy(
                currentRole = role,
                roleSwitcherSheetOpen = false,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ROLE_CONTEXT_SWITCH",
                        target = "Scope: ${role.defaultScope.code}",
                        scopeCheck = "Backend RBAC Enforced"
                    )
                ) + it.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Role Context Switched", "ປ່ຽນບົດບາດຜູ້ໃຊ້ສຳເລັດ"),
                message = BiText(
                    "Active DEMO identity: ${role.userDemoName} (${role.title.en}). Backend Data Scope is now ${role.defaultScope.code}.",
                    "ບົດບາດທົດລອງປັດຈຸບັນ: ${role.title.lo} — ຂອບເຂດຂໍ້ມູນ Backend: ${role.defaultScope.code}."
                ),
                confirmLabel = BiText("Continue", "ດຳເນີນການຕໍ່"),
                cancelLabel = null
            )
        )
    }

    fun setGlobalSearchOpen(open: Boolean) {
        _uiState.update { it.copy(globalSearchOpen = open, globalSearchQuery = if (!open) "" else it.globalSearchQuery) }
    }

    fun setGlobalSearchQuery(q: String) {
        _uiState.update { it.copy(globalSearchQuery = q) }
    }

    fun setNotificationsSheetOpen(open: Boolean) {
        _uiState.update { state ->
            val updatedNotifications = if (open) state.notifications.map { it.copy(unread = false) } else state.notifications
            state.copy(notificationsSheetOpen = open, notifications = updatedNotifications)
        }
    }

    fun setRoleSwitcherOpen(open: Boolean) {
        _uiState.update { it.copy(roleSwitcherSheetOpen = open) }
    }

    fun showSweetAlert(alert: SweetAlertState) {
        _uiState.update { it.copy(sweetAlert = alert) }
    }

    fun dismissSweetAlert() {
        _uiState.update { it.copy(sweetAlert = null) }
    }

    fun openEmployeeProfile(empId: String) {
        _uiState.update { it.copy(selectedEmployeeId = empId) }
        navigateTo(WireframeRoute.EMPLOYEE_PROFILE)
    }

    fun openDocumentDetail(docId: String) {
        _uiState.update { it.copy(selectedDocumentId = docId) }
        navigateTo(WireframeRoute.DOCUMENT_SIGNATURE)
    }

    fun performDemoLogin(username: String) {
        if (username.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Validation Error", "ຂໍ້ມູນບໍ່ຄົບຖ້ວນ"),
                    message = BiText("Please enter an LHSE username or corporate email.", "ກະລຸນາປ້ອນຊື່ຜູ້ໃຊ້ ຫຼື ອີເມວ LHSE."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        _uiState.update { it.copy(isAuthenticatedDemo = true, mfaVerifiedDemo = false) }
        navigateTo(WireframeRoute.MFA)
    }

    fun performMfaVerify(code: String) {
        if (code.length != 6 || !code.all { it.isDigit() }) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Invalid MFA Code", "ລະຫັດ MFA ບໍ່ຖືກຕ້ອງ"),
                    message = BiText("Enter a valid 6-digit TOTP authenticator code (e.g. 482910).", "ກະລຸນາປ້ອນລະຫັດ TOTP 6 ໂຕເລກ (ຕົວຢ່າງ: 482910)."),
                    confirmLabel = BiText("Retry", "ລອງໃໝ່"),
                    cancelLabel = null
                )
            )
            return
        }
        _uiState.update {
            it.copy(
                mfaVerifiedDemo = true,
                auditLogs = listOf(
                    DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", it.currentRole.userDemoName, it.currentRole.name, "MFA_TOTP_SUCCESS", "JWT Session Issued", "TLS 1.3 Verified")
                ) + it.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("MFA Verified", "ຢືນຢັນ MFA ສຳເລັດ"),
                message = BiText("Session established with RBAC scope ${uiState.value.currentRole.defaultScope.code}.", "ເຂົ້າສູ່ລະບົບສຳເລັດພ້ອມສິດທິ ${uiState.value.currentRole.defaultScope.code}."),
                confirmLabel = BiText("Open Master Dashboard", "ໄປທີ່ແດຊບອດຫຼັກ"),
                cancelLabel = null,
                onConfirm = { navigateTo(WireframeRoute.MASTER_DASHBOARD) }
            )
        )
    }

    fun updateSimulatedGpsOffset(metersAway: Double) {
        // Approximate 1 deg lat = 111,111 meters
        val deltaLat = metersAway / 111111.0
        _uiState.update {
            it.copy(
                simulatedGpsLat = DemoRepository.OFFICE_LATITUDE + deltaLat,
                simulatedGpsLng = DemoRepository.OFFICE_LONGITUDE
            )
        }
    }

    fun calculateDistanceFromOfficeMeters(lat: Double, lng: Double): Double {
        val r = 6371000.0
        val dLat = Math.toRadians(lat - DemoRepository.OFFICE_LATITUDE)
        val dLon = Math.toRadians(lng - DemoRepository.OFFICE_LONGITUDE)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(DemoRepository.OFFICE_LATITUDE)) *
            cos(Math.toRadians(lat)) * sin(dLon / 2).pow(2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }

    fun triggerGpsCheckIn() {
        val state = _uiState.value
        val dist = calculateDistanceFromOfficeMeters(state.simulatedGpsLat, state.simulatedGpsLng)
        val rounded = (dist * 10).roundToInt() / 10.0
        if (dist > DemoRepository.GPS_PERMITTED_RADIUS_METERS) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Outside 50m Geofence (HTTP 422)", "ນອກລັດສະໝີ GPS 50 ແມັດ"),
                    message = BiText(
                        "Measured distance is ${rounded}m from LHSE HQ (17.967233, 102.615733). Permitted radius is 50.0m.",
                        "ໄລຍະຫ່າງວັດໄດ້ ${rounded} ແມັດ ຈາກສຳນັກງານ LHSE (ອະນຸຍາດພາຍໃນ 50 ແມັດ)."
                    ),
                    confirmLabel = BiText("Understood", "ເຂົ້າໃຈແລ້ວ"),
                    cancelLabel = null
                )
            )
            return
        }
        val newRec = DemoAttendanceRecord(
            id = "att-${System.currentTimeMillis()}",
            empCode = "LHSE-DEMO-LIVE",
            empName = state.currentRole.userDemoName,
            departmentCode = "OPS-IT",
            source = "GPS Mobile/Web",
            checkIn = "08:00",
            checkOut = "--:--",
            status = "On Time",
            distanceMeters = rounded
        )
        _uiState.update {
            it.copy(
                attendanceRecords = listOf(newRec) + it.attendanceRecords,
                auditLogs = listOf(
                    DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", it.currentRole.userDemoName, it.currentRole.name, "GPS_CHECKIN", "Distance ${rounded}m <= 50m", "Geofence Pass")
                ) + it.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("GPS Check-In Recorded", "ບັນທຶກການເຂົ້າວຽກ GPS ສຳເລັດ"),
                message = BiText(
                    "Verified ${rounded}m from HQ (17.967233, 102.615733). Shift: 08:00–16:00 (Break 12:00–13:00).",
                    "ຢືນຢັນພິກັດຫ່າງ ${rounded} ແມັດ ພາຍໃນລັດສະໝີ 50 ແມັດ ສຳເລັດ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun triggerZktecoSyncDemo() {
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Sync ZKTeco K50 Adapter", "ຊິງຂໍ້ມູນເຄື່ອງສະແກນນິ້ວມື ZKTeco K50"),
                message = BiText(
                    "Run configurable adapter dry-sync? Note: Production port, firmware & protocol will be set after on-site IT discovery.",
                    "ທົດສອບການດຶງຂໍ້ມູນຜ່ານ Adapter? (ພອດ ແລະ Firmware ຈິງຈະກຳນົດຫຼັງກວດສອບອຸປະກອນ)."
                ),
                confirmLabel = BiText("Run Adapter Sync", "ເລີ່ມຊິງຂໍ້ມູນ"),
                onConfirm = {
                    _uiState.update {
                        it.copy(
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", it.currentRole.userDemoName, it.currentRole.name, "ZKTECO_ADAPTER_SYNC", "Adapter Dry-Run (0 dupes)", "Configurable Driver")
                            ) + it.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Adapter Sync Complete", "ຊິງຂໍ້ມູນສຳເລັດ"),
                            message = BiText("Configurable ZKTeco K50 adapter validated 5 demo biometric punches with idempotent deduplication.", "Adapter ກວດສອບຂໍ້ມູນທົດລອງ 5 ລາຍການສຳເລັດ ໂດຍບໍ່ມີຂໍ້ມູນຊ້ຳຊ້ອນ."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun triggerExcelImportWizard() {
        val role = _uiState.value.currentRole
        if (role != RbacRole.SUPER_ADMIN && role != RbacRole.HR_OFFICER) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Backend RBAC Blocked", "ບໍ່ມີສິດທິ (HTTP 403)"),
                    message = BiText(
                        "Role '${role.title.en}' lacks `employee.manage`. Only HR Officer or Super Admin can import the official LHSE Excel employee roster.",
                        "ບົດບາດ '${role.title.lo}' ບໍ່ມີສິດນຳເຂົ້າບັນຊີພະນັກງານ Excel ທາງການ."
                    ),
                    confirmLabel = BiText("Understood", "ເຂົ້າໃຈແລ້ວ"),
                    cancelLabel = null
                )
            )
            return
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Import Verified Official Excel", "ນຳເຂົ້າບັນຊີພະນັກງານ Excel ທາງການ"),
                message = BiText(
                    "Stage official LHSE Excel sheet in dry-run mode? Employee headcount is dynamically derived from the verified file (neither 103 nor 96 is hardcoded).",
                    "ທົດສອບກວດສອບໄຟລ໌ Excel ທາງການ? ຈຳນວນພະນັກງານຈະອີງຕາມໄຟລ໌ທີ່ຢືນຢັນແລ້ວເທົ່ານັ້ນ."
                ),
                confirmLabel = BiText("Stage Dry-Run", "ກວດສອບໄຟລ໌"),
                onConfirm = {
                    val newEmp = DemoEmployee(
                        id = "e-imp-${System.currentTimeMillis()}",
                        empCode = "LHSE-XLSX-${100 + _uiState.value.excelImportCountSimulated}",
                        fullNameEn = "Viengxay Phommasone (Staged DEMO)",
                        fullNameLo = "ວຽງໄຊ ພົມມະສອນ (ທົດລອງນຳເຂົ້າ)",
                        departmentCode = "OPS-IT",
                        position = "Systems Engineer",
                        email = "viengxay.demo@lhse.la",
                        phone = "+856 20 5510 0199",
                        status = "Staged Valid",
                        zkDevicePin = "ZK-1199",
                        hireDate = "2026-12-06"
                    )
                    _uiState.update {
                        it.copy(
                            employees = listOf(newEmp) + it.employees,
                            excelImportCountSimulated = it.excelImportCountSimulated + 1,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "EXCEL_ROSTER_STAGED", "1 validated demo row staged", "HR Scope Pass")
                            ) + it.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Staging Validation Passed", "ກວດສອບໄຟລ໌ Excel ສຳເລັດ"),
                            message = BiText("Added validated staging row into DEMO preview list and logged audit record.", "ເພີ່ມແຖວທົດລອງທີ່ຜ່ານການກວດສອບ ແລະ ບັນທຶກ Audit Log ແລ້ວ."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun requestApprovalAction(item: DemoApprovalItem, actionType: SweetAlertType) {
        val (title, verb, statusResult) = when (actionType) {
            SweetAlertType.APPROVAL -> Triple(
                BiText("Approve ${item.refCode}", "ອະນຸມັດ ${item.refCode}"),
                BiText("Confirm official approval (${item.routingMode}) for '${item.title}'?", "ຢືນຢັນການອະນຸມັດ '${item.title}' ແບບ ${item.routingMode}?"),
                "Approved"
            )
            SweetAlertType.REJECTION -> Triple(
                BiText("Reject ${item.refCode}", "ປະຕິເສດ ${item.refCode}"),
                BiText("Rejecting terminates this workflow and releases any linked budget reservation.", "ການປະຕິເສດຈະຢຸດ Workflow ແລະ ປ່ອຍງົບປະມານທີ່ຈອງໄວ້ຄືນ."),
                "Rejected"
            )
            else -> Triple(
                BiText("Return for Correction", "ສົ່ງກັບຄືນເພື່ອແກ້ໄຂ"),
                BiText("Return '${item.refCode}' to requester with mandatory correction instructions.", "ສົ່ງ '${item.refCode}' ກັບຄືນໃຫ້ຜູ້ສະເໜີພ້ອມຄຳແນະນຳການແກ້ໄຂ."),
                "Returned"
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = actionType,
                title = title,
                message = verb,
                confirmLabel = when (actionType) {
                    SweetAlertType.APPROVAL -> BiText("Approve & Sign", "ອະນຸມັດ ແລະ ເຊັນ")
                    SweetAlertType.REJECTION -> BiText("Confirm Reject", "ຢືນຢັນປະຕິເສດ")
                    else -> BiText("Return Item", "ສົ່ງກັບຄືນ")
                },
                requireComment = actionType != SweetAlertType.APPROVAL,
                onConfirm = { comment ->
                    val role = _uiState.value.currentRole
                    val remark = if (comment.isBlank()) "Verified per approval matrix" else comment
                    _uiState.update { state ->
                        val updated = state.approvals.map {
                            if (it.id == item.id) {
                                it.copy(
                                    status = statusResult,
                                    currentStep = "$statusResult by ${role.title.en}",
                                    history = it.history + "Just now • $statusResult by ${role.userDemoName}: $remark"
                                )
                            } else it
                        }
                        state.copy(
                            approvals = updated,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "WORKFLOW_${statusResult.uppercase()}", item.refCode, remark)
                            ) + state.auditLogs,
                            notifications = listOf(
                                DemoNotification("n-${System.currentTimeMillis()}", "${item.refCode} $statusResult", remark, "Approval", "Just now", true)
                            ) + state.notifications
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Workflow Updated", "ອັບເດດ Workflow ສຳເລັດ"),
                            message = BiText("${item.refCode} marked as $statusResult and recorded in immutable Audit Trail.", "${item.refCode} ຖືກປ່ຽນສະຖານະເປັນ $statusResult ແລະ ບັນທຶກ Audit ແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun triggerBudgetReservation(line: DemoBudgetLine, amountMlak: Double) {
        val role = _uiState.value.currentRole
        if (role == RbacRole.EMPLOYEE || role == RbacRole.DOCUMENT_OFFICER) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Unauthorized", "ບໍ່ມີສິດທິ (HTTP 403)"),
                    message = BiText("Role '${role.title.en}' does not have `budget.create` permission.", "ບົດບາດ '${role.title.lo}' ບໍ່ມີສິດຈອງງົບປະມານ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        if (amountMlak > line.remainingMlak) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Overspend Blocked (HTTP 409)", "ລະບົບປ້ອງກັນງົບປະມານເກີນ"),
                    message = BiText(
                        "Requested ${amountMlak}M LAK exceeds remaining ${"%.1f".format(line.remainingMlak)}M LAK in ${line.departmentCode}. PostgreSQL CHECK constraint & row lock prevented overspending.",
                        "ຍອດຂໍຈອງ ${amountMlak}M LAK ເກີນງົບຄົງເຫຼືອ ${"%.1f".format(line.remainingMlak)}M LAK ໃນພະແນກ ${line.departmentCode}."
                    ),
                    confirmLabel = BiText("Close", "ປິດ"),
                    cancelLabel = null
                )
            )
            return
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Atomic Budget Reservation", "ຢືນຢັນການຈອງງົບປະມານ"),
                message = BiText(
                    "Reserve ${amountMlak}M LAK under ${line.departmentCode} (${line.category}) using SELECT FOR UPDATE transaction lock?",
                    "ຢືນຢັນຈອງງົບປະມານ ${amountMlak}M LAK ໃນ ${line.departmentCode}?"
                ),
                confirmLabel = BiText("Reserve Atomic", "ຢືນຢັນຈອງງົບ"),
                onConfirm = {
                    _uiState.update { state ->
                        val updated = state.budgetLines.map {
                            if (it.id == line.id) it.copy(reservedMlak = it.reservedMlak + amountMlak) else it
                        }
                        state.copy(
                            budgetLines = updated,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "BUDGET_RESERVE_COMMIT", "${line.departmentCode} +${amountMlak}M LAK", "Idempotent Lock OK")
                            ) + state.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Budget Reserved Safely", "ຈອງງົບປະມານສຳເລັດ"),
                            message = BiText("${amountMlak}M LAK locked cleanly without duplicate reservation.", "ຈອງງົບປະມານ ${amountMlak}M LAK ສຳເລັດພ້ອມລະບົບປ້ອງກັນການຈອງຊ້ຳ."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun signDocument(doc: DemoDocument, mode: String) {
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.APPROVAL,
                title = BiText("Apply $mode Signature", "ລົງລາຍເຊັນແບບ $mode"),
                message = BiText(
                    "Sign '${doc.docNumber}' (${doc.version}) and bind SHA-256 QR verification seal ${doc.qrHash}?",
                    "ຢືນຢັນລົງລາຍເຊັນ '${doc.docNumber}' ພ້ອມລະຫັດກວດສອບ QR ${doc.qrHash}?"
                ),
                confirmLabel = BiText("Sign & Seal", "ເຊັນ ແລະ ປະທັບຕາ"),
                onConfirm = {
                    val role = _uiState.value.currentRole
                    _uiState.update { state ->
                        val updated = state.documents.map {
                            if (it.id == doc.id) it.copy(status = "Signed & Verified", signatureType = mode) else it
                        }
                        state.copy(
                            documents = updated,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "DOC_SIGNED_$mode", doc.docNumber, "QR ${doc.qrHash}")
                            ) + state.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Document Signed & Sealed", "ເຊັນເອກະສານສຳເລັດ"),
                            message = BiText("${doc.docNumber} sealed with $mode signature and QR verification hash.", "ເອກະສານ ${doc.docNumber} ຖືກລົງລາຍເຊັນ ແລະ ປະທັບຕາດິຈິຕອນແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun reviewAiSuggestion(suggestion: DemoAiSuggestion, decision: String) {
        val role = _uiState.value.currentRole
        _uiState.update { state ->
            val updated = state.aiSuggestions.map {
                if (it.id == suggestion.id) it.copy(reviewStatus = decision) else it
            }
            state.copy(
                aiSuggestions = updated,
                auditLogs = listOf(
                    DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "AI_SUGGESTION_$decision", suggestion.id, "Human-in-the-loop enforced")
                ) + state.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Human Review Recorded", "ບັນທຶກການກວດສອບໂດຍພະນັກງານແລ້ວ"),
                message = BiText(
                    "Marked '${suggestion.category}' as '$decision'. Official database records remain untouched until an authorized officer edits them.",
                    "ບັນທຶກສະຖານະ '$decision' ແລ້ວ. AI ບໍ່ໄດ້ລຶບ ຫຼື ແກ້ໄຂຂໍ້ມູນທາງການໂດຍອັດຕະໂນມັດ."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun triggerQrMeetingCheckIn(booking: DemoMeetingBooking) {
        _uiState.update { state ->
            state.copy(
                meetings = state.meetings.map {
                    if (it.id == booking.id) it.copy(qrCheckedIn = true, status = "Checked-In") else it
                }
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Room QR Check-In Verified", "ຢືນຢັນ QR ຫ້ອງປະຊຸມສຳເລັດ"),
                message = BiText("${booking.roomName} confirmed occupied for '${booking.title}'.", "ຢືນຢັນການເຂົ້າໃຊ້ ${booking.roomName} ສຳເລັດ."),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun triggerDeleteGuardDemo(itemLabel: String) {
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.DELETE_CONFIRM,
                title = BiText("Confirm Soft Deactivation", "ຢືນຢັນການປິດໃຊ້ງານຂໍ້ມູນ"),
                message = BiText(
                    "Archive '$itemLabel'? Per LHSE PostgreSQL policy, official records use Soft Delete (`deleted_at = NOW()`) and preserve audit history.",
                    "ຕ້ອງການປິດໃຊ້ງານ '$itemLabel'? ລະບົບໃຊ້ Soft Delete ເພື່ອຮັກສາປະຫວັດ Audit."
                ),
                confirmLabel = BiText("Soft Delete", "ປິດໃຊ້ງານ"),
                requireComment = true,
                onConfirm = { reason ->
                    val role = _uiState.value.currentRole
                    _uiState.update {
                        it.copy(
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "SOFT_DELETE", itemLabel, reason.ifBlank { "Archived" })
                            ) + it.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Soft-Archived", "ປິດໃຊ້ງານສຳເລັດ"),
                            message = BiText("'$itemLabel' archived safely with full audit log.", "ປິດໃຊ້ງານ '$itemLabel' ແລະ ບັນທຶກ Audit ແລ້ວ."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun triggerReportExport(reportTitle: String, format: String) {
        val role = _uiState.value.currentRole
        _uiState.update {
            it.copy(
                auditLogs = listOf(
                    DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "REPORT_EXPORT_$format", reportTitle, "Scope: ${role.defaultScope.code}")
                ) + it.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("$format Export Ready (DEMO)", "ສ້າງໄຟລ໌ $format ສຳເລັດ"),
                message = BiText(
                    "Generated '$reportTitle' ($format) watermarked for ${role.userDemoName} with scope ${role.defaultScope.code}.",
                    "ສ້າງລາຍງານ '$reportTitle' ($format) ຕາມສິດທິ ${role.defaultScope.code} ສຳເລັດ."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }
}
