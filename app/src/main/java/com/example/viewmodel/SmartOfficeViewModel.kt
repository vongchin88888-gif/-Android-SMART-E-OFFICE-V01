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
    val useDynamicColor: Boolean = false,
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
    val staffShifts: List<DemoStaffShiftSchedule> = DemoRepository.initialStaffShifts,
    val attendanceRecords: List<DemoAttendanceRecord> = DemoRepository.attendanceRecords,
    val leaveRequests: List<DemoLeaveRequest> = DemoRepository.leaveRequests,
    val leaveBalances: List<DemoLeaveBalance> = DemoRepository.initialLeaveBalances,
    val overtimeRequests: List<DemoOvertimeRequest> = DemoRepository.initialOvertimeRequests,
    val performanceEvals: List<DemoPerformanceEval> = DemoRepository.initialPerformanceEvals,
    val salaryStructures: List<DemoSalaryStructure> = DemoRepository.initialSalaryStructures,
    val payrollComponents: List<DemoPayrollComponent> = DemoRepository.initialPayrollComponents,
    val payslips: List<DemoPayslip> = DemoRepository.initialPayslips,
    val payrollCycleStatus: String = "Draft • Attendance Synced",
    val documents: List<DemoDocument> = DemoRepository.documents,
    val approvals: List<DemoApprovalItem> = DemoRepository.approvalItems,
    val workflowTemplates: List<DemoWorkflowTemplate> = DemoRepository.initialWorkflowTemplates,
    val budgetLines: List<DemoBudgetLine> = DemoRepository.budgetLines,
    val budgetReservations: List<DemoBudgetReservation> = DemoRepository.initialBudgetReservations,
    val procurements: List<DemoProcurementReq> = DemoRepository.procurementReqs,
    val supplierQuotes: List<DemoSupplierQuote> = DemoRepository.initialSupplierQuotes,
    val purchaseOrders: List<DemoPurchaseOrder> = DemoRepository.initialPurchaseOrders,
    val vendors: List<DemoVendor> = DemoRepository.initialVendors,
    val tenders: List<DemoTenderNotice> = DemoRepository.initialTenders,
    val vendorContracts: List<DemoVendorContract> = DemoRepository.initialVendorContracts,
    val vehicles: List<DemoVehicle> = DemoRepository.vehicles,
    val fleetTrips: List<DemoFleetTripBooking> = DemoRepository.initialFleetTrips,
    val fuelLogs: List<DemoFuelLog> = DemoRepository.initialFuelLogs,
    val maintenanceRecords: List<DemoMaintenanceRecord> = DemoRepository.initialMaintenanceRecords,
    val meetings: List<DemoMeetingBooking> = DemoRepository.meetingBookings,
    val meetingRooms: List<DemoMeetingRoom> = DemoRepository.meetingRooms,
    val equipmentResources: List<DemoEquipmentResource> = DemoRepository.initialEquipmentResources,
    val equipmentReservations: List<DemoEquipmentReservation> = DemoRepository.initialEquipmentReservations,
    val assets: List<DemoAssetItem> = DemoRepository.assets,
    val assetAssignments: List<DemoAssetAssignmentLog> = DemoRepository.initialAssetAssignments,
    val depreciationLogs: List<DemoDepreciationLog> = DemoRepository.initialDepreciationLogs,
    val tasks: List<DemoProjectTask> = DemoRepository.tasks,
    val aiSuggestions: List<DemoAiSuggestion> = DemoRepository.aiSuggestions,
    val auditLogs: List<DemoAuditLog> = DemoRepository.initialAuditLogs,
    val notifications: List<DemoNotification> = DemoRepository.initialNotifications,
    val announcements: List<DemoCorporateAnnouncement> = DemoRepository.initialCorporateAnnouncements,
    // Interactive simulation parameters
    val simulatedGpsLat: Double = DemoRepository.OFFICE_LATITUDE + 0.00012,
    val simulatedGpsLng: Double = DemoRepository.OFFICE_LONGITUDE + 0.00008,
    val zktecoAdapterMode: String = "ADMS_HTTP_PUSH (Pending Firmware Audit)",
    val zktecoLastSyncLabel: String = "06 Dec 08:30 (Dry-Run)",
    val zktecoSyncedCount: Int = 18,
    val zktecoDuplicatesSkipped: Int = 2,
    val excelImportCountSimulated: Int = 0
)

class SmartOfficeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SmartOfficeUiState())
    val uiState: StateFlow<SmartOfficeUiState> = _uiState.asStateFlow()
    private var preferencesHydrated = false

    fun hydratePreferencesOnce(
        language: AppLanguage,
        darkMode: Boolean,
        useDynamicColor: Boolean
    ) {
        if (preferencesHydrated) return
        preferencesHydrated = true
        _uiState.update {
            it.copy(
                language = language,
                darkMode = darkMode,
                useDynamicColor = useDynamicColor
            )
        }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
    }

    fun toggleLanguage() {
        _uiState.update {
            it.copy(language = if (it.language == AppLanguage.EN) AppLanguage.LO else AppLanguage.EN)
        }
    }

    fun toggleDarkMode() {
        _uiState.update { it.copy(darkMode = !it.darkMode) }
    }

    fun toggleDynamicColor() {
        _uiState.update { it.copy(useDynamicColor = !it.useDynamicColor) }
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

    fun triggerGpsCheckOut(simulatedOutTime: String = "17:45") {
        val state = _uiState.value
        val dist = calculateDistanceFromOfficeMeters(state.simulatedGpsLat, state.simulatedGpsLng)
        val rounded = (dist * 10).roundToInt() / 10.0
        if (dist > DemoRepository.GPS_PERMITTED_RADIUS_METERS) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Outside 50m Geofence (HTTP 422)", "ນອກລັດສະໝີ GPS 50 ແມັດ"),
                    message = BiText(
                        "Check-Out blocked: measured ${rounded}m from HQ (17.967233, 102.615733). Must be <= 50.0m.",
                        "ບໍ່ສາມາດເຊັກເອົາໄດ້: ຫ່າງ ${rounded} ແມັດ ຈາກສຳນັກງານ LHSE (ອະນຸຍາດ <= 50 ແມັດ)."
                    ),
                    confirmLabel = BiText("Understood", "ເຂົ້າໃຈແລ້ວ"),
                    cancelLabel = null
                )
            )
            return
        }
        val isOvertime = simulatedOutTime > "16:00"
        val newRec = DemoAttendanceRecord(
            id = "att-out-${System.currentTimeMillis()}",
            empCode = "LHSE-DEMO-LIVE",
            empName = state.currentRole.userDemoName,
            departmentCode = "OPS-IT",
            source = "GPS Mobile/Web",
            checkIn = "08:00",
            checkOut = simulatedOutTime,
            status = if (isOvertime) "Overtime" else "On Time",
            distanceMeters = rounded
        )
        _uiState.update {
            it.copy(
                attendanceRecords = listOf(newRec) + it.attendanceRecords,
                auditLogs = listOf(
                    DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", it.currentRole.userDemoName, it.currentRole.name, "GPS_CHECKOUT", "Out $simulatedOutTime (${rounded}m)", if (isOvertime) "OT Detected > 16:00" else "Standard Shift")
                ) + it.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("GPS Check-Out Recorded", "ບັນທຶກການອອກວຽກ GPS ສຳເລັດ"),
                message = BiText(
                    "Checked out at $simulatedOutTime (${rounded}m from HQ). " +
                        if (isOvertime) "Overtime beyond 16:00 automatically tracked for Payroll/HR review." else "Standard shift 08:00–16:00 completed.",
                    "ເຊັກເອົາເວລາ $simulatedOutTime (${rounded}m) ສຳເລັດ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun setZktecoAdapterMode(mode: String) {
        _uiState.update {
            it.copy(
                zktecoAdapterMode = mode,
                auditLogs = listOf(
                    DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", it.currentRole.userDemoName, it.currentRole.name, "ZKTECO_ADAPTER_CONFIG", mode, "Configurable Driver")
                ) + it.auditLogs
            )
        }
    }

    fun triggerZktecoSyncDemo() {
        val activeDriver = _uiState.value.zktecoAdapterMode
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Sync ZKTeco K50 Adapter", "ຊິງຂໍ້ມູນເຄື່ອງສະແກນນິ້ວມື ZKTeco K50"),
                message = BiText(
                    "Run configurable driver '$activeDriver' dry-sync? Note: Production port, firmware & protocol will be set after on-site IT discovery.",
                    "ທົດສອບການດຶງຂໍ້ມູນຜ່ານ Adapter '$activeDriver'? (ພອດ ແລະ Firmware ຈິງຈະກຳນົດຫຼັງກວດສອບອຸປະກອນ)."
                ),
                confirmLabel = BiText("Run Adapter Sync", "ເລີ່ມຊິງຂໍ້ມູນ"),
                onConfirm = {
                    val syncedRecord = DemoAttendanceRecord(
                        id = "att-zk-${System.currentTimeMillis()}",
                        empCode = "LHSE-DEMO-089",
                        empName = "Thongkham Douangmala",
                        departmentCode = "EXEC",
                        source = "ZKTeco K50 Adapter",
                        checkIn = "07:54",
                        checkOut = "17:15",
                        status = "Overtime",
                        distanceMeters = null
                    )
                    _uiState.update {
                        it.copy(
                            zktecoLastSyncLabel = "Just now (Dry-Run OK)",
                            zktecoSyncedCount = it.zktecoSyncedCount + 3,
                            zktecoDuplicatesSkipped = it.zktecoDuplicatesSkipped + 1,
                            attendanceRecords = listOf(syncedRecord) + it.attendanceRecords,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", it.currentRole.userDemoName, it.currentRole.name, "ZKTECO_ADAPTER_SYNC", "$activeDriver (+3 punches, 1 dupe skipped)", "Idempotent Key Verified")
                            ) + it.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Adapter Sync Complete", "ຊິງຂໍ້ມູນສຳເລັດ"),
                            message = BiText("ZKTeco K50 adapter ingested 3 demo punches and skipped 1 duplicate via idempotent key.", "Adapter ນຳເຂົ້າຂໍ້ມູນທົດລອງ 3 ລາຍການ ແລະ ຂ້າມຂໍ້ມູນຊ້ຳ 1 ລາຍການ."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun requestAttendanceAdjustment(rec: DemoAttendanceRecord) {
        val role = _uiState.value.currentRole
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.RETURN_CORRECTION,
                title = BiText("Attendance Adjustment Request", "ຂໍປັບປຸງເວລາເຂົ້າ-ອອກວຽກ"),
                message = BiText(
                    "Raw ZKTeco/GPS logs are immutable. Submit an adjustment request for ${rec.empName} (${rec.checkIn} / ${rec.checkOut}) to Dept Head -> HR Officer?",
                    "ຂໍ້ມູນດິບຈາກ ZKTeco/GPS ບໍ່ສາມາດແກ້ໄຂໂດຍກົງໄດ້. ຕ້ອງການສົ່ງຄຳຮ້ອງປັບປຸງເວລາສຳລັບ ${rec.empName}?"
                ),
                confirmLabel = BiText("Submit Adjustment", "ສົ່ງຄຳຮ້ອງປັບປຸງ"),
                requireComment = true,
                commentPlaceholder = BiText("Reason (e.g. off-site Ministry meeting, device missed punch)...", "ເຫດຜົນ (ເຊັ່ນ: ໄປປະຊຸມນອກສະຖານທີ່)..."),
                onConfirm = { reason ->
                    val refCode = "ATT-ADJ-${(1000..9999).random()}"
                    val newApproval = DemoApprovalItem(
                        id = "ap-att-${System.currentTimeMillis()}",
                        refCode = refCode,
                        moduleName = "Module 04 • Attendance Adjustment",
                        title = "Adjust ${rec.empName} (${rec.status}): $reason",
                        requester = role.userDemoName,
                        departmentCode = rec.departmentCode,
                        routingMode = "Sequential",
                        currentStep = "Step 1/2: Dept Head -> HR Officer",
                        amountLabel = "${rec.checkIn}–${rec.checkOut}",
                        status = "Pending",
                        history = listOf("Just now • Adjustment requested: $reason")
                    )
                    _uiState.update { cur ->
                        cur.copy(
                            approvals = listOf(newApproval) + cur.approvals,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "ATTENDANCE_ADJ_SUBMIT", "$refCode (${rec.empCode})", reason)
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Adjustment Routed", "ສົ່ງຄຳຮ້ອງປັບປຸງສຳເລັດ"),
                            message = BiText("$refCode added to Central Approval Inbox without mutating raw punch logs.", "ສ້າງ $refCode ເຂົ້າກ່ອງອະນຸມັດແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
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

    fun triggerBudgetReservation(
        line: DemoBudgetLine,
        amountMlak: Double,
        purpose: String = "Department Operational Reserve"
    ) {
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
        if (amountMlak <= 0.0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Invalid Amount", "ຈຳນວນເງິນບໍ່ຖືກຕ້ອງ"),
                    message = BiText("Enter a reservation amount greater than 0 M LAK.", "ກະລຸນາປ້ອນຈຳນວນເງິນຫຼາຍກວ່າ 0 ລ້ານກີບ."),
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
                        "Requested ${"%.1f".format(amountMlak)}M LAK exceeds remaining ${"%.1f".format(line.remainingMlak)}M LAK in ${line.departmentCode}. PostgreSQL CHECK constraint & row lock prevented overspending.",
                        "ຍອດຂໍຈອງ ${"%.1f".format(amountMlak)}M LAK ເກີນງົບຄົງເຫຼືອ ${"%.1f".format(line.remainingMlak)}M LAK ໃນພະແນກ ${line.departmentCode}."
                    ),
                    confirmLabel = BiText("Close", "ປິດ"),
                    cancelLabel = null
                )
            )
            return
        }
        val cleanPurpose = purpose.trim().ifBlank { "Department Operational Reserve (DEMO)" }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Atomic Budget Reservation", "ຢືນຢັນການຈອງງົບປະມານ"),
                message = BiText(
                    "Reserve ${"%.1f".format(amountMlak)}M LAK under ${line.departmentCode} (${line.category}) for '$cleanPurpose' using SELECT FOR UPDATE row lock?",
                    "ຢືນຢັນຈອງງົບປະມານ ${"%.1f".format(amountMlak)}M LAK ໃນ ${line.departmentCode} ສຳລັບ '$cleanPurpose'?"
                ),
                confirmLabel = BiText("Reserve Atomic", "ຢືນຢັນຈອງງົບ"),
                onConfirm = {
                    val refCode = "BDG-RES-${(1000..9999).random()}"
                    val newRes = DemoBudgetReservation(
                        id = "res-${System.currentTimeMillis()}",
                        refCode = refCode,
                        budgetLineId = line.id,
                        departmentCode = line.departmentCode,
                        purpose = cleanPurpose,
                        amountMlak = amountMlak,
                        status = "Reserved (Locked)",
                        createdBy = role.userDemoName,
                        createdAt = "Just now"
                    )
                    _uiState.update { state ->
                        val updated = state.budgetLines.map {
                            if (it.id == line.id) it.copy(reservedMlak = it.reservedMlak + amountMlak) else it
                        }
                        state.copy(
                            budgetLines = updated,
                            budgetReservations = listOf(newRes) + state.budgetReservations,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "BUDGET_RESERVE_COMMIT", "$refCode • ${line.departmentCode} +${"%.1f".format(amountMlak)}M LAK", "Idempotent Lock OK")
                            ) + state.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Budget Reserved Safely", "ຈອງງົບປະມານສຳເລັດ"),
                            message = BiText("$refCode locked ${"%.1f".format(amountMlak)}M LAK cleanly without duplicate reservation.", "ຈອງງົບປະມານ $refCode ຈຳນວນ ${"%.1f".format(amountMlak)}M LAK ສຳເລັດ."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun convertReservationToActual(res: DemoBudgetReservation) {
        val role = _uiState.value.currentRole
        val canCommit = role in listOf(RbacRole.FINANCE_OFFICER, RbacRole.EXECUTIVE, RbacRole.SUPER_ADMIN)
        if (!canCommit) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Finance Permission Required", "ບໍ່ມີສິດບັນທຶກລາຍຈ່າຍຈິງ (HTTP 403)"),
                    message = BiText("Only Finance Officer, Executive, or Super Admin can convert reserved locks into Actual Expenditure.", "ສະເພາະພະນັກງານການເງິນ, ຄະນະບໍລິຫານ ຫຼື Super Admin ເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.APPROVAL,
                title = BiText("Commit ${res.refCode} to Actual", "ບັນທຶກ ${res.refCode} ເປັນລາຍຈ່າຍຈິງ"),
                message = BiText(
                    "Convert ${"%.1f".format(res.amountMlak)}M LAK from Reserved to Actual Expenditure in ${res.departmentCode}?",
                    "ຢືນຢັນປ່ຽນຍອດຈອງ ${"%.1f".format(res.amountMlak)}M LAK ເປັນລາຍຈ່າຍຈິງໃນ ${res.departmentCode}?"
                ),
                confirmLabel = BiText("Commit Actual", "ບັນທຶກຈ່າຍຈິງ"),
                onConfirm = {
                    _uiState.update { state ->
                        val updatedLines = state.budgetLines.map { line ->
                            if (line.id == res.budgetLineId) {
                                line.copy(
                                    reservedMlak = (line.reservedMlak - res.amountMlak).coerceAtLeast(0.0),
                                    actualMlak = line.actualMlak + res.amountMlak
                                )
                            } else line
                        }
                        val updatedRes = state.budgetReservations.map {
                            if (it.id == res.id) it.copy(status = "Committed Actual") else it
                        }
                        state.copy(
                            budgetLines = updatedLines,
                            budgetReservations = updatedRes,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "BUDGET_ACTUAL_POSTED", "${res.refCode} (${res.departmentCode})", "${"%.1f".format(res.amountMlak)}M LAK")
                            ) + state.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Actual Expenditure Posted", "ບັນທຶກລາຍຈ່າຍຈິງສຳເລັດ"),
                            message = BiText("${res.refCode} moved from Reserved to Actual Expenditure cleanly.", "ບັນທຶກ ${res.refCode} ເປັນລາຍຈ່າຍຈິງສຳເລັດແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun releaseBudgetReservation(res: DemoBudgetReservation) {
        val role = _uiState.value.currentRole
        val canRelease = role in listOf(RbacRole.FINANCE_OFFICER, RbacRole.EXECUTIVE, RbacRole.DEPT_HEAD, RbacRole.SUPER_ADMIN)
        if (!canRelease) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Unauthorized", "ບໍ່ມີສິດປ່ອຍງົບຄືນ (HTTP 403)"),
                    message = BiText("Role '${role.title.en}' cannot release locked budget reservations.", "ບົດບາດ '${role.title.lo}' ບໍ່ມີສິດປ່ອຍງົບປະມານທີ່ຈອງໄວ້ຄືນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.WARNING,
                title = BiText("Release Reservation ${res.refCode}", "ປ່ອຍງົບປະມານ ${res.refCode} ຄືນ"),
                message = BiText(
                    "Release ${"%.1f".format(res.amountMlak)}M LAK lock back to ${res.departmentCode} Remaining Budget?",
                    "ຢືນຢັນປ່ອຍງົບຈອງ ${"%.1f".format(res.amountMlak)}M LAK ກັບຄືນສູ່ງົບຄົງເຫຼືອຂອງ ${res.departmentCode}?"
                ),
                confirmLabel = BiText("Release Lock", "ປ່ອຍງົບຄືນ"),
                requireComment = true,
                commentPlaceholder = BiText("Reason for release (e.g. cancelled PR)...", "ເຫດຜົນການປ່ອຍງົບຄືນ..."),
                onConfirm = { remark ->
                    _uiState.update { state ->
                        val updatedLines = state.budgetLines.map { line ->
                            if (line.id == res.budgetLineId) {
                                line.copy(reservedMlak = (line.reservedMlak - res.amountMlak).coerceAtLeast(0.0))
                            } else line
                        }
                        val updatedRes = state.budgetReservations.map {
                            if (it.id == res.id) it.copy(status = "Released") else it
                        }
                        state.copy(
                            budgetLines = updatedLines,
                            budgetReservations = updatedRes,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "BUDGET_LOCK_RELEASED", "${res.refCode} (+${"%.1f".format(res.amountMlak)}M rem)", remark)
                            ) + state.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Lock Released", "ປ່ອຍງົບປະມານຄືນສຳເລັດ"),
                            message = BiText("${"%.1f".format(res.amountMlak)}M LAK returned to ${res.departmentCode} available balance.", "ຄືນງົບ ${"%.1f".format(res.amountMlak)}M LAK ໃຫ້ ${res.departmentCode} ແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun requestBudgetTransfer(
        fromLine: DemoBudgetLine,
        toLine: DemoBudgetLine,
        amountMlak: Double,
        justification: String
    ) {
        val role = _uiState.value.currentRole
        val canTransfer = role in listOf(RbacRole.FINANCE_OFFICER, RbacRole.EXECUTIVE, RbacRole.DEPT_HEAD, RbacRole.SUPER_ADMIN)
        if (!canTransfer) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Transfer Restricted", "ບໍ່ມີສິດໂອນງົບປະມານ (HTTP 403)"),
                    message = BiText("Only Finance Officer, Dept Head, Executive, or Super Admin can initiate inter-department budget transfers.", "ສະເພາະການເງິນ, ຫົວໜ້າພະແນກ ຫຼື ຄະນະບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        if (fromLine.id == toLine.id || amountMlak <= 0.0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Invalid Transfer Request", "ຂໍ້ມູນການໂອນງົບບໍ່ຖືກຕ້ອງ"),
                    message = BiText("Choose two different departments and a positive amount in M LAK.", "ກະລຸນາເລືອກ 2 ພະແນກທີ່ຕ່າງກັນ ແລະ ຈຳນວນເງິນຫຼາຍກວ່າ 0."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        if (amountMlak > fromLine.remainingMlak) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Insufficient Source Budget (HTTP 409)", "ງົບພະແນກຕົ້ນທາງບໍ່ພຽງພໍ"),
                    message = BiText(
                        "Cannot transfer ${"%.1f".format(amountMlak)}M LAK from ${fromLine.departmentCode}; only ${"%.1f".format(fromLine.remainingMlak)}M LAK remains unencumbered.",
                        "ບໍ່ສາມາດໂອນ ${"%.1f".format(amountMlak)}M LAK ຈາກ ${fromLine.departmentCode} ໄດ້ (ຄົງເຫຼືອ ${"%.1f".format(fromLine.remainingMlak)}M LAK)."
                    ),
                    confirmLabel = BiText("Adjust Amount", "ປັບຈຳນວນເງິນ"),
                    cancelLabel = null
                )
            )
            return
        }
        val cleanReason = justification.trim().ifBlank { "Quarterly strategic reallocation" }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Execute Budget Transfer", "ຢືນຢັນການໂອນງົບປະມານ"),
                message = BiText(
                    "Reallocate ${"%.1f".format(amountMlak)}M LAK from ${fromLine.departmentCode} -> ${toLine.departmentCode} and log approval entry?",
                    "ຢືນຢັນໂອນງົບ ${"%.1f".format(amountMlak)}M LAK ຈາກ ${fromLine.departmentCode} ໄປ ${toLine.departmentCode}?"
                ),
                confirmLabel = BiText("Transfer & Audit", "ຢືນຢັນໂອນງົບ"),
                onConfirm = {
                    val refCode = "BDG-TR-2026-${(100..999).random()}"
                    val approval = DemoApprovalItem(
                        id = "ap-tr-${System.currentTimeMillis()}",
                        refCode = refCode,
                        moduleName = "Module 09 • Budget Transfer",
                        title = "Transfer ${"%.1f".format(amountMlak)}M LAK (${fromLine.departmentCode} -> ${toLine.departmentCode}): $cleanReason",
                        requester = role.userDemoName,
                        departmentCode = fromLine.departmentCode,
                        routingMode = "Parallel (ANY)",
                        currentStep = "Finance Director / Executive Review",
                        amountLabel = "${"%.1f".format(amountMlak)}M LAK",
                        status = "Pending",
                        history = listOf("Just now • Initiated by ${role.userDemoName}: $cleanReason")
                    )
                    _uiState.update { state ->
                        val updatedLines = state.budgetLines.map { line ->
                            when (line.id) {
                                fromLine.id -> line.copy(allocatedMlak = (line.allocatedMlak - amountMlak).coerceAtLeast(0.0))
                                toLine.id -> line.copy(allocatedMlak = line.allocatedMlak + amountMlak)
                                else -> line
                            }
                        }
                        state.copy(
                            budgetLines = updatedLines,
                            approvals = listOf(approval) + state.approvals,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "BUDGET_TRANSFER", "$refCode (${fromLine.departmentCode}->${toLine.departmentCode} ${"%.1f".format(amountMlak)}M)", cleanReason)
                            ) + state.auditLogs,
                            notifications = listOf(
                                DemoNotification("n-${System.currentTimeMillis()}", "Budget Transfer: $refCode", "${"%.1f".format(amountMlak)}M LAK reallocated ${fromLine.departmentCode} -> ${toLine.departmentCode}.", "Approval", "Just now", true)
                            ) + state.notifications
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Budget Reallocated", "ໂອນງົບປະມານສຳເລັດ"),
                            message = BiText("$refCode updated department allocations and routed audit record to Central Approval Inbox.", "ບັນທຶກການໂອນງົບ $refCode ແລະ ສົ່ງເຂົ້າກ່ອງອະນຸມັດແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun signDocument(
        doc: DemoDocument,
        mode: String,
        applyDigitalStamp: Boolean = true
    ) {
        val sealLabel = if (applyDigitalStamp) " + Official LHSE Digital Seal" else ""
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.APPROVAL,
                title = BiText("Apply $mode Signature", "ລົງລາຍເຊັນແບບ $mode"),
                message = BiText(
                    "Sign '${doc.docNumber}' (${doc.version})$sealLabel and bind SHA-256 QR verification token ${doc.qrHash}?",
                    "ຢືນຢັນລົງລາຍເຊັນ '${doc.docNumber}' (${doc.version}) ພ້ອມລະຫັດກວດສອບ QR ${doc.qrHash}?"
                ),
                confirmLabel = BiText("Sign & Seal", "ເຊັນ ແລະ ປະທັບຕາ"),
                onConfirm = {
                    val role = _uiState.value.currentRole
                    _uiState.update { state ->
                        val updated = state.documents.map {
                            if (it.id == doc.id) {
                                it.copy(
                                    status = "Signed & Verified",
                                    signatureType = mode,
                                    signedBy = role.userDemoName,
                                    stampApplied = applyDigitalStamp || it.stampApplied,
                                    versionNotes = it.versionNotes + "${it.version} • $mode signed by ${role.userDemoName}${if (applyDigitalStamp) " (LHSE Seal)" else ""}"
                                )
                            } else it
                        }
                        state.copy(
                            documents = updated,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "DOC_SIGNED_${mode.uppercase().replace(" ", "_")}", doc.docNumber, "QR ${doc.qrHash}")
                            ) + state.auditLogs,
                            notifications = listOf(
                                DemoNotification("n-${System.currentTimeMillis()}", "Document Signed: ${doc.docNumber}", "${doc.title} sealed with $mode signature.", "System", "Just now", true)
                            ) + state.notifications
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Document Signed & Sealed", "ເຊັນເອກະສານສຳເລັດ"),
                            message = BiText("${doc.docNumber} sealed with $mode signature and verifiable via ${doc.qrHash}.", "ເອກະສານ ${doc.docNumber} ຖືກລົງລາຍເຊັນ ແລະ ປະທັບຕາດິຈິຕອນແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun registerNewDocument(
        direction: String,
        title: String,
        departmentCode: String,
        classification: String,
        counterparty: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Document Title Required", "ກະລຸນາປ້ອນຫົວຂໍ້ເອກະສານ"),
                    message = BiText("Enter a clear subject title before reserving an official LHSE registry number.", "ກະລຸນາປ້ອນຫົວຂໍ້ເອກະສານກ່ອນອອກເລກທີທະບຽນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val role = _uiState.value.currentRole
        val dirCode = when (direction) {
            "Incoming" -> "IN"
            "Outgoing" -> "OUT"
            else -> "INT"
        }
        val seq = (230..989).random()
        val docNumber = "LHSE/$dirCode/2026-${seq.toString().padStart(4, '0')}"
        val qrHexA = (0x1000..0xFFFF).random().toString(16).uppercase()
        val qrHexB = (0x1000..0xFFFF).random().toString(16).uppercase()
        val qrHash = "QR-LHSE-$qrHexA-$qrHexB"
        val cleanCounterparty = counterparty.trim().ifBlank {
            if (direction == "Incoming") "External Ministry / Partner" else if (direction == "Outgoing") "External Recipient" else "LHSE Internal"
        }
        val initialStatus = when (direction) {
            "Incoming" -> "Registered & Routed"
            "Outgoing" -> "Pending Electronic Sign"
            else -> "Pending Review"
        }
        val newDoc = DemoDocument(
            id = "doc-${System.currentTimeMillis()}",
            docNumber = docNumber,
            direction = direction,
            title = cleanTitle,
            departmentCode = departmentCode,
            classification = classification,
            version = "v1.0",
            status = initialStatus,
            signatureType = "Unsigned",
            qrHash = qrHash,
            counterparty = cleanCounterparty,
            registeredDate = "08 Dec 2026",
            signedBy = null,
            stampApplied = direction == "Incoming",
            sha256Digest = "${qrHexA.lowercase()}${qrHexB.lowercase()}91f0c4a2...${seq}",
            versionNotes = listOf("v1.0 • Registered ($direction) by ${role.userDemoName}")
        )
        val newApproval = if (direction == "Outgoing" || classification == "Confidential") {
            DemoApprovalItem(
                id = "ap-doc-${System.currentTimeMillis()}",
                refCode = docNumber,
                moduleName = "Module 07 • E-Office Sign-Off",
                title = "$cleanTitle (DEMO)",
                requester = role.userDemoName,
                departmentCode = departmentCode,
                routingMode = "Sequential",
                currentStep = "Step 1/2: Dept Head -> Executive Signature",
                amountLabel = classification,
                status = "Pending",
                history = listOf("Just now • Registered $docNumber ($direction) & routed for signature")
            )
        } else null

        _uiState.update { cur ->
            cur.copy(
                documents = listOf(newDoc) + cur.documents,
                selectedDocumentId = newDoc.id,
                approvals = if (newApproval != null) listOf(newApproval) + cur.approvals else cur.approvals,
                auditLogs = listOf(
                    DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "DOC_REGISTERED_$dirCode", docNumber, "$classification • $qrHash")
                ) + cur.auditLogs,
                notifications = listOf(
                    DemoNotification("n-${System.currentTimeMillis()}", "Registered: $docNumber", "$direction document '$cleanTitle' assigned QR $qrHash.", "System", "Just now", true)
                ) + cur.notifications
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Document Registered", "ລົງທະບຽນເອກະສານສຳເລັດ"),
                message = BiText(
                    "Assigned $docNumber ($direction, $classification) with QR token $qrHash." +
                        if (newApproval != null) " Signature approval task routed to Central Inbox." else "",
                    "ອອກເລກທີ $docNumber ພ້ອມລະຫັດ QR $qrHash ສຳເລັດ."
                ),
                confirmLabel = BiText("Open & Sign", "ເປີດເພື່ອເຊັນ"),
                cancelLabel = BiText("Stay in Registry", "ຢູ່ໜ້າທະບຽນ"),
                onConfirm = { openDocumentDetail(newDoc.id) }
            )
        )
    }

    fun bumpDocumentVersion(doc: DemoDocument, changeNote: String) {
        val role = _uiState.value.currentRole
        val cleanNote = changeNote.trim().ifBlank { "Updated revision content" }
        val parts = doc.version.removePrefix("v").split(".")
        val major = parts.getOrNull(0)?.toIntOrNull() ?: 1
        val minor = (parts.getOrNull(1)?.toIntOrNull() ?: 0) + 1
        val nextVersion = "v$major.$minor"
        _uiState.update { cur ->
            cur.copy(
                documents = cur.documents.map {
                    if (it.id == doc.id) {
                        it.copy(
                            version = nextVersion,
                            status = "Pending Re-Sign (Updated)",
                            signatureType = "Unsigned",
                            signedBy = null,
                            versionNotes = it.versionNotes + "$nextVersion • $cleanNote (by ${role.userDemoName})"
                        )
                    } else it
                },
                auditLogs = listOf(
                    DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "DOC_VERSION_BUMP", "${doc.docNumber} -> $nextVersion", cleanNote)
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.WARNING,
                title = BiText("Version $nextVersion Created", "ສ້າງເວີຊັ່ນ $nextVersion ແລ້ວ"),
                message = BiText(
                    "Previous signature invalidated per integrity policy. Re-sign ${doc.docNumber} ($nextVersion) to seal the updated hash.",
                    "ລາຍເຊັນເກົ່າຖືກຍົກເລີກຕາມນະໂຍບາຍຄວາມຖືກຕ້ອງ. ກະລຸນາລົງລາຍເຊັນໃໝ່ສຳລັບ $nextVersion."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun logQrVerification(token: String, matchedDoc: DemoDocument?) {
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = if (matchedDoc != null) "DOC_QR_VERIFIED_OK" else "DOC_QR_VERIFY_FAILED",
                        target = matchedDoc?.docNumber ?: token,
                        scopeCheck = if (matchedDoc != null) "SHA-256 Match (${matchedDoc.version})" else "Unknown/Tampered Token"
                    )
                ) + cur.auditLogs
            )
        }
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

    fun selectEmployeeOnly(empId: String) {
        _uiState.update { it.copy(selectedEmployeeId = empId) }
    }

    fun reassignEmployeeDepartment(
        emp: DemoEmployee,
        newDepartmentCode: String,
        newPosition: String
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(RbacRole.SUPER_ADMIN, RbacRole.SYSTEM_ADMIN, RbacRole.HR_OFFICER)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Backend RBAC Blocked", "ບໍ່ມີສິດທິ (HTTP 403)"),
                    message = BiText(
                        "Role '${role.title.en}' lacks `employee.update`. Only HR Officer, System Admin, or Super Admin can reassign department/position.",
                        "ບົດບາດ '${role.title.lo}' ບໍ່ມີສິດປ່ຽນພະແນກ ຫຼື ຕຳແໜ່ງພະນັກງານ."
                    ),
                    confirmLabel = BiText("Understood", "ເຂົ້າໃຈແລ້ວ"),
                    cancelLabel = null
                )
            )
            return
        }
        val cleanPosition = newPosition.trim().ifBlank { emp.position }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Confirm Department Assignment", "ຢືນຢັນການຍ້າຍພະແນກ/ຕຳແໜ່ງ"),
                message = BiText(
                    "Assign ${emp.fullNameEn} (${emp.empCode}) from ${emp.departmentCode} to $newDepartmentCode as '$cleanPosition'?",
                    "ຢືນຢັນຍ້າຍ ${emp.fullNameLo} ຈາກ ${emp.departmentCode} ໄປພະແນກ $newDepartmentCode ຕຳແໜ່ງ '$cleanPosition'?"
                ),
                confirmLabel = BiText("Save Assignment", "ບັນທຶກການຍ້າຍ"),
                requireComment = true,
                commentPlaceholder = BiText("Official HR order / decree reference...", "ເລກທີຄຳສັ່ງ ຫຼື ເຫດຜົນການຍ້າຍ..."),
                onConfirm = { note ->
                    _uiState.update { state ->
                        val updatedEmployees = state.employees.map {
                            if (it.id == emp.id) {
                                it.copy(departmentCode = newDepartmentCode, position = cleanPosition)
                            } else it
                        }
                        state.copy(
                            employees = updatedEmployees,
                            auditLogs = listOf(
                                DemoAuditLog(
                                    id = "aud-${System.currentTimeMillis()}",
                                    timestamp = "Just now",
                                    actor = role.userDemoName,
                                    role = role.name,
                                    action = "EMPLOYEE_REASSIGN",
                                    target = "${emp.empCode} -> $newDepartmentCode ($cleanPosition)",
                                    scopeCheck = note.ifBlank { "HR Order Logged" }
                                )
                            ) + state.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Assignment Updated", "ອັບເດດພະແນກ ແລະ ຕຳແໜ່ງສຳເລັດ"),
                            message = BiText(
                                "${emp.empCode} updated to $newDepartmentCode ($cleanPosition) and synced across all 19 modules.",
                                "ອັບເດດ ${emp.empCode} ເປັນພະແນກ $newDepartmentCode ແລະ ບັນທຶກ Audit ແລ້ວ."
                            ),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun submitLeaveRequest(
        leaveTypeCode: String,
        startDate: String,
        endDate: String,
        days: Double,
        reason: String
    ) {
        val state = _uiState.value
        val balance = state.leaveBalances.firstOrNull { it.code == leaveTypeCode } ?: return
        if (days <= 0.0 || startDate.isBlank() || endDate.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Invalid Leave Request", "ຂໍ້ມູນການລາພັກບໍ່ຖືກຕ້ອງ"),
                    message = BiText("Provide valid start/end dates and duration greater than 0.5 days.", "ກະລຸນາປ້ອນວັນທີ ແລະ ຈຳນວນວັນລາພັກໃຫ້ຄົບຖ້ວນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        if (days > balance.remainingDays) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Insufficient Leave Balance", "ວັນລາພັກຄົງເຫຼືອບໍ່ພຽງພໍ"),
                    message = BiText(
                        "Requested ${days}d exceeds remaining ${balance.remainingDays}d for ${balance.nameEn}.",
                        "ຈຳນວນຂໍລາ ${days} ວັນ ເກີນຍອດຄົງເຫຼືອ ${balance.remainingDays} ວັນ ຂອງ ${balance.nameLo}."
                    ),
                    confirmLabel = BiText("Adjust Days", "ປັບຈຳນວນວັນ"),
                    cancelLabel = null
                )
            )
            return
        }
        val cleanReason = reason.trim().ifBlank { "Scheduled personal/official leave" }
        val role = state.currentRole
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Submit ${balance.nameEn}", "ຢືນຢັນສົ່ງຄຳຮ້ອງ ${balance.nameLo}"),
                message = BiText(
                    "Route ${days}d (${startDate} – ${endDate}) to Dept Head -> HR Officer via Central Workflow Engine?",
                    "ສົ່ງຄຳຮ້ອງລາ ${days} ວັນ (${startDate} – ${endDate}) ຜ່ານຫົວໜ້າພະແນກ ແລະ HR?"
                ),
                confirmLabel = BiText("Submit Request", "ສົ່ງຄຳຮ້ອງ"),
                onConfirm = {
                    val refCode = "LV-2026-${(1000..9999).random()}"
                    val newReq = DemoLeaveRequest(
                        id = "lv-${System.currentTimeMillis()}",
                        empName = role.userDemoName,
                        departmentCode = "OPS-IT",
                        leaveType = balance.nameEn,
                        dateRange = "$startDate – $endDate",
                        days = days,
                        status = "Pending",
                        approverStep = "Step 1/2: Dept Head ($refCode)"
                    )
                    val newApproval = DemoApprovalItem(
                        id = "ap-lv-${System.currentTimeMillis()}",
                        refCode = refCode,
                        moduleName = "Module 05 • Leave Request",
                        title = "${balance.nameEn} (${days}d): $cleanReason",
                        requester = role.userDemoName,
                        departmentCode = "OPS-IT",
                        routingMode = "Sequential",
                        currentStep = "Step 1/2: Department Head Review",
                        amountLabel = "${days} days",
                        status = "Pending",
                        history = listOf("Just now • Submitted by ${role.userDemoName} ($cleanReason)")
                    )
                    _uiState.update { cur ->
                        cur.copy(
                            leaveRequests = listOf(newReq) + cur.leaveRequests,
                            leaveBalances = cur.leaveBalances.map {
                                if (it.code == leaveTypeCode) it.copy(pendingDays = it.pendingDays + days) else it
                            },
                            approvals = listOf(newApproval) + cur.approvals,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "LEAVE_SUBMIT", "$refCode (${days}d ${balance.code})", "Balance Verified")
                            ) + cur.auditLogs,
                            notifications = listOf(
                                DemoNotification("n-${System.currentTimeMillis()}", "Leave Routed: $refCode", "${balance.nameEn} (${days}d) sent to Dept Head approval.", "Approval", "Just now", true)
                            ) + cur.notifications
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Leave Request Routed", "ສົ່ງຄຳຮ້ອງລາພັກສຳເລັດ"),
                            message = BiText("$refCode created, ${days}d moved to Pending balance, and Workflow approval task spawned.", "ສ້າງ $refCode ແລະ ສົ່ງເຂົ້າກ່ອງອະນຸມັດແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun submitOvertimeRequest(
        workDate: String,
        timeRange: String,
        hours: Double,
        rateLabel: String,
        reason: String
    ) {
        if (hours <= 0.0 || reason.trim().isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Justification Required", "ກະລຸນາປ້ອນເຫດຜົນການເຮັດວຽກລ່ວງເວລາ"),
                    message = BiText("Enter task justification and overtime hours (outside 08:00–16:00 core shift).", "ກະລຸນາລະບຸເຫດຜົນ ແລະ ຈຳນວນຊົ່ວໂມງລ່ວງເວລາ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val role = _uiState.value.currentRole
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Submit Overtime Claim", "ຢືນຢັນຄຳຮ້ອງລ່ວງເວລາ (OT)"),
                message = BiText(
                    "Submit ${hours}h ($rateLabel) on $workDate ($timeRange) for Dept Head + HR verification (feeds Module 06 Payroll)?",
                    "ຢືນຢັນສົ່ງຄຳຮ້ອງ OT ${hours} ຊົ່ວໂມງ ($rateLabel) ວັນທີ $workDate?"
                ),
                confirmLabel = BiText("Submit OT", "ສົ່ງຄຳຮ້ອງ OT"),
                onConfirm = {
                    val refCode = "OT-2026-${(1000..9999).random()}"
                    val newOt = DemoOvertimeRequest(
                        id = "ot-${System.currentTimeMillis()}",
                        refCode = refCode,
                        empName = role.userDemoName,
                        departmentCode = "OPS-IT",
                        workDate = workDate,
                        timeRange = timeRange,
                        hours = hours,
                        rateLabel = rateLabel,
                        reason = reason.trim(),
                        status = "Pending",
                        approverStep = "Step 1/2: Dept Head -> HR Payroll Verification"
                    )
                    val newApproval = DemoApprovalItem(
                        id = "ap-ot-${System.currentTimeMillis()}",
                        refCode = refCode,
                        moduleName = "Module 05 • Overtime Claim",
                        title = "OT ${hours}h ($rateLabel): ${reason.trim()}",
                        requester = role.userDemoName,
                        departmentCode = "OPS-IT",
                        routingMode = "Sequential",
                        currentStep = "Step 1/2: Dept Head Approval",
                        amountLabel = "${hours} hrs",
                        status = "Pending",
                        history = listOf("Just now • OT Claim $workDate ($timeRange)")
                    )
                    _uiState.update { cur ->
                        cur.copy(
                            overtimeRequests = listOf(newOt) + cur.overtimeRequests,
                            approvals = listOf(newApproval) + cur.approvals,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "OVERTIME_SUBMIT", "$refCode (${hours}h $rateLabel)", "Shift 08:00-16:00 Check")
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Overtime Request Submitted", "ສົ່ງຄຳຮ້ອງ OT ສຳເລັດ"),
                            message = BiText("$refCode routed to Approval Inbox and linked to Payroll calculation.", "ສົ່ງ $refCode ເຂົ້າຂັ້ນຕອນອະນຸມັດ ແລະ ເຊື່ອມຕໍ່ເງິນເດືອນແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun submitPerformanceEvaluation(
        emp: DemoEmployee,
        period: String,
        kpiScore: Int,
        competencyScore: Int,
        attendanceScore: Int,
        note: String
    ) {
        val role = _uiState.value.currentRole
        val canEvaluate = role in listOf(RbacRole.SUPER_ADMIN, RbacRole.EXECUTIVE, RbacRole.DEPT_HEAD, RbacRole.HR_OFFICER)
        if (!canEvaluate) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Evaluation Restricted", "ບໍ່ມີສິດປະເມີນຜົນງານ (HTTP 403)"),
                    message = BiText(
                        "Role '${role.title.en}' lacks `hr.evaluate`. Only Dept Head, HR Officer, Executive, or Super Admin can submit KPI evaluations.",
                        "ບົດບາດ '${role.title.lo}' ບໍ່ມີສິດບັນທຶກຄະແນນປະເມີນ KPI."
                    ),
                    confirmLabel = BiText("Understood", "ເຂົ້າໃຈແລ້ວ"),
                    cancelLabel = null
                )
            )
            return
        }
        val weighted = (kpiScore * 0.50) + (competencyScore * 0.30) + (attendanceScore * 0.20)
        val rounded = (weighted * 10.0).roundToInt() / 10.0
        val ratingBand = when {
            rounded >= 90.0 -> "A+ Outstanding"
            rounded >= 80.0 -> "A Exceeds"
            rounded >= 70.0 -> "B+ Meets"
            rounded >= 60.0 -> "B Developing"
            else -> "C Improvement Needed"
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.APPROVAL,
                title = BiText("Finalize KPI Evaluation", "ຢືນຢັນຄະແນນປະເມີນຜົນງານ"),
                message = BiText(
                    "Record $period score $rounded / 100 ($ratingBand) for ${emp.fullNameEn}?",
                    "ຢືນຢັນບັນທຶກຄະແນນ $rounded / 100 ($ratingBand) ໃຫ້ ${emp.fullNameLo}?"
                ),
                confirmLabel = BiText("Save Evaluation", "ບັນທຶກຜົນປະເມີນ"),
                onConfirm = {
                    val eval = DemoPerformanceEval(
                        id = "ev-${System.currentTimeMillis()}",
                        empCode = emp.empCode,
                        empName = emp.fullNameEn,
                        departmentCode = emp.departmentCode,
                        period = period,
                        kpiScore = kpiScore,
                        competencyScore = competencyScore,
                        attendanceScore = attendanceScore,
                        finalScore = rounded,
                        ratingBand = ratingBand,
                        status = "Finalized",
                        reviewerNote = note.trim().ifBlank { "Evaluated by ${role.title.en}" }
                    )
                    _uiState.update { cur ->
                        cur.copy(
                            performanceEvals = listOf(eval) + cur.performanceEvals.filterNot { it.empCode == emp.empCode && it.period == period },
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "KPI_EVAL_SAVED", "${emp.empCode} ($period): $rounded", ratingBand)
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Evaluation Saved", "ບັນທຶກຜົນປະເມີນສຳເລັດ"),
                            message = BiText("${emp.fullNameEn} scored $rounded ($ratingBand) for $period and logged to HR Records.", "ບັນທຶກຜົນປະເມີນ $rounded ($ratingBand) ສຳເລັດ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun togglePayrollComponentActive(component: DemoPayrollComponent) {
        val role = _uiState.value.currentRole
        val canManage = role in listOf(RbacRole.FINANCE_OFFICER, RbacRole.HR_OFFICER, RbacRole.SUPER_ADMIN)
        if (!canManage) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Payroll Manage Required", "ບໍ່ມີສິດແກ້ໄຂໂຄງສ້າງເງິນເດືອນ (HTTP 403)"),
                    message = BiText(
                        "Role '${role.title.en}' lacks `payroll.manage`. Only Finance Officer, HR Officer, or Super Admin can modify salary components.",
                        "ບົດບາດ '${role.title.lo}' ບໍ່ມີສິດປັບປ່ຽນອົງປະກອບເງິນເດືອນ."
                    ),
                    confirmLabel = BiText("Understood", "ເຂົ້າໃຈແລ້ວ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextActive = !component.active
        _uiState.update { cur ->
            cur.copy(
                payrollComponents = cur.payrollComponents.map {
                    if (it.id == component.id) it.copy(active = nextActive) else it
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = if (nextActive) "PAYROLL_COMP_ENABLED" else "PAYROLL_COMP_DISABLED",
                        target = "${component.code} • ${component.nameEn}",
                        scopeCheck = "Payroll Confidentiality Scope"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun addPayrollComponent(
        nameEn: String,
        category: PayrollComponentCategory,
        rule: String,
        amountMlak: Double,
        taxable: Boolean
    ) {
        val role = _uiState.value.currentRole
        val canManage = role in listOf(RbacRole.FINANCE_OFFICER, RbacRole.HR_OFFICER, RbacRole.SUPER_ADMIN)
        if (!canManage) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Payroll Manage Required", "ບໍ່ມີສິດເພີ່ມອົງປະກອບເງິນເດືອນ (HTTP 403)"),
                    message = BiText(
                        "Role '${role.title.en}' lacks `payroll.manage`. Switch to Finance Officer, HR Officer, or Super Admin.",
                        "ບົດບາດ '${role.title.lo}' ບໍ່ມີສິດເພີ່ມອົງປະກອບເງິນເດືອນ."
                    ),
                    confirmLabel = BiText("Understood", "ເຂົ້າໃຈແລ້ວ"),
                    cancelLabel = null
                )
            )
            return
        }
        val cleanName = nameEn.trim()
        if (cleanName.isBlank() || amountMlak <= 0.0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Invalid Component", "ຂໍ້ມູນອົງປະກອບບໍ່ຄົບຖ້ວນ"),
                    message = BiText("Provide a component name and positive amount in Million LAK.", "ກະລຸນາປ້ອນຊື່ອົງປະກອບ ແລະ ຈຳນວນເງິນ (ລ້ານກີບ) ໃຫ້ຖືກຕ້ອງ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val prefix = if (category == PayrollComponentCategory.ALLOWANCE) "ALW" else "DED"
        val code = "$prefix-${(100..999).random()}"
        val newComp = DemoPayrollComponent(
            id = "pc-${System.currentTimeMillis()}",
            code = code,
            nameEn = cleanName,
            nameLo = "$cleanName (DEMO)",
            category = category,
            calculationRule = rule.trim().ifBlank { "Fixed Monthly Component" },
            defaultAmountMlak = (amountMlak * 100.0).roundToInt() / 100.0,
            taxable = taxable,
            sourceModule = "Module 06 • Custom Policy",
            active = true
        )
        _uiState.update { cur ->
            cur.copy(
                payrollComponents = listOf(newComp) + cur.payrollComponents,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "PAYROLL_COMP_CREATED",
                        target = "$code • $cleanName (${newComp.defaultAmountMlak}M LAK)",
                        scopeCheck = if (taxable) "Taxable" else "Non-Taxable"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Component Added", "ເພີ່ມອົງປະກອບເງິນເດືອນສຳເລັດ"),
                message = BiText("$code ($cleanName) saved to active LHSE payroll rules and audited.", "ບັນທຶກ $code ($cleanName) ເຂົ້າລະບົບເງິນເດືອນແລ້ວ."),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun runMonthlyPayrollBatch(period: String) {
        val role = _uiState.value.currentRole
        val canRun = role in listOf(RbacRole.FINANCE_OFFICER, RbacRole.HR_OFFICER, RbacRole.SUPER_ADMIN)
        if (!canRun) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Batch Execution Restricted", "ບໍ່ມີສິດປະມວນຜົນເງິນເດືອນ (HTTP 403)"),
                    message = BiText(
                        "Only Finance Officer, HR Officer, or Super Admin can lock and route the monthly payroll batch.",
                        "ສະເພາະພະນັກງານການເງິນ, HR ຫຼື Super Admin ເທົ່ານັ້ນທີ່ສາມາດປະມວນຜົນເງິນເດືອນໄດ້."
                    ),
                    confirmLabel = BiText("Understood", "ເຂົ້າໃຈແລ້ວ"),
                    cancelLabel = null
                )
            )
            return
        }
        val periodSlips = _uiState.value.payslips.filter { it.period == period }
        val totalNet = periodSlips.sumOf { it.netPayMlak }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Lock & Route $period Payroll Batch", "ຢືນຢັນປະມວນຜົນເງິນເດືອນ $period"),
                message = BiText(
                    "Lock ${periodSlips.size} DEMO payslips (Net ${"%.2f".format(totalNet)}M LAK) with Module 04 attendance + Module 05 OT, and route to Executive Parallel Sign-Off?",
                    "ຢືນຢັນລັອກໃບເງິນເດືອນທົດລອງ ${periodSlips.size} ລາຍການ (ຍອດສຸດທິ ${"%.2f".format(totalNet)}M LAK) ແລະ ສົ່ງຂໍອະນຸມັດຈາກຄະນະບໍລິຫານ?"
                ),
                confirmLabel = BiText("Lock & Route", "ລັອກ ແລະ ສົ່ງອະນຸມັດ"),
                onConfirm = {
                    val refCode = "PAY-RUN-$period"
                    val approval = DemoApprovalItem(
                        id = "ap-pay-${System.currentTimeMillis()}",
                        refCode = refCode,
                        moduleName = "Module 06 • Payroll Batch",
                        title = "Monthly Payroll Disbursement $period (${periodSlips.size} DEMO slips)",
                        requester = role.userDemoName,
                        departmentCode = "FIN-BDG",
                        routingMode = "Parallel (ALL)",
                        currentStep = "Finance Director + Managing Director Sign-Off",
                        amountLabel = "${"%.2f".format(totalNet)}M LAK",
                        status = "Pending",
                        history = listOf("Just now • Attendance + OT locked & routed by ${role.userDemoName}")
                    )
                    _uiState.update { cur ->
                        cur.copy(
                            payrollCycleStatus = "Pending Executive Sign-Off ($period)",
                            payslips = cur.payslips.map {
                                if (it.period == period && it.status == "Calculated") it.copy(status = "Pending Approval") else it
                            },
                            approvals = listOf(approval) + cur.approvals.filterNot { it.refCode == refCode },
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "PAYROLL_BATCH_LOCKED", "$refCode (${"%.2f".format(totalNet)}M LAK)", "Confidential AES-256")
                            ) + cur.auditLogs,
                            notifications = listOf(
                                DemoNotification("n-${System.currentTimeMillis()}", "Payroll Batch Routed: $refCode", "Net ${"%.2f".format(totalNet)}M LAK awaiting Executive sign-off.", "Approval", "Just now", true)
                            ) + cur.notifications
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Payroll Batch Routed", "ສົ່ງຊຸດເງິນເດືອນຂໍອະນຸມັດແລ້ວ"),
                            message = BiText("$refCode locked and sent to Central Approval Inbox. Immutable audit log recorded.", "ສົ່ງ $refCode ເຂົ້າກ່ອງອະນຸມັດລວມສູນແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun sendPayslipEmail(slip: DemoPayslip) {
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "PAYSLIP_ENCRYPTED_DISPATCH",
                        target = "${slip.slipNumber} (${slip.empCode})",
                        scopeCheck = "Password-Protected PDF"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Encrypted Payslip Sent (DEMO)", "ສົ່ງໃບເງິນເດືອນເຂົ້າລະຫັດແລ້ວ"),
                message = BiText(
                    "Dispatched password-protected PDF ${slip.slipNumber} (${slip.period}) to ${slip.empNameEn}'s LHSE email with QR seal ${slip.qrVerificationHash}.",
                    "ສົ່ງໃບເງິນເດືອນ ${slip.slipNumber} ແບບເຂົ້າລະຫັດໄປຫາອີເມວຂອງ ${slip.empNameLo} ແລ້ວ."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun createPurchaseRequisition(
        title: String,
        departmentCode: String,
        estimatedMlak: Double,
        lockBudgetNow: Boolean
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank() || estimatedMlak <= 0.0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Invalid Purchase Requisition", "ຂໍ້ມູນໃບຂໍຈັດຊື້ບໍ່ຄົບຖ້ວນ"),
                    message = BiText("Provide a requisition title and positive estimated budget in M LAK.", "ກະລຸນາປ້ອນຊື່ລາຍການຈັດຊື້ ແລະ ງົບປະມານຄາດຄະເນຫຼາຍກວ່າ 0."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val state = _uiState.value
        val budgetLine = state.budgetLines.firstOrNull { it.departmentCode == departmentCode }
        if (lockBudgetNow && budgetLine != null && estimatedMlak > budgetLine.remainingMlak) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Budget Overspend Blocked (HTTP 409)", "ງົບປະມານພະແນກບໍ່ພຽງພໍ (HTTP 409)"),
                    message = BiText(
                        "PR estimate ${"%.1f".format(estimatedMlak)}M LAK exceeds remaining ${"%.1f".format(budgetLine.remainingMlak)}M LAK in $departmentCode.",
                        "ຍອດຂໍຈັດຊື້ ${"%.1f".format(estimatedMlak)}M LAK ເກີນງົບຄົງເຫຼືອ ${"%.1f".format(budgetLine.remainingMlak)}M LAK ໃນ $departmentCode."
                    ),
                    confirmLabel = BiText("Adjust Estimate", "ປັບງົບຄາດຄະເນ"),
                    cancelLabel = null
                )
            )
            return
        }
        val role = state.currentRole
        val prNumber = "PR-2026-${(210..899).random()}"
        val newPr = DemoProcurementReq(
            id = "pr-${System.currentTimeMillis()}",
            prNumber = prNumber,
            title = cleanTitle,
            departmentCode = departmentCode,
            estimatedMlak = estimatedMlak,
            stage = if (lockBudgetNow) "RFQ" else "Requisition",
            budgetReserved = lockBudgetNow,
            supplierSelected = "Pending Quotations"
        )
        val newApproval = DemoApprovalItem(
            id = "ap-pr-${System.currentTimeMillis()}",
            refCode = prNumber,
            moduleName = "Module 10 • Purchase Requisition",
            title = "$cleanTitle (DEMO)",
            requester = role.userDemoName,
            departmentCode = departmentCode,
            routingMode = "Sequential",
            currentStep = "Step 1/3: Dept Head -> Finance Budget Control",
            amountLabel = "${"%.1f".format(estimatedMlak)}M LAK",
            status = "Pending",
            history = listOf("Just now • Created $prNumber by ${role.userDemoName}")
        )
        val newRes = if (lockBudgetNow && budgetLine != null) {
            DemoBudgetReservation(
                id = "res-pr-${System.currentTimeMillis()}",
                refCode = prNumber,
                budgetLineId = budgetLine.id,
                departmentCode = departmentCode,
                purpose = "$cleanTitle (PR Budget Lock)",
                amountMlak = estimatedMlak,
                status = "Reserved (Locked)",
                createdBy = role.userDemoName,
                createdAt = "Just now"
            )
        } else null

        _uiState.update { cur ->
            val updatedBudget = if (lockBudgetNow && budgetLine != null) {
                cur.budgetLines.map { if (it.id == budgetLine.id) it.copy(reservedMlak = it.reservedMlak + estimatedMlak) else it }
            } else cur.budgetLines
            cur.copy(
                procurements = listOf(newPr) + cur.procurements,
                budgetLines = updatedBudget,
                budgetReservations = if (newRes != null) listOf(newRes) + cur.budgetReservations else cur.budgetReservations,
                approvals = listOf(newApproval) + cur.approvals,
                auditLogs = listOf(
                    DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "PR_CREATED", "$prNumber ($departmentCode • ${"%.1f".format(estimatedMlak)}M)", if (lockBudgetNow) "Budget Locked" else "Pending Lock")
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Requisition $prNumber Created", "ສ້າງໃບຂໍຈັດຊື້ $prNumber ສຳເລັດ"),
                message = BiText(
                    "$prNumber added to Procurement pipeline" +
                        if (lockBudgetNow) " with Module 09 atomic budget lock (${"%.1f".format(estimatedMlak)}M LAK)." else " and routed for Dept Head approval.",
                    "ສ້າງ $prNumber ສຳເລັດແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun submitSupplierQuote(
        prNumber: String,
        supplierName: String,
        quotedMlak: Double,
        deliveryDays: Int,
        technicalScore: Int
    ) {
        val cleanSupplier = supplierName.trim()
        if (cleanSupplier.isBlank() || quotedMlak <= 0.0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Invalid Quotation", "ຂໍ້ມູນໃບສະເໜີລາຄາບໍ່ຄົບຖ້ວນ"),
                    message = BiText("Provide supplier name and a valid quoted price in M LAK.", "ກະລຸນາປ້ອນຊື່ຜູ້ສະໜອງ ແລະ ລາຄາສະເໜີໃຫ້ຖືກຕ້ອງ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val state = _uiState.value
        val pr = state.procurements.firstOrNull { it.prNumber == prNumber }
        val est = pr?.estimatedMlak ?: quotedMlak
        val commercialScore = (100 - (((quotedMlak - est * 0.9) / est.coerceAtLeast(1.0)) * 60.0).roundToInt()).coerceIn(60, 99)
        val role = state.currentRole
        val quoteRef = "RFQ-${prNumber.takeLast(3)}-${('D'..'Z').random()}"
        val newQuote = DemoSupplierQuote(
            id = "qt-${System.currentTimeMillis()}",
            prNumber = prNumber,
            supplierName = "$cleanSupplier (DEMO)",
            quoteRef = quoteRef,
            quotedMlak = quotedMlak,
            deliveryDays = deliveryDays.coerceAtLeast(1),
            warrantyMonths = 24,
            technicalScore = technicalScore.coerceIn(50, 100),
            commercialScore = commercialScore,
            compliancePassed = true,
            selected = false
        )
        _uiState.update { cur ->
            val updatedQuotes = listOf(newQuote) + cur.supplierQuotes
            val quoteCountForPr = updatedQuotes.count { it.prNumber == prNumber }
            val updatedPrs = cur.procurements.map { item ->
                if (item.prNumber == prNumber && item.stage in listOf("Requisition", "RFQ")) {
                    item.copy(stage = if (quoteCountForPr >= 2) "Comparison" else "RFQ")
                } else item
            }
            cur.copy(
                supplierQuotes = updatedQuotes,
                procurements = updatedPrs,
                auditLogs = listOf(
                    DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "RFQ_QUOTE_RECORDED", "$quoteRef • $prNumber (${"%.1f".format(quotedMlak)}M)", "Weighted ${"%.1f".format(newQuote.weightedScore)}")
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Quotation Recorded", "ບັນທຶກໃບສະເໜີລາຄາສຳເລັດ"),
                message = BiText("$quoteRef from $cleanSupplier (${"%.1f".format(quotedMlak)}M LAK) added to comparison matrix.", "ເພີ່ມໃບສະເໜີລາຄາ $quoteRef ເຂົ້າຕາຕະລາງປຽບທຽບແລ້ວ."),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun selectWinningQuoteAndIssuePo(quote: DemoSupplierQuote) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(RbacRole.PROCUREMENT_OFFICER, RbacRole.FINANCE_OFFICER, RbacRole.EXECUTIVE, RbacRole.SUPER_ADMIN)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Procurement Award Restricted", "ບໍ່ມີສິດອະນຸມັດເລືອກຜູ້ສະໜອງ (HTTP 403)"),
                    message = BiText("Only Procurement Officer, Finance Officer, Executive, or Super Admin can award a supplier and issue a PO.", "ສະເພາະພະນັກງານຈັດຊື້, ການເງິນ ຫຼື ຄະນະບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("Understood", "ເຂົ້າໃຈແລ້ວ"),
                    cancelLabel = null
                )
            )
            return
        }
        val pr = _uiState.value.procurements.firstOrNull { it.prNumber == quote.prNumber }
        val prTitle = pr?.title ?: "Procurement Award ${quote.prNumber}"
        val deptCode = pr?.departmentCode ?: "PRC-FLT"

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.APPROVAL,
                title = BiText("Award & Issue PO for ${quote.prNumber}", "ເລືອກຜູ້ສະໜອງ ແລະ ອອກໃບສັ່ງຊື້ (PO)"),
                message = BiText(
                    "Award '${quote.supplierName}' at ${"%.1f".format(quote.quotedMlak)}M LAK (Score ${"%.1f".format(quote.weightedScore)}/100) and issue Purchase Order linked to existing Module 09 budget lock (zero duplicate reservation)?",
                    "ຢືນຢັນເລືອກ '${quote.supplierName}' (${"%.1f".format(quote.quotedMlak)}M LAK) ແລະ ອອກໃບສັ່ງຊື້ PO ໂດຍໃຊ້ງົບທີ່ຈອງໄວ້ແລ້ວ?"
                ),
                confirmLabel = BiText("Issue PO", "ອອກໃບສັ່ງຊື້ PO"),
                onConfirm = {
                    val poNumber = "PO-2026-${(120..999).random()}"
                    val newPo = DemoPurchaseOrder(
                        id = "po-${System.currentTimeMillis()}",
                        poNumber = poNumber,
                        prNumber = quote.prNumber,
                        supplierName = quote.supplierName,
                        departmentCode = deptCode,
                        title = prTitle,
                        amountMlak = quote.quotedMlak,
                        budgetLockRef = "RES-${quote.prNumber} (Zero Dupe)",
                        deliveryDeadline = "${quote.deliveryDays} days from issue",
                        status = "PO Issued",
                        goodsReceiptNote = null
                    )
                    val poApproval = DemoApprovalItem(
                        id = "ap-po-${System.currentTimeMillis()}",
                        refCode = poNumber,
                        moduleName = "Module 10 • Purchase Order",
                        title = "PO $poNumber • ${quote.supplierName} ($prTitle)",
                        requester = role.userDemoName,
                        departmentCode = deptCode,
                        routingMode = "Parallel (ALL)",
                        currentStep = "Finance + Executive Final Sign-Off",
                        amountLabel = "${"%.1f".format(quote.quotedMlak)}M LAK",
                        status = "Pending",
                        history = listOf("Just now • Awarded via ${quote.quoteRef} (Score ${"%.1f".format(quote.weightedScore)})")
                    )
                    _uiState.update { cur ->
                        cur.copy(
                            supplierQuotes = cur.supplierQuotes.map { q ->
                                if (q.prNumber == quote.prNumber) q.copy(selected = q.id == quote.id) else q
                            },
                            procurements = cur.procurements.map { item ->
                                if (item.prNumber == quote.prNumber) {
                                    item.copy(stage = "PO Issued", supplierSelected = quote.supplierName, budgetReserved = true)
                                } else item
                            },
                            purchaseOrders = listOf(newPo) + cur.purchaseOrders.filterNot { it.prNumber == quote.prNumber },
                            approvals = listOf(poApproval) + cur.approvals,
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "PO_ISSUED", "$poNumber -> ${quote.supplierName} (${"%.1f".format(quote.quotedMlak)}M)", "Linked ${quote.prNumber} Lock")
                            ) + cur.auditLogs,
                            notifications = listOf(
                                DemoNotification("n-${System.currentTimeMillis()}", "PO Issued: $poNumber", "Awarded ${quote.supplierName} (${"%.1f".format(quote.quotedMlak)}M LAK).", "Approval", "Just now", true)
                            ) + cur.notifications
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("$poNumber Issued", "ອອກໃບສັ່ງຊື້ $poNumber ສຳເລັດ"),
                            message = BiText("$poNumber linked to existing budget lock without double-reservation and added to Orders tab.", "ອອກ $poNumber ເຊື່ອມຕໍ່ງົບທີ່ຈອງໄວ້ແລ້ວ (ບໍ່ຈອງຊ້ຳ)."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun confirmGoodsReceipt(po: DemoPurchaseOrder) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(RbacRole.PROCUREMENT_OFFICER, RbacRole.DEPT_HEAD, RbacRole.EXECUTIVE, RbacRole.SUPER_ADMIN)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • GRN Restricted", "ບໍ່ມີສິດຢືນຢັນຮັບສິນຄ້າ (HTTP 403)"),
                    message = BiText("Only Procurement Officer, Dept Head, Executive, or Super Admin can issue a Goods Receipt Note.", "ສະເພາະພະນັກງານຈັດຊື້ ຫຼື ຫົວໜ້າພະແນກເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Confirm Goods Receipt (${po.poNumber})", "ຢືນຢັນການຮັບສິນຄ້າ (${po.poNumber})"),
                message = BiText("Inspect delivery from ${po.supplierName} and issue official GRN?", "ຢືນຢັນກວດຮັບສິນຄ້າຈາກ ${po.supplierName} ແລະ ອອກໃບຮັບສິນຄ້າ GRN?"),
                confirmLabel = BiText("Issue GRN", "ຢືນຢັນຮັບສິນຄ້າ"),
                requireComment = true,
                commentPlaceholder = BiText("Inspection remark (e.g. All items verified intact)...", "ໝາຍເຫດການກວດຮັບສິນຄ້າ..."),
                onConfirm = { remark ->
                    val grnCode = "GRN-2026-${(1000..9999).random()}"
                    _uiState.update { cur ->
                        cur.copy(
                            purchaseOrders = cur.purchaseOrders.map {
                                if (it.id == po.id) it.copy(status = "Goods Received", goodsReceiptNote = "$grnCode • $remark") else it
                            },
                            procurements = cur.procurements.map {
                                if (it.prNumber == po.prNumber) it.copy(stage = "Goods Receipt") else it
                            },
                            auditLogs = listOf(
                                DemoAuditLog("aud-${System.currentTimeMillis()}", "Just now", role.userDemoName, role.name, "GOODS_RECEIPT_ISSUED", "$grnCode (${po.poNumber})", remark)
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Goods Received ($grnCode)", "ຢືນຢັນຮັບສິນຄ້າສຳເລັດ"),
                            message = BiText("${po.poNumber} completed with $grnCode. Ready for Module 09 actual expenditure & Module 13 Asset tagging.", "ອອກ $grnCode ສຳເລັດແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    // -------------------------------------------------------------------------
    // MODULE 13: ASSET MANAGEMENT (REGISTRY, TAGGING, CUSTODY, DEPRECIATION)
    // -------------------------------------------------------------------------
    fun registerAsset(
        name: String,
        category: String,
        departmentCode: String,
        custodian: String,
        location: String,
        costMlak: Double,
        usefulLifeYears: Int,
        tags: List<String>
    ) {
        val role = _uiState.value.currentRole
        val cleanName = name.trim()
        val cleanCustodian = custodian.trim().ifBlank { role.userDemoName }
        val cleanLocation = location.trim().ifBlank { "LHSE HQ Vientiane" }
        val safeLife = usefulLifeYears.coerceIn(1, 30)

        if (cleanName.isBlank() || costMlak <= 0.0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Invalid Asset Entry", "ຂໍ້ມູນຊັບສິນບໍ່ຄົບຖ້ວນ"),
                    message = BiText("Please enter an asset description and a positive acquisition cost in M LAK.", "ກະລຸນາປ້ອນຊື່ຊັບສິນ ແລະ ມູນຄ່າຊື້ທີ່ຖືກຕ້ອງ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val allowed = role in listOf(
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FINANCE_OFFICER,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Asset Registration Restricted", "ບໍ່ມີສິດລົງທະບຽນຊັບສິນ (HTTP 403)"),
                    message = BiText("Only Procurement, Finance, Dept Head, Executive, or Super Admin can capitalize new assets.", "ສະເພາະພະນັກງານຈັດຊື້, ການເງິນ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val num = (1000..9999).random()
        val tagCode = "LHSE-AST-$num"
        val cleanTags = tags.map { it.trim().removePrefix("#") }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .ifEmpty { listOf("Capitalized", departmentCode) }

        val newAsset = DemoAssetItem(
            id = "as-${System.currentTimeMillis()}",
            assetTag = tagCode,
            name = cleanName,
            category = category,
            assignedTo = cleanCustodian,
            departmentCode = departmentCode,
            bookValueMlak = costMlak,
            status = "In Use",
            purchaseCostMlak = costMlak,
            usefulLifeYears = safeLife,
            accumulatedDepMlak = 0.0,
            acquisitionDate = "2026-12-08",
            location = cleanLocation,
            serialNumber = "SN-LHSE-26-$num",
            tags = cleanTags
        )

        val initialCustody = DemoAssetAssignmentLog(
            id = "asg-${System.currentTimeMillis()}",
            assetTag = tagCode,
            assetName = cleanName,
            fromCustodian = "Procurement Central Store",
            toCustodian = cleanCustodian,
            departmentCode = departmentCode,
            location = cleanLocation,
            transferDate = "2026-12-08",
            status = "Active Custody",
            note = "Capitalized & tagged into Module 13 Asset Registry"
        )

        _uiState.update { cur ->
            cur.copy(
                assets = listOf(newAsset) + cur.assets,
                assetAssignments = listOf(initialCustody) + cur.assetAssignments,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ASSET_REGISTERED",
                        target = "$tagCode • $cleanName",
                        scopeCheck = "Cost ${"%.1f".format(costMlak)}M LAK • ${safeLife}y SL"
                    )
                ) + cur.auditLogs,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Asset Capitalized: $tagCode",
                        body = "$cleanName assigned to $cleanCustodian ($departmentCode).",
                        channel = "System",
                        timestamp = "Just now",
                        unread = true
                    )
                ) + cur.notifications
            )
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Asset Registered ($tagCode)", "ລົງທະບຽນຊັບສິນສຳເລັດ"),
                message = BiText("$cleanName capitalized at ${"%.1f".format(costMlak)}M LAK (${safeLife}-yr straight-line) under $cleanCustodian.", "ລົງທະບຽນ $cleanName ມູນຄ່າ ${"%.1f".format(costMlak)}M LAK ສຳເລັດ."),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun addTagToAsset(asset: DemoAssetItem, rawTag: String) {
        val cleaned = rawTag.trim().removePrefix("#").trim()
        if (cleaned.isBlank()) return
        if (asset.tags.any { it.equals(cleaned, ignoreCase = true) }) return

        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                assets = cur.assets.map { item ->
                    if (item.id == asset.id) item.copy(tags = item.tags + cleaned) else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ASSET_TAG_ADDED",
                        target = "${asset.assetTag} -> #$cleaned",
                        scopeCheck = "Tagging Taxonomy Updated"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun removeTagFromAsset(asset: DemoAssetItem, tag: String) {
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                assets = cur.assets.map { item ->
                    if (item.id == asset.id) item.copy(tags = item.tags.filterNot { it == tag }) else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ASSET_TAG_REMOVED",
                        target = "${asset.assetTag} - #$tag",
                        scopeCheck = "Tagging Taxonomy Updated"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun transferAssetCustody(
        asset: DemoAssetItem,
        toDepartmentCode: String,
        toCustodian: String,
        newLocation: String,
        note: String
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FINANCE_OFFICER,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Custody Transfer Denied", "ບໍ່ມີສິດໂອນຍ້າຍຊັບສິນ (HTTP 403)"),
                    message = BiText("Switch to Procurement Officer, Finance Officer, Dept Head, Executive, or Super Admin to transfer custody.", "ສະເພາະພະນັກງານຈັດຊື້, ການເງິນ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val cleanCustodian = toCustodian.trim()
        val cleanLocation = newLocation.trim().ifBlank { asset.location }
        val cleanNote = note.trim().ifBlank { "Departmental custody handover verified" }
        if (cleanCustodian.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Custodian Required", "ກະລຸນາລະບຸຜູ້ຮັບຜິດຊອບ"),
                    message = BiText("Enter the receiving custodian or unit name before transferring ${asset.assetTag}.", "ກະລຸນາປ້ອນຊື່ຜູ້ຮັບມອບຊັບສິນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Confirm Custody Transfer", "ຢືນຢັນການໂອນຍ້າຍຊັບສິນ"),
                message = BiText(
                    "Transfer ${asset.assetTag} (${asset.name}) from ${asset.assignedTo} (${asset.departmentCode}) to $cleanCustodian ($toDepartmentCode)?",
                    "ຢືນຢັນໂອນຍ້າຍ ${asset.assetTag} ຈາກ ${asset.assignedTo} ໄປໃຫ້ $cleanCustodian ($toDepartmentCode)?"
                ),
                confirmLabel = BiText("Transfer Custody", "ຢືນຢັນໂອນຍ້າຍ"),
                onConfirm = {
                    val handoverLog = DemoAssetAssignmentLog(
                        id = "asg-${System.currentTimeMillis()}",
                        assetTag = asset.assetTag,
                        assetName = asset.name,
                        fromCustodian = "${asset.assignedTo} (${asset.departmentCode})",
                        toCustodian = cleanCustodian,
                        departmentCode = toDepartmentCode,
                        location = cleanLocation,
                        transferDate = "2026-12-08",
                        status = "Active Custody",
                        note = cleanNote
                    )
                    val approvalItem = DemoApprovalItem(
                        id = "ap-ast-${System.currentTimeMillis()}",
                        refCode = asset.assetTag,
                        moduleName = "Module 13 • Asset Custody",
                        title = "Custody Transfer: ${asset.name} -> $cleanCustodian ($toDepartmentCode)",
                        requester = role.userDemoName,
                        departmentCode = toDepartmentCode,
                        routingMode = "Sequential",
                        currentStep = "Receiving Dept Head Sign-Off",
                        amountLabel = "${"%.1f".format(asset.bookValueMlak)}M LAK NBV",
                        status = "Pending",
                        history = listOf("Just now • Initiated by ${role.userDemoName}: $cleanNote")
                    )
                    _uiState.update { cur ->
                        cur.copy(
                            assets = cur.assets.map { item ->
                                if (item.id == asset.id) {
                                    item.copy(
                                        assignedTo = cleanCustodian,
                                        departmentCode = toDepartmentCode,
                                        location = cleanLocation
                                    )
                                } else item
                            },
                            assetAssignments = listOf(handoverLog) + cur.assetAssignments,
                            approvals = listOf(approvalItem) + cur.approvals,
                            auditLogs = listOf(
                                DemoAuditLog(
                                    id = "aud-${System.currentTimeMillis()}",
                                    timestamp = "Just now",
                                    actor = role.userDemoName,
                                    role = role.name,
                                    action = "ASSET_CUSTODY_TRANSFER",
                                    target = "${asset.assetTag} -> $cleanCustodian ($toDepartmentCode)",
                                    scopeCheck = cleanLocation
                                )
                            ) + cur.auditLogs,
                            notifications = listOf(
                                DemoNotification(
                                    id = "n-${System.currentTimeMillis()}",
                                    title = "Asset Custody Transferred: ${asset.assetTag}",
                                    body = "${asset.name} moved to $cleanCustodian ($toDepartmentCode).",
                                    channel = "Approval",
                                    timestamp = "Just now",
                                    unread = true
                                )
                            ) + cur.notifications
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Custody Updated", "ໂອນຍ້າຍຜູ້ຮັບຜິດຊອບສຳເລັດ"),
                            message = BiText("${asset.assetTag} is now assigned to $cleanCustodian ($toDepartmentCode) and logged in Central Approvals.", "ໂອນຍ້າຍ ${asset.assetTag} ໃຫ້ $cleanCustodian ສຳເລັດແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun runMonthlyDepreciationBatch(period: String = "2026-12") {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.FINANCE_OFFICER,
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Depreciation Posting Restricted", "ບໍ່ມີສິດບັນທຶກຄ່າຫຼຸ້ຍຫ້ຽນ (HTTP 403)"),
                    message = BiText("Only Finance Officer, Procurement Officer, Executive, or Super Admin can post monthly depreciation.", "ສະເພາະພະນັກງານການເງິນ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val alreadyPosted = _uiState.value.depreciationLogs.any { it.period == period }
        if (alreadyPosted) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Period $period Already Posted", "ບັນທຶກງວດ $period ແລ້ວ"),
                    message = BiText("Straight-line depreciation for $period has already been posted to the asset ledger (idempotency guard).", "ຄ່າຫຼຸ້ຍຫ້ຽນງວດ $period ໄດ້ຖືກບັນທຶກໄປແລ້ວ (ປ້ອງກັນການບັນທຶກຊ້ຳ)."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val eligibleAssets = _uiState.value.assets.filter { it.bookValueMlak > 0.01 && it.monthlyDepMlak > 0.0 }
        val totalBatchExpense = eligibleAssets.sumOf { min(it.monthlyDepMlak, it.bookValueMlak) }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Run $period Depreciation Batch", "ຄຳນວນຄ່າຫຼຸ້ຍຫ້ຽນປະຈຳເດືອນ $period"),
                message = BiText(
                    "Post Straight-Line monthly depreciation for ${eligibleAssets.size} capitalized assets totaling ${"%.2f".format(totalBatchExpense)}M LAK?",
                    "ຢືນຢັນບັນທຶກຄ່າຫຼຸ້ຍຫ້ຽນແບບເສັ້ນຊື່ສຳລັບ ${eligibleAssets.size} ຊັບສິນ ລວມ ${"%.2f".format(totalBatchExpense)}M LAK?"
                ),
                confirmLabel = BiText("Post Batch", "ບັນທຶກຄ່າຫຼຸ້ຍຫ້ຽນ"),
                onConfirm = {
                    val nowTs = System.currentTimeMillis()
                    val newLogs = mutableListOf<DemoDepreciationLog>()
                    val updatedAssets = _uiState.value.assets.mapIndexed { idx, item ->
                        if (item.bookValueMlak > 0.01 && item.monthlyDepMlak > 0.0) {
                            val rawExp = min(item.monthlyDepMlak, item.bookValueMlak)
                            val exp = (rawExp * 100.0).roundToInt() / 100.0
                            val newBook = ((item.bookValueMlak - exp).coerceAtLeast(0.0) * 100.0).roundToInt() / 100.0
                            val newAcc = ((item.accumulatedDepMlak + exp) * 100.0).roundToInt() / 100.0
                            newLogs += DemoDepreciationLog(
                                id = "dep-$nowTs-$idx",
                                period = period,
                                assetTag = item.assetTag,
                                assetName = item.name,
                                method = "Straight-Line",
                                monthlyExpenseMlak = exp,
                                accumulatedMlak = newAcc,
                                closingBookValueMlak = newBook,
                                postedBy = role.userDemoName
                            )
                            item.copy(
                                bookValueMlak = newBook,
                                accumulatedDepMlak = newAcc
                            )
                        } else item
                    }

                    _uiState.update { cur ->
                        cur.copy(
                            assets = updatedAssets,
                            depreciationLogs = newLogs + cur.depreciationLogs,
                            auditLogs = listOf(
                                DemoAuditLog(
                                    id = "aud-$nowTs",
                                    timestamp = "Just now",
                                    actor = role.userDemoName,
                                    role = role.name,
                                    action = "ASSET_DEPRECIATION_POSTED",
                                    target = "Period $period (${newLogs.size} assets)",
                                    scopeCheck = "Expense ${"%.2f".format(totalBatchExpense)}M LAK"
                                )
                            ) + cur.auditLogs,
                            notifications = listOf(
                                DemoNotification(
                                    id = "n-$nowTs",
                                    title = "Depreciation Posted: $period",
                                    body = "${newLogs.size} assets depreciated by ${"%.2f".format(totalBatchExpense)}M LAK.",
                                    channel = "System",
                                    timestamp = "Just now",
                                    unread = true
                                )
                            ) + cur.notifications
                        )
                    }

                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Depreciation Posted ($period)", "ບັນທຶກຄ່າຫຼຸ້ຍຫ້ຽນສຳເລັດ"),
                            message = BiText("Updated Net Book Value across ${newLogs.size} assets. Total monthly expense: ${"%.2f".format(totalBatchExpense)}M LAK.", "ອັບເດດມູນຄ່າສຸດທິ ${newLogs.size} ຊັບສິນ ສຳເລັດແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    // -------------------------------------------------------------------------
    // MODULE 12: MEETING ROOM & EQUIPMENT RESOURCE BOOKING
    // -------------------------------------------------------------------------
    fun bookMeetingRoom(
        roomName: String,
        title: String,
        departmentCode: String,
        dateLabel: String,
        startHour: Int,
        endHour: Int,
        attendees: Int,
        equipmentSelected: List<String>,
        cateringRequested: Boolean
    ) {
        val role = _uiState.value.currentRole
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Meeting Subject Required", "ກະລຸນາປ້ອນຫົວຂໍ້ປະຊຸມ"),
                    message = BiText("Enter a meeting agenda or title before reserving $roomName.", "ກະລຸນາປ້ອນຫົວຂໍ້ການປະຊຸມກ່ອນຈອງຫ້ອງ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        if (endHour <= startHour) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Invalid Time Slot", "ເວລາບໍ່ຖືກຕ້ອງ"),
                    message = BiText("End time must be after start time.", "ເວລາສິ້ນສຸດຕ້ອງຫຼັງເວລາເລີ່ມຕົ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val roomObj = _uiState.value.meetingRooms.firstOrNull { it.name == roomName }
        val safeAttendees = attendees.coerceAtLeast(1)
        if (roomObj != null && safeAttendees > roomObj.capacity) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Room Capacity Exceeded", "ເກີນຄວາມຈຸຂອງຫ້ອງປະຊຸມ"),
                    message = BiText("${roomObj.name} accommodates up to ${roomObj.capacity} seats (requested $safeAttendees).", "${roomObj.name} ຮອງຮັບໄດ້ສູງສຸດ ${roomObj.capacity} ຄົນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        // PostgreSQL GIST Exclusion Constraint Check (HTTP 409 Conflict)
        val conflict = _uiState.value.meetings.firstOrNull { existing ->
            existing.status != "Cancelled" &&
                existing.roomName == roomName &&
                existing.dateLabel == dateLabel &&
                existing.startHour < endHour &&
                startHour < existing.endHour
        }
        if (conflict != null) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 409 • Overlap Lock Rejected", "ຫ້ອງບໍ່ວ່າງໃນເວລານີ້ (HTTP 409)"),
                    message = BiText(
                        "$roomName is already reserved on $dateLabel (${conflict.timeSlot}) for '${conflict.title}' by ${conflict.organizer}.",
                        "$roomName ຖືກຈອງແລ້ວໃນວັນທີ $dateLabel (${conflict.timeSlot}) ໂດຍ ${conflict.organizer}."
                    ),
                    confirmLabel = BiText("Choose Another Slot", "ເລືອກເວລາໃໝ່"),
                    cancelLabel = null
                )
            )
            return
        }

        val timeSlot = "%02d:00 – %02d:00".format(startHour, endHour)
        val qrToken = "QR-MTG-${dateLabel.takeLast(2)}%02d-${(10..99).random()}".format(startHour)
        val needsExecSignOff = roomObj?.requiresExecApproval == true &&
            role !in listOf(RbacRole.EXECUTIVE, RbacRole.SUPER_ADMIN)
        val bookingStatus = if (needsExecSignOff) "Pending Approval" else "Approved"

        val newBooking = DemoMeetingBooking(
            id = "mt-${System.currentTimeMillis()}",
            roomName = roomName,
            title = cleanTitle,
            organizer = role.userDemoName,
            timeSlot = timeSlot,
            attendees = safeAttendees,
            status = bookingStatus,
            qrCheckedIn = false,
            dateLabel = dateLabel,
            startHour = startHour,
            endHour = endHour,
            departmentCode = departmentCode,
            equipmentReserved = equipmentSelected,
            cateringRequested = cateringRequested,
            qrToken = qrToken
        )

        val execApprovalItem = if (needsExecSignOff) {
            DemoApprovalItem(
                id = "ap-mtg-${System.currentTimeMillis()}",
                refCode = qrToken,
                moduleName = "Module 12 • Boardroom",
                title = "$roomName ($dateLabel $timeSlot): $cleanTitle",
                requester = role.userDemoName,
                departmentCode = departmentCode,
                routingMode = "Sequential",
                currentStep = "Executive Secretariat Confirmation",
                amountLabel = "$safeAttendees attendees",
                status = "Pending",
                history = listOf("Just now • GIST overlap check passed; awaiting Secretariat sign-off")
            )
        } else null

        _uiState.update { cur ->
            cur.copy(
                meetings = listOf(newBooking) + cur.meetings,
                approvals = if (execApprovalItem != null) listOf(execApprovalItem) + cur.approvals else cur.approvals,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "MEETING_ROOM_BOOKED",
                        target = "$roomName ($dateLabel $timeSlot)",
                        scopeCheck = "GIST Lock Verified • $qrToken"
                    )
                ) + cur.auditLogs,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Room Booked: $roomName",
                        body = "$cleanTitle scheduled for $dateLabel ($timeSlot). Token: $qrToken.",
                        channel = "System",
                        timestamp = "Just now",
                        unread = true
                    )
                ) + cur.notifications
            )
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Room Reserved ($qrToken)", "ຈອງຫ້ອງປະຊຸມສຳເລັດ"),
                message = BiText(
                    "$roomName booked for $dateLabel ($timeSlot) with zero overlap conflict. Status: $bookingStatus.",
                    "ຈອງ $roomName ວັນທີ $dateLabel ($timeSlot) ສຳເລັດແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun cancelMeetingBooking(booking: DemoMeetingBooking) {
        val role = _uiState.value.currentRole
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Cancel Room Booking", "ຍົກເລີກການຈອງຫ້ອງປະຊຸມ"),
                message = BiText(
                    "Release ${booking.roomName} on ${booking.dateLabel} (${booking.timeSlot}) for '${booking.title}'?",
                    "ຢືນຢັນຍົກເລີກການຈອງ ${booking.roomName} (${booking.timeSlot})?"
                ),
                confirmLabel = BiText("Release Slot", "ຍົກເລີກການຈອງ"),
                onConfirm = {
                    _uiState.update { cur ->
                        cur.copy(
                            meetings = cur.meetings.map { item ->
                                if (item.id == booking.id) item.copy(status = "Cancelled", qrCheckedIn = false) else item
                            },
                            auditLogs = listOf(
                                DemoAuditLog(
                                    id = "aud-${System.currentTimeMillis()}",
                                    timestamp = "Just now",
                                    actor = role.userDemoName,
                                    role = role.name,
                                    action = "MEETING_BOOKING_CANCELLED",
                                    target = "${booking.roomName} (${booking.dateLabel} ${booking.timeSlot})",
                                    scopeCheck = "GIST Slot Released"
                                )
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Slot Released", "ປ່ອຍຫ້ອງວ່າງແລ້ວ"),
                            message = BiText("${booking.roomName} (${booking.timeSlot}) is now available on the calendar.", "${booking.roomName} ວ່າງໃຫ້ຈອງໃໝ່ແລ້ວ."),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun reserveEquipment(
        resource: DemoEquipmentResource,
        linkedRoom: String,
        departmentCode: String,
        dateLabel: String,
        timeSlot: String,
        quantity: Int = 1
    ) {
        val role = _uiState.value.currentRole
        if (quantity <= 0 || quantity > resource.availableUnits) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Insufficient Equipment Stock", "ອຸປະກອນບໍ່ພຽງພໍ"),
                    message = BiText(
                        "${resource.name} has ${resource.availableUnits} of ${resource.totalUnits} units available.",
                        "${resource.name} ເຫຼືອພຽງ ${resource.availableUnits} ຊຸດ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val resCode = "RES-EQ-2026-${(100..999).random()}"
        val newRes = DemoEquipmentReservation(
            id = "eqr-${System.currentTimeMillis()}",
            reservationCode = resCode,
            equipmentCode = resource.code,
            equipmentName = resource.name,
            bookedBy = role.userDemoName,
            departmentCode = departmentCode,
            dateLabel = dateLabel,
            timeSlot = timeSlot,
            linkedRoom = linkedRoom,
            quantity = quantity,
            status = "Reserved"
        )

        _uiState.update { cur ->
            cur.copy(
                equipmentResources = cur.equipmentResources.map { item ->
                    if (item.id == resource.id) {
                        val rem = (item.availableUnits - quantity).coerceAtLeast(0)
                        val nextStatus = when {
                            rem == 0 -> "Checked Out"
                            rem == 1 -> "Low Stock"
                            else -> "Available"
                        }
                        item.copy(availableUnits = rem, status = nextStatus)
                    } else item
                },
                equipmentReservations = listOf(newRes) + cur.equipmentReservations,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "EQUIPMENT_RESERVED",
                        target = "$resCode • ${resource.code} x$quantity",
                        scopeCheck = "$linkedRoom ($dateLabel $timeSlot)"
                    )
                ) + cur.auditLogs,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Equipment Reserved: ${resource.code}",
                        body = "$quantity× ${resource.name} reserved for $linkedRoom ($dateLabel).",
                        channel = "System",
                        timestamp = "Just now",
                        unread = true
                    )
                ) + cur.notifications
            )
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Equipment Reserved ($resCode)", "ຈອງອຸປະກອນສຳເລັດ"),
                message = BiText(
                    "$quantity× ${resource.name} allocated to $linkedRoom on $dateLabel ($timeSlot).",
                    "ຈອງ ${resource.name} ສຳລັບ $linkedRoom ສຳເລັດແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun returnEquipmentReservation(reservation: DemoEquipmentReservation) {
        if (reservation.status == "Returned") return
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                equipmentReservations = cur.equipmentReservations.map { item ->
                    if (item.id == reservation.id) item.copy(status = "Returned") else item
                },
                equipmentResources = cur.equipmentResources.map { res ->
                    if (res.code == reservation.equipmentCode) {
                        val restored = (res.availableUnits + reservation.quantity).coerceAtMost(res.totalUnits)
                        val nextStatus = when {
                            restored == 0 -> "Checked Out"
                            restored == 1 && res.totalUnits > 1 -> "Low Stock"
                            else -> "Available"
                        }
                        res.copy(availableUnits = restored, status = nextStatus)
                    } else res
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "EQUIPMENT_RETURNED",
                        target = "${reservation.reservationCode} • ${reservation.equipmentCode}",
                        scopeCheck = "Inventory Restored"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Equipment Checked Back In", "ສົ່ງຄືນອຸປະກອນສຳເລັດ"),
                message = BiText(
                    "${reservation.equipmentName} (${reservation.reservationCode}) returned to stock.",
                    "ບັນທຶກການສົ່ງຄືນ ${reservation.equipmentName} ແລ້ວ."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    // -------------------------------------------------------------------------
    // MODULE 11: FLEET & VEHICLE MANAGEMENT
    // -------------------------------------------------------------------------
    fun bookFleetTrip(
        vehicle: DemoVehicle,
        departmentCode: String,
        destination: String,
        dateLabel: String,
        startHour: Int,
        endHour: Int,
        estimatedKm: Int
    ) {
        val role = _uiState.value.currentRole
        val cleanDest = destination.trim()
        if (vehicle.status == "Maintenance") {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Vehicle Under Maintenance", "ລົດກຳລັງສ້ອມແປງ"),
                    message = BiText(
                        "${vehicle.plate} (${vehicle.model}) is currently in workshop maintenance and cannot be dispatched.",
                        "${vehicle.plate} ກຳລັງຢູ່ໃນການສ້ອມແປງ ບໍ່ສາມາດຈອງໄດ້."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        if (cleanDest.isBlank() || endHour <= startHour) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Invalid Trip Request", "ຂໍ້ມູນການເດີນທາງບໍ່ຄົບ"),
                    message = BiText("Enter a destination and valid start/end hours.", "ກະລຸນາປ້ອນຈຸດໝາຍປາຍທາງ ແລະ ເວລາທີ່ຖືກຕ້ອງ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val conflict = _uiState.value.fleetTrips.firstOrNull { existing ->
            existing.status !in listOf("Cancelled", "Completed") &&
                existing.vehicleId == vehicle.id &&
                existing.dateLabel == dateLabel &&
                existing.startHour < endHour &&
                startHour < existing.endHour
        }
        if (conflict != null) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 409 • Vehicle Schedule Conflict", "ລົດບໍ່ວ່າງໃນເວລານີ້ (HTTP 409)"),
                    message = BiText(
                        "${vehicle.plate} is already booked on $dateLabel (${conflict.timeSlot}) for ${conflict.destination} (${conflict.tripCode}).",
                        "${vehicle.plate} ຖືກຈອງແລ້ວວັນທີ $dateLabel (${conflict.timeSlot})."
                    ),
                    confirmLabel = BiText("Pick Another Vehicle/Slot", "ເລືອກເວລາໃໝ່"),
                    cancelLabel = null
                )
            )
            return
        }

        val tripCode = "FLT-2026-${(1000..9999).random()}"
        val slotLabel = "%02d:00 – %02d:00".format(startHour, endHour)
        val safeKm = estimatedKm.coerceAtLeast(5)
        val newTrip = DemoFleetTripBooking(
            id = "trp-${System.currentTimeMillis()}",
            tripCode = tripCode,
            vehicleId = vehicle.id,
            plate = vehicle.plate,
            vehicleModel = vehicle.model,
            driver = vehicle.driver,
            requester = role.userDemoName,
            departmentCode = departmentCode,
            destination = cleanDest,
            dateLabel = dateLabel,
            timeSlot = slotLabel,
            startHour = startHour,
            endHour = endHour,
            estimatedKm = safeKm,
            status = "Scheduled"
        )
        val approvalItem = DemoApprovalItem(
            id = "ap-flt-${System.currentTimeMillis()}",
            refCode = tripCode,
            moduleName = "Module 11 • Fleet Dispatch",
            title = "${vehicle.plate} (${vehicle.model}) -> $cleanDest",
            requester = role.userDemoName,
            departmentCode = departmentCode,
            routingMode = "Sequential",
            currentStep = "Fleet Officer Driver Dispatch",
            amountLabel = "$safeKm km est.",
            status = "Pending",
            history = listOf("Just now • Overlap check passed for $dateLabel $slotLabel")
        )

        _uiState.update { cur ->
            cur.copy(
                fleetTrips = listOf(newTrip) + cur.fleetTrips,
                approvals = listOf(approvalItem) + cur.approvals,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "FLEET_TRIP_BOOKED",
                        target = "$tripCode • ${vehicle.plate} -> $cleanDest",
                        scopeCheck = "$dateLabel $slotLabel"
                    )
                ) + cur.auditLogs,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Trip Booked: $tripCode",
                        body = "${vehicle.model} (${vehicle.driver}) booked to $cleanDest on $dateLabel.",
                        channel = "Approval",
                        timestamp = "Just now",
                        unread = true
                    )
                ) + cur.notifications
            )
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Trip Booked ($tripCode)", "ຈອງຍານພາຫະນະສຳເລັດ"),
                message = BiText(
                    "${vehicle.plate} (${vehicle.driver}) reserved for $dateLabel ($slotLabel) to $cleanDest.",
                    "ຈອງ ${vehicle.plate} ວັນທີ $dateLabel ($slotLabel) ສຳເລັດແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun advanceFleetTripStatus(trip: DemoFleetTripBooking) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.FLEET_OFFICER,
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Dispatch Restricted", "ບໍ່ມີສິດສັ່ງປ່ອຍລົດ (HTTP 403)"),
                    message = BiText("Switch to Fleet Officer, Procurement Officer, Dept Head, Executive, or Super Admin to dispatch or close trips.", "ສະເພາະພະນັກງານຍານພາຫະນະ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val nextStatus = when (trip.status) {
            "Scheduled" -> "Dispatched"
            "Dispatched" -> "Completed"
            else -> return
        }

        _uiState.update { cur ->
            cur.copy(
                fleetTrips = cur.fleetTrips.map { item ->
                    if (item.id == trip.id) item.copy(status = nextStatus) else item
                },
                vehicles = cur.vehicles.map { v ->
                    if (v.id == trip.vehicleId) {
                        when (nextStatus) {
                            "Dispatched" -> v.copy(status = "On Trip")
                            "Completed" -> v.copy(
                                status = "Available",
                                mileageKm = v.mileageKm + trip.estimatedKm,
                                fuelLevelPct = (v.fuelLevelPct - 8).coerceAtLeast(15)
                            )
                            else -> v
                        }
                    } else v
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "FLEET_TRIP_$nextStatus".uppercase(),
                        target = "${trip.tripCode} (${trip.plate})",
                        scopeCheck = if (nextStatus == "Completed") "+${trip.estimatedKm} km logged" else "Driver ${trip.driver} dispatched"
                    )
                ) + cur.auditLogs
            )
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Trip $nextStatus", "ອັບເດດສະຖານະການເດີນທາງສຳເລັດ"),
                message = BiText(
                    if (nextStatus == "Dispatched") "${trip.plate} dispatched with ${trip.driver}."
                    else "${trip.tripCode} completed; vehicle returned Available (+${trip.estimatedKm} km odometer).",
                    "ອັບເດດ ${trip.tripCode} ເປັນ $nextStatus ສຳເລັດ."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun logFuelEntry(
        vehicle: DemoVehicle,
        liters: Double,
        costMlak: Double,
        odometerKm: Int,
        station: String
    ) {
        val role = _uiState.value.currentRole
        val cleanStation = station.trim().ifBlank { "PTT Lane Xang Avenue" }
        if (liters <= 0.0 || costMlak <= 0.0 || odometerKm < vehicle.mileageKm) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Invalid Fuel Voucher", "ຂໍ້ມູນໃບບິນນ້ຳມັນບໍ່ຖືກຕ້ອງ"),
                    message = BiText(
                        "Enter positive liters/cost and odometer >= current ${vehicle.mileageKm} km.",
                        "ກະລຸນາປ້ອນຈຳນວນລິດ, ມູນຄ່າ ແລະ ເລກກິໂລແມັດ (>= ${vehicle.mileageKm} km)."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val voucher = "FUEL-2026-${(1000..9999).random()}"
        val entry = DemoFuelLog(
            id = "fl-${System.currentTimeMillis()}",
            voucherCode = voucher,
            vehicleId = vehicle.id,
            plate = vehicle.plate,
            vehicleModel = vehicle.model,
            dateLabel = "2026-12-08",
            liters = liters,
            costMlak = costMlak,
            odometerKm = odometerKm,
            station = cleanStation,
            fuelType = vehicle.fuelType,
            loggedBy = role.userDemoName
        )

        _uiState.update { cur ->
            cur.copy(
                fuelLogs = listOf(entry) + cur.fuelLogs,
                vehicles = cur.vehicles.map { v ->
                    if (v.id == vehicle.id) v.copy(mileageKm = maxOf(v.mileageKm, odometerKm), fuelLevelPct = 100) else v
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "FLEET_FUEL_LOGGED",
                        target = "$voucher • ${vehicle.plate}",
                        scopeCheck = "${"%.1f".format(liters)}L • ${"%.2f".format(costMlak)}M LAK"
                    )
                ) + cur.auditLogs
            )
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Fuel Voucher Logged ($voucher)", "ບັນທຶກນ້ຳມັນສຳເລັດ"),
                message = BiText(
                    "${"%.1f".format(liters)}L (${"%.2f".format(costMlak)}M LAK) recorded for ${vehicle.plate} at $odometerKm km.",
                    "ບັນທຶກນ້ຳມັນ ${"%.1f".format(liters)}L ສຳລັບ ${vehicle.plate} ສຳເລັດ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun scheduleMaintenance(
        vehicle: DemoVehicle,
        serviceType: String,
        scheduledDate: String,
        dueOdometerKm: Int,
        estimatedCostMlak: Double,
        workshop: String,
        notes: String
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.FLEET_OFFICER,
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FINANCE_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Service Scheduling Restricted", "ບໍ່ມີສິດຈັດຕາຕະລາງສ້ອມແປງ (HTTP 403)"),
                    message = BiText("Only Fleet Officer, Procurement, Finance, Executive, or Super Admin can issue maintenance work orders.", "ສະເພາະພະນັກງານຍານພາຫະນະ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val cleanService = serviceType.trim()
        val cleanWorkshop = workshop.trim().ifBlank { "Lao Toyota Service Vientiane" }
        if (cleanService.isBlank() || estimatedCostMlak <= 0.0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Incomplete Work Order", "ຂໍ້ມູນການສ້ອມແປງບໍ່ຄົບ"),
                    message = BiText("Enter the service description and positive cost estimate in M LAK.", "ກະລຸນາປ້ອນລາຍລະອຽດການສ້ອມແປງ ແລະ ງົບປະມານ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val woCode = "WO-FLT-2026-${(100..999).random()}"
        val record = DemoMaintenanceRecord(
            id = "mnt-${System.currentTimeMillis()}",
            workOrderCode = woCode,
            vehicleId = vehicle.id,
            plate = vehicle.plate,
            vehicleModel = vehicle.model,
            serviceType = cleanService,
            scheduledDate = scheduledDate.trim().ifBlank { "2026-12-18" },
            dueOdometerKm = dueOdometerKm.coerceAtLeast(vehicle.mileageKm),
            estimatedCostMlak = estimatedCostMlak,
            workshop = cleanWorkshop,
            status = "Scheduled",
            notes = notes.trim().ifBlank { "Scheduled preventive maintenance linked to PRC-FLT budget" }
        )

        _uiState.update { cur ->
            cur.copy(
                maintenanceRecords = listOf(record) + cur.maintenanceRecords,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "FLEET_MAINTENANCE_SCHEDULED",
                        target = "$woCode • ${vehicle.plate}",
                        scopeCheck = "Est. ${"%.1f".format(estimatedCostMlak)}M LAK @ $cleanWorkshop"
                    )
                ) + cur.auditLogs,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Service Scheduled: $woCode",
                        body = "${vehicle.plate} booked at $cleanWorkshop (${"%.1f".format(estimatedCostMlak)}M LAK).",
                        channel = "System",
                        timestamp = "Just now",
                        unread = true
                    )
                ) + cur.notifications
            )
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Work Order Issued ($woCode)", "ສ້າງໃບສ້ອມແປງສຳເລັດ"),
                message = BiText("$cleanService scheduled for ${vehicle.plate} on ${record.scheduledDate}.", "ຈັດຕາຕະລາງສ້ອມແປງ ${vehicle.plate} ສຳເລັດແລ້ວ."),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun advanceMaintenanceStatus(record: DemoMaintenanceRecord) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.FLEET_OFFICER,
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FINANCE_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Maintenance Restricted", "ບໍ່ມີສິດອັບເດດການສ້ອມແປງ (HTTP 403)"),
                    message = BiText("Only Fleet Officer, Procurement, Finance, Executive, or Super Admin can update service status.", "ສະເພາະພະນັກງານຍານພາຫະນະ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val nextStatus = when (record.status) {
            "Scheduled" -> "In Service"
            "In Service" -> "Completed"
            else -> return
        }

        _uiState.update { cur ->
            cur.copy(
                maintenanceRecords = cur.maintenanceRecords.map { item ->
                    if (item.id == record.id) item.copy(status = nextStatus) else item
                },
                vehicles = cur.vehicles.map { v ->
                    if (v.id == record.vehicleId) {
                        when (nextStatus) {
                            "In Service" -> v.copy(status = "Maintenance")
                            "Completed" -> v.copy(status = "Available", nextServiceKm = maxOf(v.nextServiceKm, v.mileageKm) + 5000)
                            else -> v
                        }
                    } else v
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "FLEET_MAINTENANCE_${nextStatus.replace(" ", "_").uppercase()}",
                        target = "${record.workOrderCode} (${record.plate})",
                        scopeCheck = if (nextStatus == "Completed") "Returned to Available Fleet" else "Checked into Workshop"
                    )
                ) + cur.auditLogs
            )
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Service $nextStatus", "ອັບເດດສະຖານະສ້ອມແປງສຳເລັດ"),
                message = BiText(
                    if (nextStatus == "In Service") "${record.plate} marked in workshop maintenance."
                    else "${record.workOrderCode} completed; ${record.plate} returned to active fleet (+5,000 km service interval).",
                    "ອັບເດດ ${record.workOrderCode} ເປັນ $nextStatus ສຳເລັດແລ້ວ."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    // -------------------------------------------------------------------------
    // MODULE 08: WORKFLOW & APPROVAL MANAGEMENT (VISUAL DESIGNER + INBOX)
    // -------------------------------------------------------------------------
    fun addWorkflowStep(
        templateId: String,
        title: String,
        stepType: String,
        approverRoles: List<String>,
        resolverStrategy: String,
        slaHours: Int,
        requireSignature: Boolean
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(RbacRole.SUPER_ADMIN, RbacRole.SYSTEM_ADMIN, RbacRole.EXECUTIVE, RbacRole.DEPT_HEAD)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Designer Restricted", "ບໍ່ມີສິດແກ້ໄຂ Workflow (HTTP 403)"),
                    message = BiText("Switch to Super Admin, System Admin, Executive, or Dept Head to edit workflow steps.", "ສະເພາະຜູ້ດູແລລະບົບ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val cleanTitle = title.trim()
        val cleanRoles = approverRoles.filter { it.isNotBlank() }.ifEmpty { listOf("Department Head") }
        if (cleanTitle.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Step Name Required", "ກະລຸນາປ້ອນຊື່ຂັ້ນຕອນ"),
                    message = BiText("Enter a descriptive approval step title before adding to the canvas.", "ກະລຸນາປ້ອນຊື່ຂັ້ນຕອນການອະນຸມັດ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        _uiState.update { cur ->
            cur.copy(
                workflowTemplates = cur.workflowTemplates.map { tpl ->
                    if (tpl.id == templateId) {
                        val nextOrder = tpl.steps.size + 1
                        val newStep = DemoWorkflowStep(
                            id = "wfs-${System.currentTimeMillis()}",
                            stepOrder = nextOrder,
                            title = cleanTitle,
                            stepType = stepType,
                            approverRoles = cleanRoles,
                            resolverStrategy = resolverStrategy,
                            slaHours = slaHours.coerceIn(4, 168),
                            allowReturn = stepType != "Final PKI Sign",
                            requireSignature = requireSignature || stepType == "Final PKI Sign"
                        )
                        tpl.copy(steps = tpl.steps + newStep, status = "Draft")
                    } else tpl
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "WORKFLOW_STEP_ADDED",
                        target = "$templateId -> $cleanTitle ($stepType)",
                        scopeCheck = cleanRoles.joinToString(" + ")
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun moveWorkflowStep(templateId: String, stepId: String, moveUp: Boolean) {
        _uiState.update { cur ->
            cur.copy(
                workflowTemplates = cur.workflowTemplates.map { tpl ->
                    if (tpl.id == templateId) {
                        val mutable = tpl.steps.toMutableList()
                        val idx = mutable.indexOfFirst { it.id == stepId }
                        val targetIdx = if (moveUp) idx - 1 else idx + 1
                        if (idx in mutable.indices && targetIdx in mutable.indices) {
                            val item = mutable.removeAt(idx)
                            mutable.add(targetIdx, item)
                            val renumbered = mutable.mapIndexed { i, step -> step.copy(stepOrder = i + 1) }
                            tpl.copy(steps = renumbered, status = "Draft")
                        } else tpl
                    } else tpl
                }
            )
        }
    }

    fun cycleWorkflowStepMode(templateId: String, stepId: String) {
        val modes = listOf("Sequential", "Parallel (ALL)", "Parallel (ANY)", "Final PKI Sign")
        _uiState.update { cur ->
            cur.copy(
                workflowTemplates = cur.workflowTemplates.map { tpl ->
                    if (tpl.id == templateId) {
                        tpl.copy(
                            status = "Draft",
                            steps = tpl.steps.map { step ->
                                if (step.id == stepId) {
                                    val nextIdx = (modes.indexOf(step.stepType) + 1) % modes.size
                                    val nextMode = modes[nextIdx]
                                    val nextRoles = if (nextMode.startsWith("Parallel") && step.approverRoles.size < 2) {
                                        step.approverRoles + "Finance Budget Officer"
                                    } else step.approverRoles
                                    step.copy(
                                        stepType = nextMode,
                                        approverRoles = nextRoles,
                                        requireSignature = nextMode == "Final PKI Sign" || step.requireSignature
                                    )
                                } else step
                            }
                        )
                    } else tpl
                }
            )
        }
    }

    fun removeWorkflowStep(templateId: String, stepId: String) {
        val tpl = _uiState.value.workflowTemplates.firstOrNull { it.id == templateId } ?: return
        if (tpl.steps.size <= 1) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Minimum 1 Step Required", "ຕ້ອງມີຢ່າງໜ້ອຍ 1 ຂັ້ນຕອນ"),
                    message = BiText("A workflow template must retain at least one approval gate.", "ແມ່ແບບ Workflow ຕ້ອງມີຢ່າງໜ້ອຍ 1 ຂັ້ນຕອນການອະນຸມັດ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        _uiState.update { cur ->
            cur.copy(
                workflowTemplates = cur.workflowTemplates.map { t ->
                    if (t.id == templateId) {
                        val remaining = t.steps.filterNot { it.id == stepId }
                            .mapIndexed { i, step -> step.copy(stepOrder = i + 1) }
                        t.copy(steps = remaining, status = "Draft")
                    } else t
                }
            )
        }
    }

    fun publishWorkflowTemplateVersion(template: DemoWorkflowTemplate) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(RbacRole.SUPER_ADMIN, RbacRole.SYSTEM_ADMIN, RbacRole.EXECUTIVE)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Publish Restricted", "ບໍ່ມີສິດເຜີຍແຜ່ Workflow (HTTP 403)"),
                    message = BiText("Only Super Admin, System Admin, or Executive can publish new workflow template versions.", "ສະເພາະຜູ້ດູແລລະບົບ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val nextVersion = template.version + 1
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Publish ${template.code} v$nextVersion", "ເຜີຍແຜ່ ${template.code} v$nextVersion"),
                message = BiText(
                    "Activate v$nextVersion with ${template.steps.size} approval steps? ${template.inFlightInstances} in-flight requests remain pinned to v${template.version}.",
                    "ຢືນຢັນເປີດໃຊ້ v$nextVersion (${template.steps.size} ຂັ້ນຕອນ)? ລາຍການທີ່ກຳລັງດຳເນີນການຢູ່ຈະຍັງໃຊ້ v${template.version}."
                ),
                confirmLabel = BiText("Publish v$nextVersion", "ເຜີຍແຜ່ v$nextVersion"),
                onConfirm = {
                    _uiState.update { cur ->
                        cur.copy(
                            workflowTemplates = cur.workflowTemplates.map { t ->
                                if (t.id == template.id) t.copy(version = nextVersion, status = "Active") else t
                            },
                            auditLogs = listOf(
                                DemoAuditLog(
                                    id = "aud-${System.currentTimeMillis()}",
                                    timestamp = "Just now",
                                    actor = role.userDemoName,
                                    role = role.name,
                                    action = "WORKFLOW_VERSION_PUBLISHED",
                                    target = "${template.code} v$nextVersion",
                                    scopeCheck = "${template.steps.size} steps • Pinning Preserved"
                                )
                            ) + cur.auditLogs,
                            notifications = listOf(
                                DemoNotification(
                                    id = "n-${System.currentTimeMillis()}",
                                    title = "Workflow Published: ${template.code} v$nextVersion",
                                    body = "${template.name} updated with ${template.steps.size} steps.",
                                    channel = "System",
                                    timestamp = "Just now",
                                    unread = true
                                )
                            ) + cur.notifications
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("${template.code} v$nextVersion Active", "ເປີດໃຊ້ v$nextVersion ສຳເລັດ"),
                            message = BiText("Versioned workflow template saved and logged to the immutable Audit Trail.", "ບັນທຶກ Template Workflow v$nextVersion ສຳເລັດແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun launchWorkflowTestInstance(
        template: DemoWorkflowTemplate,
        subjectTitle: String,
        departmentCode: String
    ) {
        val role = _uiState.value.currentRole
        val cleanSubject = subjectTitle.trim().ifBlank { "${template.name} (Test Run)" }
        val firstStep = template.steps.firstOrNull()
        val refCode = "${template.code.take(6)}-${(1000..9999).random()}"
        val routingLabel = firstStep?.stepType ?: "Sequential"
        val stepDesc = firstStep?.let { "Step 1/${template.steps.size}: ${it.title} (${it.approverRoles.joinToString(" + ")})" }
            ?: "Step 1: Pending Review"

        val newApproval = DemoApprovalItem(
            id = "ap-wf-${System.currentTimeMillis()}",
            refCode = refCode,
            moduleName = "${template.moduleScope} (v${template.version})",
            title = cleanSubject,
            requester = role.userDemoName,
            departmentCode = departmentCode,
            routingMode = routingLabel,
            currentStep = stepDesc,
            amountLabel = "${template.steps.size} Gates",
            status = "Pending",
            history = listOf("Just now • Launched from ${template.code} v${template.version} by ${role.userDemoName}")
        )

        _uiState.update { cur ->
            cur.copy(
                approvals = listOf(newApproval) + cur.approvals,
                workflowTemplates = cur.workflowTemplates.map { t ->
                    if (t.id == template.id) t.copy(inFlightInstances = t.inFlightInstances + 1) else t
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "WORKFLOW_INSTANCE_LAUNCHED",
                        target = "$refCode (${template.code} v${template.version})",
                        scopeCheck = "$routingLabel • $departmentCode"
                    )
                ) + cur.auditLogs
            )
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Instance Routed ($refCode)", "ສົ່ງເຂົ້າກ່ອງອະນຸມັດສຳເລັດ"),
                message = BiText("Created $refCode in the Central Approval Inbox under ${template.code} v${template.version}.", "ສ້າງລາຍການ $refCode ໃນກ່ອງອະນຸມັດແລ້ວ."),
                confirmLabel = BiText("Open Inbox", "ໄປທີ່ກ່ອງອະນຸມັດ"),
                cancelLabel = null
            )
        )
    }

    // -------------------------------------------------------------------------
    // MODULE 01: EXECUTIVE DASHBOARD — CORPORATE ANNOUNCEMENTS
    // -------------------------------------------------------------------------
    fun acknowledgeAnnouncement(announcement: DemoCorporateAnnouncement) {
        if (announcement.acknowledged) return
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                announcements = cur.announcements.map { item ->
                    if (item.id == announcement.id) item.copy(acknowledged = true) else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ANNOUNCEMENT_ACKNOWLEDGED",
                        target = "${announcement.refCode} • ${announcement.titleEn}",
                        scopeCheck = "Read Receipt Verified"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun publishCorporateAnnouncement(
        titleEn: String,
        titleLo: String,
        summaryEn: String,
        category: String,
        priority: String,
        pinned: Boolean
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.SUPER_ADMIN,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.EXECUTIVE,
            RbacRole.DEPT_HEAD,
            RbacRole.HR_OFFICER,
            RbacRole.DOCUMENT_OFFICER
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Broadcast Restricted", "ບໍ່ມີສິດອອກປະກາດອົງກອນ (HTTP 403)"),
                    message = BiText("Switch to Executive, Dept Head, HR Officer, Document Officer, or Admin to publish corporate announcements.", "ສະເພາະຜູ້ບໍລິຫານ, ຫົວໜ້າພະແນກ ຫຼື HR ເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val cleanTitleEn = titleEn.trim()
        val cleanSummary = summaryEn.trim()
        if (cleanTitleEn.isBlank() || cleanSummary.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Announcement Details Required", "ກະລຸນາປ້ອນເນື້ອໃນປະກາດ"),
                    message = BiText("Enter both an announcement headline and brief summary before broadcasting.", "ກະລຸນາປ້ອນຫົວຂໍ້ ແລະ ລາຍລະອຽດກ່ອນເຜີຍແຜ່."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val refCode = "ANN-2026-${(100..999).random()}"
        val cleanTitleLo = titleLo.trim().ifBlank { cleanTitleEn }
        val deptCode = when (role) {
            RbacRole.EXECUTIVE -> "EXEC"
            RbacRole.HR_OFFICER -> "HR-ADM"
            RbacRole.FINANCE_OFFICER -> "FIN-BDG"
            RbacRole.PROCUREMENT_OFFICER, RbacRole.FLEET_OFFICER -> "PRC-FLT"
            else -> "OPS-IT"
        }

        val newItem = DemoCorporateAnnouncement(
            id = "ann-${System.currentTimeMillis()}",
            refCode = refCode,
            category = category,
            titleEn = cleanTitleEn,
            titleLo = cleanTitleLo,
            summaryEn = cleanSummary,
            summaryLo = cleanSummary,
            author = role.userDemoName,
            departmentCode = deptCode,
            publishedAt = "09 Dec 2026",
            priority = priority,
            pinned = pinned,
            acknowledged = false
        )

        _uiState.update { cur ->
            val sortedList = (listOf(newItem) + cur.announcements).sortedByDescending { it.pinned }
            cur.copy(
                announcements = sortedList,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Corporate Broadcast: $refCode",
                        body = cleanTitleEn,
                        channel = "System",
                        timestamp = "Just now",
                        unread = true
                    )
                ) + cur.notifications,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "CORPORATE_ANNOUNCEMENT_POSTED",
                        target = "$refCode • $cleanTitleEn",
                        scopeCheck = "$category • Priority: $priority"
                    )
                ) + cur.auditLogs
            )
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Announcement Published ($refCode)", "ເຜີຍແຜ່ປະກາດສຳເລັດ"),
                message = BiText("Broadcasted '$cleanTitleEn' to all 5 LHSE departments and logged to Audit Trail.", "ເຜີຍແຜ່ປະກາດ '$cleanTitleEn' ໄປຍັງທັງ 5 ພະແນກແລ້ວ."),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    // -------------------------------------------------------------------------
    // MODULE 03: HR, ATTENDANCE & PERSONNEL — SHIFTS & LEAVE DECISIONS
    // -------------------------------------------------------------------------
    fun updateStaffShiftSchedule(
        shift: DemoStaffShiftSchedule,
        newShiftName: String,
        newTimeWindow: String,
        newWorkDays: String,
        newStatus: String
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.HR_OFFICER,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Shift Edit Restricted", "ບໍ່ມີສິດແກ້ໄຂກະການເຮັດວຽກ (HTTP 403)"),
                    message = BiText("Switch to HR Officer, Dept Head, Executive, or Admin to reassign staff shifts.", "ສະເພາະພະນັກງານ HR, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        _uiState.update { cur ->
            cur.copy(
                staffShifts = cur.staffShifts.map { item ->
                    if (item.id == shift.id) {
                        item.copy(
                            shiftName = newShiftName,
                            timeWindow = newTimeWindow,
                            workDays = newWorkDays,
                            status = newStatus
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "STAFF_SHIFT_UPDATED",
                        target = "${shift.empCode} (${shift.empName})",
                        scopeCheck = "$newShiftName • $newTimeWindow ($newWorkDays)"
                    )
                ) + cur.auditLogs
            )
        }

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Shift Updated", "ອັບເດດຕາຕະລາງກະສຳເລັດ"),
                message = BiText(
                    "${shift.empName} assigned to $newShiftName ($newTimeWindow, $newWorkDays) synced with Attendance rules.",
                    "ອັບເດດກະການເຮັດວຽກຂອງ ${shift.empName} ເປັນ $newShiftName ສຳເລັດ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun processLeaveRequestDecision(req: DemoLeaveRequest, decision: String) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.HR_OFFICER,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Leave Approval Restricted", "ບໍ່ມີສິດອະນຸມັດລາພັກ (HTTP 403)"),
                    message = BiText("Only HR Officer, Dept Head, Executive, or Super Admin can approve, return, or reject leave requests.", "ສະເພາະ HR, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val alertType = when (decision) {
            "Approved" -> SweetAlertType.APPROVAL
            "Rejected" -> SweetAlertType.REJECTION
            else -> SweetAlertType.RETURN_CORRECTION
        }
        showSweetAlert(
            SweetAlertState(
                type = alertType,
                title = BiText("$decision Leave (${req.empName})", "ຢືນຢັນ $decision ຄຳຮ້ອງລາພັກ"),
                message = BiText(
                    "Mark ${req.leaveType} (${req.dateRange}, ${req.days}d) for ${req.empName} as $decision?",
                    "ຢືນຢັນປ່ຽນສະຖານະການລາພັກຂອງ ${req.empName} ເປັນ $decision?"
                ),
                confirmLabel = BiText(decision, decision),
                requireComment = decision != "Approved",
                onConfirm = { remark ->
                    val note = remark.ifBlank { "Verified by ${role.title.en}" }
                    _uiState.update { cur ->
                        cur.copy(
                            leaveRequests = cur.leaveRequests.map { item ->
                                if (item.id == req.id) {
                                    item.copy(status = decision, approverStep = "$decision by ${role.title.en}")
                                } else item
                            },
                            auditLogs = listOf(
                                DemoAuditLog(
                                    id = "aud-${System.currentTimeMillis()}",
                                    timestamp = "Just now",
                                    actor = role.userDemoName,
                                    role = role.name,
                                    action = "LEAVE_${decision.uppercase()}",
                                    target = "${req.empName} (${req.dateRange})",
                                    scopeCheck = note
                                )
                            ) + cur.auditLogs,
                            notifications = listOf(
                                DemoNotification(
                                    id = "n-${System.currentTimeMillis()}",
                                    title = "Leave $decision: ${req.empName}",
                                    body = "${req.leaveType} (${req.dateRange}) marked $decision.",
                                    channel = "Approval",
                                    timestamp = "Just now",
                                    unread = true
                                )
                            ) + cur.notifications
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Leave $decision", "ອັບເດດຄຳຮ້ອງລາພັກສຳເລັດ"),
                            message = BiText("${req.empName}'s leave request updated and logged to immutable Audit Trail.", "ອັບເດດຄຳຮ້ອງລາພັກ ແລະ ບັນທຶກ Audit ແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    // -------------------------------------------------------------------------
    // PROCUREMENT & VENDOR MANAGEMENT — VENDORS, TENDERS & CONTRACT TRACKING
    // -------------------------------------------------------------------------
    fun registerVendor(
        name: String,
        category: String,
        taxId: String,
        contactPerson: String,
        email: String,
        phone: String
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FINANCE_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Vendor Onboarding Restricted", "ບໍ່ມີສິດລົງທະບຽນຜູ້ສະໜອງ (HTTP 403)"),
                    message = BiText("Switch to Procurement Officer, Finance Officer, Executive, or Super Admin to onboard vendors.", "ສະເພາະພະນັກງານຈັດຊື້, ການເງິນ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val cleanName = name.trim()
        val cleanTax = taxId.trim()
        if (cleanName.isBlank() || cleanTax.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Incomplete Vendor Profile", "ຂໍ້ມູນຜູ້ສະໜອງບໍ່ຄົບຖ້ວນ"),
                    message = BiText("Company Name and Lao Tax ID (TIN) are mandatory for LHSE vendor compliance.", "ກະລຸນາປ້ອນຊື່ບໍລິສັດ ແລະ ເລກປະຈຳຕົວຜູ້ເສຍອາກອນ (TIN)."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val code = "VND-LHSE-${(_uiState.value.vendors.size + 1).toString().padStart(3, '0')}"
        val newVendor = DemoVendor(
            id = "vnd-${System.currentTimeMillis()}",
            vendorCode = code,
            name = cleanName,
            category = category,
            taxId = cleanTax,
            contactPerson = contactPerson.trim().ifBlank { "Authorized Representative" },
            email = email.trim().ifBlank { "contact@vendor.la" },
            phone = phone.trim().ifBlank { "+856 21 000 000" },
            complianceScore = 85,
            activeContractsCount = 0,
            status = "Under Review"
        )
        _uiState.update { cur ->
            cur.copy(
                vendors = listOf(newVendor) + cur.vendors,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "VENDOR_REGISTERED",
                        target = "$code • $cleanName",
                        scopeCheck = "TIN: $cleanTax • Status: Under Review"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Vendor Registered ($code)", "ລົງທະບຽນຜູ້ສະໜອງສຳເລັດ"),
                message = BiText("$cleanName added to LHSE Vendor Directory pending compliance verification.", "ເພີ່ມ $cleanName ເຂົ້າບັນຊີຜູ້ສະໜອງ LHSE ແລ້ວ."),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun updateVendorStatus(vendor: DemoVendor, newStatus: String) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FINANCE_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Compliance Action Restricted", "ບໍ່ມີສິດປ່ຽນສະຖານະຜູ້ສະໜອງ (HTTP 403)"),
                    message = BiText("Only Procurement, Finance, or Executive roles may change vendor compliance status.", "ສະເພາະພະນັກງານຈັດຊື້, ການເງິນ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        showSweetAlert(
            SweetAlertState(
                type = if (newStatus == "Suspended") SweetAlertType.REJECTION else SweetAlertType.APPROVAL,
                title = BiText("Set Vendor Status: $newStatus", "ປ່ຽນສະຖານະຜູ້ສະໜອງເປັນ $newStatus"),
                message = BiText(
                    "Change ${vendor.name} (${vendor.vendorCode}) from ${vendor.status} to $newStatus?",
                    "ຢືນຢັນປ່ຽນສະຖານະຂອງ ${vendor.name} ເປັນ $newStatus?"
                ),
                confirmLabel = BiText("Confirm", "ຢືນຢັນ"),
                requireComment = newStatus == "Suspended",
                onConfirm = { remark ->
                    _uiState.update { cur ->
                        cur.copy(
                            vendors = cur.vendors.map { v ->
                                if (v.id == vendor.id) {
                                    val scoreDelta = when (newStatus) {
                                        "Preferred" -> 95
                                        "Approved" -> maxOf(v.complianceScore, 88)
                                        "Suspended" -> 45
                                        else -> v.complianceScore
                                    }
                                    v.copy(status = newStatus, complianceScore = scoreDelta)
                                } else v
                            },
                            auditLogs = listOf(
                                DemoAuditLog(
                                    id = "aud-${System.currentTimeMillis()}",
                                    timestamp = "Just now",
                                    actor = role.userDemoName,
                                    role = role.name,
                                    action = "VENDOR_STATUS_${newStatus.uppercase().replace(" ", "_")}",
                                    target = "${vendor.vendorCode} • ${vendor.name}",
                                    scopeCheck = remark.ifBlank { "Updated by ${role.title.en}" }
                                )
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Vendor Status Updated", "ອັບເດດສະຖານະຜູ້ສະໜອງສຳເລັດ"),
                            message = BiText("${vendor.name} is now marked $newStatus.", "${vendor.name} ຖືກອັບເດດເປັນ $newStatus ແລ້ວ."),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun publishTenderNotice(
        title: String,
        linkedPrNumber: String,
        deptCode: String,
        method: String,
        ceilingMlak: Double,
        closingDate: String
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Tender Publishing Restricted", "ບໍ່ມີສິດເປີດການປະມູນ (HTTP 403)"),
                    message = BiText("Switch to Procurement Officer, Executive, or Super Admin to publish tender notices.", "ສະເພາະພະນັກງານຈັດຊື້ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank() || ceilingMlak <= 0.0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Invalid Tender Notice", "ຂໍ້ມູນການປະມູນບໍ່ຄົບຖ້ວນ"),
                    message = BiText("Provide a tender title and a valid budget ceiling in M LAK.", "ກະລຸນາປ້ອນຫົວຂໍ້ການປະມູນ ແລະ ວົງເງິນກາງ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val tenderCode = "TND-LHSE-2026-0${(_uiState.value.tenders.size + 16)}"
        val newTender = DemoTenderNotice(
            id = "tnd-${System.currentTimeMillis()}",
            tenderCode = tenderCode,
            title = cleanTitle,
            linkedPrNumber = linkedPrNumber.ifBlank { "PR-2026-0194" },
            departmentCode = deptCode,
            procurementMethod = method,
            ceilingMlak = ceilingMlak,
            closingDate = closingDate.ifBlank { "30 Dec 2026" },
            bidsReceived = 0,
            stage = "Published",
            awardedVendor = null
        )
        _uiState.update { cur ->
            cur.copy(
                tenders = listOf(newTender) + cur.tenders,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "TENDER_PUBLISHED",
                        target = "$tenderCode • $cleanTitle",
                        scopeCheck = "$method • Ceiling ${"%.1f".format(ceilingMlak)}M LAK"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Tender Published ($tenderCode)", "ປະກາດເປີດຊອງປະມູນສຳເລັດ"),
                message = BiText("Tender $tenderCode linked to ${newTender.linkedPrNumber} is now open for sealed bids.", "ປະກາດການປະມູນ $tenderCode ແລ້ວ."),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun advanceTenderStage(tender: DemoTenderNotice, awardedVendorName: String? = null) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FINANCE_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Tender Committee Only", "ບໍ່ມີສິດດຳເນີນຂັ້ນຕອນປະມູນ (HTTP 403)"),
                    message = BiText("Only Procurement, Finance, or Executive committee members can advance tender stages.", "ສະເພາະຄະນະກຳມະການຈັດຊື້ເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStage = when (tender.stage) {
            "Published" -> "Sealed Bids Open"
            "Sealed Bids Open" -> "Technical Eval"
            "Technical Eval" -> "Awarded"
            else -> return
        }
        val winner = if (nextStage == "Awarded") {
            awardedVendorName ?: _uiState.value.vendors.firstOrNull { it.status == "Preferred" }?.name ?: "Lao Tech Systems Co., Ltd"
        } else null

        showSweetAlert(
            SweetAlertState(
                type = if (nextStage == "Awarded") SweetAlertType.APPROVAL else SweetAlertType.CONFIRMATION,
                title = BiText("Advance ${tender.tenderCode} → $nextStage", "ເລື່ອນຂັ້ນຕອນ ${tender.tenderCode} → $nextStage"),
                message = BiText(
                    if (nextStage == "Awarded")
                        "Award tender to $winner and auto-generate a Pending Sign contract in Contract Tracking?"
                    else
                        "Move ${tender.tenderCode} from ${tender.stage} to $nextStage with committee audit log?",
                    if (nextStage == "Awarded")
                        "ມອບໝາຍຜົນການປະມູນໃຫ້ $winner ແລະ ສ້າງຮ່າງສັນຍາອັດຕະໂນມັດ?"
                    else
                        "ຢືນຢັນເລື່ອນຂັ້ນຕອນການປະມູນເປັນ $nextStage?"
                ),
                confirmLabel = BiText(if (nextStage == "Awarded") "Award Tender" else "Advance", "ຢືນຢັນ"),
                onConfirm = {
                    _uiState.update { cur ->
                        val updatedTenders = cur.tenders.map { t ->
                            if (t.id == tender.id) {
                                t.copy(
                                    stage = nextStage,
                                    bidsReceived = if (nextStage == "Sealed Bids Open") maxOf(t.bidsReceived, 3) else t.bidsReceived,
                                    awardedVendor = winner ?: t.awardedVendor
                                )
                            } else t
                        }
                        val updatedContracts = if (nextStage == "Awarded" && winner != null) {
                            val ctrCode = "CTR-LHSE-2026-0${cur.vendorContracts.size + 70}"
                            listOf(
                                DemoVendorContract(
                                    id = "cnt-${System.currentTimeMillis()}",
                                    contractNumber = ctrCode,
                                    title = tender.title,
                                    vendorName = winner,
                                    departmentCode = tender.departmentCode,
                                    linkedRef = tender.tenderCode,
                                    valueMlak = (tender.ceilingMlak * 0.94),
                                    disbursedMlak = 0.0,
                                    startDate = "15 Dec 2026",
                                    endDate = "14 Dec 2027",
                                    renewalNoticeDays = 365,
                                    milestonesCompleted = 0,
                                    totalMilestones = 4,
                                    status = "Pending Sign"
                                )
                            ) + cur.vendorContracts
                        } else cur.vendorContracts

                        cur.copy(
                            tenders = updatedTenders,
                            vendorContracts = updatedContracts,
                            auditLogs = listOf(
                                DemoAuditLog(
                                    id = "aud-${System.currentTimeMillis()}",
                                    timestamp = "Just now",
                                    actor = role.userDemoName,
                                    role = role.name,
                                    action = "TENDER_STAGE_${nextStage.uppercase().replace(" ", "_")}",
                                    target = tender.tenderCode,
                                    scopeCheck = winner?.let { "Awarded to $it" } ?: "Committee verified"
                                )
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Tender Updated ($nextStage)", "ອັບເດດຂັ້ນຕອນປະມູນສຳເລັດ"),
                            message = BiText(
                                if (winner != null) "${tender.tenderCode} awarded to $winner and contract drafted."
                                else "${tender.tenderCode} moved to $nextStage.",
                                "ອັບເດດ ${tender.tenderCode} ເປັນ $nextStage ແລ້ວ."
                            ),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun registerVendorContract(
        title: String,
        vendorName: String,
        deptCode: String,
        linkedRef: String,
        valueMlak: Double,
        startDate: String,
        endDate: String,
        totalMilestones: Int
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FINANCE_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Contract Registry Restricted", "ບໍ່ມີສິດບັນທຶກສັນຍາ (HTTP 403)"),
                    message = BiText("Only Procurement, Finance, or Executive roles may register vendor contracts.", "ສະເພາະພະນັກງານຈັດຊື້, ການເງິນ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank() || valueMlak <= 0.0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Invalid Contract Details", "ຂໍ້ມູນສັນຍາບໍ່ຄົບຖ້ວນ"),
                    message = BiText("Provide a contract title and positive value in M LAK.", "ກະລຸນາປ້ອນຫົວຂໍ້ສັນຍາ ແລະ ມູນຄ່າສັນຍາ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val ctrCode = "CTR-LHSE-2026-0${(_uiState.value.vendorContracts.size + 70)}"
        val newContract = DemoVendorContract(
            id = "cnt-${System.currentTimeMillis()}",
            contractNumber = ctrCode,
            title = cleanTitle,
            vendorName = vendorName,
            departmentCode = deptCode,
            linkedRef = linkedRef.ifBlank { "PO-2026-NEW" },
            valueMlak = valueMlak,
            disbursedMlak = 0.0,
            startDate = startDate.ifBlank { "15 Dec 2026" },
            endDate = endDate.ifBlank { "14 Dec 2027" },
            renewalNoticeDays = 365,
            milestonesCompleted = 0,
            totalMilestones = totalMilestones.coerceIn(1, 12),
            status = "Active"
        )
        _uiState.update { cur ->
            cur.copy(
                vendorContracts = listOf(newContract) + cur.vendorContracts,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "VENDOR_CONTRACT_REGISTERED",
                        target = "$ctrCode • $vendorName",
                        scopeCheck = "${"%.1f".format(valueMlak)}M LAK • ${newContract.totalMilestones} Milestones"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Contract Registered ($ctrCode)", "ບັນທຶກສັນຍາໃໝ່ສຳເລັດ"),
                message = BiText("$cleanTitle with $vendorName is now active in LHSE Contract Tracking.", "ບັນທຶກສັນຍາ $ctrCode ກັບ $vendorName ສຳເລັດແລ້ວ."),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun recordContractMilestone(contract: DemoVendorContract) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FINANCE_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Milestone Release Restricted", "ບໍ່ມີສິດອະນຸມັດງວດສັນຍາ (HTTP 403)"),
                    message = BiText("Only Procurement, Finance, or Executive roles may certify contract milestones.", "ສະເພາະພະນັກງານຈັດຊື້, ການເງິນ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        if (contract.milestonesCompleted >= contract.totalMilestones) return
        val nextCount = contract.milestonesCompleted + 1
        val trancheMlak = contract.valueMlak / contract.totalMilestones.coerceAtLeast(1)
        val nextDisbursed = (contract.disbursedMlak + trancheMlak).coerceAtMost(contract.valueMlak)
        val nextStatus = if (nextCount >= contract.totalMilestones) "Completed" else "Active"

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.APPROVAL,
                title = BiText("Certify Milestone $nextCount/${contract.totalMilestones}", "ຢືນຢັນມອບຮັບງວດທີ $nextCount/${contract.totalMilestones}"),
                message = BiText(
                    "Release ${"%.2f".format(trancheMlak)}M LAK for ${contract.contractNumber} (${contract.vendorName})?",
                    "ອະນຸມັດຈ່າຍງວດ ${"%.2f".format(trancheMlak)}M LAK ສຳລັບສັນຍາ ${contract.contractNumber}?"
                ),
                confirmLabel = BiText("Certify & Disburse", "ຢືນຢັນງວດ"),
                onConfirm = {
                    _uiState.update { cur ->
                        cur.copy(
                            vendorContracts = cur.vendorContracts.map { c ->
                                if (c.id == contract.id) {
                                    c.copy(
                                        milestonesCompleted = nextCount,
                                        disbursedMlak = nextDisbursed,
                                        status = nextStatus
                                    )
                                } else c
                            },
                            auditLogs = listOf(
                                DemoAuditLog(
                                    id = "aud-${System.currentTimeMillis()}",
                                    timestamp = "Just now",
                                    actor = role.userDemoName,
                                    role = role.name,
                                    action = "CONTRACT_MILESTONE_CERTIFIED",
                                    target = "${contract.contractNumber} (M$nextCount/${contract.totalMilestones})",
                                    scopeCheck = "Disbursed ${"%.2f".format(nextDisbursed)} / ${"%.1f".format(contract.valueMlak)}M LAK"
                                )
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Milestone Certified", "ຢືນຢັນງວດສັນຍາສຳເລັດ"),
                            message = BiText(
                                "${contract.contractNumber} updated to $nextCount/${contract.totalMilestones} milestones ($nextStatus).",
                                "ອັບເດດງວດສັນຍາ ${contract.contractNumber} ເປັນ $nextCount/${contract.totalMilestones} ແລ້ວ."
                            ),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }
}




