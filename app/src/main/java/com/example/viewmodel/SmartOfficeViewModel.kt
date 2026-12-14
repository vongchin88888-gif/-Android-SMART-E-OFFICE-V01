package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BlueprintDeliverablesJtoR
import com.example.data.CloudAuditLogEntry
import com.example.data.CloudBackupRetentionPolicy
import com.example.data.CloudBackupRetentionRepository
import com.example.data.CloudBackupSnapshot
import com.example.data.CloudBlueprintDeliverable
import com.example.data.CloudEnterpriseTask
import com.example.data.CloudModuleState
import com.example.data.CloudRbacSecurityPolicy
import com.example.data.CloudRbacSecurityRepository
import com.example.data.CloudUserPermission
import com.example.data.CloudflareEdgeConnectionStatus
import com.example.data.CloudflareEdgeGatewayState
import com.example.data.CloudflareEdgeRepository
import com.example.data.DEFAULT_EXECUTIVE_ONLY_MODULES
import com.example.data.DEFAULT_STAFF_READABLE_MODULES
import com.example.data.DEFAULT_STAFF_WRITABLE_MODULES
import com.example.data.DemoRepository
import com.example.data.EnterpriseModuleKey
import com.example.data.LhseCloudRepository
import com.example.data.MatrixCellPermission
import com.example.data.ModuleAccessLevel
import com.example.data.ModuleCloudCodec
import com.example.data.OperationType
import com.example.data.RbacAccessEvaluator
import com.example.data.handleFirestoreError
import com.example.model.*
import com.example.util.DailyBackupWorkScheduler
import com.example.util.NetworkConnectivityMonitor
import com.example.util.WorkManagerScheduleInfo
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.*

enum class BulkSyncPhase {
    IDLE,
    ACTIVE,
    COMPLETED,
    WARNING
}

data class BulkSyncBannerState(
    val phase: BulkSyncPhase = BulkSyncPhase.IDLE,
    val titleEn: String = "",
    val titleLo: String = "",
    val currentTarget: String = "",
    val completedSteps: Int = 0,
    val totalSteps: Int = 0
) {
    val isVisible: Boolean
        get() = phase != BulkSyncPhase.IDLE

    val isDeterminate: Boolean
        get() = totalSteps > 0

    val progressFraction: Float
        get() = if (totalSteps > 0) {
            (completedSteps.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}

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
    val archivedDocuments: List<DemoArchivedDocument> = DemoRepository.initialArchivedDocuments,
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
    val fleetDrivers: List<DemoFleetDriver> = DemoRepository.initialFleetDrivers,
    val fleetGpsUnits: List<DemoFleetGpsUnit> = DemoRepository.initialFleetGpsUnits,
    val hseIncidents: List<DemoHseIncident> = DemoRepository.initialHseIncidents,
    val hseAudits: List<DemoHseSafetyAudit> = DemoRepository.initialHseAudits,
    val hseCompliance: List<DemoHseComplianceItem> = DemoRepository.initialHseCompliance,
    val hseProtocols: List<DemoHseEmergencyProtocol> = DemoRepository.initialHseProtocols,
    val hseDaysWithoutLti: Int = 148,
    val smartMeters: List<DemoSmartMeter> = DemoRepository.initialSmartMeters,
    val carbonRecords: List<DemoCarbonRecord> = DemoRepository.initialCarbonRecords,
    val energyAudits: List<DemoEnergyAudit> = DemoRepository.initialEnergyAudits,
    val esgPillars: List<DemoEsgReportPillar> = DemoRepository.initialEsgPillars,
    val esgRenewableSharePct: Int = 84,
    val legalContracts: List<DemoLegalContract> = DemoRepository.initialLegalContracts,
    val regulatoryFilings: List<DemoRegulatoryFiling> = DemoRepository.initialRegulatoryFilings,
    val litigationCases: List<DemoLitigationCase> = DemoRepository.initialLitigationCases,
    val complianceChecklists: List<DemoComplianceChecklist> = DemoRepository.initialComplianceChecklists,
    val enterpriseRisks: List<DemoEnterpriseRisk> = DemoRepository.initialEnterpriseRisks,
    val riskMitigationPlans: List<DemoRiskMitigationPlan> = DemoRepository.initialRiskMitigationPlans,
    val riskKriMonitors: List<DemoRiskKriMonitor> = DemoRepository.initialRiskKriMonitors,
    val itInfraAssets: List<DemoItInfraAsset> = DemoRepository.initialItInfraAssets,
    val vulnerabilityAlerts: List<DemoVulnerabilityAlert> = DemoRepository.initialVulnerabilityAlerts,
    val accessControlLogs: List<DemoAccessControlLog> = DemoRepository.initialAccessControlLogs,
    val cyberIncidentTickets: List<DemoCyberIncidentTicket> = DemoRepository.initialCyberIncidentTickets,
    val lastCyberScanLabel: String = "Today 09:40 (DEMO)",
    val boardMeetings: List<DemoBoardMeeting> = DemoRepository.initialBoardMeetings,
    val corporateResolutions: List<DemoCorporateResolution> = DemoRepository.initialCorporateResolutions,
    val executiveReports: List<DemoExecutiveReport> = DemoRepository.initialExecutiveReports,
    val projectCharters: List<DemoProjectCharter> = DemoRepository.initialProjectCharters,
    val projectMilestones: List<DemoProjectMilestone> = DemoRepository.initialProjectMilestones,
    val resourceAllocations: List<DemoResourceAllocation> = DemoRepository.initialResourceAllocations,
    val capexProposals: List<DemoCapexProposal> = DemoRepository.initialCapexProposals,
    val opexCostCenters: List<DemoOpexCostCenter> = DemoRepository.initialOpexCostCenters,
    val cashFlowPeriods: List<DemoCashFlowPeriod> = DemoRepository.initialCashFlowPeriods,
    val cashFlowScenario: String = "Base Case",
    val ledgerAuditEntries: List<DemoLedgerAuditEntry> = DemoRepository.initialLedgerAuditEntries,
    val supplierDeliveries: List<DemoSupplierDelivery> = DemoRepository.initialSupplierDeliveries,
    val warehouseFlows: List<DemoWarehouseFlowMovement> = DemoRepository.initialWarehouseFlows,
    val logisticsDispatches: List<DemoLogisticsDispatch> = DemoRepository.initialLogisticsDispatches,
    val inventoryTurnovers: List<DemoInventoryTurnoverMetric> = DemoRepository.initialInventoryTurnovers,
    val predictiveForecasts: List<DemoPredictiveMaintForecast> = DemoRepository.initialPredictiveForecasts,
    val assetUtilizations: List<DemoAssetUtilizationRow> = DemoRepository.initialAssetUtilizations,
    val assetLifecycleCurves: List<DemoAssetLifecycleCurve> = DemoRepository.initialAssetLifecycleCurves,
    val assetAutoAuditLogs: List<DemoAssetAutoAuditLog> = DemoRepository.initialAssetAutoAuditLogs,
    val buildingFloorZones: List<DemoBuildingFloorZone> = DemoRepository.initialBuildingFloorZones,
    val hvacClimateZones: List<DemoHvacClimateZone> = DemoRepository.initialHvacZones,
    val smartLightingSchedules: List<DemoSmartLightingSchedule> = DemoRepository.initialLightingSchedules,
    val iotMaintenanceAlerts: List<DemoIotMaintenanceAlert> = DemoRepository.initialIotMaintAlerts,
    val bmsEcoModeEnabled: Boolean = false,
    val fleetPredictiveRoutes: List<DemoFleetPredictiveRoute> = DemoRepository.initialFleetPredictiveRoutes,
    val autoDispatchAssignments: List<DemoAutoDispatchAssignment> = DemoRepository.initialAutoDispatchAssignments,
    val fleetFuelMetrics: List<DemoFleetFuelMetric> = DemoRepository.initialFleetFuelMetrics,
    val fleetAutoPilotEnabled: Boolean = true,
    val meetings: List<DemoMeetingBooking> = DemoRepository.meetingBookings,
    val meetingRooms: List<DemoMeetingRoom> = DemoRepository.meetingRooms,
    val equipmentResources: List<DemoEquipmentResource> = DemoRepository.initialEquipmentResources,
    val equipmentReservations: List<DemoEquipmentReservation> = DemoRepository.initialEquipmentReservations,
    val visitorPasses: List<DemoVisitorPass> = DemoRepository.initialVisitorPasses,
    val hotDesks: List<DemoHotDesk> = DemoRepository.initialHotDesks,
    val cafeteriaMenu: List<DemoCafeteriaMenuItem> = DemoRepository.initialCafeteriaMenu,
    val cafeteriaOrders: List<DemoCafeteriaOrder> = DemoRepository.initialCafeteriaOrders,
    val assets: List<DemoAssetItem> = DemoRepository.assets,
    val assetAssignments: List<DemoAssetAssignmentLog> = DemoRepository.initialAssetAssignments,
    val depreciationLogs: List<DemoDepreciationLog> = DemoRepository.initialDepreciationLogs,
    val assetQrAuditLogs: List<DemoAssetQrAuditLog> = DemoRepository.initialAssetQrAudits,
    val warehouseStock: List<DemoWarehouseStockItem> = DemoRepository.initialWarehouseStock,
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
    val excelImportCountSimulated: Int = 0,
    // Firebase Auth & Cloud Firestore Sync State
    val signedInUid: String? = null,
    val signedInName: String? = null,
    val signedInEmail: String? = null,
    val cloudSyncConnected: Boolean = false,
    val cloudSyncStatus: String = "Local Session",
    val cloudErrorMessage: String? = null,
    val cloudTasks: List<CloudEnterpriseTask> = emptyList(),
    val syncedModulesMap: Map<EnterpriseModuleKey, CloudModuleState> = emptyMap(),
    val blueprintCloudMap: Map<String, CloudBlueprintDeliverable> = emptyMap(),
    val cloudSyncSheetOpen: Boolean = false,
    val cloudSyncSheetInitialTab: Int = 0,
    val isManualSyncingAll: Boolean = false,
    val isDeviceOnline: Boolean = true,
    val isFirestoreNetworkEnabled: Boolean = true,
    val isServingFromCache: Boolean = false,
    val pendingWriteModuleKeys: Set<EnterpriseModuleKey> = emptySet(),
    val cachedModuleKeys: Set<EnterpriseModuleKey> = emptySet(),
    val syncingModuleKeys: Set<EnterpriseModuleKey> = emptySet(),
    val lastCloudSyncTimeLabel: String = "--:--:--",
    // Automated Daily Cloud Backup Scheduling & Enterprise Data Retention State
    val backupRetentionPolicy: CloudBackupRetentionPolicy = CloudBackupRetentionPolicy(),
    val cloudBackups: List<CloudBackupSnapshot> = emptyList(),
    val workManagerScheduleInfo: WorkManagerScheduleInfo = WorkManagerScheduleInfo(),
    val isRunningBackup: Boolean = false,
    val isRunningRetentionPurge: Boolean = false,
    val verifyingBackupId: String? = null,
    val backupActionFeedback: String? = null,
    // Centralized Cloud Audit Log Viewer State (Immutable Firestore WORM stream)
    val cloudAuditLogs: List<CloudAuditLogEntry> = emptyList(),
    val isAppendingAuditLog: Boolean = false,
    // Animated Top Bulk Synchronization Banner State
    val bulkSyncBanner: BulkSyncBannerState = BulkSyncBannerState(),
    // Firestore Security Rules RBAC Configuration & Managed User Permissions State
    val rbacSecurityPolicy: CloudRbacSecurityPolicy = CloudRbacSecurityPolicy(),
    val managedUserPermissions: List<CloudUserPermission> = emptyList(),
    val isSavingSecurityPolicy: Boolean = false,
    val securityActionFeedback: String? = null,
    // Cloudflare Workers Edge Cache & Firebase Auth Proxy Layer State
    val cloudflareEdge: CloudflareEdgeGatewayState = CloudflareEdgeGatewayState()
) {
    val isCloudOnline: Boolean
        get() = isDeviceOnline && isFirestoreNetworkEnabled && !isServingFromCache

    val pendingWritesCount: Int
        get() = (pendingWriteModuleKeys + syncingModuleKeys).size
}

class SmartOfficeViewModel(
    private val cloudRepository: LhseCloudRepository? = null,
    private val currentUserId: String? = null,
    private val signedInDisplayName: String? = null,
    private val signedInEmail: String? = null,
    private val networkMonitor: NetworkConnectivityMonitor? = null,
    private val backupRepository: CloudBackupRetentionRepository? = null,
    private val backupScheduler: DailyBackupWorkScheduler? = null,
    private val rbacSecurityRepository: CloudRbacSecurityRepository? = null,
    private val cloudflareEdgeRepository: CloudflareEdgeRepository? = null
) : ViewModel() {
    private val initialEdgeValidation = cloudflareEdgeRepository?.endpointValidation
    private val _uiState = MutableStateFlow(
        SmartOfficeUiState(
            signedInUid = currentUserId,
            signedInName = signedInDisplayName,
            signedInEmail = signedInEmail,
            cloudSyncConnected = cloudRepository != null && !currentUserId.isNullOrBlank(),
            cloudSyncStatus = if (cloudRepository != null && !currentUserId.isNullOrBlank()) "Connecting..." else "Local Session",
            isDeviceOnline = networkMonitor?.isCurrentlyOnline() ?: true,
            cloudflareEdge = CloudflareEdgeGatewayState(
                endpointUrl = initialEdgeValidation?.normalizedUrl.orEmpty(),
                isEndpointConfigured = initialEdgeValidation?.isConfiguredAndSafe == true,
                endpointValidationReason = initialEdgeValidation?.reason,
                connectionStatus = if (initialEdgeValidation?.isConfiguredAndSafe == true) {
                    CloudflareEdgeConnectionStatus.CHECKING
                } else {
                    CloudflareEdgeConnectionStatus.UNCONFIGURED
                }
            )
        )
    )
    val uiState: StateFlow<SmartOfficeUiState> = _uiState.asStateFlow()
    private var preferencesHydrated = false
    private var cloudProfileApplied = false
    private val lastSyncedModulePayloads = mutableMapOf<EnterpriseModuleKey, String>()
    private val moduleRevisions = mutableMapOf<EnterpriseModuleKey, Int>()
    private var initialModulesHydrated = false
    private var pendingAutoSyncJob: Job? = null
    private var bulkSyncDismissJob: Job? = null

    private fun startBulkSyncBanner(
        titleEn: String,
        titleLo: String,
        currentTarget: String,
        totalSteps: Int = 0,
        completedSteps: Int = 0
    ) {
        bulkSyncDismissJob?.cancel()
        _uiState.update {
            it.copy(
                bulkSyncBanner = BulkSyncBannerState(
                    phase = BulkSyncPhase.ACTIVE,
                    titleEn = titleEn,
                    titleLo = titleLo,
                    currentTarget = currentTarget,
                    completedSteps = completedSteps,
                    totalSteps = totalSteps
                )
            )
        }
    }

    private fun updateBulkSyncProgress(
        completedSteps: Int,
        totalSteps: Int,
        currentTarget: String
    ) {
        _uiState.update { cur ->
            if (cur.bulkSyncBanner.phase != BulkSyncPhase.ACTIVE) return@update cur
            cur.copy(
                bulkSyncBanner = cur.bulkSyncBanner.copy(
                    completedSteps = completedSteps,
                    totalSteps = totalSteps,
                    currentTarget = currentTarget
                )
            )
        }
    }

    private fun finishBulkSyncBanner(
        titleEn: String,
        titleLo: String,
        detail: String,
        hasWarning: Boolean = false,
        totalSteps: Int = 0
    ) {
        bulkSyncDismissJob?.cancel()
        _uiState.update {
            it.copy(
                bulkSyncBanner = BulkSyncBannerState(
                    phase = if (hasWarning) BulkSyncPhase.WARNING else BulkSyncPhase.COMPLETED,
                    titleEn = titleEn,
                    titleLo = titleLo,
                    currentTarget = detail,
                    completedSteps = totalSteps,
                    totalSteps = totalSteps
                )
            )
        }
        bulkSyncDismissJob = viewModelScope.launch {
            delay(2600L)
            _uiState.update { cur ->
                if (cur.bulkSyncBanner.phase == BulkSyncPhase.COMPLETED ||
                    cur.bulkSyncBanner.phase == BulkSyncPhase.WARNING
                ) {
                    cur.copy(bulkSyncBanner = BulkSyncBannerState())
                } else {
                    cur
                }
            }
        }
    }

    init {
        if (networkMonitor != null) {
            viewModelScope.launch {
                networkMonitor.observeIsOnline().collect { online ->
                    _uiState.update { state ->
                        state.copy(
                            isDeviceOnline = online,
                            cloudSyncStatus = resolveCloudStatusLabel(
                                online = online,
                                firestoreEnabled = state.isFirestoreNetworkEnabled,
                                fromCache = state.isServingFromCache,
                                pendingCount = state.pendingWritesCount,
                                isManualSyncing = state.isManualSyncingAll
                            )
                        )
                    }
                }
            }
        }
        if (backupScheduler != null) {
            viewModelScope.launch {
                backupScheduler.observeScheduleInfo().collect { scheduleInfo ->
                    _uiState.update { it.copy(workManagerScheduleInfo = scheduleInfo) }
                }
            }
        }
        if (cloudRepository != null && !currentUserId.isNullOrBlank()) {
            initializeCloudSync(cloudRepository, currentUserId)
        }
        if (backupRepository != null && !currentUserId.isNullOrBlank()) {
            initializeBackupAndRetention(backupRepository, currentUserId)
        }
        if (cloudflareEdgeRepository?.endpointValidation?.isConfiguredAndSafe == true) {
            probeCloudflareEdgeHealth()
        }
    }

    private fun initializeBackupAndRetention(
        repo: CloudBackupRetentionRepository,
        uid: String
    ) {
        viewModelScope.launch {
            repo.getOrCreateDefaultPolicy().onSuccess { policy ->
                _uiState.update { it.copy(backupRetentionPolicy = policy) }
                backupScheduler?.syncScheduleWithPolicy(policy)
            }.onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }

        viewModelScope.launch {
            try {
                repo.observeBackupRetentionPolicy(uid).collect { policy ->
                    if (policy != null) {
                        _uiState.update { it.copy(backupRetentionPolicy = policy) }
                        backupScheduler?.syncScheduleWithPolicy(policy)
                    }
                }
            } catch (e: CancellationException) {
                val fsEx = e.cause as? FirebaseFirestoreException
                if (fsEx == null) throw e
                _uiState.update { it.copy(cloudErrorMessage = fsEx.localizedMessage) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cloudErrorMessage = e.localizedMessage) }
            }
        }

        viewModelScope.launch {
            try {
                repo.observeBackupSnapshots(uid).collect { snapshots ->
                    _uiState.update { it.copy(cloudBackups = snapshots) }
                }
            } catch (e: CancellationException) {
                val fsEx = e.cause as? FirebaseFirestoreException
                if (fsEx == null) throw e
                _uiState.update { it.copy(cloudErrorMessage = fsEx.localizedMessage) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cloudErrorMessage = e.localizedMessage) }
            }
        }
    }

    private fun currentTimeStampLabel(): String =
        SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())

    private fun resolveCloudStatusLabel(
        online: Boolean,
        firestoreEnabled: Boolean,
        fromCache: Boolean,
        pendingCount: Int,
        isManualSyncing: Boolean
    ): String = when {
        isManualSyncing -> "Syncing..."
        !online -> "Offline (Device)"
        !firestoreEnabled -> "Offline (Paused)"
        pendingCount > 0 -> "$pendingCount Pending"
        fromCache -> "Cached"
        else -> "Live Synced"
    }

    private fun initializeCloudSync(repo: LhseCloudRepository, uid: String) {
        val current = _uiState.value
        val displayName = signedInDisplayName?.takeIf { it.isNotBlank() } ?: current.currentRole.userDemoName
        val email = signedInEmail?.takeIf { it.isNotBlank() } ?: "officer@lhse.la"

        viewModelScope.launch {
            repo.ensureUserProfile(
                displayName = displayName,
                email = email,
                roleId = current.currentRole.name,
                departmentCode = departmentCodeForRole(current.currentRole),
                languageCode = current.language.name,
                darkMode = current.darkMode
            ).onSuccess {
                repo.appendAuditLog(
                    actor = displayName,
                    role = current.currentRole.name,
                    action = "USER_AUTH_SIGNED_IN",
                    target = "Google OAuth ($email • UID:${uid.take(8)})",
                    scopeCheck = "Firebase Auth + Credential Manager Verified"
                )
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        cloudSyncStatus = "Sync Warning",
                        cloudErrorMessage = handleFirestoreError(err, OperationType.WRITE, "users/$uid")
                    )
                }
            }
            startBulkSyncBanner(
                titleEn = "Hydrating Enterprise Cloud Workspace",
                titleLo = "ກຳລັງຊິງຄ໌ຂໍ້ມູນອົງກອນກັບ Cloud",
                currentTarget = "Preparing 19 LHSE modules & Phase 0 A–R",
                totalSteps = 3,
                completedSteps = 0
            )
            repo.seedInitialApprovalsIfEmpty(DemoRepository.approvalItems)
            updateBulkSyncProgress(1, 3, "Syncing 19 Enterprise Modules (M01–M19)")

            // Seed all 19 enterprise modules and 18 Phase 0 Blueprint deliverables (A-R) if missing
            val initialSnapshots = withContext(Dispatchers.Default) {
                EnterpriseModuleKey.entries.map { key ->
                    ModuleCloudCodec.encodeModule(key, _uiState.value)
                }
            }
            initialSnapshots.forEach { snap ->
                lastSyncedModulePayloads.putIfAbsent(snap.key, snap.payloadJson)
                moduleRevisions.putIfAbsent(snap.key, 1)
            }
            var initError: String? = null
            repo.seedMissingModules(initialSnapshots).onFailure { err ->
                initError = handleFirestoreError(err, OperationType.CREATE, "users/$uid/modules")
                _uiState.update { it.copy(cloudErrorMessage = initError) }
            }
            updateBulkSyncProgress(2, 3, "Syncing Phase 0 Blueprint Deliverables (A–R)")
            repo.seedMissingBlueprints(BlueprintDeliverablesJtoR.allDeliverables).onFailure { err ->
                val bpErr = handleFirestoreError(err, OperationType.CREATE, "users/$uid/blueprints")
                if (initError == null) initError = bpErr
                _uiState.update { it.copy(cloudErrorMessage = bpErr) }
            }
            initialModulesHydrated = true
            finishBulkSyncBanner(
                titleEn = if (initError == null) "Cloud Workspace Synchronized" else "Cloud Sync Warning",
                titleLo = if (initError == null) "ຊິງຄ໌ຂໍ້ມູນ Cloud ຄົບຖ້ວນແລ້ວ" else "ແຈ້ງເຕືອນການຊິງຄ໌ Cloud",
                detail = if (initError == null) "19 Modules & 18 Phase 0 Blueprints Live" else initError ?: "",
                hasWarning = initError != null,
                totalSteps = 3
            )
        }

        // 1. Live User Workspace Profile listener
        viewModelScope.launch {
            try {
                repo.observeUserProfile(uid).collect { profile ->
                    if (profile != null) {
                        _uiState.update { state ->
                            val resolvedRole = RbacRole.entries.find { it.name == profile.roleId } ?: state.currentRole
                            val resolvedLang = if (profile.languageCode == "LO") AppLanguage.LO else AppLanguage.EN
                            if (!cloudProfileApplied) {
                                cloudProfileApplied = true
                                state.copy(
                                    currentRole = resolvedRole,
                                    language = resolvedLang,
                                    darkMode = profile.darkMode,
                                    signedInName = profile.displayName.ifBlank { state.signedInName },
                                    signedInEmail = profile.email.ifBlank { state.signedInEmail },
                                    cloudSyncConnected = true,
                                    cloudSyncStatus = "Live Synced",
                                    cloudErrorMessage = null
                                )
                            } else {
                                state.copy(
                                    cloudSyncConnected = true,
                                    cloudSyncStatus = "Live Synced",
                                    cloudErrorMessage = null
                                )
                            }
                        }
                    }
                }
            } catch (e: Throwable) {
                val fsEx = e as? FirebaseFirestoreException ?: e.cause as? FirebaseFirestoreException
                if (e is CancellationException && fsEx == null) throw e
                val msg = handleFirestoreError(fsEx ?: e, OperationType.GET, "users/$uid")
                _uiState.update { it.copy(cloudSyncStatus = "Sync Error", cloudErrorMessage = msg) }
            }
        }

        // 2. Live Immutable Audit Logs listener
        viewModelScope.launch {
            try {
                repo.observeAuditLogs(uid).collect { cloudLogs ->
                    val formatter = SimpleDateFormat("dd MMM HH:mm", Locale.US)
                    val mapped = cloudLogs.map { entry ->
                        val tsLabel = entry.createdAt?.toDate()?.let { formatter.format(it) } ?: "Cloud Sync"
                        DemoAuditLog(
                            id = "cloud-${entry.id}",
                            timestamp = tsLabel,
                            actor = entry.actor,
                            role = entry.role,
                            action = entry.action,
                            target = entry.target,
                            scopeCheck = "${entry.scopeCheck} • Cloud"
                        )
                    }
                    _uiState.update { state ->
                        val localOnly = state.auditLogs.filterNot { it.id.startsWith("cloud-") }
                        state.copy(
                            cloudAuditLogs = cloudLogs,
                            auditLogs = mapped + localOnly,
                            cloudSyncConnected = true,
                            cloudSyncStatus = "Live Synced"
                        )
                    }
                }
            } catch (e: Throwable) {
                val fsEx = e as? FirebaseFirestoreException ?: e.cause as? FirebaseFirestoreException
                if (e is CancellationException && fsEx == null) throw e
                val msg = handleFirestoreError(fsEx ?: e, OperationType.LIST, "users/$uid/auditLogs")
                _uiState.update { it.copy(cloudErrorMessage = msg) }
            }
        }

        // 3. Live Approval Decisions listener
        viewModelScope.launch {
            try {
                repo.observeApprovals(uid).collect { cloudApprovals ->
                    if (cloudApprovals.isEmpty()) return@collect
                    _uiState.update { state ->
                        val byId = cloudApprovals.associateBy { it.id }
                        val byRef = cloudApprovals.associateBy { it.refCode }
                        val merged = state.approvals.map { local ->
                            val match = byId[local.id] ?: byRef[local.refCode]
                            if (match != null) {
                                val updatedHistory = if (!match.decisionComment.isNullOrBlank() &&
                                    local.history.none { it.contains(match.decisionComment) }
                                ) {
                                    local.history + "Cloud • ${match.status}: ${match.decisionComment}"
                                } else {
                                    local.history
                                }
                                local.copy(
                                    status = match.status,
                                    currentStep = if (match.status == "Pending") local.currentStep else "${match.status} (Cloud Verified)",
                                    history = updatedHistory
                                )
                            } else {
                                local
                            }
                        }
                        state.copy(
                            approvals = merged,
                            cloudSyncConnected = true,
                            cloudSyncStatus = "Live Synced"
                        )
                    }
                }
            } catch (e: Throwable) {
                val fsEx = e as? FirebaseFirestoreException ?: e.cause as? FirebaseFirestoreException
                if (e is CancellationException && fsEx == null) throw e
                val msg = handleFirestoreError(fsEx ?: e, OperationType.LIST, "users/$uid/approvals")
                _uiState.update { it.copy(cloudErrorMessage = msg) }
            }
        }

        // 4. Live Cloud Enterprise Tasks listener
        viewModelScope.launch {
            try {
                repo.observeTasks(uid).collect { cloudTaskList ->
                    val mappedTasks = cloudTaskList.map { ct ->
                        DemoProjectTask(
                            id = "cloud-${ct.id}",
                            projectCode = "CLOUD-${ct.departmentCode}",
                            title = ct.title,
                            owner = ct.assigneeName,
                            departmentCode = ct.departmentCode,
                            milestone = "Due ${ct.dueDate} • ${ct.priority}",
                            progress = when (ct.status) {
                                "Completed" -> 1.0f
                                "In Progress" -> 0.55f
                                else -> 0.1f
                            },
                            status = ct.status
                        )
                    }
                    _uiState.update { state ->
                        val baseTasks = state.tasks.filterNot { it.id.startsWith("cloud-") }
                        state.copy(
                            cloudTasks = cloudTaskList,
                            tasks = mappedTasks + baseTasks,
                            cloudSyncConnected = true,
                            cloudSyncStatus = "Live Synced"
                        )
                    }
                }
            } catch (e: Throwable) {
                val fsEx = e as? FirebaseFirestoreException ?: e.cause as? FirebaseFirestoreException
                if (e is CancellationException && fsEx == null) throw e
                val msg = handleFirestoreError(fsEx ?: e, OperationType.LIST, "users/$uid/tasks")
                _uiState.update { it.copy(cloudErrorMessage = msg) }
            }
        }

        // 5. Live 19 Enterprise Modules (M01-M19) real-time listener with SnapshotMetadata
        viewModelScope.launch {
            try {
                repo.observeModuleStates(uid).collect { syncSnap ->
                    val cloudModules = syncSnap.modules
                    val resolvedMap = mutableMapOf<EnterpriseModuleKey, CloudModuleState>()
                    cloudModules.forEach { mod ->
                        val key = EnterpriseModuleKey.entries.firstOrNull { it.name == mod.moduleKey }
                        if (key != null) {
                            resolvedMap[key] = mod
                            moduleRevisions[key] = mod.revision
                        }
                    }

                    // Only apply modules whose remote payload actually changed (zero echo / zero redundant decode)
                    val changedEntries = resolvedMap.filter { (key, mod) ->
                        mod.payloadJson.length >= 2 && lastSyncedModulePayloads[key] != mod.payloadJson
                    }
                    changedEntries.forEach { (key, mod) ->
                        lastSyncedModulePayloads[key] = mod.payloadJson
                    }

                    val preMerged = if (changedEntries.isNotEmpty()) {
                        withContext(Dispatchers.Default) {
                            var acc = _uiState.value
                            changedEntries.forEach { (key, mod) ->
                                acc = ModuleCloudCodec.applyModulePayload(key, acc, mod.payloadJson)
                            }
                            acc
                        }
                    } else null

                    val syncTime = if (!syncSnap.isCollectionFromCache && !syncSnap.hasCollectionPendingWrites) {
                        currentTimeStampLabel()
                    } else null

                    _uiState.update { cur ->
                        val base = if (preMerged != null) {
                            var merged = cur
                            changedEntries.forEach { (key, mod) ->
                                merged = ModuleCloudCodec.applyModulePayload(key, merged, mod.payloadJson)
                            }
                            merged
                        } else {
                            cur
                        }
                        val nextPending = syncSnap.pendingWriteKeys
                        val nextTotalPending = (nextPending + cur.syncingModuleKeys).size
                        base.copy(
                            syncedModulesMap = if (resolvedMap.isNotEmpty()) resolvedMap else cur.syncedModulesMap,
                            pendingWriteModuleKeys = nextPending,
                            cachedModuleKeys = syncSnap.fromCacheKeys,
                            isServingFromCache = syncSnap.isCollectionFromCache,
                            lastCloudSyncTimeLabel = syncTime ?: cur.lastCloudSyncTimeLabel,
                            cloudSyncConnected = true,
                            cloudSyncStatus = resolveCloudStatusLabel(
                                online = cur.isDeviceOnline,
                                firestoreEnabled = cur.isFirestoreNetworkEnabled,
                                fromCache = syncSnap.isCollectionFromCache,
                                pendingCount = nextTotalPending,
                                isManualSyncing = cur.isManualSyncingAll
                            )
                        )
                    }
                    if (resolvedMap.isNotEmpty()) {
                        initialModulesHydrated = true
                    }
                }
            } catch (e: Throwable) {
                val fsEx = e as? FirebaseFirestoreException ?: e.cause as? FirebaseFirestoreException
                if (e is CancellationException && fsEx == null) throw e
                val msg = handleFirestoreError(fsEx ?: e, OperationType.LIST, "users/$uid/modules")
                _uiState.update { it.copy(cloudErrorMessage = msg) }
            }
        }

        // 6. Live Phase 0 Blueprint Deliverables (A-R) real-time listener
        viewModelScope.launch {
            try {
                repo.observeBlueprintDeliverables(uid).collect { cloudBlueprints ->
                    _uiState.update { state ->
                        state.copy(
                            blueprintCloudMap = cloudBlueprints.associateBy { it.deliverableCode },
                            cloudSyncConnected = true
                        )
                    }
                }
            } catch (e: Throwable) {
                val fsEx = e as? FirebaseFirestoreException ?: e.cause as? FirebaseFirestoreException
                if (e is CancellationException && fsEx == null) throw e
                val msg = handleFirestoreError(fsEx ?: e, OperationType.LIST, "users/$uid/blueprints")
                _uiState.update { it.copy(cloudErrorMessage = msg) }
            }
        }

        // 6B. Live Firestore RBAC Security Rules Policy & Managed User Permissions Listeners
        val secRepo = rbacSecurityRepository
        if (secRepo != null) {
            viewModelScope.launch {
                val ownerName = signedInDisplayName?.takeIf { it.isNotBlank() } ?: "LHSE Executive"
                val ownerEmail = signedInEmail?.takeIf { it.isNotBlank() } ?: "executive@lhse.gov.la"
                secRepo.ensureDefaultPolicyAndDirectorySeeded(ownerName, ownerEmail)
            }
            viewModelScope.launch {
                try {
                    secRepo.observeSecurityPolicy(uid).collect { policy ->
                        if (policy != null) {
                            _uiState.update { it.copy(rbacSecurityPolicy = policy) }
                        }
                    }
                } catch (e: Throwable) {
                    val fsEx = e as? FirebaseFirestoreException ?: e.cause as? FirebaseFirestoreException
                    if (e is CancellationException && fsEx == null) throw e
                    val msg = handleFirestoreError(fsEx ?: e, OperationType.GET, "users/$uid/securityConfig/rbac_policy")
                    _uiState.update { it.copy(cloudErrorMessage = msg) }
                }
            }
            viewModelScope.launch {
                try {
                    secRepo.observeUserPermissions(uid).collect { members ->
                        _uiState.update { it.copy(managedUserPermissions = members) }
                    }
                } catch (e: Throwable) {
                    val fsEx = e as? FirebaseFirestoreException ?: e.cause as? FirebaseFirestoreException
                    if (e is CancellationException && fsEx == null) throw e
                    val msg = handleFirestoreError(fsEx ?: e, OperationType.LIST, "users/$uid/userPermissions")
                    _uiState.update { it.copy(cloudErrorMessage = msg) }
                }
            }
        }

        // 7. Automatic Debounced 19-Module Dirty-Diff Cloud Sync Watcher
        viewModelScope.launch {
            _uiState.collect { snapshotState ->
                if (!initialModulesHydrated) return@collect
                pendingAutoSyncJob?.cancel()
                pendingAutoSyncJob = viewModelScope.launch {
                    delay(450L)
                    val dirtyModules = withContext(Dispatchers.Default) {
                        EnterpriseModuleKey.entries.mapNotNull { key ->
                            val access = RbacAccessEvaluator.evaluate(
                                snapshotState.currentRole,
                                key,
                                snapshotState.rbacSecurityPolicy
                            )
                            if (!access.canWrite) return@mapNotNull null
                            val encoded = ModuleCloudCodec.encodeModule(key, snapshotState)
                            val prev = lastSyncedModulePayloads[key]
                            if (prev != encoded.payloadJson) encoded else null
                        }
                    }
                    if (dirtyModules.isEmpty()) return@launch
                    val dirtyKeySet = dirtyModules.map { it.key }.toSet()
                    _uiState.update { cur ->
                        val nextSyncing = cur.syncingModuleKeys + dirtyKeySet
                        cur.copy(
                            syncingModuleKeys = nextSyncing,
                            cloudSyncStatus = resolveCloudStatusLabel(
                                online = cur.isDeviceOnline,
                                firestoreEnabled = cur.isFirestoreNetworkEnabled,
                                fromCache = cur.isServingFromCache,
                                pendingCount = (cur.pendingWriteModuleKeys + nextSyncing).size,
                                isManualSyncing = cur.isManualSyncingAll
                            )
                        )
                    }
                    val isBatch = dirtyModules.size >= 2
                    var batchErr: String? = null
                    if (isBatch) {
                        startBulkSyncBanner(
                            titleEn = "Syncing ${dirtyModules.size} Updated Modules",
                            titleLo = "ກຳລັງຊິງຄ໌ ${dirtyModules.size} ໂມດູນທີ່ປ່ຽນແປງ",
                            currentTarget = "Batch cloud write to Firestore...",
                            totalSteps = dirtyModules.size,
                            completedSteps = 0
                        )
                    }
                    dirtyModules.forEachIndexed { idx, encoded ->
                        val modCode = "M${encoded.key.moduleNumber.toString().padStart(2, '0')}"
                        if (isBatch) {
                            updateBulkSyncProgress(
                                completedSteps = idx,
                                totalSteps = dirtyModules.size,
                                currentTarget = "$modCode • ${encoded.key.titleEn}"
                            )
                        }
                        lastSyncedModulePayloads[encoded.key] = encoded.payloadJson
                        val curRev = moduleRevisions[encoded.key] ?: 1
                        repo.upsertModuleState(
                            snapshot = encoded,
                            lastAction = "SYNC_${snapshotState.currentWireframe.name}",
                            currentRevision = curRev
                        ).onSuccess { newRev ->
                            moduleRevisions[encoded.key] = newRev
                        }.onFailure { err ->
                            if (batchErr == null) batchErr = err.localizedMessage
                            _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
                        }
                        _uiState.update { cur ->
                            val nextSyncing = cur.syncingModuleKeys - encoded.key
                            cur.copy(
                                syncingModuleKeys = nextSyncing,
                                lastCloudSyncTimeLabel = currentTimeStampLabel(),
                                cloudSyncStatus = resolveCloudStatusLabel(
                                    online = cur.isDeviceOnline,
                                    firestoreEnabled = cur.isFirestoreNetworkEnabled,
                                    fromCache = cur.isServingFromCache,
                                    pendingCount = (cur.pendingWriteModuleKeys + nextSyncing).size,
                                    isManualSyncing = cur.isManualSyncingAll
                                )
                            )
                        }
                        if (isBatch) {
                            updateBulkSyncProgress(
                                completedSteps = idx + 1,
                                totalSteps = dirtyModules.size,
                                currentTarget = "$modCode synced (${idx + 1}/${dirtyModules.size})"
                            )
                        }
                    }
                    if (isBatch) {
                        finishBulkSyncBanner(
                            titleEn = if (batchErr == null) "Batch Sync Complete" else "Batch Sync Warning",
                            titleLo = if (batchErr == null) "ຊິງຄ໌ຊຸດຂໍ້ມູນສຳເລັດ" else "ແຈ້ງເຕືອນການຊິງຄ໌",
                            detail = if (batchErr == null) "${dirtyModules.size} modules updated in Firestore" else batchErr ?: "",
                            hasWarning = batchErr != null,
                            totalSteps = dirtyModules.size
                        )
                    }
                }
            }
        }
    }

    private fun departmentCodeForRole(role: RbacRole): String = when (role) {
        RbacRole.SUPER_ADMIN, RbacRole.SYSTEM_ADMIN -> "OPS-IT"
        RbacRole.EXECUTIVE -> "EXEC"
        RbacRole.DEPT_HEAD, RbacRole.FINANCE_OFFICER -> "FIN-BDG"
        RbacRole.HR_OFFICER -> "HR-ADM"
        RbacRole.PROCUREMENT_OFFICER, RbacRole.FLEET_OFFICER -> "PRC-FLT"
        RbacRole.DOCUMENT_OFFICER -> "EOFFICE"
        RbacRole.AUDITOR -> "AUDIT"
        RbacRole.EMPLOYEE -> "OPS-GEN"
    }

    private fun syncWorkspacePreferencesToCloud() {
        val repo = cloudRepository ?: return
        val state = _uiState.value
        viewModelScope.launch {
            repo.updateWorkspacePreferences(
                roleId = state.currentRole.name,
                departmentCode = departmentCodeForRole(state.currentRole),
                languageCode = state.language.name,
                darkMode = state.darkMode
            ).onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }
    }

    private fun syncAuditToCloud(action: String, target: String, scopeCheck: String) {
        val repo = cloudRepository ?: return
        val state = _uiState.value
        val actor = state.signedInName?.takeIf { it.isNotBlank() } ?: state.currentRole.userDemoName
        viewModelScope.launch {
            repo.appendAuditLog(
                actor = actor,
                role = state.currentRole.name,
                action = action,
                target = target,
                scopeCheck = scopeCheck
            )
        }
    }

    fun clearCloudError() {
        _uiState.update { it.copy(cloudErrorMessage = null) }
    }

    fun createCloudTask(
        title: String,
        departmentCode: String,
        dueDate: String = "2026-12-30",
        priority: String = "High"
    ) {
        val repo = cloudRepository ?: return
        val state = _uiState.value
        val assignee = state.signedInName?.takeIf { it.isNotBlank() } ?: state.currentRole.userDemoName
        viewModelScope.launch {
            repo.createTask(
                title = title,
                departmentCode = departmentCode,
                assigneeName = assignee,
                dueDate = dueDate,
                priority = priority
            ).onSuccess {
                syncAuditToCloud("CLOUD_TASK_CREATED", title.take(120), "Firestore Task Sync")
            }.onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }
    }

    fun updateCloudTaskStatus(taskId: String, newStatus: String) {
        val repo = cloudRepository ?: return
        val cleanId = taskId.removePrefix("cloud-")
        viewModelScope.launch {
            repo.updateTaskStatus(cleanId, newStatus).onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }
    }

    fun deleteCloudTask(taskId: String) {
        val repo = cloudRepository ?: return
        val cleanId = taskId.removePrefix("cloud-")
        viewModelScope.launch {
            repo.deleteTask(cleanId).onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }
    }

    fun setCloudSyncSheetOpen(open: Boolean, initialTab: Int = 0) {
        _uiState.update {
            it.copy(
                cloudSyncSheetOpen = open,
                cloudSyncSheetInitialTab = if (open) initialTab.coerceIn(0, 2) else it.cloudSyncSheetInitialTab
            )
        }
    }

    fun clearBackupActionFeedback() {
        _uiState.update { it.copy(backupActionFeedback = null) }
    }

    fun saveBackupRetentionPolicy(updatedPolicy: CloudBackupRetentionPolicy) {
        val repo = backupRepository ?: return
        val uid = currentUserId ?: return
        val normalized = updatedPolicy.copy(userId = uid)
        _uiState.update { it.copy(backupRetentionPolicy = normalized) }
        backupScheduler?.syncScheduleWithPolicy(normalized)
        viewModelScope.launch {
            repo.saveBackupRetentionPolicy(normalized).onSuccess {
                syncAuditToCloud(
                    action = "BACKUP_RETENTION_POLICY_UPDATED",
                    target = "Daily=${normalized.dailyBackupEnabled}@${normalized.formattedScheduleTime} Tier=${normalized.complianceTier}",
                    scopeCheck = "Ret:${normalized.backupRetentionDays}d Hold:${normalized.legalHoldEnabled}"
                )
                _uiState.update {
                    it.copy(
                        backupActionFeedback = if (it.language == AppLanguage.LO) {
                            "ບັນທຶກຕາຕະລາງສຳຮອງ & ນະໂຍບາຍເກັບຮັກສາຂໍ້ມູນສຳເລັດ (${normalized.formattedScheduleTime})"
                        } else {
                            "Saved daily backup schedule (${normalized.formattedScheduleTime}) & ${normalized.complianceTier} retention policy"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }
    }

    fun applyRetentionCompliancePreset(tier: String) {
        val current = _uiState.value.backupRetentionPolicy
        val preset = when (tier) {
            "STANDARD_30D" -> current.copy(
                complianceTier = "STANDARD_30D",
                backupRetentionDays = 30,
                maxSnapshotsRetained = 15,
                auditLogRetentionDays = 90,
                approvalRetentionDays = 180,
                taskRetentionDays = 90,
                autoPurgeExpired = true
            )
            "SOVEREIGN_7YR" -> current.copy(
                complianceTier = "SOVEREIGN_7YR",
                backupRetentionDays = 365,
                maxSnapshotsRetained = 90,
                auditLogRetentionDays = 2555,
                approvalRetentionDays = 2555,
                taskRetentionDays = 1095,
                autoPurgeExpired = false,
                includeBlueprints = true
            )
            else -> current.copy(
                complianceTier = "ENTERPRISE_365D",
                backupRetentionDays = 90,
                maxSnapshotsRetained = 30,
                auditLogRetentionDays = 365,
                approvalRetentionDays = 365,
                taskRetentionDays = 180,
                autoPurgeExpired = true,
                includeBlueprints = true
            )
        }
        saveBackupRetentionPolicy(preset)
    }

    fun triggerManualCloudBackupNow(notes: String = "") {
        val repo = backupRepository ?: return
        if (_uiState.value.isRunningBackup) return
        _uiState.update { it.copy(isRunningBackup = true, backupActionFeedback = null) }
        startBulkSyncBanner(
            titleEn = "Creating Cloud Backup Snapshot",
            titleLo = "ກຳລັງສຳຮອງຂໍ້ມູນຂຶ້ນ Cloud",
            currentTarget = "Hashing 19 modules & Phase 0 blueprints (SHA-256)",
            totalSteps = 0
        )
        viewModelScope.launch {
            val policy = _uiState.value.backupRetentionPolicy
            repo.createCloudBackupSnapshot(
                triggerType = "MANUAL",
                notes = notes,
                policyOverride = policy
            ).onSuccess { snap ->
                finishBulkSyncBanner(
                    titleEn = "Cloud Backup Snapshot Completed",
                    titleLo = "ສຳຮອງຂໍ້ມູນ Cloud ສຳເລັດ",
                    detail = "${snap.moduleCount}/19 mod • SHA-256 #${snap.checksumSha256.take(10)}",
                    hasWarning = false,
                    totalSteps = 1
                )
                _uiState.update {
                    it.copy(
                        isRunningBackup = false,
                        lastCloudSyncTimeLabel = currentTimeStampLabel(),
                        backupActionFeedback = if (it.language == AppLanguage.LO) {
                            "ສຳຮອງຂໍ້ມູນສຳເລັດ: ${snap.moduleCount}/19 ໂມດູນ • SHA-256 #${snap.checksumSha256.take(10)}"
                        } else {
                            "Cloud backup created: ${snap.moduleCount}/19 modules • SHA-256 #${snap.checksumSha256.take(10)}"
                        }
                    )
                }
            }.onFailure { err ->
                finishBulkSyncBanner(
                    titleEn = "Cloud Backup Failed",
                    titleLo = "ສຳຮອງຂໍ້ມູນ Cloud ບໍ່ສຳເລັດ",
                    detail = err.localizedMessage ?: "Firestore write interrupted",
                    hasWarning = true,
                    totalSteps = 1
                )
                _uiState.update {
                    it.copy(
                        isRunningBackup = false,
                        cloudErrorMessage = err.localizedMessage
                    )
                }
            }
        }
    }

    fun runRetentionPolicyEnforcementNow() {
        val repo = backupRepository ?: return
        if (_uiState.value.isRunningRetentionPurge) return
        _uiState.update { it.copy(isRunningRetentionPurge = true, backupActionFeedback = null) }
        startBulkSyncBanner(
            titleEn = "Enforcing Data Retention Policy",
            titleLo = "ກຳລັງບັງຄັບໃຊ້ນະໂຍບາຍເກັບຮັກສາຂໍ້ມູນ",
            currentTarget = "Auditing backups, tasks, approvals & WORM logs",
            totalSteps = 0
        )
        viewModelScope.launch {
            val policy = _uiState.value.backupRetentionPolicy
            repo.enforceRetentionPolicies(policyOverride = policy).onSuccess { report ->
                finishBulkSyncBanner(
                    titleEn = "Retention Policy Enforced",
                    titleLo = "ບັງຄັບໃຊ້ນະໂຍບາຍເກັບຮັກສາຂໍ້ມູນແລ້ວ",
                    detail = report.summary.take(72),
                    hasWarning = false,
                    totalSteps = 1
                )
                _uiState.update {
                    it.copy(
                        isRunningRetentionPurge = false,
                        backupActionFeedback = report.summary
                    )
                }
            }.onFailure { err ->
                finishBulkSyncBanner(
                    titleEn = "Retention Audit Warning",
                    titleLo = "ແຈ້ງເຕືອນການກວດສອບເກັບຮັກສາຂໍ້ມູນ",
                    detail = err.localizedMessage ?: "Policy check failed",
                    hasWarning = true,
                    totalSteps = 1
                )
                _uiState.update {
                    it.copy(
                        isRunningRetentionPurge = false,
                        cloudErrorMessage = err.localizedMessage
                    )
                }
            }
        }
    }

    fun verifyBackupSnapshotIntegrity(backupId: String) {
        val repo = backupRepository ?: return
        _uiState.update { it.copy(verifyingBackupId = backupId) }
        viewModelScope.launch {
            repo.verifySnapshotIntegrity(backupId).onSuccess { intact ->
                _uiState.update {
                    it.copy(
                        verifyingBackupId = null,
                        backupActionFeedback = if (intact) {
                            if (it.language == AppLanguage.LO) "ກວດສອບ SHA-256 ຜ່ານ 100% ($backupId)"
                            else "SHA-256 integrity verified OK ($backupId)"
                        } else {
                            "Integrity verification mismatch ($backupId)"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        verifyingBackupId = null,
                        cloudErrorMessage = err.localizedMessage
                    )
                }
            }
        }
    }

    fun toggleBackupSnapshotLegalHold(backupId: String, legalHold: Boolean) {
        val repo = backupRepository ?: return
        viewModelScope.launch {
            repo.setSnapshotLegalHold(backupId, legalHold).onSuccess {
                _uiState.update {
                    it.copy(
                        backupActionFeedback = if (legalHold) {
                            if (it.language == AppLanguage.LO) "ລັອກ Legal Hold ສຳເລັດ ($backupId)"
                            else "Legal Hold LOCKED on $backupId (protected by Firestore rules)"
                        } else {
                            if (it.language == AppLanguage.LO) "ປົດລັອກ Legal Hold ແລ້ວ ($backupId)"
                            else "Legal Hold released on $backupId"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }
    }

    fun deleteBackupSnapshot(backupId: String) {
        val repo = backupRepository ?: return
        viewModelScope.launch {
            repo.deleteBackupSnapshot(backupId).onSuccess {
                _uiState.update {
                    it.copy(
                        backupActionFeedback = if (it.language == AppLanguage.LO) {
                            "ລຶບສຳເນົາສຳຮອງ $backupId ແລ້ວ"
                        } else {
                            "Deleted backup snapshot $backupId"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }
    }

    fun toggleFirestoreNetwork(enabled: Boolean) {
        val repo = cloudRepository ?: return
        viewModelScope.launch {
            repo.setFirestoreNetworkEnabled(enabled).onSuccess {
                _uiState.update { cur ->
                    cur.copy(
                        isFirestoreNetworkEnabled = enabled,
                        cloudErrorMessage = null,
                        cloudSyncStatus = resolveCloudStatusLabel(
                            online = cur.isDeviceOnline,
                            firestoreEnabled = enabled,
                            fromCache = if (!enabled) true else cur.isServingFromCache,
                            pendingCount = cur.pendingWritesCount,
                            isManualSyncing = cur.isManualSyncingAll
                        )
                    )
                }
                if (enabled) {
                    syncAuditToCloud("FIRESTORE_NETWORK_ONLINE", "19 Modules Sync", "Reconnected")
                } else {
                    syncAuditToCloud("FIRESTORE_NETWORK_OFFLINE", "19 Modules Sync", "Offline Queue Mode Enabled")
                }
            }.onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }
    }

    suspend fun recordAuthSignOutEvent() {
        val repo = cloudRepository ?: return
        val state = _uiState.value
        val actor = state.signedInName?.takeIf { it.isNotBlank() } ?: state.currentRole.userDemoName
        val email = state.signedInEmail ?: "officer@lhse.la"
        withTimeoutOrNull(1800L) {
            repo.appendAuditLog(
                actor = actor,
                role = state.currentRole.name,
                action = "USER_AUTH_SIGNED_OUT",
                target = "Session Terminated ($email)",
                scopeCheck = "Firebase Auth Sign-Out Completed"
            )
        }
    }

    fun logAdminComplianceEvent(
        actionCode: String,
        target: String,
        scopeNote: String
    ) {
        val repo = cloudRepository ?: return
        val state = _uiState.value
        val actor = state.signedInName?.takeIf { it.isNotBlank() } ?: state.currentRole.userDemoName
        val safeAction = actionCode.trim().uppercase().replace(" ", "_").take(100).ifEmpty { "ADMIN_COMPLIANCE_CHECK" }
        val safeTarget = target.trim().take(160).ifEmpty { "LHSE Enterprise Workspace" }
        val safeScope = scopeNote.trim().take(240).ifEmpty { "RBAC:${state.currentRole.name} • WORM Verified" }
        _uiState.update { it.copy(isAppendingAuditLog = true) }
        viewModelScope.launch {
            repo.appendAuditLog(
                actor = actor,
                role = state.currentRole.name,
                action = safeAction,
                target = safeTarget,
                scopeCheck = safeScope
            ).onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
            _uiState.update { it.copy(isAppendingAuditLog = false) }
        }
    }

    fun recordAuditTrailExportEvent(
        eventCount: Int,
        filterLabel: String,
        sha256Short: String,
        formatLabel: String = "CSV",
        scopeLabel: String = "AUDIT_LOGS"
    ) {
        syncAuditToCloud(
            action = "AUDIT_REPORT_${formatLabel.uppercase(Locale.US)}_EXPORTED",
            target = "$eventCount records • $scopeLabel ($filterLabel • SHA:#$sha256Short)",
            scopeCheck = "Immutable Cloud Audit & Sync $formatLabel Export"
        )
    }

    fun clearSecurityActionFeedback() {
        _uiState.update { it.copy(securityActionFeedback = null) }
    }

    fun updateRbacSecurityPolicy(
        updatedPolicy: CloudRbacSecurityPolicy,
        actionSummary: String = "Updated Firestore RBAC security rules policy"
    ) {
        val secRepo = rbacSecurityRepository
        val curState = _uiState.value
        val canManage = RbacAccessEvaluator.isExecutiveOrAdmin(curState.currentRole)
        if (!canManage) {
            _uiState.update {
                it.copy(
                    securityActionFeedback = if (curState.language == AppLanguage.LO) {
                        "ຖືກປະຕິເສດ: ສະເພາະບົດບາດຜູ້ບໍລິຫານ/ແອັດມິນເທົ່ານັ້ນທີ່ສາມາດແກ້ໄຂ Firestore Rules ໄດ້"
                    } else {
                        "Denied by RBAC Policy: Only Executive or Admin roles can modify Firestore Security Rules."
                    }
                )
            }
            return
        }
        val nextPolicy = updatedPolicy.copy(
            userId = currentUserId ?: updatedPolicy.userId,
            rulesRevision = curState.rbacSecurityPolicy.rulesRevision + 1
        )
        _uiState.update {
            it.copy(
                rbacSecurityPolicy = nextPolicy,
                isSavingSecurityPolicy = secRepo != null
            )
        }
        if (secRepo == null) return
        viewModelScope.launch {
            secRepo.saveSecurityPolicy(nextPolicy)
                .onSuccess { rev ->
                    syncAuditToCloud(
                        action = "RBAC_SECURITY_POLICY_UPDATED",
                        target = "Rules v$rev • ${nextPolicy.executiveOnlyModules.size} Exec-Only modules",
                        scopeCheck = actionSummary.take(220)
                    )
                    _uiState.update {
                        it.copy(
                            rbacSecurityPolicy = nextPolicy.copy(rulesRevision = rev),
                            isSavingSecurityPolicy = false,
                            securityActionFeedback = if (it.language == AppLanguage.LO) {
                                "ບັນທຶກນະໂຍບາຍ Firestore Rules v$rev ຂຶ້ນ Cloud ແລ້ວ"
                            } else {
                                "Saved Firestore RBAC Rules Policy v$rev to Cloud"
                            }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSavingSecurityPolicy = false,
                            securityActionFeedback = "Firestore Rule Denied: ${err.localizedMessage ?: "Insufficient role privileges"}"
                        )
                    }
                }
        }
    }

    fun setModuleAccessLevel(moduleKey: EnterpriseModuleKey, level: ModuleAccessLevel) {
        val cur = _uiState.value.rbacSecurityPolicy
        val k = moduleKey.name
        val nextExec = cur.executiveOnlyModules.toMutableList()
        val nextStaffRead = cur.staffReadableModules.toMutableList()
        val nextStaffWrite = cur.staffWritableModules.toMutableList()

        nextExec.remove(k)
        nextStaffRead.remove(k)
        nextStaffWrite.remove(k)

        when (level) {
            ModuleAccessLevel.EXECUTIVE_ONLY -> {
                nextExec.add(k)
            }
            ModuleAccessLevel.STAFF_READ_ONLY -> {
                nextStaffRead.add(k)
            }
            ModuleAccessLevel.STAFF_READ_WRITE -> {
                nextStaffRead.add(k)
                nextStaffWrite.add(k)
            }
        }

        updateRbacSecurityPolicy(
            updatedPolicy = cur.copy(
                executiveOnlyModules = nextExec,
                staffReadableModules = nextStaffRead,
                staffWritableModules = nextStaffWrite
            ),
            actionSummary = "Module ${moduleKey.name} set to ${level.badge}"
        )
    }

    fun applySecurityPolicyPreset(presetCode: String) {
        val cur = _uiState.value.rbacSecurityPolicy
        val allKeys = EnterpriseModuleKey.entries.map { it.name }
        val next = when (presetCode) {
            "STRICT_EXEC" -> cur.copy(
                enforceRoleRestrictions = true,
                strictExecutiveWriteOnly = true,
                requireMfaForSensitiveModules = true,
                allowStaffExportReports = false,
                executiveOnlyModules = listOf(
                    EnterpriseModuleKey.M01_EXEC_GOV.name,
                    EnterpriseModuleKey.M02_PPM_ORG.name,
                    EnterpriseModuleKey.M03_FIN_MGMT.name,
                    EnterpriseModuleKey.M06_PAYROLL.name,
                    EnterpriseModuleKey.M08_WORKFLOW.name,
                    EnterpriseModuleKey.M09_BUDGET_HSE.name,
                    EnterpriseModuleKey.M10_PROC_ESG.name,
                    EnterpriseModuleKey.M13_ASSETS_ERM.name,
                    EnterpriseModuleKey.M14_TASKS_CYBER.name,
                    EnterpriseModuleKey.M16_SUPPLY_CHAIN.name,
                    EnterpriseModuleKey.M17_ASSET_INTEL.name,
                    EnterpriseModuleKey.M18_FLEET_AI.name,
                    EnterpriseModuleKey.M19_SMART_IOT.name
                ),
                staffReadableModules = listOf(
                    EnterpriseModuleKey.M04_ATTENDANCE.name,
                    EnterpriseModuleKey.M05_LEAVE_HR.name,
                    EnterpriseModuleKey.M07_EOFFICE.name,
                    EnterpriseModuleKey.M11_FLEET.name,
                    EnterpriseModuleKey.M12_MEETINGS_LEGAL.name,
                    EnterpriseModuleKey.M15_HR_NOTIF.name
                ),
                staffWritableModules = listOf(
                    EnterpriseModuleKey.M04_ATTENDANCE.name,
                    EnterpriseModuleKey.M05_LEAVE_HR.name
                ),
                policyNotes = "Strict Sovereign Executive Governance (13 Exec-Only Modules)"
            )
            "ADVISORY_OPEN" -> cur.copy(
                enforceRoleRestrictions = false,
                strictExecutiveWriteOnly = false,
                requireMfaForSensitiveModules = false,
                allowStaffExportReports = true,
                executiveOnlyModules = emptyList(),
                staffReadableModules = allKeys,
                staffWritableModules = allKeys,
                policyNotes = "Advisory Mode — Monitoring Only (No Module Blocks)"
            )
            else -> cur.copy(
                enforceRoleRestrictions = true,
                strictExecutiveWriteOnly = false,
                requireMfaForSensitiveModules = true,
                allowStaffExportReports = false,
                executiveOnlyModules = DEFAULT_EXECUTIVE_ONLY_MODULES,
                staffReadableModules = DEFAULT_STAFF_READABLE_MODULES,
                staffWritableModules = DEFAULT_STAFF_WRITABLE_MODULES,
                policyNotes = "Balanced LHSE Enterprise Role Policy (6 Exec-Only Modules)"
            )
        }
        updateRbacSecurityPolicy(next, "Applied Security Preset: $presetCode")
    }

    fun publishRbacMatrixOverrides(
        rawMatrix: Map<String, String>,
        summaryNote: String = "Visual RBAC Matrix synced to Firestore Security Rules"
    ) {
        val cur = _uiState.value.rbacSecurityPolicy
        val sanitized = RbacAccessEvaluator.sanitizeRoleModuleMatrix(rawMatrix)
        // Compact out entries that exactly match the baseline tier rule so Firestore policy stays crisp & readable
        val compacted = sanitized.filter { (key, value) ->
            val parts = key.split("__")
            val role = RbacRole.entries.firstOrNull { it.name == parts.getOrNull(0) } ?: return@filter false
            val mod = EnterpriseModuleKey.entries.firstOrNull { it.name == parts.getOrNull(1) } ?: return@filter false
            val baseline = RbacAccessEvaluator.baselineCellPermission(role, mod, cur)
            value != baseline.code
        }
        updateRbacSecurityPolicy(
            updatedPolicy = cur.copy(
                roleModuleMatrix = compacted,
                policyNotes = summaryNote.take(300)
            ),
            actionSummary = "Published Visual RBAC Matrix (${compacted.size} custom cell rules)"
        )
    }

    fun applyMatrixTemplate(templateCode: String) {
        val cur = _uiState.value.rbacSecurityPolicy
        val nextMatrix = mutableMapOf<String, String>()
        val summary = when (templateCode) {
            "ZERO_TRUST_LOCKDOWN" -> {
                // Officers restricted strictly to their specialty modules; Staff only Attendance & Leave; Auditor read-only except IoT
                listOf(
                    RbacRole.FINANCE_OFFICER,
                    RbacRole.HR_OFFICER,
                    RbacRole.PROCUREMENT_OFFICER,
                    RbacRole.FLEET_OFFICER,
                    RbacRole.DOCUMENT_OFFICER
                ).forEach { officer ->
                    EnterpriseModuleKey.entries.forEach { mod ->
                        if (!RbacAccessEvaluator.isOfficerSpecialtyModule(officer, mod) &&
                            mod != EnterpriseModuleKey.M04_ATTENDANCE &&
                            mod != EnterpriseModuleKey.M05_LEAVE_HR
                        ) {
                            nextMatrix[RbacAccessEvaluator.matrixCellKey(officer, mod)] = MatrixCellPermission.DENY.code
                        }
                    }
                }
                EnterpriseModuleKey.entries.forEach { mod ->
                    val perm = when (mod) {
                        EnterpriseModuleKey.M04_ATTENDANCE, EnterpriseModuleKey.M05_LEAVE_HR -> MatrixCellPermission.RW
                        EnterpriseModuleKey.M07_EOFFICE, EnterpriseModuleKey.M12_MEETINGS_LEGAL -> MatrixCellPermission.READ
                        else -> MatrixCellPermission.DENY
                    }
                    nextMatrix[RbacAccessEvaluator.matrixCellKey(RbacRole.EMPLOYEE, mod)] = perm.code
                }
                "Zero-Trust Lockdown Matrix Template applied"
            }
            "DEPT_AUTONOMY" -> {
                // Department Officers get R/W on adjacent operational modules & Read on M02/M14/M16; Dept Head full R/W
                listOf(
                    RbacRole.FINANCE_OFFICER to EnterpriseModuleKey.M13_ASSETS_ERM,
                    RbacRole.FINANCE_OFFICER to EnterpriseModuleKey.M10_PROC_ESG,
                    RbacRole.HR_OFFICER to EnterpriseModuleKey.M02_PPM_ORG,
                    RbacRole.PROCUREMENT_OFFICER to EnterpriseModuleKey.M13_ASSETS_ERM,
                    RbacRole.FLEET_OFFICER to EnterpriseModuleKey.M16_SUPPLY_CHAIN,
                    RbacRole.DOCUMENT_OFFICER to EnterpriseModuleKey.M15_HR_NOTIF
                ).forEach { (role, mod) ->
                    nextMatrix[RbacAccessEvaluator.matrixCellKey(role, mod)] = MatrixCellPermission.RW.code
                }
                nextMatrix[RbacAccessEvaluator.matrixCellKey(RbacRole.EMPLOYEE, EnterpriseModuleKey.M14_TASKS_CYBER)] = MatrixCellPermission.READ.code
                "Departmental Autonomy Matrix Template applied"
            }
            "AUDIT_HARDENED" -> {
                // Auditor gets Read-Only everywhere (explicitly enforced); Dept Head Read-Only on Payroll & Exec Gov
                nextMatrix[RbacAccessEvaluator.matrixCellKey(RbacRole.DEPT_HEAD, EnterpriseModuleKey.M01_EXEC_GOV)] = MatrixCellPermission.READ.code
                nextMatrix[RbacAccessEvaluator.matrixCellKey(RbacRole.DEPT_HEAD, EnterpriseModuleKey.M06_PAYROLL)] = MatrixCellPermission.READ.code
                nextMatrix[RbacAccessEvaluator.matrixCellKey(RbacRole.SYSTEM_ADMIN, EnterpriseModuleKey.M06_PAYROLL)] = MatrixCellPermission.READ.code
                nextMatrix[RbacAccessEvaluator.matrixCellKey(RbacRole.SYSTEM_ADMIN, EnterpriseModuleKey.M03_FIN_MGMT)] = MatrixCellPermission.READ.code
                "Separation-of-Duties Audit Matrix Template applied"
            }
            else -> {
                // RESET_BASELINE
                "Reset RBAC Matrix overrides to baseline tier policy"
            }
        }
        publishRbacMatrixOverrides(nextMatrix, summary)
    }

    fun saveManagedUserPermission(record: CloudUserPermission, isNew: Boolean) {
        val secRepo = rbacSecurityRepository ?: return
        val curState = _uiState.value
        if (!RbacAccessEvaluator.isExecutiveOrAdmin(curState.currentRole)) {
            _uiState.update {
                it.copy(
                    securityActionFeedback = if (curState.language == AppLanguage.LO) {
                        "ຖືກປະຕິເສດ: ສະເພາະຜູ້ບໍລິຫານ/ແອັດມິນເທົ່ານັ້ນທີ່ຈັດການສິດຜູ້ໃຊ້ໄດ້"
                    } else {
                        "Denied by RBAC Policy: Only Executive/Admin roles can manage user permissions."
                    }
                )
            }
            return
        }
        val assignedBy = curState.signedInName?.takeIf { it.isNotBlank() } ?: curState.currentRole.userDemoName
        _uiState.update { it.copy(isSavingSecurityPolicy = true) }
        viewModelScope.launch {
            secRepo.upsertUserPermission(record, isNew, assignedBy)
                .onSuccess { docId ->
                    syncAuditToCloud(
                        action = if (isNew) "USER_PERMISSION_GRANTED" else "USER_PERMISSION_UPDATED",
                        target = "${record.memberEmail} -> ${record.roleId} (${record.allowedModules.size}/19 mod)",
                        scopeCheck = "Firestore User Permissions Directory ($docId)"
                    )
                    _uiState.update {
                        it.copy(
                            isSavingSecurityPolicy = false,
                            securityActionFeedback = if (it.language == AppLanguage.LO) {
                                "ບັນທຶກສິດຜູ້ໃຊ້ ${record.memberName} ແລ້ວ"
                            } else {
                                "Saved permission profile for ${record.memberName}"
                            }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSavingSecurityPolicy = false,
                            securityActionFeedback = "Permission Update Denied: ${err.localizedMessage ?: "Unauthorized"}"
                        )
                    }
                }
        }
    }

    fun toggleManagedUserStatus(member: CloudUserPermission) {
        val secRepo = rbacSecurityRepository ?: return
        val curState = _uiState.value
        if (!RbacAccessEvaluator.isExecutiveOrAdmin(curState.currentRole)) {
            _uiState.update {
                it.copy(
                    securityActionFeedback = "Denied by RBAC Policy: Executive/Admin role required to change user status."
                )
            }
            return
        }
        val nextStatus = when (member.activeStatus) {
            "ACTIVE" -> "RESTRICTED"
            "RESTRICTED" -> "SUSPENDED"
            else -> "ACTIVE"
        }
        val assignedBy = curState.signedInName?.takeIf { it.isNotBlank() } ?: curState.currentRole.userDemoName
        viewModelScope.launch {
            secRepo.updateUserStatus(member.id, nextStatus, assignedBy)
                .onSuccess {
                    syncAuditToCloud(
                        action = "USER_ACCESS_STATUS_CHANGED",
                        target = "${member.memberEmail} -> $nextStatus",
                        scopeCheck = "Executive RBAC Enforcement"
                    )
                    _uiState.update {
                        it.copy(securityActionFeedback = "${member.memberName} status set to $nextStatus")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(securityActionFeedback = "Status change failed: ${err.localizedMessage}")
                    }
                }
        }
    }

    fun deleteManagedUserPermission(member: CloudUserPermission) {
        val secRepo = rbacSecurityRepository ?: return
        val curState = _uiState.value
        if (!RbacAccessEvaluator.isExecutiveOrAdmin(curState.currentRole)) {
            _uiState.update {
                it.copy(securityActionFeedback = "Denied by RBAC Policy: Executive/Admin role required.")
            }
            return
        }
        viewModelScope.launch {
            secRepo.deleteUserPermission(member.id)
                .onSuccess {
                    syncAuditToCloud(
                        action = "USER_PERMISSION_REVOKED",
                        target = "${member.memberEmail} (${member.roleId})",
                        scopeCheck = "Removed from LHSE User Permissions Directory"
                    )
                    _uiState.update {
                        it.copy(securityActionFeedback = "Removed ${member.memberName} from permissions directory")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(securityActionFeedback = "Delete failed: ${err.localizedMessage}")
                    }
                }
        }
    }

    // -------------------------------------------------------------------------
    // Cloudflare Workers Edge Cache & Firebase Auth Proxy Layer Actions
    // -------------------------------------------------------------------------

    fun toggleCloudflareEdgeCache(enabled: Boolean) {
        _uiState.update { cur ->
            cur.copy(
                cloudflareEdge = cur.cloudflareEdge.copy(
                    edgeCacheEnabled = enabled,
                    lastActionMessage = if (enabled) {
                        "Cloudflare Edge read-through caching enabled (${cur.cloudflareEdge.edgeTtlSeconds}s TTL)"
                    } else {
                        "Cloudflare Edge caching paused — direct Firestore reads only"
                    }
                )
            )
        }
    }

    fun toggleCloudflareAuthProxy(enabled: Boolean) {
        _uiState.update { cur ->
            cur.copy(
                cloudflareEdge = cur.cloudflareEdge.copy(
                    authProxyEnabled = enabled,
                    lastActionMessage = if (enabled) {
                        "Firebase ID Token edge verification proxy active"
                    } else {
                        "Edge auth verification proxy paused"
                    }
                )
            )
        }
    }

    fun setCloudflareEdgeTtl(ttlSeconds: Int) {
        val safeTtl = ttlSeconds.coerceIn(10, 3600)
        _uiState.update { cur ->
            cur.copy(
                cloudflareEdge = cur.cloudflareEdge.copy(
                    edgeTtlSeconds = safeTtl,
                    lastActionMessage = "Cloudflare Edge Cache TTL set to ${safeTtl}s"
                )
            )
        }
    }

    fun clearCloudflareEdgeFeedback() {
        _uiState.update { cur ->
            cur.copy(
                cloudflareEdge = cur.cloudflareEdge.copy(
                    lastActionMessage = null,
                    lastErrorMessage = null
                )
            )
        }
    }

    fun probeCloudflareEdgeHealth() {
        val repo = cloudflareEdgeRepository ?: return
        if (!repo.endpointValidation.isConfiguredAndSafe) {
            _uiState.update { cur ->
                cur.copy(
                    cloudflareEdge = cur.cloudflareEdge.copy(
                        connectionStatus = CloudflareEdgeConnectionStatus.UNCONFIGURED,
                        lastErrorMessage = repo.endpointValidation.reason
                    )
                )
            }
            return
        }
        _uiState.update { cur ->
            cur.copy(
                cloudflareEdge = cur.cloudflareEdge.copy(
                    isBusy = true,
                    connectionStatus = CloudflareEdgeConnectionStatus.CHECKING,
                    lastErrorMessage = null
                )
            )
        }
        viewModelScope.launch {
            repo.checkEdgeHealth()
                .onSuccess { res ->
                    _uiState.update { cur ->
                        cur.copy(
                            cloudflareEdge = cur.cloudflareEdge.copy(
                                isBusy = false,
                                connectionStatus = CloudflareEdgeConnectionStatus.CONNECTED,
                                edgeColo = res.dto.edgeColo,
                                edgeCountry = res.dto.edgeCountry,
                                kvBound = res.dto.kvBound,
                                lastCfRay = res.cfRay,
                                lastLatencyMs = res.latencyMs,
                                lastActionMessage = "Edge PoP ${res.dto.edgeColo} (${res.dto.edgeCountry}) healthy • ${res.latencyMs}ms",
                                lastErrorMessage = null
                            )
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { cur ->
                        cur.copy(
                            cloudflareEdge = cur.cloudflareEdge.copy(
                                isBusy = false,
                                connectionStatus = CloudflareEdgeConnectionStatus.ERROR,
                                lastErrorMessage = err.localizedMessage ?: "Cloudflare Edge unreachable"
                            )
                        )
                    }
                }
        }
    }

    fun verifyFirebaseSessionViaCloudflareProxy(forceRefreshToken: Boolean = false) {
        val repo = cloudflareEdgeRepository ?: return
        if (!repo.endpointValidation.isConfiguredAndSafe) {
            _uiState.update { cur ->
                cur.copy(
                    cloudflareEdge = cur.cloudflareEdge.copy(
                        connectionStatus = CloudflareEdgeConnectionStatus.UNCONFIGURED,
                        lastErrorMessage = repo.endpointValidation.reason
                    )
                )
            }
            return
        }
        _uiState.update { cur ->
            cur.copy(
                cloudflareEdge = cur.cloudflareEdge.copy(
                    isBusy = true,
                    lastErrorMessage = null
                )
            )
        }
        viewModelScope.launch {
            repo.verifyAuthViaEdgeProxy(forceRefreshToken)
                .onSuccess { res ->
                    val stamp = currentTimeStampLabel()
                    syncAuditToCloud(
                        action = "CLOUDFLARE_AUTH_PROXY_VERIFIED",
                        target = "PoP ${res.dto.edgeColo} • ${res.latencyMs}ms (RS256 JWT)",
                        scopeCheck = "Firebase ID Token verified at Cloudflare Edge"
                    )
                    _uiState.update { cur ->
                        cur.copy(
                            cloudflareEdge = cur.cloudflareEdge.copy(
                                isBusy = false,
                                connectionStatus = CloudflareEdgeConnectionStatus.AUTH_VERIFIED,
                                edgeColo = res.dto.edgeColo,
                                edgeCountry = res.dto.edgeCountry,
                                lastCfRay = res.cfRay,
                                lastLatencyMs = res.latencyMs,
                                lastVerifiedUid = res.dto.uid,
                                lastVerifiedEmail = res.dto.email,
                                lastVerifiedAtLabel = stamp,
                                lastTokenExpEpochSec = res.dto.expiresAtEpochSec,
                                lastActionMessage = "RS256 Firebase JWT verified at ${res.dto.edgeColo} (${res.latencyMs}ms)",
                                lastErrorMessage = null
                            )
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { cur ->
                        cur.copy(
                            cloudflareEdge = cur.cloudflareEdge.copy(
                                isBusy = false,
                                connectionStatus = CloudflareEdgeConnectionStatus.ERROR,
                                lastErrorMessage = err.localizedMessage ?: "Edge Auth Proxy verification failed"
                            )
                        )
                    }
                }
        }
    }

    fun fetchModuleThroughCloudflareEdge(
        key: EnterpriseModuleKey,
        bypassCache: Boolean = false
    ) {
        val repo = cloudflareEdgeRepository ?: return
        val edgeState = _uiState.value.cloudflareEdge
        if (!repo.endpointValidation.isConfiguredAndSafe) {
            _uiState.update { cur ->
                cur.copy(
                    cloudflareEdge = cur.cloudflareEdge.copy(
                        connectionStatus = CloudflareEdgeConnectionStatus.UNCONFIGURED,
                        lastErrorMessage = repo.endpointValidation.reason
                    )
                )
            }
            return
        }
        _uiState.update { cur ->
            cur.copy(
                cloudflareEdge = cur.cloudflareEdge.copy(
                    isBusy = true,
                    lastErrorMessage = null
                )
            )
        }
        viewModelScope.launch {
            repo.fetchModuleViaEdgeCache(
                moduleKey = key,
                ttlSeconds = edgeState.edgeTtlSeconds,
                bypassCache = bypassCache
            ).onSuccess { res ->
                val isHit = res.cacheHeader.startsWith("HIT", ignoreCase = true)
                _uiState.update { cur ->
                    val prev = cur.cloudflareEdge
                    cur.copy(
                        cloudflareEdge = prev.copy(
                            isBusy = false,
                            connectionStatus = CloudflareEdgeConnectionStatus.AUTH_VERIFIED,
                            edgeColo = res.edgeColo,
                            lastCfRay = res.cfRay,
                            lastLatencyMs = res.latencyMs,
                            cacheHitCount = prev.cacheHitCount + if (isHit) 1 else 0,
                            cacheMissCount = prev.cacheMissCount + if (!isHit) 1 else 0,
                            moduleCacheBadges = prev.moduleCacheBadges + (key to res.cacheHeader),
                            lastActionMessage = "${key.name}: Edge ${res.cacheHeader} via ${res.edgeColo} (${res.latencyMs}ms • rev v${res.dto.revision})",
                            lastErrorMessage = null
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update { cur ->
                    cur.copy(
                        cloudflareEdge = cur.cloudflareEdge.copy(
                            isBusy = false,
                            lastErrorMessage = err.localizedMessage ?: "Edge cache fetch failed"
                        )
                    )
                }
            }
        }
    }

    fun purgeCloudflareEdgeCache(key: EnterpriseModuleKey? = null) {
        val repo = cloudflareEdgeRepository ?: return
        if (!repo.endpointValidation.isConfiguredAndSafe) {
            _uiState.update { cur ->
                cur.copy(
                    cloudflareEdge = cur.cloudflareEdge.copy(
                        connectionStatus = CloudflareEdgeConnectionStatus.UNCONFIGURED,
                        lastErrorMessage = repo.endpointValidation.reason
                    )
                )
            }
            return
        }
        _uiState.update { cur ->
            cur.copy(
                cloudflareEdge = cur.cloudflareEdge.copy(
                    isBusy = true,
                    lastErrorMessage = null
                )
            )
        }
        viewModelScope.launch {
            repo.purgeEdgeCache(key)
                .onSuccess { res ->
                    syncAuditToCloud(
                        action = "CLOUDFLARE_EDGE_CACHE_PURGED",
                        target = "${res.dto.scope} (${res.dto.purgedEntries}/${res.dto.evaluatedKeys} purged)",
                        scopeCheck = "Edge PoP ${res.dto.edgeColo} • CF-Ray ${res.cfRay}"
                    )
                    _uiState.update { cur ->
                        val nextBadges = if (key == null) {
                            EnterpriseModuleKey.entries.associateWith { "PURGED" }
                        } else {
                            cur.cloudflareEdge.moduleCacheBadges + (key to "PURGED")
                        }
                        cur.copy(
                            cloudflareEdge = cur.cloudflareEdge.copy(
                                isBusy = false,
                                edgeColo = res.dto.edgeColo,
                                lastCfRay = res.cfRay,
                                lastLatencyMs = res.latencyMs,
                                moduleCacheBadges = nextBadges,
                                lastActionMessage = "Purged ${res.dto.scope} at PoP ${res.dto.edgeColo} (${res.latencyMs}ms)",
                                lastErrorMessage = null
                            )
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { cur ->
                        cur.copy(
                            cloudflareEdge = cur.cloudflareEdge.copy(
                                isBusy = false,
                                lastErrorMessage = err.localizedMessage ?: "Edge cache purge failed"
                            )
                        )
                    }
                }
        }
    }

    fun syncSingleModuleNow(key: EnterpriseModuleKey) {
        val repo = cloudRepository ?: return
        val curState = _uiState.value
        if (key in curState.syncingModuleKeys) return
        val access = RbacAccessEvaluator.evaluate(curState.currentRole, key, curState.rbacSecurityPolicy)
        if (!access.canWrite) {
            _uiState.update {
                it.copy(
                    securityActionFeedback = access.reason.get(curState.language),
                    cloudErrorMessage = access.reason.get(curState.language)
                )
            }
            return
        }
        _uiState.update { cur ->
            val nextSyncing = cur.syncingModuleKeys + key
            cur.copy(
                syncingModuleKeys = nextSyncing,
                cloudSyncStatus = resolveCloudStatusLabel(
                    online = cur.isDeviceOnline,
                    firestoreEnabled = cur.isFirestoreNetworkEnabled,
                    fromCache = cur.isServingFromCache,
                    pendingCount = (cur.pendingWriteModuleKeys + nextSyncing).size,
                    isManualSyncing = cur.isManualSyncingAll
                )
            )
        }
        viewModelScope.launch {
            val encoded = withContext(Dispatchers.Default) {
                ModuleCloudCodec.encodeModule(key, _uiState.value)
            }
            lastSyncedModulePayloads[key] = encoded.payloadJson
            val curRev = moduleRevisions[key] ?: 1
            var errorMsg: String? = null
            repo.upsertModuleState(
                snapshot = encoded,
                lastAction = "MANUAL_SINGLE_SYNC",
                currentRevision = curRev
            ).onSuccess { nextRev ->
                moduleRevisions[key] = nextRev
                syncAuditToCloud(
                    action = "MODULE_CLOUD_SYNC",
                    target = "${key.name} (rev v$nextRev • ${encoded.recordCount} rec)",
                    scopeCheck = "Manual Single-Module Sync Verified"
                )
                // Keep Cloudflare Edge Cache warm alongside Firestore writes when configured
                val edgeRepo = cloudflareEdgeRepository
                val edgeState = _uiState.value.cloudflareEdge
                if (edgeRepo != null && edgeState.isEndpointConfigured && edgeState.edgeCacheEnabled) {
                    edgeRepo.warmEdgeCacheForModule(
                        moduleKey = key,
                        payloadJson = encoded.payloadJson,
                        revision = nextRev,
                        recordCount = encoded.recordCount,
                        ttlSeconds = edgeState.edgeTtlSeconds
                    ).onSuccess { warm ->
                        _uiState.update { cur ->
                            cur.copy(
                                cloudflareEdge = cur.cloudflareEdge.copy(
                                    edgeColo = warm.dto.edgeColo,
                                    lastCfRay = warm.cfRay,
                                    lastLatencyMs = warm.latencyMs,
                                    moduleCacheBadges = cur.cloudflareEdge.moduleCacheBadges + (key to "WARMED")
                                )
                            )
                        }
                    }
                }
            }.onFailure { err ->
                errorMsg = err.localizedMessage
            }
            _uiState.update { cur ->
                val nextSyncing = cur.syncingModuleKeys - key
                cur.copy(
                    syncingModuleKeys = nextSyncing,
                    lastCloudSyncTimeLabel = currentTimeStampLabel(),
                    cloudErrorMessage = errorMsg ?: cur.cloudErrorMessage,
                    cloudSyncStatus = resolveCloudStatusLabel(
                        online = cur.isDeviceOnline,
                        firestoreEnabled = cur.isFirestoreNetworkEnabled,
                        fromCache = cur.isServingFromCache,
                        pendingCount = (cur.pendingWriteModuleKeys + nextSyncing).size,
                        isManualSyncing = cur.isManualSyncingAll
                    )
                )
            }
        }
    }

    fun syncAllModulesAndBlueprintsNow() {
        val repo = cloudRepository ?: return
        if (_uiState.value.isManualSyncingAll) return
        val allKeys = EnterpriseModuleKey.entries.toSet()
        val totalBulkSteps = EnterpriseModuleKey.entries.size + 1 // 19 modules + Phase 0 A-R
        _uiState.update {
            it.copy(
                isManualSyncingAll = true,
                syncingModuleKeys = it.syncingModuleKeys + allKeys,
                cloudSyncStatus = "Syncing 19 Modules..."
            )
        }
        startBulkSyncBanner(
            titleEn = "Firestore Bulk Sync Active",
            titleLo = "ກຳລັງຊິງຄ໌ຂໍ້ມູນທັງໝົດກັບ Firestore",
            currentTarget = "Encoding 19 LHSE enterprise modules...",
            totalSteps = totalBulkSteps,
            completedSteps = 0
        )
        viewModelScope.launch {
            if (!_uiState.value.isFirestoreNetworkEnabled) {
                repo.setFirestoreNetworkEnabled(true)
                _uiState.update { it.copy(isFirestoreNetworkEnabled = true) }
            }
            val stateSnap = _uiState.value
            val allEncoded = withContext(Dispatchers.Default) {
                EnterpriseModuleKey.entries.mapNotNull { key ->
                    val access = RbacAccessEvaluator.evaluate(
                        stateSnap.currentRole,
                        key,
                        stateSnap.rbacSecurityPolicy
                    )
                    if (!access.canWrite) return@mapNotNull null
                    ModuleCloudCodec.encodeModule(key, stateSnap)
                }
            }
            var firstError: String? = null
            allEncoded.forEachIndexed { idx, encoded ->
                val modCode = "M${encoded.key.moduleNumber.toString().padStart(2, '0')}"
                updateBulkSyncProgress(
                    completedSteps = idx,
                    totalSteps = totalBulkSteps,
                    currentTarget = "$modCode • ${encoded.key.titleEn}"
                )
                lastSyncedModulePayloads[encoded.key] = encoded.payloadJson
                val curRev = moduleRevisions[encoded.key] ?: 1
                repo.upsertModuleState(
                    snapshot = encoded,
                    lastAction = "MANUAL_FULL_SYNC",
                    currentRevision = curRev
                ).onSuccess { nextRev ->
                    moduleRevisions[encoded.key] = nextRev
                }.onFailure { err ->
                    if (firstError == null) firstError = err.localizedMessage
                }
                _uiState.update { cur ->
                    cur.copy(syncingModuleKeys = cur.syncingModuleKeys - encoded.key)
                }
                updateBulkSyncProgress(
                    completedSteps = idx + 1,
                    totalSteps = totalBulkSteps,
                    currentTarget = "$modCode synced (${idx + 1}/19)"
                )
            }
            updateBulkSyncProgress(
                completedSteps = EnterpriseModuleKey.entries.size,
                totalSteps = totalBulkSteps,
                currentTarget = "Verifying Phase 0 Blueprint Deliverables (A–R)"
            )
            repo.seedMissingBlueprints(BlueprintDeliverablesJtoR.allDeliverables)
                .onFailure { err -> if (firstError == null) firstError = err.localizedMessage }
            syncAuditToCloud(
                action = "FULL_19_MODULE_CLOUD_SYNC",
                target = "19 Modules + Phase 0 A-R",
                scopeCheck = if (firstError == null) "All 37 Collections Verified" else "Partial Sync Warning"
            )
            val syncTime = currentTimeStampLabel()
            _uiState.update { cur ->
                cur.copy(
                    isManualSyncingAll = false,
                    syncingModuleKeys = emptySet(),
                    lastCloudSyncTimeLabel = syncTime,
                    cloudSyncStatus = if (firstError == null) {
                        resolveCloudStatusLabel(
                            online = cur.isDeviceOnline,
                            firestoreEnabled = cur.isFirestoreNetworkEnabled,
                            fromCache = cur.isServingFromCache,
                            pendingCount = cur.pendingWriteModuleKeys.size,
                            isManualSyncing = false
                        )
                    } else {
                        "Sync Warning"
                    },
                    cloudErrorMessage = firstError
                )
            }
            finishBulkSyncBanner(
                titleEn = if (firstError == null) "All 19 Modules & Phase 0 Synced" else "Bulk Sync Finished with Warning",
                titleLo = if (firstError == null) "ຊິງຄ໌ຄົບທັງ 19 ໂມດູນ & ແຜນ A–R ແລ້ວ" else "ຊິງຄ໌ສຳເລັດພ້ອມຄຳເຕືອນ",
                detail = if (firstError == null) "37 cloud documents verified at $syncTime" else firstError ?: "",
                hasWarning = firstError != null,
                totalSteps = totalBulkSteps
            )
        }
    }

    fun toggleBlueprintBookmark(deliverable: BlueprintDeliverable) {
        val repo = cloudRepository ?: return
        val currentBookmarked = _uiState.value.blueprintCloudMap[deliverable.id.code]?.bookmarked ?: false
        val next = !currentBookmarked
        viewModelScope.launch {
            repo.updateBlueprintDeliverable(
                deliverable = deliverable,
                bookmarked = next
            ).onSuccess {
                syncAuditToCloud(
                    action = if (next) "BLUEPRINT_BOOKMARKED" else "BLUEPRINT_UNBOOKMARKED",
                    target = "Deliverable ${deliverable.id.code}",
                    scopeCheck = deliverable.id.title.en
                )
            }.onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }
    }

    fun updateBlueprintReviewStatus(deliverable: BlueprintDeliverable, newStatus: String) {
        val repo = cloudRepository ?: return
        viewModelScope.launch {
            repo.updateBlueprintDeliverable(
                deliverable = deliverable,
                reviewStatus = newStatus
            ).onSuccess {
                syncAuditToCloud(
                    action = "BLUEPRINT_STATUS_${newStatus.uppercase().replace(" ", "_")}",
                    target = "Deliverable ${deliverable.id.code}",
                    scopeCheck = "Phase 0 Governance Review"
                )
            }.onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }
    }

    fun saveBlueprintSignOffNotes(deliverable: BlueprintDeliverable, notes: String) {
        val repo = cloudRepository ?: return
        viewModelScope.launch {
            repo.updateBlueprintDeliverable(
                deliverable = deliverable,
                signOffNotes = notes
            ).onSuccess {
                syncAuditToCloud(
                    action = "BLUEPRINT_SIGNOFF_NOTES_SAVED",
                    target = "Deliverable ${deliverable.id.code}",
                    scopeCheck = notes.take(80).ifBlank { "Notes Cleared" }
                )
                showSweetAlert(
                    SweetAlertState(
                        type = SweetAlertType.SUCCESS,
                        title = BiText("Saved to Cloud Firestore", "ບັນທຶກຂຶ້ນ Cloud ສຳເລັດ"),
                        message = BiText(
                            "Architecture sign-off notes for Deliverable ${deliverable.id.code} synced to Firestore.",
                            "ບັນທຶກການຮັບຮອງເອກະສານ ${deliverable.id.code} ຂຶ້ນ Firestore ສຳເລັດແລ້ວ."
                        ),
                        confirmLabel = BiText("Done", "ສຳເລັດ"),
                        cancelLabel = null
                    )
                )
            }.onFailure { err ->
                _uiState.update { it.copy(cloudErrorMessage = err.localizedMessage) }
            }
        }
    }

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
        syncWorkspacePreferencesToCloud()
    }

    fun toggleLanguage() {
        _uiState.update {
            it.copy(language = if (it.language == AppLanguage.EN) AppLanguage.LO else AppLanguage.EN)
        }
        syncWorkspacePreferencesToCloud()
    }

    fun toggleDarkMode() {
        _uiState.update { it.copy(darkMode = !it.darkMode) }
        syncWorkspacePreferencesToCloud()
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
        if (state.cloudSyncSheetOpen) {
            _uiState.update { it.copy(cloudSyncSheetOpen = false) }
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
        syncWorkspacePreferencesToCloud()
        syncAuditToCloud(
            action = "ROLE_CONTEXT_SWITCH",
            target = "Scope: ${role.defaultScope.code}",
            scopeCheck = "Backend RBAC Enforced"
        )
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Role Context Switched", "ປ່ຽນບົດບາດຜູ້ໃຊ້ສຳເລັດ"),
                message = BiText(
                    "Active identity: ${role.userDemoName} (${role.title.en}). Backend Data Scope is now ${role.defaultScope.code}.",
                    "ບົດບາດປັດຈຸບັນ: ${role.title.lo} — ຂອບເຂດຂໍ້ມູນ Backend: ${role.defaultScope.code}."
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
                    cloudRepository?.let { repo ->
                        viewModelScope.launch {
                            repo.createOrUpdateApprovalDecision(
                                item = item,
                                newStatus = statusResult,
                                decisionComment = remark
                            )
                        }
                    }
                    syncAuditToCloud(
                        action = "WORKFLOW_${statusResult.uppercase()}",
                        target = item.refCode,
                        scopeCheck = remark
                    )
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

    // -------------------------------------------------------------------------
    // ENTERPRISE DOCUMENT MANAGEMENT & E-REGISTRY — SECURE ARCHIVING VAULT
    // -------------------------------------------------------------------------
    fun archiveDocumentToVault(
        doc: DemoDocument,
        retentionPolicy: String,
        enableLegalHold: Boolean
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.DOCUMENT_OFFICER,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Archive Vault Restricted", "ບໍ່ມີສິດຈັດເກັບເຂົ້າຄັງຖາວອນ (HTTP 403)"),
                    message = BiText("Only Document Officer, Dept Head, Executive, or Admin can seal records into the WORM archive vault.", "ສະເພາະພະນັກງານສາລະບານ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val retentionUntil = when (retentionPolicy) {
            "Permanent Charter" -> "Permanent (WORM)"
            "10-Year State Audit" -> "09 Dec 2036"
            else -> "09 Dec 2031"
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Seal ${doc.docNumber} to Archive Vault", "ຢືນຢັນຈັດເກັບ ${doc.docNumber} ເຂົ້າຄັງຖາວອນ"),
                message = BiText(
                    "Encrypt with AES-256-GCM & apply WORM retention ($retentionPolicy until $retentionUntil)?",
                    "ເຂົ້າລະຫັດ AES-256-GCM ແລະ ລັອກການຈັດເກັບແບບ WORM ($retentionPolicy)?"
                ),
                confirmLabel = BiText("Seal to Vault", "ຈັດເກັບຖາວອນ"),
                onConfirm = {
                    val code = "ARC-LHSE-2026-${(_uiState.value.archivedDocuments.size + 1).toString().padStart(3, '0')}"
                    val archived = DemoArchivedDocument(
                        id = "arc-${System.currentTimeMillis()}",
                        archiveCode = code,
                        docNumber = doc.docNumber,
                        title = doc.title,
                        departmentCode = doc.departmentCode,
                        classification = doc.classification,
                        finalVersion = doc.version,
                        retentionPolicy = retentionPolicy,
                        retentionUntil = retentionUntil,
                        archivedDate = "09 Dec 2026",
                        archivedBy = role.userDemoName,
                        sha256Checksum = doc.sha256Digest,
                        legalHold = enableLegalHold
                    )
                    _uiState.update { cur ->
                        cur.copy(
                            archivedDocuments = listOf(archived) + cur.archivedDocuments,
                            documents = cur.documents.map { d ->
                                if (d.id == doc.id) {
                                    d.copy(
                                        status = "Archived (Vault)",
                                        versionNotes = d.versionNotes + "${d.version} • Sealed to Archive Vault $code ($retentionPolicy)"
                                    )
                                } else d
                            },
                            auditLogs = listOf(
                                DemoAuditLog(
                                    id = "aud-${System.currentTimeMillis()}",
                                    timestamp = "Just now",
                                    actor = role.userDemoName,
                                    role = role.name,
                                    action = "DOC_ARCHIVED_WORM",
                                    target = "$code (${doc.docNumber})",
                                    scopeCheck = "$retentionPolicy • LegalHold=$enableLegalHold"
                                )
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Sealed to Vault ($code)", "ຈັດເກັບເຂົ້າຄັງຖາວອນສຳເລັດ"),
                            message = BiText(
                                "${doc.docNumber} (${doc.version}) locked under $retentionPolicy with SHA-256 integrity seal.",
                                "ຈັດເກັບ ${doc.docNumber} ພ້ອມລະຫັດກວດສອບ SHA-256 ສຳເລັດແລ້ວ."
                            ),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun toggleArchiveLegalHold(item: DemoArchivedDocument) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.DOCUMENT_OFFICER,
            RbacRole.AUDITOR,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Legal Hold Restricted", "ບໍ່ມີສິດປ່ຽນສະຖານະ Legal Hold (HTTP 403)"),
                    message = BiText("Only Document Officer, Auditor, Executive, or Super Admin may modify Legal Hold status.", "ສະເພາະສາລະບານ, ຜູ້ກວດສອບ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextHold = !item.legalHold
        showSweetAlert(
            SweetAlertState(
                type = if (nextHold) SweetAlertType.APPROVAL else SweetAlertType.WARNING,
                title = BiText(
                    if (nextHold) "Enable Legal Hold (${item.archiveCode})" else "Release Legal Hold (${item.archiveCode})",
                    if (nextHold) "ເປີດ Legal Hold (${item.archiveCode})" else "ປົດ Legal Hold (${item.archiveCode})"
                ),
                message = BiText(
                    if (nextHold) "Prevent any scheduled disposal of ${item.docNumber} until legal/audit clearance?"
                    else "Releasing Legal Hold requires an official audit remark. Proceed?",
                    if (nextHold) "ລັອກບໍ່ໃຫ້ທຳລາຍເອກະສານ ${item.docNumber} ຈົນກວ່າການກວດສອບສິ້ນສຸດ?"
                    else "ການປົດ Legal Hold ຕ້ອງລະບຸເຫດຜົນທາງການ."
                ),
                confirmLabel = BiText(if (nextHold) "Apply Hold" else "Release Hold", "ຢືນຢັນ"),
                requireComment = !nextHold,
                onConfirm = { remark ->
                    _uiState.update { cur ->
                        cur.copy(
                            archivedDocuments = cur.archivedDocuments.map { a ->
                                if (a.id == item.id) a.copy(legalHold = nextHold) else a
                            },
                            auditLogs = listOf(
                                DemoAuditLog(
                                    id = "aud-${System.currentTimeMillis()}",
                                    timestamp = "Just now",
                                    actor = role.userDemoName,
                                    role = role.name,
                                    action = if (nextHold) "ARCHIVE_LEGAL_HOLD_ON" else "ARCHIVE_LEGAL_HOLD_OFF",
                                    target = "${item.archiveCode} (${item.docNumber})",
                                    scopeCheck = remark.ifBlank { "Governance action by ${role.title.en}" }
                                )
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Legal Hold Updated", "ອັບເດດສະຖານະ Legal Hold ສຳເລັດ"),
                            message = BiText(
                                "${item.archiveCode} Legal Hold is now ${if (nextHold) "ACTIVE" else "RELEASED"}.",
                                "ອັບເດດສະຖານະ Legal Hold ຂອງ ${item.archiveCode} ແລ້ວ."
                            ),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun verifyArchiveIntegrity(item: DemoArchivedDocument) {
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ARCHIVE_CHECKSUM_VERIFIED",
                        target = "${item.archiveCode} • ${item.docNumber}",
                        scopeCheck = "SHA-256 Verified (${item.sha256Checksum})"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Vault Integrity Verified", "ກວດສອບຄວາມຖືກຕ້ອງຄັງຖາວອນຜ່ານ"),
                message = BiText(
                    "${item.archiveCode} (${item.finalVersion}) matched SHA-256 ${item.sha256Checksum} under ${item.encryptionStandard}. Zero tampering detected.",
                    "ລະຫັດ SHA-256 ຂອງ ${item.archiveCode} ກົງກັນ 100% ພາຍໃຕ້ ${item.encryptionStandard}."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    // -------------------------------------------------------------------------
    // ENTERPRISE ASSET MANAGEMENT & INVENTORY — QR AUDITING & WAREHOUSE STOCK
    // -------------------------------------------------------------------------
    fun recordAssetQrAudit(
        qrOrTag: String,
        condition: String,
        verifiedLocation: String,
        notes: String
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FINANCE_OFFICER,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • QR Audit Restricted", "ບໍ່ມີສິດບັນທຶກການກວດສອບ QR (HTTP 403)"),
                    message = BiText("Only Auditor, Procurement, Finance, Dept Head, Executive, or Admin can post physical QR audits.", "ສະເພາະຜູ້ກວດສອບ, ຈັດຊື້, ການເງິນ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val query = qrOrTag.trim()
        val matched = _uiState.value.assets.firstOrNull {
            it.assetTag.equals(query, ignoreCase = true) ||
                it.serialNumber.equals(query, ignoreCase = true)
        }
        if (matched == null) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("QR Tag Not Found", "ບໍ່ພົບລະຫັດ QR ຊັບສິນ"),
                    message = BiText("No fixed asset matched '$query'. Select an active tag from the registry or check the printed QR label.", "ບໍ່ພົບຊັບສິນທີ່ກົງກັບ '$query'."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val code = "AUD-QR-2026-0${_uiState.value.assetQrAuditLogs.size + 84}"
        val loc = verifiedLocation.trim().ifBlank { matched.location }
        val cleanNote = notes.trim().ifBlank { "Physical QR barcode verified on-site" }
        val newAudit = DemoAssetQrAuditLog(
            id = "qra-${System.currentTimeMillis()}",
            auditCode = code,
            assetTag = matched.assetTag,
            assetName = matched.name,
            departmentCode = matched.departmentCode,
            verifiedLocation = loc,
            condition = condition,
            auditedBy = role.userDemoName,
            auditedAt = "09 Dec 2026 • Just now",
            notes = cleanNote
        )
        _uiState.update { cur ->
            cur.copy(
                assetQrAuditLogs = listOf(newAudit) + cur.assetQrAuditLogs,
                assets = cur.assets.map { a ->
                    if (a.id == matched.id) {
                        val updatedStatus = when (condition) {
                            "Needs Service" -> "Maintenance"
                            "Missing" -> "Audit Flagged"
                            else -> a.status
                        }
                        a.copy(status = updatedStatus, location = loc)
                    } else a
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ASSET_QR_AUDIT_${condition.uppercase().replace(" ", "_")}",
                        target = "${matched.assetTag} ($code)",
                        scopeCheck = "$loc • $cleanNote"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = if (condition == "Missing" || condition == "Needs Service") SweetAlertType.WARNING else SweetAlertType.SUCCESS,
                title = BiText("QR Audit Logged ($code)", "ບັນທຶກການກວດສອບ QR ສຳເລັດ"),
                message = BiText(
                    "${matched.assetTag} (${matched.name}) recorded as '$condition' at $loc.",
                    "ບັນທຶກການກວດສອບ ${matched.assetTag} ສະຖານະ '$condition' ສຳເລັດ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun addWarehouseStockItem(
        name: String,
        category: String,
        warehouseBin: String,
        unit: String,
        initialQty: Int,
        reorderPoint: Int,
        unitCostMlak: Double
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FLEET_OFFICER,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Warehouse SKU Restricted", "ບໍ່ມີສິດເພີ່ມພັດສະດຸສາງ (HTTP 403)"),
                    message = BiText("Switch to Procurement, Fleet, Dept Head, Executive, or Admin to add warehouse SKUs.", "ສະເພາະພະນັກງານຈັດຊື້, ຍານພາຫະນະ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val cleanName = name.trim()
        if (cleanName.isBlank() || initialQty < 0 || unitCostMlak <= 0.0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Invalid Stock SKU", "ຂໍ້ມູນພັດສະດຸບໍ່ຄົບຖ້ວນ"),
                    message = BiText("Enter item name, non-negative quantity, and positive unit cost (M LAK).", "ກະລຸນາປ້ອນຊື່ພັດສະດຸ, ຈຳນວນ ແລະ ລາຄາຕໍ່ໜ່ວຍ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val skuCode = "SKU-WH-${(_uiState.value.warehouseStock.size + 101)}"
        val newItem = DemoWarehouseStockItem(
            id = "wh-${System.currentTimeMillis()}",
            skuCode = skuCode,
            name = cleanName,
            category = category,
            warehouseBin = warehouseBin.trim().ifBlank { "HQ-WH-NEW" },
            unit = unit.trim().ifBlank { "Unit" },
            quantityOnHand = initialQty,
            reorderPoint = reorderPoint.coerceAtLeast(1),
            unitCostMlak = unitCostMlak,
            lastMovementNote = "Initial stock received by ${role.userDemoName}"
        )
        _uiState.update { cur ->
            cur.copy(
                warehouseStock = listOf(newItem) + cur.warehouseStock,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "WAREHOUSE_SKU_CREATED",
                        target = "$skuCode • $cleanName",
                        scopeCheck = "Qty: $initialQty ${newItem.unit} • Bin ${newItem.warehouseBin}"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Warehouse SKU Added ($skuCode)", "ເພີ່ມພັດສະດຸໃໝ່ສຳເລັດ"),
                message = BiText("$cleanName ($initialQty ${newItem.unit}) logged into bin ${newItem.warehouseBin}.", "ບັນທຶກ $cleanName ເຂົ້າສາງ ${newItem.warehouseBin} ແລ້ວ."),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun adjustWarehouseStock(
        item: DemoWarehouseStockItem,
        delta: Int,
        referenceNote: String
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FLEET_OFFICER,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Stock Movement Restricted", "ບໍ່ມີສິດເບີກ-ຮັບພັດສະດຸສາງ (HTTP 403)"),
                    message = BiText("Only Procurement, Fleet, Dept Head, Executive, or Admin may post warehouse stock movements.", "ສະເພາະພະນັກງານຈັດຊື້, ຍານພາຫະນະ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        if (delta == 0) return
        val nextQty = item.quantityOnHand + delta
        if (nextQty < 0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Insufficient Warehouse Stock", "ຈຳນວນພັດສະດຸໃນສາງບໍ່ພຽງພໍ"),
                    message = BiText("Cannot issue ${-delta} ${item.unit}(s); only ${item.quantityOnHand} available in ${item.warehouseBin}.", "ມີຄົງເຫຼືອພຽງ ${item.quantityOnHand} ${item.unit} ໃນສາງ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val moveLabel = if (delta > 0) "Received +$delta" else "Issued ${-delta}"
        val cleanRef = referenceNote.trim().ifBlank { if (delta > 0) "PO Goods Receipt" else "Department Requisition" }
        val crossedLow = nextQty <= item.reorderPoint

        _uiState.update { cur ->
            val lowAlert = if (crossedLow) {
                listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Low Stock Alert: ${item.skuCode}",
                        body = "${item.name} is at $nextQty ${item.unit} (Reorder Point: ${item.reorderPoint}).",
                        channel = "System",
                        timestamp = "Just now",
                        unread = true
                    )
                )
            } else emptyList()
            cur.copy(
                warehouseStock = cur.warehouseStock.map { s ->
                    if (s.id == item.id) {
                        s.copy(
                            quantityOnHand = nextQty,
                            lastMovementNote = "$moveLabel ${item.unit} • $cleanRef"
                        )
                    } else s
                },
                notifications = lowAlert + cur.notifications,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = if (delta > 0) "WAREHOUSE_STOCK_IN" else "WAREHOUSE_STOCK_OUT",
                        target = "${item.skuCode} (${item.warehouseBin})",
                        scopeCheck = "$moveLabel • New Qty: $nextQty • $cleanRef"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = if (crossedLow) SweetAlertType.WARNING else SweetAlertType.SUCCESS,
                title = BiText("Stock Updated (${item.skuCode})", "ອັບເດດສະຕັອກສາງສຳເລັດ"),
                message = BiText(
                    "$moveLabel ${item.unit} of ${item.name}. On hand: $nextQty ${item.unit}." +
                        if (crossedLow) " Below reorder point (${item.reorderPoint}) — replenishment flagged!" else "",
                    "$moveLabel ${item.unit} ສຳເລັດ. ຄົງເຫຼືອໃນສາງ: $nextQty ${item.unit}."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    // -------------------------------------------------------------------------
    // FACILITIES & WORKPLACE MANAGEMENT — VISITORS, HOT-DESKING & CAFETERIA
    // -------------------------------------------------------------------------
    fun registerVisitorPass(
        visitorName: String,
        organization: String,
        deptCode: String,
        purpose: String,
        visitWindow: String,
        idSuffix: String
    ) {
        val role = _uiState.value.currentRole
        val cleanName = visitorName.trim()
        val cleanOrg = organization.trim()
        if (cleanName.isBlank() || cleanOrg.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("Incomplete Visitor Registration", "ຂໍ້ມູນຜູ້ມາຢ້ຽມຢາມບໍ່ຄົບຖ້ວນ"),
                    message = BiText("Enter the visitor's full name and organization / ministry.", "ກະລຸນາປ້ອນຊື່ຜູ້ມາຢ້ຽມຢາມ ແລະ ພາກສ່ວນ/ກະຊວງ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val seq = _uiState.value.visitorPasses.size + 403
        val passCode = "VIS-2026-$seq"
        val qrToken = "QR-VIS-${seq}X"
        val newPass = DemoVisitorPass(
            id = "vis-${System.currentTimeMillis()}",
            passCode = passCode,
            visitorName = cleanName,
            organization = cleanOrg,
            hostName = role.userDemoName,
            departmentCode = deptCode,
            purpose = purpose.trim().ifBlank { "Official LHSE HQ Meeting" },
            visitWindow = visitWindow.trim().ifBlank { "09 Dec • 14:00 – 16:00" },
            idDocSuffix = "ID-•••${idSuffix.trim().takeLast(4).ifBlank { "9021" }}",
            qrBadgeToken = qrToken,
            status = "Pre-Registered"
        )
        _uiState.update { cur ->
            cur.copy(
                visitorPasses = listOf(newPass) + cur.visitorPasses,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "VISITOR_PRE_REGISTERED",
                        target = "$passCode • $cleanName",
                        scopeCheck = "$cleanOrg • Badge $qrToken"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Visitor Pass Issued ($passCode)", "ລົງທະບຽນບັດຜູ້ມາຢ້ຽມຢາມສຳເລັດ"),
                message = BiText("Lobby QR pass $qrToken generated for $cleanName ($cleanOrg).", "ສ້າງລະຫັດ QR $qrToken ສຳລັບ $cleanName ແລ້ວ."),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun updateVisitorPassStatus(pass: DemoVisitorPass, nextStatus: String) {
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                visitorPasses = cur.visitorPasses.map { v ->
                    if (v.id == pass.id) v.copy(status = nextStatus) else v
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Visitor $nextStatus: ${pass.visitorName}",
                        body = "${pass.passCode} (${pass.organization}) marked $nextStatus at LHSE Lobby.",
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
                        action = "VISITOR_${nextStatus.uppercase().replace(" ", "_")}",
                        target = "${pass.passCode} • ${pass.visitorName}",
                        scopeCheck = "QR Badge: ${pass.qrBadgeToken}"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Visitor $nextStatus", "ອັບເດດສະຖານະຜູ້ມາຢ້ຽມຢາມສຳເລັດ"),
                message = BiText("${pass.visitorName} (${pass.passCode}) is now $nextStatus.", "${pass.visitorName} ຖືກບັນທຶກສະຖານະ $nextStatus ແລ້ວ."),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun toggleHotDeskBooking(desk: DemoHotDesk, timeWindow: String = "08:30 – 17:00") {
        val role = _uiState.value.currentRole
        val isReleasing = desk.status != "Available"
        if (isReleasing) {
            val canRelease = desk.bookedBy == role.userDemoName || role in listOf(
                RbacRole.HR_OFFICER, RbacRole.EXECUTIVE, RbacRole.SYSTEM_ADMIN, RbacRole.SUPER_ADMIN
            )
            if (!canRelease) {
                showSweetAlert(
                    SweetAlertState(
                        type = SweetAlertType.ERROR,
                        title = BiText("Desk Assigned to Another Staff", "ໂຕະນີ້ຖືກຈອງໂດຍພະນັກງານອື່ນ"),
                        message = BiText("${desk.deskCode} is booked by ${desk.bookedBy}. Only the occupant or Facilities/Admin can release it.", "${desk.deskCode} ຖືກຈອງໂດຍ ${desk.bookedBy}."),
                        confirmLabel = BiText("OK", "ຕົກລົງ"),
                        cancelLabel = null
                    )
                )
                return
            }
        }

        _uiState.update { cur ->
            cur.copy(
                hotDesks = cur.hotDesks.map { d ->
                    if (d.id == desk.id) {
                        if (isReleasing) {
                            d.copy(status = "Available", bookedBy = null)
                        } else {
                            d.copy(status = "Booked", bookedBy = role.userDemoName, timeWindow = timeWindow)
                        }
                    } else d
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = if (isReleasing) "HOT_DESK_RELEASED" else "HOT_DESK_BOOKED",
                        target = "${desk.deskCode} (${desk.floorZone})",
                        scopeCheck = if (isReleasing) "Returned to pool" else "Window: $timeWindow"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText(
                    if (isReleasing) "Desk Released (${desk.deskCode})" else "Desk Reserved (${desk.deskCode})",
                    if (isReleasing) "ປ່ອຍໂຕະເຮັດວຽກແລ້ວ (${desk.deskCode})" else "ຈອງໂຕະເຮັດວຽກສຳເລັດ (${desk.deskCode})"
                ),
                message = BiText(
                    if (isReleasing) "${desk.deskCode} is now available for flexible hot-desking."
                    else "${desk.deskCode} (${desk.floorZone}) reserved for ${role.userDemoName} ($timeWindow).",
                    if (isReleasing) "${desk.deskCode} ພ້ອມໃຫ້ພະນັກງານຄົນອື່ນຈອງແລ້ວ."
                    else "ຈອງໂຕະ ${desk.deskCode} ເວລາ $timeWindow ສຳເລັດ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun placeCafeteriaOrder(
        item: DemoCafeteriaMenuItem,
        quantity: Int,
        pickupSlot: String,
        deliveryTarget: String
    ) {
        val role = _uiState.value.currentRole
        val qty = quantity.coerceIn(1, 20)
        val total = item.priceKip * qty
        val code = "CAF-2026-${820 + _uiState.value.cafeteriaOrders.size}"
        val target = deliveryTarget.trim().ifBlank { "Cafeteria Counter A" }
        val newOrder = DemoCafeteriaOrder(
            id = "ord-${System.currentTimeMillis()}",
            orderCode = code,
            itemName = item.nameEn,
            quantity = qty,
            totalKip = total,
            orderedBy = role.userDemoName,
            pickupSlot = pickupSlot,
            deliveryTarget = target,
            status = "Preparing"
        )
        _uiState.update { cur ->
            cur.copy(
                cafeteriaOrders = listOf(newOrder) + cur.cafeteriaOrders,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Cafeteria Order $code",
                        body = "${qty}x ${item.nameEn} queued for $pickupSlot ($target).",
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
                        action = "CAFETERIA_ORDER_PLACED",
                        target = "$code • ${qty}x ${item.code}",
                        scopeCheck = "%,d LAK • $pickupSlot ($target)".format(total)
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Order Placed ($code)", "ສັ່ງອາຫານສຳເລັດ ($code)"),
                message = BiText(
                    "${qty}x ${item.nameEn} (%,d LAK) scheduled for $pickupSlot at $target.".format(total),
                    "ສັ່ງ ${qty}x ${item.nameLo} (%,d ກີບ) ສຳລັບເວລາ $pickupSlot ສຳເລັດ.".format(total)
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun completeCafeteriaOrder(order: DemoCafeteriaOrder) {
        val nextStatus = when (order.status) {
            "Preparing" -> "Ready for Pickup"
            "Ready for Pickup" -> "Completed"
            else -> return
        }
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                cafeteriaOrders = cur.cafeteriaOrders.map { o ->
                    if (o.id == order.id) o.copy(status = nextStatus) else o
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "CAFETERIA_ORDER_${nextStatus.uppercase().replace(" ", "_")}",
                        target = order.orderCode,
                        scopeCheck = "${order.itemName} -> $nextStatus"
                    )
                ) + cur.auditLogs
            )
        }
    }

    // =========================================================================
    // MODULE 08 — FLEET & TRANSPORTATION: DRIVER DISPATCH & GPS TELEMETRY
    // =========================================================================
    fun assignDriverToTrip(
        trip: DemoFleetTripBooking,
        driver: DemoFleetDriver
    ) {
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
                    title = BiText("HTTP 403 • Dispatch Restricted", "ບໍ່ມີສິດຈັດສົ່ງຄົນຂັບ (HTTP 403)"),
                    message = BiText(
                        "Switch to Fleet Officer, Dept Head, Executive, or Super Admin to assign and dispatch drivers.",
                        "ສະເພາະພະນັກງານຍານພາຫະນະ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        _uiState.update { cur ->
            cur.copy(
                fleetTrips = cur.fleetTrips.map { item ->
                    if (item.id == trip.id) {
                        item.copy(
                            driver = driver.fullName,
                            status = if (item.status == "Scheduled") "Dispatched" else item.status
                        )
                    } else item
                },
                fleetDrivers = cur.fleetDrivers.map { d ->
                    when {
                        d.id == driver.id -> d.copy(
                            status = "On Duty",
                            assignedPlate = trip.plate,
                            tripsCompletedMonth = d.tripsCompletedMonth + 1
                        )
                        d.assignedPlate == trip.plate && d.id != driver.id && d.status == "On Duty" -> d.copy(
                            status = "Available"
                        )
                        else -> d
                    }
                },
                vehicles = cur.vehicles.map { v ->
                    if (v.id == trip.vehicleId) {
                        v.copy(driver = driver.fullName, status = "On Trip")
                    } else v
                },
                fleetGpsUnits = cur.fleetGpsUnits.map { unit ->
                    if (unit.vehicleId == trip.vehicleId) {
                        unit.copy(
                            driverName = driver.fullName,
                            ignitionOn = true,
                            speedKmh = if (unit.speedKmh == 0) 36 else unit.speedKmh,
                            heading = if (unit.heading == "Parked") "E • 088°" else unit.heading,
                            zoneLabel = "En Route • ${trip.destination.take(32)}",
                            geofenceStatus = "Authorized Route",
                            lastPingLabel = "Live • Just now (DEMO)"
                        )
                    } else unit
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Driver Dispatched (${trip.tripCode})",
                        body = "${driver.fullName} (${driver.driverCode}) assigned to ${trip.plate} for ${trip.destination}.",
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
                        action = "FLEET_DRIVER_DISPATCHED",
                        target = "${trip.tripCode} • ${trip.plate}",
                        scopeCheck = "Driver ${driver.fullName} (${driver.driverCode}) dispatched"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Driver Dispatched", "ຈັດສົ່ງຄົນຂັບສຳເລັດ"),
                message = BiText(
                    "${driver.fullName} (${driver.driverCode}) assigned to ${trip.plate} for ${trip.tripCode} -> ${trip.destination}.",
                    "ມອບໝາຍ ${driver.fullName} ຂັບລົດ ${trip.plate} (${trip.tripCode}) ສຳເລັດແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun updateDriverDutyStatus(
        driver: DemoFleetDriver,
        nextStatus: String
    ) {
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
                    title = BiText("HTTP 403 • Roster Restricted", "ບໍ່ມີສິດແກ້ໄຂສະຖານະຄົນຂັບ"),
                    message = BiText(
                        "Switch to Fleet Officer, Dept Head, Executive, or Super Admin to update driver duty status.",
                        "ສະເພາະພະນັກງານຍານພາຫະນະ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        _uiState.update { cur ->
            cur.copy(
                fleetDrivers = cur.fleetDrivers.map { d ->
                    if (d.id == driver.id) d.copy(status = nextStatus) else d
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "FLEET_DRIVER_STATUS_UPDATED",
                        target = "${driver.driverCode} • ${driver.fullName}",
                        scopeCheck = "Duty status -> $nextStatus"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun pingFleetGpsTelemetry(unit: DemoFleetGpsUnit? = null) {
        val role = _uiState.value.currentRole
        val tick = ((System.currentTimeMillis() / 1000L) % 7L).toInt()
        _uiState.update { cur ->
            cur.copy(
                fleetGpsUnits = cur.fleetGpsUnits.mapIndexed { idx, item ->
                    if (unit == null || item.id == unit.id) {
                        val deltaSpeed = if (item.ignitionOn) ((tick + idx) % 5) - 2 else 0
                        val updatedSpeed = if (item.ignitionOn) (item.speedKmh + deltaSpeed).coerceIn(8, 68) else 0
                        val updatedLat = item.lat + if (item.ignitionOn) 0.0004 else 0.0
                        val updatedLng = item.lng + if (item.ignitionOn) 0.0003 else 0.0
                        val updatedX = if (item.ignitionOn) (item.mapNormX + 0.015f).coerceIn(0.14f, 0.88f) else item.mapNormX
                        val updatedY = if (item.ignitionOn) (item.mapNormY + 0.01f).coerceIn(0.16f, 0.82f) else item.mapNormY
                        item.copy(
                            lat = updatedLat,
                            lng = updatedLng,
                            speedKmh = updatedSpeed,
                            lastPingLabel = "Live • Just now (DEMO)",
                            mapNormX = updatedX,
                            mapNormY = updatedY
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "FLEET_GPS_TELEMETRY_PING",
                        target = unit?.plate ?: "ALL LHSE FLEET UNITS (${_uiState.value.fleetGpsUnits.size})",
                        scopeCheck = "Simulated GPS telemetry refresh (DEMO)"
                    )
                ) + cur.auditLogs
            )
        }
        val title = if (unit != null) {
            BiText("GPS Ping Verified (${unit.plate})", "ກວດສອບພິກັດ GPS ສຳເລັດ")
        } else {
            BiText("Fleet GPS Telemetry Synced", "ຊິງຄ໌ຂໍ້ມູນ GPS ທັງໝົດສຳເລັດ")
        }
        val msg = if (unit != null) {
            BiText(
                "DEMO telemetry lock on ${unit.plate}: ${"%.4f".format(unit.lat)}°N, ${"%.4f".format(unit.lng)}°E • ${unit.zoneLabel} (${unit.geofenceStatus}).",
                "ພິກັດ DEMO ລົດ ${unit.plate}: ${"%.4f".format(unit.lat)}°N, ${"%.4f".format(unit.lng)}°E • ${unit.zoneLabel}."
            )
        } else {
            BiText(
                "Refreshed DEMO GPS telemetry for ${_uiState.value.fleetGpsUnits.size} LHSE official vehicles across Vientiane Capital.",
                "ອັບເດດຂໍ້ມູນ GPS DEMO ສຳລັບຍານພາຫະນະ ${_uiState.value.fleetGpsUnits.size} ຄັນ ໃນນະຄອນຫຼວງວຽງຈັນແລ້ວ."
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = title,
                message = msg,
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun acknowledgeGpsGeofenceAlert(unit: DemoFleetGpsUnit) {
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
                    title = BiText("HTTP 403 • Geofence Override Restricted", "ບໍ່ມີສິດຢືນຢັນເຂດ GPS"),
                    message = BiText(
                        "Switch to Fleet Officer, Dept Head, Executive, or Super Admin to clear geofence alerts.",
                        "ສະເພາະພະນັກງານຍານພາຫະນະ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        _uiState.update { cur ->
            cur.copy(
                fleetGpsUnits = cur.fleetGpsUnits.map { item ->
                    if (item.id == unit.id) {
                        item.copy(
                            geofenceStatus = "Authorized Route",
                            lastPingLabel = "Cleared • Just now (DEMO)"
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "FLEET_GEOFENCE_ALERT_CLEARED",
                        target = "${unit.plate} (${unit.driverName})",
                        scopeCheck = "Workshop corridor verified & authorized"
                    )
                ) + cur.auditLogs
            )
        }
    }

    // =========================================================================
    // MODULE 09 — HEALTH, SAFETY & ENVIRONMENT (HSE) MANAGEMENT
    // =========================================================================
    fun reportHseIncident(
        title: String,
        category: String,
        severity: String,
        siteLocation: String,
        departmentCode: String,
        correctiveAction: String
    ) {
        val cleanTitle = title.trim()
        val cleanSite = siteLocation.trim().ifBlank { "LHSE HQ Vientiane" }
        val cleanAction = correctiveAction.trim().ifBlank { "Area cordoned off; HSE Officer dispatched for assessment." }
        if (cleanTitle.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Incident Title Required", "ກະລຸນາປ້ອນຫົວຂໍ້ເຫດການ"),
                    message = BiText(
                        "Please describe the hazard, near miss, or incident before submitting.",
                        "ກະລຸນາລະບຸລາຍລະອຽດຂອງເຫດການ ຫຼື ຄວາມສ່ຽງກ່ອນສົ່ງລາຍງານ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val role = _uiState.value.currentRole
        val seq = 145 + _uiState.value.hseIncidents.size
        val code = "INC-2026-0$seq"
        val newIncident = DemoHseIncident(
            id = "hse-inc-${System.currentTimeMillis()}",
            incidentCode = code,
            title = cleanTitle,
            category = category,
            severity = severity,
            siteLocation = cleanSite,
            reportedBy = role.userDemoName,
            departmentCode = departmentCode,
            reportedAt = "2026-12-09 Just now",
            status = "Reported",
            correctiveAction = cleanAction
        )
        val resetLti = category == "Workplace Injury" && (severity == "Critical" || severity == "High")

        _uiState.update { cur ->
            cur.copy(
                hseIncidents = listOf(newIncident) + cur.hseIncidents,
                hseDaysWithoutLti = if (resetLti) 0 else cur.hseDaysWithoutLti,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "HSE Incident $code ($severity)",
                        body = "$cleanTitle at $cleanSite reported by ${role.userDemoName}.",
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
                        action = "HSE_INCIDENT_REPORTED",
                        target = "$code • $severity ($category)",
                        scopeCheck = "Site: $cleanSite • Dept: $departmentCode"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Incident Logged ($code)", "ບັນທຶກລາຍງານ HSE ສຳເລັດ ($code)"),
                message = BiText(
                    "$severity $category logged for $cleanSite. HSE Command and department safety warden have been notified.",
                    "ບັນທຶກເຫດການລະດັບ $severity ທີ່ $cleanSite ສຳເລັດ ແລະ ແຈ້ງທີມ HSE ແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun advanceHseIncidentStatus(incident: DemoHseIncident) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN,
            RbacRole.AUDITOR,
            RbacRole.FLEET_OFFICER
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • HSE Investigation Restricted", "ບໍ່ມີສິດອັບເດດສະຖານະ HSE"),
                    message = BiText(
                        "Switch to Auditor, Dept Head, Fleet Officer, Executive, or Super Admin to advance incident workflow.",
                        "ສະເພາະຜູ້ກວດສອບ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val nextStatus = when (incident.status) {
            "Reported" -> "Investigating"
            "Investigating" -> "Mitigated"
            "Mitigated" -> "Closed"
            else -> return
        }

        _uiState.update { cur ->
            cur.copy(
                hseIncidents = cur.hseIncidents.map { item ->
                    if (item.id == incident.id) item.copy(status = nextStatus) else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "HSE_INCIDENT_${nextStatus.uppercase()}",
                        target = incident.incidentCode,
                        scopeCheck = "${incident.title.take(36)} -> $nextStatus"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun logHseSafetyAudit(
        title: String,
        siteLocation: String,
        scorePct: Int,
        openFindings: Int
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Audit Logging Restricted", "ບໍ່ມີສິດບັນທຶກການກວດສອບ HSE"),
                    message = BiText(
                        "Switch to Auditor, Dept Head, Executive, or Super Admin to schedule or file safety audits.",
                        "ສະເພາະຜູ້ກວດສອບ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val cleanTitle = title.trim()
        val cleanSite = siteLocation.trim().ifBlank { "LHSE HQ Vientiane" }
        if (cleanTitle.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Audit Title Required", "ກະລຸນາປ້ອນຊື່ການກວດສອບ"),
                    message = BiText("Enter a descriptive safety audit title to log.", "ກະລຸນາປ້ອນຊື່ຫົວຂໍ້ການກວດສອບຄວາມປອດໄພ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val clampedScore = scorePct.coerceIn(0, 100)
        val clampedFindings = openFindings.coerceAtLeast(0)
        val status = when {
            clampedScore >= 85 && clampedFindings == 0 -> "Passed"
            clampedScore < 80 || clampedFindings >= 2 -> "Action Required"
            else -> "In Progress"
        }
        val code = "AUD-HSE-2026-0${_uiState.value.hseAudits.size + 11}"
        val newAudit = DemoHseSafetyAudit(
            id = "hse-aud-${System.currentTimeMillis()}",
            auditCode = code,
            title = cleanTitle,
            siteLocation = cleanSite,
            inspector = role.userDemoName,
            scheduledDate = "2026-12-09",
            scorePct = clampedScore,
            openFindings = clampedFindings,
            checklistItems = listOf(
                "PPE & hazard signage inspection completed",
                "Emergency exit & extinguisher readiness verified",
                "Corrective action tracker synced with LHSE HSE Desk"
            ),
            status = status
        )

        _uiState.update { cur ->
            cur.copy(
                hseAudits = listOf(newAudit) + cur.hseAudits,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "HSE_SAFETY_AUDIT_LOGGED",
                        target = "$code • $cleanSite",
                        scopeCheck = "Score: $clampedScore% • Findings: $clampedFindings ($status)"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Safety Audit Filed ($code)", "ບັນທຶກຜົນກວດສອບສຳເລັດ ($code)"),
                message = BiText(
                    "$cleanTitle logged with score $clampedScore% ($clampedFindings open findings, status: $status).",
                    "ບັນທຶກ $cleanTitle ຄະແນນ $clampedScore% (ສະຖານະ: $status) ສຳເລັດ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun advanceHseAuditStatus(audit: DemoHseSafetyAudit) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Audit Sign-Off Restricted", "ບໍ່ມີສິດອະນຸມັດຜົນກວດສອບ"),
                    message = BiText(
                        "Switch to Auditor, Dept Head, Executive, or Super Admin to update safety audits.",
                        "ສະເພາະຜູ້ກວດສອບ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStatus = when (audit.status) {
            "Scheduled" -> "In Progress"
            "In Progress", "Action Required" -> "Passed"
            else -> return
        }
        _uiState.update { cur ->
            cur.copy(
                hseAudits = cur.hseAudits.map { item ->
                    if (item.id == audit.id) {
                        item.copy(
                            status = nextStatus,
                            openFindings = if (nextStatus == "Passed") 0 else item.openFindings,
                            scorePct = if (nextStatus == "Passed") item.scorePct.coerceAtLeast(92) else item.scorePct
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "HSE_AUDIT_${nextStatus.uppercase().replace(" ", "_")}",
                        target = audit.auditCode,
                        scopeCheck = "${audit.siteLocation} -> $nextStatus"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun renewHseCompliance(item: DemoHseComplianceItem) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Compliance Renewal Restricted", "ບໍ່ມີສິດຕໍ່ອາຍຸໃບຢັ້ງຢືນ"),
                    message = BiText(
                        "Switch to Auditor, Dept Head, Executive, or Super Admin to certify regulatory renewals.",
                        "ສະເພາະຜູ້ກວດສອບ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        _uiState.update { cur ->
            cur.copy(
                hseCompliance = cur.hseCompliance.map { c ->
                    if (c.id == item.id) {
                        c.copy(
                            status = "Compliant",
                            compliancePct = 100,
                            expiryDate = "2027-12-31"
                        )
                    } else c
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "HSE_COMPLIANCE_CERTIFIED",
                        target = item.regulationCode,
                        scopeCheck = "${item.authority} renewed through 2027-12-31 (100%)"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Compliance Verified", "ຢືນຢັນມາດຕະຖານສຳເລັດ"),
                message = BiText(
                    "${item.standardName} (${item.regulationCode}) marked 100% Compliant and extended to 2027-12-31.",
                    "ຕໍ່ອາຍຸ ${item.standardName} ຄົບຖ້ວນ 100% ຮອດວັນທີ 2027-12-31."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun triggerHseEmergencyDrill(protocol: DemoHseEmergencyProtocol) {
        val role = _uiState.value.currentRole
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Execute ${protocol.protocolCode} Safety Drill (DEMO)", "ດຳເນີນການຊ້ອມແຜນ ${protocol.protocolCode} (DEMO)"),
                message = BiText(
                    "Broadcast DEMO safety drill notice for \"${protocol.titleEn}\" to assembly point ${protocol.assemblyPoint} (Warden: ${protocol.wardenName})?",
                    "ຢືນຢັນການຊ້ອມແຜນສຸກເສີນ DEMO ສຳລັບ \"${protocol.titleLo}\" ໄປຍັງຈຸດລວມພົນ ${protocol.assemblyPoint}?"
                ),
                confirmLabel = BiText("Run Drill", "ເລີ່ມຊ້ອມ"),
                cancelLabel = BiText("Cancel", "ຍົກເລີກ"),
                onConfirm = {
                    _uiState.update { cur ->
                        cur.copy(
                            hseProtocols = cur.hseProtocols.map { p ->
                                if (p.id == protocol.id) {
                                    p.copy(
                                        lastDrillDate = "2026-12-09 (Verified)",
                                        drillStatus = "Verified"
                                    )
                                } else p
                            },
                            notifications = listOf(
                                DemoNotification(
                                    id = "n-${System.currentTimeMillis()}",
                                    title = "DEMO Drill: ${protocol.protocolCode} Executed",
                                    body = "${protocol.titleEn} • Assembly: ${protocol.assemblyPoint} (Warden: ${protocol.wardenName}).",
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
                                    action = "HSE_EMERGENCY_DRILL_EXECUTED",
                                    target = "${protocol.protocolCode} • ${protocol.category}",
                                    scopeCheck = "DEMO drill logged • Assembly: ${protocol.assemblyPoint}"
                                )
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Safety Drill Logged (DEMO)", "ບັນທຶກການຊ້ອມແຜນສຳເລັດ"),
                            message = BiText(
                                "${protocol.protocolCode} readiness verified. Warden ${protocol.wardenName} logged muster at ${protocol.assemblyPoint}.",
                                "ຢືນຢັນຄວາມພ້ອມແຜນ ${protocol.protocolCode} ແລະ ບັນທຶກການລວມພົນທີ່ ${protocol.assemblyPoint} ສຳເລັດ."
                            ),
                            confirmLabel = BiText("OK", "ຕົກລົງ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    // =========================================================================
    // MODULE 10 — ENERGY, SUSTAINABILITY & ESG MANAGEMENT
    // =========================================================================
    fun refreshSmartMeterTelemetry(meter: DemoSmartMeter? = null) {
        val role = _uiState.value.currentRole
        val tick = ((System.currentTimeMillis() / 1000L) % 5L).toInt()
        _uiState.update { cur ->
            cur.copy(
                smartMeters = cur.smartMeters.mapIndexed { idx, item ->
                    if (meter == null || item.id == meter.id) {
                        val delta = ((tick + idx) % 3 - 1) * 1.8
                        val updatedKw = (item.currentKw + delta).coerceIn(10.0, 220.0)
                        val updatedHistory = (item.loadHistoryKw.drop(1) + updatedKw.toFloat())
                        item.copy(
                            currentKw = updatedKw,
                            dailyKwh = item.dailyKwh + (updatedKw * 0.05),
                            lastSyncLabel = "Live • Just now (DEMO)",
                            loadHistoryKw = updatedHistory
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ESG_SMART_METER_POLL",
                        target = meter?.meterCode ?: "ALL LHSE SMART METERS (${_uiState.value.smartMeters.size})",
                        scopeCheck = "Simulated smart meter telemetry refresh (DEMO)"
                    )
                ) + cur.auditLogs
            )
        }
        val title = if (meter != null) {
            BiText("Meter Synced (${meter.meterCode})", "ຊິງຄ໌ມິເຕີໄຟຟ້າສຳເລັດ")
        } else {
            BiText("Smart Meters Synced (DEMO)", "ອັບເດດມິເຕີອັດສະລິຍະທັງໝົດແລ້ວ")
        }
        val msg = if (meter != null) {
            BiText(
                "DEMO telemetry reading updated for ${meter.facilityName}: ${"%.1f".format(meter.currentKw)} kW • PF ${"%.2f".format(meter.powerFactor)}.",
                "ອັບເດດຄ່າໄຟຟ້າ DEMO ຂອງ ${meter.meterCode}: ${"%.1f".format(meter.currentKw)} kW."
            )
        } else {
            BiText(
                "Refreshed live DEMO telemetry for ${_uiState.value.smartMeters.size} LHSE smart meters across Vientiane facilities.",
                "ຊິງຄ໌ຂໍ້ມູນພະລັງງານ DEMO ຈາກມິເຕີ ${_uiState.value.smartMeters.size} ຈຸດສຳເລັດ."
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = title,
                message = msg,
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun logCarbonEmissionRecord(
        scope: String,
        sourceName: String,
        departmentCode: String,
        emissionsTco2e: Double
    ) {
        val cleanSource = sourceName.trim()
        if (cleanSource.isBlank() || emissionsTco2e <= 0.0) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Valid Source & Emissions Required", "ກະລຸນາປ້ອນແຫຼ່ງທີ່ມາ ແລະ ປະລິມານ CO2"),
                    message = BiText(
                        "Enter an emission source description and a positive tCO2e figure.",
                        "ກະລຸນາລະບຸແຫຼ່ງປ່ອຍກາກບອນ ແລະ ຄ່າ tCO2e ທີ່ຖືກຕ້ອງ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val role = _uiState.value.currentRole
        val code = "CO2-2026-Q40${_uiState.value.carbonRecords.size + 1}"
        val record = DemoCarbonRecord(
            id = "co2-${System.currentTimeMillis()}",
            recordCode = code,
            periodLabel = "Q4 2026",
            scope = scope,
            sourceName = cleanSource,
            departmentCode = departmentCode,
            emissionsTco2e = emissionsTco2e,
            targetTco2e = (emissionsTco2e * 1.05),
            verificationStatus = "Pending Audit"
        )

        _uiState.update { cur ->
            cur.copy(
                carbonRecords = listOf(record) + cur.carbonRecords,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ESG_CARBON_ENTRY_LOGGED",
                        target = "$code • $scope",
                        scopeCheck = "${"%.1f".format(emissionsTco2e)} tCO2e ($departmentCode)"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Carbon Record Logged ($code)", "ບັນທຶກຄ່າກາກບອນສຳເລັດ ($code)"),
                message = BiText(
                    "${"%.1f".format(emissionsTco2e)} tCO2e logged under $scope ($cleanSource). Queued for ESG verification.",
                    "ບັນທຶກ ${"%.1f".format(emissionsTco2e)} tCO2e ໃນ $scope ($cleanSource) ສຳເລັດ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun verifyCarbonRecord(record: DemoCarbonRecord) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • ESG Verification Restricted", "ບໍ່ມີສິດຢັ້ງຢືນຂໍ້ມູນກາກບອນ"),
                    message = BiText(
                        "Switch to Auditor, Dept Head, Executive, or Super Admin to verify GHG carbon disclosures.",
                        "ສະເພາະຜູ້ກວດສອບ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        _uiState.update { cur ->
            cur.copy(
                carbonRecords = cur.carbonRecords.map { item ->
                    if (item.id == record.id) item.copy(verificationStatus = "Verified") else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ESG_CARBON_VERIFIED",
                        target = record.recordCode,
                        scopeCheck = "${record.scope} • ${"%.1f".format(record.emissionsTco2e)} tCO2e verified"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun advanceEnergyAuditStatus(audit: DemoEnergyAudit) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Energy Audit Restricted", "ບໍ່ມີສິດອັບເດດການກວດພະລັງງານ"),
                    message = BiText(
                        "Switch to Auditor, Dept Head, Executive, or Super Admin to advance energy efficiency audits.",
                        "ສະເພາະຜູ້ກວດສອບ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStatus = when (audit.status) {
            "Scheduled" -> "In Review"
            "In Review" -> "Implemented"
            else -> return
        }
        _uiState.update { cur ->
            cur.copy(
                energyAudits = cur.energyAudits.map { item ->
                    if (item.id == audit.id) {
                        item.copy(
                            status = nextStatus,
                            efficiencyScorePct = if (nextStatus == "Implemented") {
                                (item.efficiencyScorePct + 9).coerceAtMost(98)
                            } else item.efficiencyScorePct
                        )
                    } else item
                },
                esgRenewableSharePct = if (nextStatus == "Implemented") {
                    (cur.esgRenewableSharePct + 2).coerceAtMost(96)
                } else cur.esgRenewableSharePct,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ESG_ENERGY_AUDIT_${nextStatus.uppercase().replace(" ", "_")}",
                        target = audit.auditCode,
                        scopeCheck = "${audit.facilityName} -> $nextStatus (${"%.1f".format(audit.estimatedSavingsMlak)}M LAK/yr)"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun publishEsgPillarReport(pillar: DemoEsgReportPillar) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN,
            RbacRole.AUDITOR,
            RbacRole.DEPT_HEAD
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Board Disclosure Restricted", "ບໍ່ມີສິດເຜີຍແຜ່ລາຍງານ ESG"),
                    message = BiText(
                        "Switch to Executive, Auditor, Dept Head, or Super Admin to publish ESG Board disclosures.",
                        "ສະເພາະຜູ້ບໍລິຫານ ຫຼື ຜູ້ກວດສອບເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        _uiState.update { cur ->
            cur.copy(
                esgPillars = cur.esgPillars.map { p ->
                    if (p.id == pillar.id) {
                        p.copy(
                            reportingStatus = "Published",
                            scorePct = p.scorePct.coerceAtLeast(p.targetPct)
                        )
                    } else p
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "ESG Pillar ${pillar.pillarCode} Published",
                        body = "${pillar.titleEn} (${pillar.frameworkRef}) released to LHSE Board & Ministry Portal.",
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
                        action = "ESG_REPORT_PUBLISHED",
                        target = "Pillar ${pillar.pillarCode} • ${pillar.frameworkRef}",
                        scopeCheck = "Board ESG disclosure published by ${role.title.en}"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("ESG Disclosure Published", "ເຜີຍແຜ່ລາຍງານ ESG ສຳເລັດ"),
                message = BiText(
                    "Pillar ${pillar.pillarCode} (${pillar.frameworkRef}) is now published to the LHSE Executive Sustainability Registry.",
                    "ເຜີຍແຜ່ລາຍງານເສົາຫຼັກ ${pillar.pillarCode} (${pillar.frameworkRef}) ສຳເລັດແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    // =========================================================================
    // MODULE 12 — LEGAL & REGULATORY COMPLIANCE
    // =========================================================================
    fun createLegalContract(
        title: String,
        counterparty: String,
        category: String,
        valueMlak: Double,
        ownerDept: String,
        riskLevel: String
    ) {
        val cleanTitle = title.trim()
        val cleanParty = counterparty.trim()
        if (cleanTitle.isBlank() || cleanParty.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Contract Details Required", "ກະລຸນາປ້ອນຂໍ້ມູນສັນຍາ"),
                    message = BiText(
                        "Enter both the contract title and counterparty organization before registering.",
                        "ກະລຸນາລະບຸຊື່ສັນຍາ ແລະ ຄູ່ສັນຍາກ່ອນບັນທຶກ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val role = _uiState.value.currentRole
        val code = "LGL-CTR-2026-10${_uiState.value.legalContracts.size + 1}"
        val newContract = DemoLegalContract(
            id = "lgl-ctr-${System.currentTimeMillis()}",
            contractCode = code,
            title = cleanTitle,
            counterparty = cleanParty,
            category = category,
            valueMlak = valueMlak.coerceAtLeast(0.0),
            ownerDept = ownerDept,
            effectiveDate = "2026-12-15",
            expiryDate = "2028-12-14",
            stage = "Drafting",
            riskLevel = riskLevel
        )

        _uiState.update { cur ->
            cur.copy(
                legalContracts = listOf(newContract) + cur.legalContracts,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "LEGAL_CONTRACT_CREATED",
                        target = "$code • $cleanParty",
                        scopeCheck = "$category • ${"%.1f".format(newContract.valueMlak)}M LAK (Risk: $riskLevel)"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Contract Drafted ($code)", "ສ້າງຮ່າງສັນຍາສຳເລັດ ($code)"),
                message = BiText(
                    "\"$cleanTitle\" with $cleanParty registered in Drafting stage for Legal Counsel review.",
                    "ບັນທຶກຮ່າງສັນຍາ \"$cleanTitle\" ກັບ $cleanParty ເຂົ້າສູ່ຂັ້ນຕອນກວດສອບກົດໝາຍແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun advanceLegalContractStage(contract: DemoLegalContract) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN,
            RbacRole.AUDITOR,
            RbacRole.PROCUREMENT_OFFICER
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Legal Sign-Off Restricted", "ບໍ່ມີສິດອະນຸມັດຂັ້ນຕອນສັນຍາ"),
                    message = BiText(
                        "Switch to Auditor, Procurement Officer, Dept Head, Executive, or Super Admin to advance contract lifecycle.",
                        "ສະເພາະຜູ້ກວດສອບ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStage = when (contract.stage) {
            "Drafting" -> "Legal Review"
            "Legal Review" -> "Executed"
            "Renewal Due" -> "Executed"
            else -> return
        }
        _uiState.update { cur ->
            cur.copy(
                legalContracts = cur.legalContracts.map { c ->
                    if (c.id == contract.id) {
                        c.copy(
                            stage = nextStage,
                            expiryDate = if (contract.stage == "Renewal Due") "2028-12-31" else c.expiryDate,
                            riskLevel = if (nextStage == "Executed" && contract.stage == "Renewal Due") "Low" else c.riskLevel
                        )
                    } else c
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "LEGAL_CONTRACT_${nextStage.uppercase().replace(" ", "_")}",
                        target = contract.contractCode,
                        scopeCheck = "${contract.counterparty} -> $nextStage"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun submitRegulatoryFiling(filing: DemoRegulatoryFiling) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Statutory Filing Restricted", "ບໍ່ມີສິດຍື່ນເອກະສານທາງການ"),
                    message = BiText(
                        "Switch to Auditor, Dept Head, Executive, or Super Admin to submit statutory regulatory filings.",
                        "ສະເພາະຜູ້ກວດສອບ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStatus = when (filing.status) {
            "Pending Submission" -> "Under Review"
            "Under Review" -> "Filed"
            else -> return
        }
        val hashSuffix = (System.currentTimeMillis() % 0xFFFF).toString(16).uppercase().padStart(4, '0')
        val receiptHash = if (filing.referenceHash.startsWith("SHA256")) filing.referenceHash else "SHA256-LHSE-$hashSuffix"

        _uiState.update { cur ->
            cur.copy(
                regulatoryFilings = cur.regulatoryFilings.map { f ->
                    if (f.id == filing.id) {
                        f.copy(
                            status = nextStatus,
                            submittedBy = role.userDemoName,
                            referenceHash = receiptHash
                        )
                    } else f
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Filing ${filing.filingCode} -> $nextStatus",
                        body = "${filing.regulator}: ${filing.title} ($receiptHash).",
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
                        action = "LEGAL_REGULATORY_FILING_${nextStatus.uppercase().replace(" ", "_")}",
                        target = "${filing.filingCode} • ${filing.regulator}",
                        scopeCheck = "Receipt: $receiptHash"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Filing Updated ($nextStatus)", "ອັບເດດເອກະສານທາງການສຳເລັດ"),
                message = BiText(
                    "${filing.filingCode} for ${filing.regulator} updated to $nextStatus (Ref: $receiptHash).",
                    "${filing.filingCode} ສຳລັບ ${filing.regulator} ປ່ຽນສະຖານະເປັນ $nextStatus ແລ້ວ."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun advanceLitigationStatus(caseItem: DemoLitigationCase) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Litigation Docket Restricted", "ບໍ່ມີສິດອັບເດດສຳນວນຄະດີ"),
                    message = BiText(
                        "Switch to Auditor, Dept Head, Executive, or Super Admin to update litigation case status.",
                        "ສະເພາະຜູ້ກວດສອບ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStatus = when (caseItem.status) {
            "Active" -> "Mediation"
            "Mediation" -> "Settled"
            "Settled" -> "Closed"
            else -> return
        }
        _uiState.update { cur ->
            cur.copy(
                litigationCases = cur.litigationCases.map { item ->
                    if (item.id == caseItem.id) item.copy(status = nextStatus) else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "LEGAL_LITIGATION_${nextStatus.uppercase()}",
                        target = caseItem.caseCode,
                        scopeCheck = "${caseItem.counterparty} -> $nextStatus"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun toggleComplianceChecklistItem(
        checklistId: String,
        pointId: String
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Audit Checklist Restricted", "ບໍ່ມີສິດຕິກກວດສອບລະບຽບ"),
                    message = BiText(
                        "Switch to Auditor, Dept Head, Executive, or Super Admin to update compliance audit controls.",
                        "ສະເພາະຜູ້ກວດສອບ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        var toggledCode = ""
        var toggledState = false
        _uiState.update { cur ->
            cur.copy(
                complianceChecklists = cur.complianceChecklists.map { chk ->
                    if (chk.id == checklistId) {
                        toggledCode = chk.checklistCode
                        chk.copy(
                            lastAuditDate = "2026-12-09",
                            items = chk.items.map { pt ->
                                if (pt.id == pointId) {
                                    toggledState = !pt.checked
                                    pt.copy(checked = toggledState)
                                } else pt
                            }
                        )
                    } else chk
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "LEGAL_COMPLIANCE_CONTROL_${if (toggledState) "VERIFIED" else "REOPENED"}",
                        target = "$toggledCode • $pointId",
                        scopeCheck = "Control item marked ${if (toggledState) "Compliant" else "Pending"}"
                    )
                ) + cur.auditLogs
            )
        }
    }

    // =========================================================================
    // MODULE 13 — ENTERPRISE RISK MANAGEMENT (ERM)
    // =========================================================================
    fun registerEnterpriseRisk(
        title: String,
        category: String,
        ownerDept: String,
        likelihood: Int,
        impact: Int,
        strategy: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Risk Title Required", "ກະລຸນາປ້ອນຫົວຂໍ້ຄວາມສ່ຽງ"),
                    message = BiText(
                        "Enter a clear risk statement before registering into the LHSE Risk Register.",
                        "ກະລຸນາລະບຸລາຍລະອຽດຄວາມສ່ຽງກ່ອນບັນທຶກເຂົ້າທະບຽນ ERM."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val role = _uiState.value.currentRole
        val l = likelihood.coerceIn(1, 5)
        val i = impact.coerceIn(1, 5)
        val resL = (l - 1).coerceAtLeast(1)
        val code = "ERM-2026-00${_uiState.value.enterpriseRisks.size + 1}"
        val newRisk = DemoEnterpriseRisk(
            id = "erm-${System.currentTimeMillis()}",
            riskCode = code,
            title = cleanTitle,
            category = category,
            ownerDept = ownerDept,
            riskOwner = role.userDemoName,
            inherentLikelihood = l,
            inherentImpact = i,
            residualLikelihood = resL,
            residualImpact = i,
            status = "Open",
            treatmentStrategy = strategy,
            lastReviewed = "2026-12-10"
        )

        _uiState.update { cur ->
            cur.copy(
                enterpriseRisks = listOf(newRisk) + cur.enterpriseRisks,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "New Risk Logged ($code)",
                        body = "$cleanTitle (Inherent ${l * i}/25, Strategy: $strategy) registered by ${role.userDemoName}.",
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
                        action = "ERM_RISK_REGISTERED",
                        target = "$code • $category",
                        scopeCheck = "Inherent ${l}x$i=${l * i} • Residual ${resL}x$i=${resL * i} ($ownerDept)"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Risk Registered ($code)", "ບັນທຶກຄວາມສ່ຽງສຳເລັດ ($code)"),
                message = BiText(
                    "\"$cleanTitle\" plotted on the 5x5 ERM Heat Map (Inherent ${l * i}/25, Residual ${resL * i}/25).",
                    "ບັນທຶກ \"$cleanTitle\" ລົງແຜນທີ່ຄວາມສ່ຽງ 5x5 ສຳເລັດແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun reassessRiskResidual(
        risk: DemoEnterpriseRisk,
        newLikelihood: Int,
        newImpact: Int
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Risk Reassessment Restricted", "ບໍ່ມີສິດປະເມີນຄ່າຄວາມສ່ຽງ"),
                    message = BiText(
                        "Switch to Auditor, Dept Head, Executive, or Super Admin to update residual risk scores.",
                        "ສະເພາະຜູ້ກວດສອບ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val clampedL = newLikelihood.coerceIn(1, 5)
        val clampedI = newImpact.coerceIn(1, 5)
        val nextScore = clampedL * clampedI
        val nextStatus = when {
            nextScore <= 6 -> "Monitored"
            else -> "Mitigating"
        }
        _uiState.update { cur ->
            cur.copy(
                enterpriseRisks = cur.enterpriseRisks.map { r ->
                    if (r.id == risk.id) {
                        r.copy(
                            residualLikelihood = clampedL,
                            residualImpact = clampedI,
                            status = nextStatus,
                            lastReviewed = "2026-12-10"
                        )
                    } else r
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ERM_RISK_REASSESSED",
                        target = risk.riskCode,
                        scopeCheck = "Residual updated to ${clampedL}x$clampedI=$nextScore ($nextStatus)"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun advanceMitigationPlan(plan: DemoRiskMitigationPlan) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Mitigation Plan Restricted", "ບໍ່ມີສິດອັບເດດແຜນຫຼຸດຄວາມສ່ຽງ"),
                    message = BiText(
                        "Switch to Auditor, Dept Head, Executive, or Super Admin to advance mitigation milestones.",
                        "ສະເພາະຜູ້ກວດສອບ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        if (plan.status == "Completed") return
        val nextProgress = (plan.progressPct + 25).coerceAtMost(100)
        val nextStatus = if (nextProgress >= 100) "Completed" else "In Progress"

        _uiState.update { cur ->
            cur.copy(
                riskMitigationPlans = cur.riskMitigationPlans.map { p ->
                    if (p.id == plan.id) p.copy(progressPct = nextProgress, status = nextStatus) else p
                },
                enterpriseRisks = if (nextStatus == "Completed") {
                    cur.enterpriseRisks.map { r ->
                        if (r.riskCode == plan.linkedRiskCode) {
                            r.copy(
                                residualLikelihood = (r.residualLikelihood - 1).coerceAtLeast(1),
                                status = "Monitored",
                                lastReviewed = "2026-12-10"
                            )
                        } else r
                    }
                } else cur.enterpriseRisks,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ERM_MITIGATION_${nextStatus.uppercase().replace(" ", "_")}",
                        target = "${plan.planCode} (${plan.linkedRiskCode})",
                        scopeCheck = "Progress -> $nextProgress% ($nextStatus)"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun refreshRiskKriMonitoring(kri: DemoRiskKriMonitor? = null) {
        val role = _uiState.value.currentRole
        val tick = ((System.currentTimeMillis() / 1000L) % 4L).toInt()
        _uiState.update { cur ->
            cur.copy(
                riskKriMonitors = cur.riskKriMonitors.mapIndexed { idx, item ->
                    if (kri == null || item.id == kri.id) {
                        val lastVal = item.trendHistory.lastOrNull() ?: 50f
                        val nudge = ((tick + idx) % 3 - 1) * 0.6f
                        val updatedTrend = item.trendHistory.drop(1) + (lastVal + nudge).coerceAtLeast(0f)
                        item.copy(
                            trendHistory = updatedTrend,
                            lastCheckedLabel = "Live • Just now (DEMO)"
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "ERM_KRI_CONTINUOUS_SCAN",
                        target = kri?.kriCode ?: "ALL LHSE KRI MONITORS (${_uiState.value.riskKriMonitors.size})",
                        scopeCheck = "Continuous risk telemetry scan executed (DEMO)"
                    )
                ) + cur.auditLogs
            )
        }
        val title = if (kri != null) {
            BiText("KRI Scanned (${kri.kriCode})", "ກວດສອບຕົວຊີ້ວັດ KRI ສຳເລັດ")
        } else {
            BiText("Continuous KRI Scan Complete (DEMO)", "ສະແກນຕົວຊີ້ວັດຄວາມສ່ຽງທັງໝົດແລ້ວ")
        }
        val msg = if (kri != null) {
            BiText(
                "DEMO telemetry verified for ${kri.indicatorName}: ${kri.currentValueLabel} (${kri.status}).",
                "ກວດສອບຕົວຊີ້ວັດ DEMO ${kri.indicatorName}: ${kri.currentValueLabel}."
            )
        } else {
            BiText(
                "Refreshed continuous DEMO KRI feeds across Financial, Operational, Cyber & Regulatory thresholds.",
                "ອັບເດດຂໍ້ມູນ KRI DEMO ທັງໝົດ 4 ໝວດຄວາມສ່ຽງສຳເລັດ."
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = title,
                message = msg,
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    // -------------------------------------------------------------------------
    // MODULE 14: IT & CYBER SECURITY OPERATIONS (SOC)
    // -------------------------------------------------------------------------
    fun toggleItAssetIsolation(asset: DemoItInfraAsset) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.SUPER_ADMIN,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.EXECUTIVE,
            RbacRole.AUDITOR
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • SOC Containment Restricted", "ບໍ່ມີສິດຄວບຄຸມອຸປະກອນ IT (HTTP 403)"),
                    message = BiText(
                        "Switch to System Admin, Super Admin, Auditor, or Executive to isolate or restore network endpoints.",
                        "ສະເພາະຜູ້ດູແລລະບົບ, ຜູ້ກວດສອບ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val isIsolated = asset.edrStatus == "Isolated"
        val nextStatus = if (isIsolated) "Protected" else "Isolated"
        val nextHeartbeat = if (isIsolated) "Restored • Just now (DEMO)" else "Isolated • Just now"

        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = if (isIsolated) {
                    BiText("Restore Asset to Corporate VLAN?", "ກູ້ຄືນການເຊື່ອມຕໍ່ເຄືອຂ່າຍ?")
                } else {
                    BiText("Isolate Endpoint via EDR?", "ແຍກອຸປະກອນອອກຈາກເຄືອຂ່າຍ?")
                },
                message = BiText(
                    if (isIsolated) "Release ${asset.hostname} (${asset.ipAddress}) from EDR quarantine?"
                    else "Quarantine ${asset.hostname} (${asset.ipAddress}) from LHSE corporate VLAN immediately?",
                    if (isIsolated) "ຢືນຢັນປ່ອຍ ${asset.hostname} ກັບຄືນສູ່ເຄືອຂ່າຍປົກກະຕິ?"
                    else "ຢືນຢັນແຍກ ${asset.hostname} (${asset.ipAddress}) ອອກຈາກເຄືອຂ່າຍທັນທີ?"
                ),
                confirmLabel = if (isIsolated) BiText("Restore", "ກູ້ຄືນ") else BiText("Isolate Host", "ແຍກອຸປະກອນ"),
                onConfirm = {
                    _uiState.update { cur ->
                        cur.copy(
                            itInfraAssets = cur.itInfraAssets.map { item ->
                                if (item.id == asset.id) {
                                    item.copy(edrStatus = nextStatus, lastHeartbeat = nextHeartbeat)
                                } else item
                            },
                            notifications = listOf(
                                DemoNotification(
                                    id = "n-${System.currentTimeMillis()}",
                                    title = "SOC EDR Action: ${asset.assetCode}",
                                    body = "${asset.hostname} status updated to $nextStatus by ${role.userDemoName}.",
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
                                    action = if (isIsolated) "SOC_ASSET_RESTORED" else "SOC_ASSET_ISOLATED",
                                    target = "${asset.assetCode} • ${asset.hostname}",
                                    scopeCheck = "EDR -> $nextStatus (${asset.ipAddress})"
                                )
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Endpoint $nextStatus", "ອັບເດດສະຖານະອຸປະກອນສຳເລັດ"),
                            message = BiText(
                                "${asset.hostname} is now marked $nextStatus in the LHSE SOC Asset Inventory.",
                                "${asset.hostname} ຖືກປ່ຽນສະຖານະເປັນ $nextStatus ແລ້ວ."
                            ),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    fun runVulnerabilityScan() {
        val role = _uiState.value.currentRole
        val assetsCount = _uiState.value.itInfraAssets.size
        val openCves = _uiState.value.vulnerabilityAlerts.count { it.status != "Patched" }
        _uiState.update { cur ->
            cur.copy(
                lastCyberScanLabel = "Live • Just now (DEMO)",
                itInfraAssets = cur.itInfraAssets.map { asset ->
                    if (asset.edrStatus != "Isolated") asset.copy(lastHeartbeat = "Scanned • Just now (DEMO)") else asset
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "SOC_VULNERABILITY_SCAN_RUN",
                        target = "$assetsCount LHSE Infrastructure Assets",
                        scopeCheck = "$openCves open CVEs verified (DEMO Scanner)"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Vulnerability Scan Complete (DEMO)", "ສະແກນຊ່ອງໂຫວ່ລະບົບສຳເລັດ"),
                message = BiText(
                    "Scanned $assetsCount IT/OT assets across LHSE VLANs. $openCves active CVE finding(s) require patch verification.",
                    "ສະແກນອຸປະກອນ IT $assetsCount ລາຍການສຳເລັດ. ພົບຊ່ອງໂຫວ່ທີ່ຍັງເປີດຢູ່ $openCves ລາຍການ."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun remediateVulnerability(alert: DemoVulnerabilityAlert) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.SUPER_ADMIN,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.EXECUTIVE,
            RbacRole.AUDITOR
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Patch Deployment Restricted", "ບໍ່ມີສິດອັບເດດແພັດຊ໌ຄວາມປອດໄພ"),
                    message = BiText(
                        "Switch to System Admin, Super Admin, Auditor, or Executive to deploy security patches.",
                        "ສະເພາະຜູ້ດູແລລະບົບ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStatus = when (alert.status) {
            "Open" -> "Patching"
            "Patching" -> "Patched"
            else -> return
        }
        _uiState.update { cur ->
            cur.copy(
                vulnerabilityAlerts = cur.vulnerabilityAlerts.map { item ->
                    if (item.id == alert.id) item.copy(status = nextStatus) else item
                },
                itInfraAssets = if (nextStatus == "Patched") {
                    cur.itInfraAssets.map { asset ->
                        if (asset.assetCode == alert.affectedAssetCode && asset.edrStatus == "Patch Pending") {
                            asset.copy(edrStatus = "Protected", patchLevel = "2026-12 Patched")
                        } else asset
                    }
                } else cur.itInfraAssets,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "SOC_CVE_${nextStatus.uppercase()}",
                        target = "${alert.cveId} • ${alert.affectedAssetCode}",
                        scopeCheck = "CVSS ${alert.cvssScore} -> $nextStatus"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("${alert.cveId} $nextStatus", "ອັບເດດສະຖານະຊ່ອງໂຫວ່ສຳເລັດ"),
                message = BiText(
                    if (nextStatus == "Patched") "Patch verified on ${alert.affectedAssetName}; vulnerability remediated."
                    else "Patch rollout initiated on ${alert.affectedAssetName} (${alert.affectedAssetCode}).",
                    "ອັບເດດສະຖານະ ${alert.cveId} ເປັນ $nextStatus ແລ້ວ."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun revokeAccessSession(log: DemoAccessControlLog) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.SUPER_ADMIN,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.EXECUTIVE,
            RbacRole.AUDITOR
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • IAM Revocation Restricted", "ບໍ່ມີສິດຍົກເລີກເຊສຊັນ (HTTP 403)"),
                    message = BiText(
                        "Switch to System Admin, Super Admin, Auditor, or Executive to revoke active IAM sessions.",
                        "ສະເພາະຜູ້ດູແລລະບົບ, ຜູ້ກວດສອບ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        if (log.decision == "Blocked") return
        _uiState.update { cur ->
            cur.copy(
                accessControlLogs = cur.accessControlLogs.map { item ->
                    if (item.id == log.id) {
                        item.copy(
                            decision = "Blocked",
                            anomalyNote = "Session token revoked & IP flagged by ${role.userDemoName} (SOC Zero-Trust)."
                        )
                    } else item
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "IAM Session Revoked: ${log.logCode}",
                        body = "Access for ${log.actorName} (${log.sourceIp}) blocked by ${role.userDemoName}.",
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
                        action = "SOC_IAM_SESSION_REVOKED",
                        target = "${log.logCode} • ${log.actorName}",
                        scopeCheck = "Blocked ${log.sourceIp} on ${log.resourceTarget}"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Session Revoked (${log.logCode})", "ຍົກເລີກເຊສຊັນສຳເລັດ"),
                message = BiText(
                    "Token terminated for ${log.actorName} from ${log.sourceIp}.",
                    "ບລັອກການເຂົ້າເຖິງຂອງ ${log.actorName} ຈາກ ${log.sourceIp} ແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun createCyberIncidentTicket(
        title: String,
        category: String,
        severity: String,
        affectedSystem: String,
        playbookSummary: String
    ) {
        val role = _uiState.value.currentRole
        val cleanTitle = title.trim()
        val cleanSystem = affectedSystem.trim().ifBlank { "LHSE Core Infrastructure" }
        val cleanPlaybook = playbookSummary.trim().ifBlank {
            "SOC Tier 1 triage initiated: preserve SIEM logs, validate IOCs, and notify system owner."
        }
        if (cleanTitle.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Incident Title Required", "ກະລຸນາປ້ອນຫົວຂໍ້ເຫດການໄຊເບີ"),
                    message = BiText(
                        "Enter a clear summary of the IT or security incident before opening a SOC ticket.",
                        "ກະລຸນາປ້ອນລາຍລະອຽດເຫດການກ່ອນເປີດໃບແຈ້ງເຫດ SOC."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val code = "SOC-2026-0${(421..999).random()}"
        val sla = when (severity) {
            "P1 Critical" -> "1h Contain • Active"
            "P2 High" -> "2h Triage • Active"
            else -> "8h Standard • Active"
        }
        val newTicket = DemoCyberIncidentTicket(
            id = "soc-${System.currentTimeMillis()}",
            ticketCode = code,
            title = cleanTitle,
            category = category,
            severity = severity,
            affectedSystem = cleanSystem,
            assignedAnalyst = role.userDemoName,
            slaTarget = sla,
            openedAt = "Just now",
            stage = "New",
            playbookSummary = cleanPlaybook
        )

        _uiState.update { cur ->
            cur.copy(
                cyberIncidentTickets = listOf(newTicket) + cur.cyberIncidentTickets,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "SOC Ticket Opened: $code",
                        body = "[$severity] $cleanTitle on $cleanSystem.",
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
                        action = "SOC_INCIDENT_TICKET_CREATED",
                        target = "$code • $severity",
                        scopeCheck = "$category on $cleanSystem"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("SOC Ticket Created ($code)", "ເປີດໃບແຈ້ງເຫດ SOC ສຳເລັດ"),
                message = BiText(
                    "\"$cleanTitle\" queued in SOC Incident Response ($severity • $sla).",
                    "ບັນທຶກໃບແຈ້ງເຫດ $code ($severity) ເຂົ້າສູ່ສູນ SOC ແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun advanceCyberIncidentTicket(ticket: DemoCyberIncidentTicket) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.SUPER_ADMIN,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.EXECUTIVE,
            RbacRole.AUDITOR
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • IR Stage Update Restricted", "ບໍ່ມີສິດປັບສະຖານະໃບແຈ້ງເຫດ SOC"),
                    message = BiText(
                        "Switch to System Admin, Super Admin, Auditor, or Executive to advance SOC incident tickets.",
                        "ສະເພາະຜູ້ດູແລລະບົບ, ຜູ້ກວດສອບ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStage = when (ticket.stage) {
            "New" -> "Triaging"
            "Triaging" -> "Contained"
            "Contained" -> "Resolved"
            else -> return
        }
        val nextSla = if (nextStage == "Resolved") "SLA Met • Closed" else ticket.slaTarget
        _uiState.update { cur ->
            cur.copy(
                cyberIncidentTickets = cur.cyberIncidentTickets.map { t ->
                    if (t.id == ticket.id) t.copy(stage = nextStage, slaTarget = nextSla) else t
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "SOC_TICKET_${nextStage.uppercase()}",
                        target = ticket.ticketCode,
                        scopeCheck = "${ticket.severity} -> $nextStage"
                    )
                ) + cur.auditLogs
            )
        }
    }

    // -------------------------------------------------------------------------
    // MODULE 15: HUMAN RESOURCES & PAYROLL MANAGEMENT
    // -------------------------------------------------------------------------
    fun registerPersonnelRecord(
        fullNameEn: String,
        fullNameLo: String,
        departmentCode: String,
        position: String,
        email: String,
        phone: String
    ) {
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
                    title = BiText("HTTP 403 • HR Directory Restricted", "ບໍ່ມີສິດເພີ່ມພະນັກງານ (HTTP 403)"),
                    message = BiText(
                        "Switch to HR Officer, Dept Head, Executive, or Super Admin to onboard new personnel.",
                        "ສະເພາະພະນັກງານ HR, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val cleanEn = fullNameEn.trim()
        val cleanPos = position.trim()
        if (cleanEn.isBlank() || cleanPos.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Required Fields Missing", "ກະລຸນາປ້ອນຂໍ້ມູນພະນັກງານ"),
                    message = BiText("Enter the employee's full name and job position.", "ກະລຸນາປ້ອນຊື່ ແລະ ຕຳແໜ່ງງານໃຫ້ຄົບຖ້ວນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val seq = _uiState.value.employees.size + 41
        val empCode = "LHSE-DEMO-${seq.toString().padStart(3, '0')}"
        val zkPin = "ZK-${1000 + seq}"
        val cleanLo = fullNameLo.trim().ifBlank { "$cleanEn (DEMO)" }
        val cleanEmail = email.trim().ifBlank {
            "${cleanEn.lowercase().replace(Regex("[^a-z0-9]+"), ".")}@lhse.gov.la"
        }
        val cleanPhone = phone.trim().ifBlank { "+856 20 55${(10..99).random()} ${(1000..9999).random()}" }

        val newEmp = DemoEmployee(
            id = "e-${System.currentTimeMillis()}",
            empCode = empCode,
            fullNameEn = cleanEn,
            fullNameLo = cleanLo,
            departmentCode = departmentCode,
            position = cleanPos,
            email = cleanEmail,
            phone = cleanPhone,
            status = "Active",
            zkDevicePin = zkPin,
            hireDate = "2026-12-10"
        )

        _uiState.update { cur ->
            cur.copy(
                employees = listOf(newEmp) + cur.employees,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Personnel Onboarded: $empCode",
                        body = "$cleanEn ($cleanPos • $departmentCode) enrolled with biometric PIN $zkPin.",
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
                        action = "HR_PERSONNEL_CREATED",
                        target = "$empCode • $cleanEn",
                        scopeCheck = "$departmentCode • Biometric $zkPin"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Personnel Added ($empCode)", "ເພີ່ມພະນັກງານສຳເລັດ"),
                message = BiText(
                    "$cleanEn added to $departmentCode with ZKTeco K50 PIN $zkPin.",
                    "ບັນທຶກ $cleanLo ເຂົ້າພະແນກ $departmentCode (ລະຫັດສະແກນ $zkPin) ສຳເລັດ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun recordBiometricPunchDemo(emp: DemoEmployee) {
        val role = _uiState.value.currentRole
        val punch = DemoAttendanceRecord(
            id = "att-bio-${System.currentTimeMillis()}",
            empCode = emp.empCode,
            empName = emp.fullNameEn,
            departmentCode = emp.departmentCode,
            source = "ZKTeco K50 Adapter (${emp.zkDevicePin})",
            checkIn = "08:02",
            checkOut = "17:04",
            status = "On Time",
            distanceMeters = null
        )
        _uiState.update { cur ->
            cur.copy(
                attendanceRecords = listOf(punch) + cur.attendanceRecords,
                zktecoSyncedCount = cur.zktecoSyncedCount + 1,
                zktecoLastSyncLabel = "Live Punch • Just now (DEMO)",
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "HR_BIOMETRIC_PUNCH_INGESTED",
                        target = "${emp.empCode} (${emp.zkDevicePin})",
                        scopeCheck = "ZKTeco K50 Biometric Match (DEMO)"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Biometric Check-In Verified (DEMO)", "ຢືນຢັນການສະແກນເຂົ້າວຽກສຳເລັດ"),
                message = BiText(
                    "${emp.fullNameEn} (${emp.zkDevicePin}) logged via ZKTeco K50 biometric terminal: 08:02 – 17:04 (On Time).",
                    "ບັນທຶກເວລາເຂົ້າວຽກຂອງ ${emp.fullNameLo} ຜ່ານເຄື່ອງ ZKTeco K50 (${emp.zkDevicePin}) ສຳເລັດ."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun disbursePayrollCycle(period: String) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.FINANCE_OFFICER,
            RbacRole.HR_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Disbursement Restricted", "ບໍ່ມີສິດອະນຸມັດຈ່າຍເງິນເດືອນ (HTTP 403)"),
                    message = BiText(
                        "Switch to Finance Officer, HR Officer, Executive, or Super Admin to disburse payroll.",
                        "ສະເພາະການເງິນ, HR ຫຼື ຜູ້ບໍລິຫານເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val pendingSlips = _uiState.value.payslips.filter { it.period == period && it.status != "Paid" }
        if (pendingSlips.isEmpty()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Cycle $period Already Paid", "ຈ່າຍເງິນເດືອນງວດ $period ຄົບແລ້ວ"),
                    message = BiText("All DEMO payslips for $period are already marked Paid.", "ໃບເງິນເດືອນທຸກລາຍການໃນງວດ $period ຖືກຈ່າຍແລ້ວ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val netSum = pendingSlips.sumOf { it.netPayMlak }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.CONFIRMATION,
                title = BiText("Disburse $period Payroll?", "ຢືນຢັນໂອນຈ່າຍເງິນເດືອນ $period?"),
                message = BiText(
                    "Mark ${pendingSlips.size} payslip(s) totaling ${"%.2f".format(netSum)}M LAK as Paid via BCEL corporate bank batch?",
                    "ຢືນຢັນໂອນຈ່າຍເງິນເດືອນ ${pendingSlips.size} ລາຍການ ລວມ ${"%.2f".format(netSum)}M LAK ຜ່ານລະບົບທະນາຄານ?"
                ),
                confirmLabel = BiText("Disburse Now", "ຢືນຢັນຈ່າຍ"),
                onConfirm = {
                    _uiState.update { cur ->
                        cur.copy(
                            payrollCycleStatus = "Disbursed • Bank Batch Sent ($period)",
                            payslips = cur.payslips.map { slip ->
                                if (slip.period == period) slip.copy(status = "Paid") else slip
                            },
                            notifications = listOf(
                                DemoNotification(
                                    id = "n-${System.currentTimeMillis()}",
                                    title = "Payroll Disbursed: $period",
                                    body = "${pendingSlips.size} DEMO payslips (${"%.2f".format(netSum)}M LAK) marked Paid.",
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
                                    action = "HR_PAYROLL_DISBURSED",
                                    target = "Cycle $period (${pendingSlips.size} slips)",
                                    scopeCheck = "Net ${"%.2f".format(netSum)}M LAK • BCEL Batch (DEMO)"
                                )
                            ) + cur.auditLogs
                        )
                    }
                    showSweetAlert(
                        SweetAlertState(
                            type = SweetAlertType.SUCCESS,
                            title = BiText("Payroll Disbursed ($period)", "ໂອນຈ່າຍເງິນເດືອນສຳເລັດ"),
                            message = BiText(
                                "${pendingSlips.size} payslip(s) (${"%.2f".format(netSum)}M LAK) marked Paid and logged to audit trail.",
                                "ບັນທຶກການຈ່າຍເງິນເດືອນ ${pendingSlips.size} ລາຍການ (${"%.2f".format(netSum)}M LAK) ສຳເລັດແລ້ວ."
                            ),
                            confirmLabel = BiText("Done", "ສຳເລັດ"),
                            cancelLabel = null
                        )
                    )
                }
            )
        )
    }

    // -------------------------------------------------------------------------
    // MODULE 01: EXECUTIVE DASHBOARD & CORPORATE GOVERNANCE
    // -------------------------------------------------------------------------
    fun scheduleBoardMeeting(
        title: String,
        committee: String,
        dateLabel: String,
        timeWindow: String,
        location: String,
        agendaTopic: String
    ) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN,
            RbacRole.DEPT_HEAD,
            RbacRole.AUDITOR
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Board Secretariat Restricted", "ບໍ່ມີສິດນັດປະຊຸມສະພາບໍລິຫານ (HTTP 403)"),
                    message = BiText(
                        "Switch to Executive, Dept Head, Auditor, or Super Admin to schedule Board or Committee sessions.",
                        "ສະເພາະຄະນະບໍລິຫານ, ຫົວໜ້າພະແນກ ຫຼື ຜູ້ກວດສອບເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Session Title Required", "ກະລຸນາປ້ອນຫົວຂໍ້ປະຊຸມ"),
                    message = BiText("Enter the Board or Committee meeting title before scheduling.", "ກະລຸນາປ້ອນຫົວຂໍ້ກອງປະຊຸມສະພາບໍລິຫານ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }

        val prefix = when {
            committee.startsWith("Board") -> "BOD"
            committee.startsWith("Audit") -> "ARC"
            committee.startsWith("Investment") -> "INV"
            else -> "ESG"
        }
        val code = "$prefix-2026-0${(12..99).random()}"
        val cleanDate = dateLabel.trim().ifBlank { "24 Dec 2026" }
        val cleanTime = timeWindow.trim().ifBlank { "09:00 – 11:30" }
        val cleanLoc = location.trim().ifBlank { "Boardroom Mekong (Floor 5)" }
        val topics = agendaTopic.split(";").map { it.trim() }.filter { it.isNotBlank() }
            .ifEmpty { listOf("Executive Strategic Briefing & Resolution Voting") }

        val newSession = DemoBoardMeeting(
            id = "bm-${System.currentTimeMillis()}",
            meetingCode = code,
            title = cleanTitle,
            committee = committee,
            dateLabel = cleanDate,
            timeWindow = cleanTime,
            location = cleanLoc,
            chairperson = role.userDemoName,
            quorumPresent = 5,
            quorumRequired = 5,
            boardPackReady = true,
            status = "Scheduled",
            keyAgendaTopics = topics
        )

        _uiState.update { cur ->
            cur.copy(
                boardMeetings = listOf(newSession) + cur.boardMeetings,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Board Session Scheduled: $code",
                        body = "$cleanTitle ($committee) on $cleanDate, $cleanTime.",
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
                        action = "GOV_BOARD_MEETING_SCHEDULED",
                        target = "$code • $committee",
                        scopeCheck = "$cleanDate ($cleanLoc)"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Board Session Scheduled ($code)", "ນັດປະຊຸມສະພາບໍລິຫານສຳເລັດ"),
                message = BiText(
                    "\"$cleanTitle\" added to the Corporate Governance calendar for $cleanDate ($cleanTime).",
                    "ບັນທຶກກອງປະຊຸມ $code ວັນທີ $cleanDate ສຳເລັດແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun advanceBoardMeetingStatus(meeting: DemoBoardMeeting) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(RbacRole.EXECUTIVE, RbacRole.SUPER_ADMIN, RbacRole.AUDITOR)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Executive Chair Required", "ບໍ່ມີສິດດຳເນີນກອງປະຊຸມ (HTTP 403)"),
                    message = BiText("Switch to Executive, Auditor, or Super Admin to open or close Board sessions.", "ສະເພາະຄະນະບໍລິຫານ ຫຼື ຜູ້ກວດສອບເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStatus = when (meeting.status) {
            "Scheduled" -> "In Session"
            "In Session" -> "Completed"
            else -> return
        }
        _uiState.update { cur ->
            cur.copy(
                boardMeetings = cur.boardMeetings.map { item ->
                    if (item.id == meeting.id) item.copy(status = nextStatus, boardPackReady = true) else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "GOV_BOARD_SESSION_${nextStatus.uppercase().replace(" ", "_")}",
                        target = meeting.meetingCode,
                        scopeCheck = "Quorum ${meeting.quorumPresent}/${meeting.quorumRequired} Verified"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun castResolutionVote(resolution: DemoCorporateResolution, voteType: String) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(RbacRole.EXECUTIVE, RbacRole.SUPER_ADMIN, RbacRole.DEPT_HEAD)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Board Voting Restricted", "ບໍ່ມີສິດລົງຄະແນນມະຕິ (HTTP 403)"),
                    message = BiText("Switch to Executive, Dept Head, or Super Admin to cast Board resolution votes.", "ສະເພາະຄະນະບໍລິຫານ ຫຼື ຫົວໜ້າພະແນກເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        if (resolution.status == "Enacted") return
        val newFor = resolution.votesFor + if (voteType == "FOR") 1 else 0
        val newAgainst = resolution.votesAgainst + if (voteType == "AGAINST") 1 else 0
        val newAbstain = resolution.votesAbstain + if (voteType == "ABSTAIN") 1 else 0
        val autoRatify = newFor >= 7 && resolution.status in listOf("Proposed", "In Voting")
        val nextStatus = if (autoRatify) "Ratified" else if (resolution.status == "Proposed") "In Voting" else resolution.status

        _uiState.update { cur ->
            cur.copy(
                corporateResolutions = cur.corporateResolutions.map { item ->
                    if (item.id == resolution.id) {
                        item.copy(
                            votesFor = newFor,
                            votesAgainst = newAgainst,
                            votesAbstain = newAbstain,
                            status = nextStatus
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "GOV_RESOLUTION_VOTE_$voteType",
                        target = resolution.resolutionCode,
                        scopeCheck = "Tally $newFor-$newAgainst-$newAbstain ($nextStatus)"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Vote Recorded (${resolution.resolutionCode})", "ບັນທຶກຄະແນນສຽງສຳເລັດ"),
                message = BiText(
                    "Recorded '$voteType' vote. Updated Board tally: $newFor For • $newAgainst Against • $newAbstain Abstain ($nextStatus).",
                    "ບັນທຶກສຽງ '$voteType' ແລ້ວ (ເຫັນດີ $newFor • ຄັດຄ້ານ $newAgainst • ງົດອອກສຽງ $newAbstain)."
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun advanceResolutionStatus(resolution: DemoCorporateResolution) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(RbacRole.EXECUTIVE, RbacRole.SUPER_ADMIN)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Executive Seal Required", "ຕ້ອງການສິດຄະນະບໍລິຫານ (HTTP 403)"),
                    message = BiText("Switch to Executive or Super Admin to ratify or enact corporate resolutions.", "ສະເພາະຄະນະບໍລິຫານ ຫຼື Super Admin ເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStatus = when (resolution.status) {
            "Proposed" -> "In Voting"
            "In Voting" -> "Ratified"
            "Ratified" -> "Enacted"
            else -> return
        }
        _uiState.update { cur ->
            cur.copy(
                corporateResolutions = cur.corporateResolutions.map { item ->
                    if (item.id == resolution.id) item.copy(status = nextStatus) else item
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Resolution $nextStatus: ${resolution.resolutionCode}",
                        body = "${resolution.title} moved to $nextStatus by ${role.userDemoName}.",
                        channel = "Approval",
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
                        action = "GOV_RESOLUTION_${nextStatus.uppercase().replace(" ", "_")}",
                        target = resolution.resolutionCode,
                        scopeCheck = "Executive PKI Governance Seal"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun publishExecutiveReport(report: DemoExecutiveReport) {
        val role = _uiState.value.currentRole
        if (report.status == "Published") {
            triggerReportExport("${report.reportCode} • ${report.title}", report.formatLabel)
            return
        }
        val allowed = role in listOf(RbacRole.EXECUTIVE, RbacRole.SUPER_ADMIN, RbacRole.AUDITOR)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Report Sign-Off Restricted", "ບໍ່ມີສິດອະນຸມັດລາຍງານຜູ້ບໍລິຫານ"),
                    message = BiText("Switch to Executive, Auditor, or Super Admin to approve and publish Board reports.", "ສະເພາະຄະນະບໍລິຫານ ຫຼື ຜູ້ກວດສອບເທົ່ານັ້ນ."),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        _uiState.update { cur ->
            cur.copy(
                executiveReports = cur.executiveReports.map { item ->
                    if (item.id == report.id) item.copy(status = "Published", updatedAt = "Published • Just now") else item
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Board Report Published: ${report.reportCode}",
                        body = "${report.title} signed off and published to Board portal.",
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
                        action = "GOV_EXEC_REPORT_PUBLISHED",
                        target = report.reportCode,
                        scopeCheck = "${report.classification} • ${report.formatLabel}"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Report Published (${report.reportCode})", "ເຜີຍແຜ່ລາຍງານຜູ້ບໍລິຫານສຳເລັດ"),
                message = BiText(
                    "\"${report.title}\" has been signed off and distributed to the LHSE Board Portal.",
                    "ອະນຸມັດ ແລະ ເຜີຍແຜ່ລາຍງານ ${report.reportCode} ໄປຍັງພອດທໍສະພາບໍລິຫານແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    // ─── Module 02: Enterprise Project & Portfolio Management (PPM) ──────────────

    fun createProjectCharter(
        title: String,
        category: String,
        dept: String,
        budgetMlak: Double,
        objective: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Charter Title Required", "ກະລຸນາລະບຸຊື່ໂຄງການ"),
                    message = BiText(
                        "Enter a clear project title before registering a new portfolio charter.",
                        "ກະລຸນາປ້ອນຊື່ໂຄງການກ່ອນລົງທະບຽນ Charter ໂຄງການໃໝ່."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN,
            RbacRole.DEPT_HEAD,
            RbacRole.FINANCE_OFFICER,
            RbacRole.SYSTEM_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • PMO Charter Authority Required", "ບໍ່ມີສິດສ້າງ Charter ໂຄງການ (HTTP 403)"),
                    message = BiText(
                        "Switch to Executive, Dept Head, Finance Officer, or Super Admin to register portfolio charters.",
                        "ສະເພາະຄະນະບໍລິຫານ, ຫົວໜ້າພະແນກ, ການເງິນ ຫຼື Super Admin ເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val safeBudget = budgetMlak.coerceAtLeast(100.0)
        val cleanObjective = objective.trim().ifBlank {
            "Strategic LHSE holding initiative governed under PMO Stage-Gate framework."
        }
        val nextNum = _uiState.value.projectCharters.size + 1
        val projectCode = "PRJ-2026-%03d".format(nextNum)
        val newCharter = DemoProjectCharter(
            id = "prj-${System.currentTimeMillis()}",
            projectCode = projectCode,
            title = cleanTitle,
            portfolioCategory = category,
            sponsorName = role.userDemoName,
            projectManager = "PMO Lead • $dept",
            departmentCode = dept,
            budgetMlak = safeBudget,
            spentMlak = 0.0,
            startMonthIdx = 2,
            endMonthIdx = 10,
            progressPct = 5,
            healthStatus = "On Track",
            charterApproved = false,
            objectiveSummary = cleanObjective
        )
        _uiState.update { cur ->
            cur.copy(
                projectCharters = listOf(newCharter) + cur.projectCharters,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "New Project Charter: $projectCode",
                        body = "$cleanTitle (${safeBudget.toInt()}M LAK) submitted for PMO charter approval.",
                        channel = "Approval",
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
                        action = "PPM_CHARTER_CREATED",
                        target = projectCode,
                        scopeCheck = "CAPEX ${safeBudget.toInt()}M LAK • $dept"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Charter Registered ($projectCode)", "ລົງທະບຽນ Charter ສຳເລັດ ($projectCode)"),
                message = BiText(
                    "\"$cleanTitle\" has been added to the LHSE Portfolio awaiting executive charter sign-off.",
                    "ເພີ່ມໂຄງການ \"$cleanTitle\" ເຂົ້າໃນພອດໂຟລິໂອ LHSE ແລ້ວ ແລະ ລໍຖ້າການອະນຸມັດ Charter."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun approveProjectCharter(charter: DemoProjectCharter) {
        if (charter.charterApproved) return
        val role = _uiState.value.currentRole
        val allowed = role in listOf(RbacRole.EXECUTIVE, RbacRole.SUPER_ADMIN, RbacRole.DEPT_HEAD)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Charter Sign-Off Restricted", "ບໍ່ມີສິດອະນຸມັດ Charter ໂຄງການ"),
                    message = BiText(
                        "Switch to Executive, Dept Head, or Super Admin to approve official project charters.",
                        "ສະເພາະຄະນະບໍລິຫານ, ຫົວໜ້າພະແນກ ຫຼື Super Admin ເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        _uiState.update { cur ->
            cur.copy(
                projectCharters = cur.projectCharters.map { item ->
                    if (item.id == charter.id) {
                        item.copy(
                            charterApproved = true,
                            healthStatus = if (item.healthStatus == "Delayed") "On Track" else item.healthStatus
                        )
                    } else item
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Charter Approved: ${charter.projectCode}",
                        body = "${charter.title} authorized for CAPEX execution by ${role.userDemoName}.",
                        channel = "Approval",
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
                        action = "PPM_CHARTER_APPROVED",
                        target = charter.projectCode,
                        scopeCheck = "Executive PMO Stage-Gate Seal"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Charter Approved (${charter.projectCode})", "ອະນຸມັດ Charter ສຳເລັດ"),
                message = BiText(
                    "\"${charter.title}\" is now formally chartered and authorized for milestone execution.",
                    "ອະນຸມັດ Charter ໂຄງການ ${charter.projectCode} ເພື່ອດຳເນີນງານຕາມແຜນແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun advanceProjectMilestone(milestone: DemoProjectMilestone) {
        if (milestone.progressPct >= 100 || milestone.status == "Completed") return
        val role = _uiState.value.currentRole
        val nextProgress = (milestone.progressPct + 25).coerceAtMost(100)
        val nextStatus = if (nextProgress >= 100) "Completed" else "In Progress"
        _uiState.update { cur ->
            val updatedMilestones = cur.projectMilestones.map { item ->
                if (item.id == milestone.id) {
                    item.copy(progressPct = nextProgress, status = nextStatus)
                } else item
            }
            val parentMilestones = updatedMilestones.filter { it.projectCode == milestone.projectCode }
            val updatedCharters = if (parentMilestones.isNotEmpty()) {
                val avgPct = parentMilestones.map { it.progressPct }.average().toInt().coerceIn(0, 100)
                cur.projectCharters.map { ch ->
                    if (ch.projectCode == milestone.projectCode) {
                        ch.copy(
                            progressPct = maxOf(ch.progressPct, avgPct),
                            healthStatus = if (avgPct >= 100) "Completed" else if (ch.healthStatus == "Delayed" && nextProgress >= 75) "On Track" else ch.healthStatus
                        )
                    } else ch
                }
            } else cur.projectCharters

            cur.copy(
                projectMilestones = updatedMilestones,
                projectCharters = updatedCharters,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Milestone $nextProgress%: ${milestone.milestoneCode}",
                        body = "${milestone.title} (${milestone.projectCode}) updated to $nextStatus.",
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
                        action = "PPM_MILESTONE_UPDATED",
                        target = milestone.milestoneCode,
                        scopeCheck = "${milestone.projectCode} • $nextProgress% ($nextStatus)"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun rebalanceResourceAllocation(alloc: DemoResourceAllocation, deltaPct: Int) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN,
            RbacRole.DEPT_HEAD,
            RbacRole.HR_OFFICER,
            RbacRole.SYSTEM_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Resource Leveling Restricted", "ບໍ່ມີສິດປັບສົມດຸນຊັບພະຍາກອນ"),
                    message = BiText(
                        "Switch to Executive, Dept Head, HR Officer, or Super Admin to rebalance team capacity.",
                        "ສະເພາະຄະນະບໍລິຫານ, ຫົວໜ້າພະແນກ, HR ຫຼື Super Admin ເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextPct = (alloc.allocatedPct + deltaPct).coerceIn(20, 120)
        if (nextPct == alloc.allocatedPct) return
        val nextStatus = when {
            nextPct > 100 -> "Overallocated"
            nextPct < 70 -> "Available"
            else -> "Optimal"
        }
        _uiState.update { cur ->
            cur.copy(
                resourceAllocations = cur.resourceAllocations.map { item ->
                    if (item.id == alloc.id) item.copy(allocatedPct = nextPct, status = nextStatus) else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "PPM_RESOURCE_REBALANCED",
                        target = alloc.allocationCode,
                        scopeCheck = "${alloc.resourceName}: ${alloc.allocatedPct}% -> $nextPct% ($nextStatus)"
                    )
                ) + cur.auditLogs
            )
        }
    }

    // ─── Module 03: Financial Management & Budgeting ───────────────────────────

    fun submitCapexProposal(
        title: String,
        assetCategory: String,
        dept: String,
        requestedMlak: Double,
        irrPct: Double
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("CAPEX Title Required", "ກະລຸນາລະບຸຊື່ໂຄງການລົງທຶນ CAPEX"),
                    message = BiText(
                        "Enter a capital investment title before submitting for CFO & Board evaluation.",
                        "ກະລຸນາປ້ອນຊື່ໂຄງການລົງທຶນກ່ອນສົ່ງໃຫ້ CFO ພິຈາລະນາ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.EXECUTIVE,
            RbacRole.FINANCE_OFFICER,
            RbacRole.DEPT_HEAD,
            RbacRole.SUPER_ADMIN,
            RbacRole.PROCUREMENT_OFFICER
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • CAPEX Submission Restricted", "ບໍ່ມີສິດສະເໜີງົບ CAPEX (HTTP 403)"),
                    message = BiText(
                        "Switch to Finance Officer, Dept Head, Executive, or Super Admin to submit CAPEX plans.",
                        "ສະເພາະພະແນກການເງິນ, ຫົວໜ້າພະແນກ, ຄະນະບໍລິຫານ ຫຼື Super Admin ເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val safeReq = requestedMlak.coerceAtLeast(100.0)
        val safeIrr = irrPct.coerceIn(5.0, 45.0)
        val estNpv = (safeReq * (safeIrr / 55.0)).toInt().toDouble()
        val nextCode = "CAP-2026-%03d".format(_uiState.value.capexProposals.size + 1)
        val proposal = DemoCapexProposal(
            id = "cap-${System.currentTimeMillis()}",
            capexCode = nextCode,
            title = cleanTitle,
            assetCategory = assetCategory,
            departmentCode = dept,
            sponsorName = role.userDemoName,
            requestedMlak = safeReq,
            approvedMlak = 0.0,
            committedMlak = 0.0,
            npvMlak = estNpv,
            irrPct = safeIrr,
            fiscalYear = "FY2027",
            stage = "Business Case",
            status = "Pending Review"
        )
        _uiState.update { cur ->
            cur.copy(
                capexProposals = listOf(proposal) + cur.capexProposals,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "CAPEX Proposal Submitted: $nextCode",
                        body = "$cleanTitle (${safeReq.toInt()}M LAK • IRR ${String.format("%.1f", safeIrr)}%) queued for CFO Review.",
                        channel = "Approval",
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
                        action = "FIN_CAPEX_SUBMITTED",
                        target = nextCode,
                        scopeCheck = "${safeReq.toInt()}M LAK • IRR ${String.format("%.1f", safeIrr)}%"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("CAPEX Proposal Logged ($nextCode)", "ບັນທຶກແຜນ CAPEX ສຳເລັດ ($nextCode)"),
                message = BiText(
                    "\"$cleanTitle\" has been added to the LHSE Capital Expenditure Pipeline.",
                    "ເພີ່ມແຜນລົງທຶນ \"$cleanTitle\" ເຂົ້າສູ່ລະບົບພິຈາລະນາ CAPEX ແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun advanceCapexStage(proposal: DemoCapexProposal) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(RbacRole.EXECUTIVE, RbacRole.FINANCE_OFFICER, RbacRole.SUPER_ADMIN)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • CFO / Executive Gate Required", "ຕ້ອງການສິດ CFO ຫຼື ຄະນະບໍລິຫານ"),
                    message = BiText(
                        "Switch to Finance Officer, Executive, or Super Admin to approve CAPEX stage transitions.",
                        "ສະເພາະພະແນກການເງິນ, ຄະນະບໍລິຫານ ຫຼື Super Admin ເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStage = when (proposal.stage) {
            "Business Case" -> "CFO Review"
            "CFO Review" -> "Board Approved"
            "Board Approved" -> "Disbursing"
            else -> return
        }
        val nextStatus = when (nextStage) {
            "Board Approved" -> "Approved"
            "Disbursing" -> "Active"
            else -> "Pending Review"
        }
        val nextApproved = if (nextStage == "Board Approved" || nextStage == "Disbursing") {
            proposal.requestedMlak
        } else proposal.approvedMlak
        val nextCommitted = if (nextStage == "Disbursing" && proposal.committedMlak == 0.0) {
            (proposal.requestedMlak * 0.35).toInt().toDouble()
        } else proposal.committedMlak

        _uiState.update { cur ->
            cur.copy(
                capexProposals = cur.capexProposals.map { item ->
                    if (item.id == proposal.id) {
                        item.copy(
                            stage = nextStage,
                            status = nextStatus,
                            approvedMlak = nextApproved,
                            committedMlak = nextCommitted
                        )
                    } else item
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "CAPEX $nextStage: ${proposal.capexCode}",
                        body = "${proposal.title} advanced to $nextStage by ${role.userDemoName}.",
                        channel = "Approval",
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
                        action = "FIN_CAPEX_STAGE_${nextStage.uppercase().replace(" ", "_")}",
                        target = proposal.capexCode,
                        scopeCheck = "Approved ${nextApproved.toInt()}M LAK"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun approveOpexSupplement(costCenter: DemoOpexCostCenter, addMlak: Double = 150.0) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(RbacRole.EXECUTIVE, RbacRole.FINANCE_OFFICER, RbacRole.SUPER_ADMIN)
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • OPEX Ceiling Authority Required", "ບໍ່ມີສິດປັບເພດານງົບ OPEX"),
                    message = BiText(
                        "Switch to Finance Officer, Executive, or Super Admin to authorize OPEX budget supplements.",
                        "ສະເພາະພະແນກການເງິນ, ຄະນະບໍລິຫານ ຫຼື Super Admin ເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextBudget = costCenter.annualBudgetMlak + addMlak
        val projectedAnnual = costCenter.ytdActualMlak + costCenter.committedMlak
        val nextVariance = (((projectedAnnual - nextBudget) / nextBudget) * 100.0)
        val roundedVar = kotlin.math.round(nextVariance * 10.0) / 10.0
        val nextAlert = when {
            roundedVar > 5.0 -> "Overrun"
            roundedVar > 0.0 -> "Watchlist"
            else -> "On Budget"
        }
        _uiState.update { cur ->
            cur.copy(
                opexCostCenters = cur.opexCostCenters.map { cc ->
                    if (cc.id == costCenter.id) {
                        cc.copy(
                            annualBudgetMlak = nextBudget,
                            variancePct = roundedVar,
                            alertLevel = nextAlert
                        )
                    } else cc
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "FIN_OPEX_SUPPLEMENT_APPROVED",
                        target = costCenter.costCenterCode,
                        scopeCheck = "+${addMlak.toInt()}M LAK -> ${nextBudget.toInt()}M ($nextAlert)"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun setCashFlowScenario(scenario: String) {
        val multiplier = when (scenario) {
            "Conservative (-12%)" -> 0.88
            "Growth (+10%)" -> 1.10
            else -> 1.00
        }
        val basePeriods = DemoRepository.initialCashFlowPeriods
        var runningBalance = basePeriods.firstOrNull()?.openingBalanceMlak ?: 6200.0
        val recalculated = basePeriods.map { period ->
            if (period.isActual) {
                runningBalance = period.closingBalanceMlak
                period
            } else {
                val adjInflow = kotlin.math.round(period.operatingInflowMlak * multiplier)
                val openBal = runningBalance
                val closeBal = openBal + adjInflow - period.investingOutflowMlak + period.financingNetMlak
                runningBalance = closeBal
                period.copy(
                    operatingInflowMlak = adjInflow,
                    openingBalanceMlak = openBal,
                    closingBalanceMlak = closeBal
                )
            }
        }
        _uiState.update { cur ->
            cur.copy(
                cashFlowScenario = scenario,
                cashFlowPeriods = recalculated
            )
        }
    }

    fun auditLedgerEntry(entry: DemoLedgerAuditEntry, newStatus: String) {
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.FINANCE_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Financial Audit Sign-Off Restricted", "ບໍ່ມີສິດກວດສອບບັນຊີແຍກປະເພດ"),
                    message = BiText(
                        "Switch to Auditor, Finance Officer, Executive, or Super Admin to verify or flag GL vouchers.",
                        "ສະເພາະຜູ້ກວດສອບ, ການເງິນ, ຄະນະບໍລິຫານ ຫຼື Super Admin ເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val note = if (newStatus == "Verified") {
            "Verified & reconciled by ${role.userDemoName} (PKI Audit Seal)"
        } else {
            "Flagged for supporting voucher & tax invoice inspection by ${role.userDemoName}"
        }
        _uiState.update { cur ->
            cur.copy(
                ledgerAuditEntries = cur.ledgerAuditEntries.map { item ->
                    if (item.id == entry.id) {
                        item.copy(auditStatus = newStatus, reconciliationNote = note)
                    } else item
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "GL Voucher $newStatus: ${entry.voucherCode}",
                        body = "Account ${entry.glAccountCode} (${entry.glAccountName}) marked $newStatus.",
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
                        action = "FIN_LEDGER_${newStatus.uppercase()}",
                        target = entry.voucherCode,
                        scopeCheck = "GL ${entry.glAccountCode} • Dr ${entry.debitMlak.toInt()}M / Cr ${entry.creditMlak.toInt()}M"
                    )
                ) + cur.auditLogs
            )
        }
    }

    // ─── Module 16: Supply Chain & Logistics Management ────────────────────────

    fun advanceSupplierDelivery(delivery: DemoSupplierDelivery) {
        if (delivery.status == "Delivered") return
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.PROCUREMENT_OFFICER,
            RbacRole.FLEET_OFFICER,
            RbacRole.DEPT_HEAD,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Logistics Clearance Restricted", "ບໍ່ມີສິດອັບເດດສະຖານະຂົນສົ່ງ (HTTP 403)"),
                    message = BiText(
                        "Switch to Procurement Officer, Fleet Officer, Dept Head, Executive, or Super Admin to update shipments.",
                        "ສະເພາະພະແນກຈັດຊື້, ຂົນສົ່ງ, ຫົວໜ້າພະແນກ, ຄະນະບໍລິຫານ ຫຼື Super Admin ເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val (nextStatus, nextPct, cleared) = when (delivery.status) {
            "Dispatched" -> Triple("In Transit", 70, true)
            "Customs Hold" -> Triple("In Transit", 82, true)
            "In Transit" -> Triple("Delivered", 100, true)
            else -> return
        }
        _uiState.update { cur ->
            cur.copy(
                supplierDeliveries = cur.supplierDeliveries.map { item ->
                    if (item.id == delivery.id) {
                        item.copy(status = nextStatus, progressPct = nextPct, customsCleared = cleared)
                    } else item
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Shipment $nextStatus: ${delivery.shipmentCode}",
                        body = "${delivery.supplierName} (${delivery.poRef}) updated to $nextStatus ($nextPct%).",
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
                        action = "SCM_SHIPMENT_${nextStatus.uppercase().replace(" ", "_")}",
                        target = delivery.shipmentCode,
                        scopeCheck = "${delivery.poRef} • Customs Cleared=$cleared"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun logWarehouseFlowMovement(
        skuCode: String,
        itemName: String,
        zone: String,
        movementType: String,
        quantity: Int
    ) {
        val cleanSku = skuCode.trim().ifBlank { "SKU-GEN-099" }
        val cleanName = itemName.trim()
        if (cleanName.isBlank()) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.WARNING,
                    title = BiText("Item Description Required", "ກະລຸນາລະບຸຊື່ສິນຄ້າ/ອຸປະກອນ"),
                    message = BiText(
                        "Enter an item name before posting a warehouse inventory movement.",
                        "ກະລຸນາປ້ອນຊື່ລາຍການກ່ອນບັນທຶກການເຄື່ອນໄຫວສາງ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val role = _uiState.value.currentRole
        val safeQty = quantity.coerceAtLeast(1)
        val nextCode = "WHF-2026-%03d".format(902 + _uiState.value.warehouseFlows.size)
        val movement = DemoWarehouseFlowMovement(
            id = "whf-${System.currentTimeMillis()}",
            movementCode = nextCode,
            skuCode = cleanSku.uppercase(),
            itemName = cleanName,
            warehouseZone = zone,
            movementType = movementType,
            quantity = safeQty,
            unit = "Units",
            stockAfter = if (movementType == "Outbound Issue") (100 - safeQty).coerceAtLeast(5) else 50 + safeQty,
            timestampLabel = "Just now",
            handledBy = role.userDemoName,
            status = "Pending QC"
        )
        _uiState.update { cur ->
            cur.copy(
                warehouseFlows = listOf(movement) + cur.warehouseFlows,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Warehouse Flow Logged: $nextCode",
                        body = "$movementType of $safeQty Units ($cleanName) awaiting QC verification.",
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
                        action = "SCM_WAREHOUSE_FLOW_LOGGED",
                        target = nextCode,
                        scopeCheck = "$movementType • $safeQty Units • $zone"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Movement Logged ($nextCode)", "ບັນທຶກການເຄື່ອນໄຫວສາງສຳເລັດ"),
                message = BiText(
                    "$movementType for \"$cleanName\" ($safeQty Units) queued for Warehouse QC sign-off.",
                    "ບັນທຶກ $movementType ຈຳນວນ $safeQty ໜ່ວຍ ເຂົ້າສູ່ຄິວກວດ QC ສາງແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun verifyWarehouseFlow(movement: DemoWarehouseFlowMovement) {
        if (movement.status == "Posted") return
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                warehouseFlows = cur.warehouseFlows.map { item ->
                    if (item.id == movement.id) item.copy(status = "Posted") else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "SCM_WAREHOUSE_QC_POSTED",
                        target = movement.movementCode,
                        scopeCheck = "${movement.skuCode} • Qty ${movement.quantity}"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun advanceLogisticsDispatch(dispatch: DemoLogisticsDispatch) {
        if (dispatch.status == "Completed") return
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
                    title = BiText("HTTP 403 • Dispatch Control Restricted", "ບໍ່ມີສິດສັ່ງປ່ອຍລົດຂົນສົ່ງ (HTTP 403)"),
                    message = BiText(
                        "Switch to Fleet Officer, Procurement Officer, Dept Head, Executive, or Super Admin to advance dispatches.",
                        "ສະເພາະພະແນກຂົນສົ່ງ, ຈັດຊື້, ຫົວໜ້າພະແນກ, ຄະນະບໍລິຫານ ຫຼື Super Admin ເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val nextStatus = when (dispatch.status) {
            "Scheduled" -> "Loading"
            "Loading" -> "En Route"
            "En Route" -> "Completed"
            else -> return
        }
        _uiState.update { cur ->
            cur.copy(
                logisticsDispatches = cur.logisticsDispatches.map { item ->
                    if (item.id == dispatch.id) item.copy(status = nextStatus) else item
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Dispatch $nextStatus: ${dispatch.dispatchCode}",
                        body = "${dispatch.routeTitle} (${dispatch.driverName}) moved to $nextStatus.",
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
                        action = "SCM_DISPATCH_${nextStatus.uppercase().replace(" ", "_")}",
                        target = dispatch.dispatchCode,
                        scopeCheck = "${dispatch.carrierVehicle} • ${dispatch.cargoWeightKg}kg"
                    )
                ) + cur.auditLogs
            )
        }
    }

    // ─── Module 17: Enterprise Asset Intelligence & Analytics ──────────────────

    fun dispatchPredictiveWorkOrder(forecast: DemoPredictiveMaintForecast) {
        if (forecast.status == "Mitigated") return
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.SYSTEM_ADMIN,
            RbacRole.DEPT_HEAD,
            RbacRole.FLEET_OFFICER,
            RbacRole.EXECUTIVE,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Maintenance Dispatch Restricted", "ບໍ່ມີສິດອອກໃບສັ່ງບຳລຸງຮັກສາ"),
                    message = BiText(
                        "Switch to System Admin, Dept Head, Fleet Officer, Executive, or Super Admin to dispatch predictive work orders.",
                        "ສະເພາະຜູ້ດູແລລະບົບ, ຫົວໜ້າພະແນກ, ຂົນສົ່ງ, ຄະນະບໍລິຫານ ຫຼື Super Admin ເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        val isMitigating = forecast.status == "Work Order Queued"
        val nextStatus = if (isMitigating) "Mitigated" else "Work Order Queued"
        val nextHealth = if (isMitigating) 96 else (forecast.healthScorePct + 12).coerceAtMost(90)
        val nextRisk = if (isMitigating) 8 else (forecast.failureRiskPct - 24).coerceAtLeast(15)
        val nextRul = if (isMitigating) 185 else forecast.remainingUsefulDays + 45
        val nextPriority = if (isMitigating) "Low" else forecast.priority
        val autoEventCode = "AUT-2026-%03d".format(902 + _uiState.value.assetAutoAuditLogs.size)
        val hashSuffix = (System.currentTimeMillis() % 0xFFFF).toString(16).padStart(4, '0')

        val newAutoLog = DemoAssetAutoAuditLog(
            id = "aal-${System.currentTimeMillis()}",
            auditEventCode = autoEventCode,
            assetTag = forecast.assetTag,
            assetName = forecast.assetName,
            triggerSource = "Maintenance Sensor",
            departmentCode = "OPS-IT",
            timestampLabel = "Just now",
            deltaSummary = "Predictive state ${forecast.status} → $nextStatus (Health $nextHealth%, RUL ${nextRul}d)",
            integrityHash = "SHA256:a7f1...$hashSuffix",
            verificationState = "Auto-Verified"
        )

        _uiState.update { cur ->
            cur.copy(
                predictiveForecasts = cur.predictiveForecasts.map { item ->
                    if (item.id == forecast.id) {
                        item.copy(
                            status = nextStatus,
                            healthScorePct = nextHealth,
                            failureRiskPct = nextRisk,
                            remainingUsefulDays = nextRul,
                            priority = nextPriority
                        )
                    } else item
                },
                assetAutoAuditLogs = listOf(newAutoLog) + cur.assetAutoAuditLogs,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Asset $nextStatus: ${forecast.assetTag}",
                        body = "${forecast.assetName} moved to $nextStatus (Health $nextHealth%, Risk $nextRisk%).",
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
                        action = "AIA_PREDICTIVE_${nextStatus.uppercase().replace(" ", "_")}",
                        target = forecast.assetTag,
                        scopeCheck = "Health $nextHealth% • RUL ${nextRul}d • $autoEventCode"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun rebalanceAssetUtilization(row: DemoAssetUtilizationRow) {
        if (row.status == "Optimal") return
        val role = _uiState.value.currentRole
        val balancedSlots = if (row.status == "Over-Utilized") {
            row.weeklySlotsPct.map { (it - 14).coerceIn(66, 82) }
        } else {
            row.weeklySlotsPct.map { (it + 26).coerceIn(62, 78) }
        }
        val newAvg = balancedSlots.average().toInt()
        val newPeak = balancedSlots.maxOrNull() ?: newAvg
        val newIdle = if (row.status == "Over-Utilized") row.idleHoursWeek + 8 else (row.idleHoursWeek - 24).coerceAtLeast(12)
        val autoEventCode = "AUT-2026-%03d".format(902 + _uiState.value.assetAutoAuditLogs.size)
        val hashSuffix = (System.currentTimeMillis() % 0xFFFF).toString(16).padStart(4, '0')

        val newAutoLog = DemoAssetAutoAuditLog(
            id = "aal-${System.currentTimeMillis()}",
            auditEventCode = autoEventCode,
            assetTag = row.assetGroupCode,
            assetName = row.groupName,
            triggerSource = "IoT Telemetry",
            departmentCode = row.departmentCode,
            timestampLabel = "Just now",
            deltaSummary = "Utilization rebalanced ${row.avgUtilizationPct}% → $newAvg% (Optimal load band)",
            integrityHash = "SHA256:5c8d...$hashSuffix",
            verificationState = "Auto-Verified"
        )

        _uiState.update { cur ->
            cur.copy(
                assetUtilizations = cur.assetUtilizations.map { item ->
                    if (item.id == row.id) {
                        item.copy(
                            weeklySlotsPct = balancedSlots,
                            avgUtilizationPct = newAvg,
                            peakLoadPct = newPeak,
                            idleHoursWeek = newIdle,
                            status = "Optimal"
                        )
                    } else item
                },
                assetAutoAuditLogs = listOf(newAutoLog) + cur.assetAutoAuditLogs,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "AIA_UTILIZATION_REBALANCED",
                        target = row.assetGroupCode,
                        scopeCheck = "${row.avgUtilizationPct}% -> $newAvg% (Optimal)"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun runAutomatedAssetAuditScan() {
        val role = _uiState.value.currentRole
        val nextCode = "AUT-2026-%03d".format(902 + _uiState.value.assetAutoAuditLogs.size)
        val hashSuffix = (System.currentTimeMillis() % 0xFFFF).toString(16).padStart(4, '0')
        val sweepLog = DemoAssetAutoAuditLog(
            id = "aal-${System.currentTimeMillis()}",
            auditEventCode = nextCode,
            assetTag = "LHSE-ALL-EQUIP",
            assetName = "Enterprise RFID + IoT + GL Reconciliation Sweep",
            triggerSource = "RFID Gate",
            departmentCode = "FIN-BDG",
            timestampLabel = "Just now",
            deltaSummary = "Verified ${ _uiState.value.assetLifecycleCurves.size } capital depreciation ledgers & 5 sensor fleets (0 ghost assets)",
            integrityHash = "SHA256:e41b...$hashSuffix",
            verificationState = "Auto-Verified"
        )
        _uiState.update { cur ->
            cur.copy(
                assetAutoAuditLogs = listOf(sweepLog) + cur.assetAutoAuditLogs,
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Automated Asset Audit Complete ($nextCode)",
                        body = "RFID, IoT telemetry & GL depreciation ledgers reconciled with zero variance.",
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
                        action = "AIA_AUTO_AUDIT_SWEEP",
                        target = nextCode,
                        scopeCheck = "RFID + IoT + GL Verified • SHA256:e41b...$hashSuffix"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Automated Audit Sweep Logged", "ກວດສອບຊັບສິນອັດຕະໂນມັດສຳເລັດ"),
                message = BiText(
                    "Audit event $nextCode verified all RFID gates, predictive sensors, and depreciation balances.",
                    "ບັນທຶກການກວດສອບ $nextCode ຢັ້ງຢືນ RFID, ເຊັນເຊີ ແລະ ບັນຊີຄ່າຫຼຸ້ຍຫ້ຽນຄົບຖ້ວນແລ້ວ."
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }

    fun verifyAssetAutoAudit(log: DemoAssetAutoAuditLog, nextState: String) {
        if (log.verificationState == nextState) return
        val role = _uiState.value.currentRole
        val allowed = role in listOf(
            RbacRole.AUDITOR,
            RbacRole.EXECUTIVE,
            RbacRole.SYSTEM_ADMIN,
            RbacRole.FINANCE_OFFICER,
            RbacRole.SUPER_ADMIN
        )
        if (!allowed) {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.ERROR,
                    title = BiText("HTTP 403 • Audit Verification Restricted", "ບໍ່ມີສິດຢັ້ງຢືນບັນທຶກກວດສອບ"),
                    message = BiText(
                        "Switch to Auditor, Finance Officer, System Admin, Executive, or Super Admin to verify or escalate audit logs.",
                        "ສະເພາະຜູ້ກວດສອບ, ການເງິນ, ຜູ້ດູແລລະບົບ, ຄະນະບໍລິຫານ ຫຼື Super Admin ເທົ່ານັ້ນ."
                    ),
                    confirmLabel = BiText("OK", "ຕົກລົງ"),
                    cancelLabel = null
                )
            )
            return
        }
        _uiState.update { cur ->
            cur.copy(
                assetAutoAuditLogs = cur.assetAutoAuditLogs.map { item ->
                    if (item.id == log.id) item.copy(verificationState = nextState) else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "AIA_AUDIT_${nextState.uppercase().replace("-", "_").replace(" ", "_")}",
                        target = log.auditEventCode,
                        scopeCheck = "${log.assetTag} • ${log.triggerSource}"
                    )
                ) + cur.auditLogs
            )
        }
    }

    // ─── Module 19: Smart Building IoT Integration ─────────────────────────────

    fun adjustHvacTargetTemp(zone: DemoHvacClimateZone, deltaC: Double) {
        val nextTarget = (kotlin.math.round((zone.targetTempC + deltaC) * 10.0) / 10.0).coerceIn(19.0, 27.0)
        if (nextTarget == zone.targetTempC) return
        val role = _uiState.value.currentRole
        val nextPower = (zone.powerDrawKw - deltaC * 1.8).coerceIn(8.5, 38.0)
        val roundedPower = kotlin.math.round(nextPower * 10.0) / 10.0
        val nextStatus = when {
            zone.ecoAutomationEnabled && nextTarget >= 24.5 -> "Eco Saving"
            kotlin.math.abs(zone.currentTempC - nextTarget) > 2.5 -> "Thermal Alert"
            else -> "Optimal"
        }
        val nextAirflow = when {
            nextTarget <= 21.5 -> "Cooling Boost"
            nextTarget >= 24.5 -> "Auto Eco"
            else -> zone.airflowMode
        }
        _uiState.update { cur ->
            cur.copy(
                hvacClimateZones = cur.hvacClimateZones.map { item ->
                    if (item.id == zone.id) {
                        item.copy(
                            targetTempC = nextTarget,
                            powerDrawKw = roundedPower,
                            airflowMode = nextAirflow,
                            status = nextStatus
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "IOT_HVAC_SETPOINT_CHANGED",
                        target = zone.hvacCode,
                        scopeCheck = "${zone.targetTempC}°C -> ${nextTarget}°C (${roundedPower}kW)"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun toggleHvacEcoAutomation(zone: DemoHvacClimateZone) {
        val nextEco = !zone.ecoAutomationEnabled
        val role = _uiState.value.currentRole
        val nextTarget = if (nextEco && zone.targetTempC < 24.0 && zone.floorCode != "F4") 24.5 else zone.targetTempC
        val nextPower = if (nextEco) (zone.powerDrawKw * 0.86) else (zone.powerDrawKw * 1.12)
        val roundedPower = kotlin.math.round(nextPower * 10.0) / 10.0
        _uiState.update { cur ->
            cur.copy(
                hvacClimateZones = cur.hvacClimateZones.map { item ->
                    if (item.id == zone.id) {
                        item.copy(
                            ecoAutomationEnabled = nextEco,
                            targetTempC = nextTarget,
                            airflowMode = if (nextEco) "Auto Eco" else "Cooling Boost",
                            powerDrawKw = roundedPower,
                            status = if (nextEco) "Eco Saving" else "Optimal"
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = if (nextEco) "IOT_HVAC_ECO_ENABLED" else "IOT_HVAC_ECO_MANUAL",
                        target = zone.hvacCode,
                        scopeCheck = "Setpoint ${nextTarget}°C • ${roundedPower}kW"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun toggleSmartLightingCircuit(circuit: DemoSmartLightingSchedule) {
        val nextOn = !circuit.isOn
        val role = _uiState.value.currentRole
        val nextWatts = if (nextOn) {
            (circuit.brightnessPct * 24).coerceAtLeast(420)
        } else 0
        _uiState.update { cur ->
            cur.copy(
                smartLightingSchedules = cur.smartLightingSchedules.map { item ->
                    if (item.id == circuit.id) item.copy(isOn = nextOn, powerWatts = nextWatts) else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = if (nextOn) "IOT_LIGHTING_ON" else "IOT_LIGHTING_OFF",
                        target = circuit.circuitCode,
                        scopeCheck = "${circuit.floorCode} • ${nextWatts}W"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun cycleLightingBrightness(circuit: DemoSmartLightingSchedule) {
        val (nextBright, nextScene) = when {
            circuit.brightnessPct < 45 -> 65 to "Executive Daylight"
            circuit.brightnessPct < 75 -> 85 to "Focus 4000K"
            circuit.brightnessPct < 95 -> 100 to "Full Presentation"
            else -> 30 to "Eco Dim 30%"
        }
        val nextWatts = (nextBright * 24).coerceAtLeast(360)
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                smartLightingSchedules = cur.smartLightingSchedules.map { item ->
                    if (item.id == circuit.id) {
                        item.copy(
                            isOn = true,
                            brightnessPct = nextBright,
                            scenePreset = nextScene,
                            powerWatts = nextWatts
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "IOT_LIGHTING_SCENE_SET",
                        target = circuit.circuitCode,
                        scopeCheck = "$nextScene ($nextBright% • ${nextWatts}W)"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun dispatchIotMaintenanceAlert(alert: DemoIotMaintenanceAlert) {
        if (alert.status == "Resolved") return
        val role = _uiState.value.currentRole
        val nextStatus = if (alert.status == "Triggered") "Dispatched" else "Resolved"
        _uiState.update { cur ->
            cur.copy(
                iotMaintenanceAlerts = cur.iotMaintenanceAlerts.map { item ->
                    if (item.id == alert.id) item.copy(status = nextStatus) else item
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "BMS Alert $nextStatus: ${alert.alertCode}",
                        body = "${alert.equipmentName} (${alert.floorCode}) assigned to ${alert.assignedTechnician} is $nextStatus.",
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
                        action = "IOT_BMS_ALERT_${nextStatus.uppercase()}",
                        target = alert.alertCode,
                        scopeCheck = "${alert.sensorId} • ${alert.assignedTechnician}"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun toggleBuildingEcoMasterMode() {
        val nextEco = !_uiState.value.bmsEcoModeEnabled
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                bmsEcoModeEnabled = nextEco,
                hvacClimateZones = cur.hvacClimateZones.map { z ->
                    if (nextEco && z.floorCode != "F4") {
                        z.copy(
                            ecoAutomationEnabled = true,
                            targetTempC = 24.5,
                            airflowMode = "Auto Eco",
                            powerDrawKw = kotlin.math.round((z.powerDrawKw * 0.85) * 10.0) / 10.0,
                            status = "Eco Saving"
                        )
                    } else z
                },
                smartLightingSchedules = cur.smartLightingSchedules.map { l ->
                    if (nextEco && l.isOn && l.brightnessPct > 65) {
                        l.copy(
                            brightnessPct = 60,
                            scenePreset = "Eco Daylight 60%",
                            powerWatts = (l.powerWatts * 0.72).toInt()
                        )
                    } else l
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = if (nextEco) "IOT_TOWER_ECO_MASTER_ON" else "IOT_TOWER_ECO_MASTER_OFF",
                        target = "LHSE-HQ-BMS",
                        scopeCheck = "Floors 1–5 HVAC & DALI-2 Lighting Optimization"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = if (nextEco) {
                    BiText("Tower Eco Automation Active", "ເປີດໂໝດປະຢັດພະລັງງານອາຄານແລ້ວ")
                } else {
                    BiText("Standard Comfort Profile Restored", "ກັບຄືນສູ່ໂໝດປົກກະຕິຂອງອາຄານ")
                },
                message = if (nextEco) {
                    BiText(
                        "HVAC setpoints optimized to 24.5°C Eco band and non-critical DALI-2 circuits dimmed to 60%.",
                        "ປັບອຸນຫະພູມ HVAC ເປັນ 24.5°C ປະຢັດພະລັງງານ ແລະ ຫຼຸດແສງໄຟ DALI-2 ເປັນ 60% ແລ້ວ."
                    )
                } else {
                    BiText(
                        "Master Eco override released; individual zone schedules remain active.",
                        "ປິດການບັງຄັບໃຊ້ໂໝດປະຢັດລວມແລ້ວ ໂດຍຍັງຮັກສາຕາຕະລາງແຕ່ລະໂຊນ."
                    )
                },
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    // -------------------------------------------------------------------------
    // MODULE 18: ENTERPRISE FLEET AI & AUTOMATED DISPATCH
    // -------------------------------------------------------------------------
    fun toggleFleetAutoPilot() {
        val nextEnabled = !_uiState.value.fleetAutoPilotEnabled
        val role = _uiState.value.currentRole
        _uiState.update { cur ->
            cur.copy(
                fleetAutoPilotEnabled = nextEnabled,
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = if (nextEnabled) "FLEET_AI_AUTOPILOT_ON" else "FLEET_AI_AUTOPILOT_MANUAL",
                        target = "LHSE-FLEET-AI-ENGINE",
                        scopeCheck = if (nextEnabled) "Autonomous Dispatch & Predictive Rerouting Active" else "Manual Fleet Officer Override"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun approvePredictiveMaintRoute(route: DemoFleetPredictiveRoute) {
        if (route.status == "Serviced") return
        val role = _uiState.value.currentRole
        val nextStatus = if (route.status == "Routing Suggested") "Bay Booked" else "Serviced"
        val nextRisk = if (nextStatus == "Serviced") 14 else (route.healthRiskPct - 18).coerceAtLeast(22)
        val nextKm = if (nextStatus == "Serviced") 4800 else route.kmToFailure
        _uiState.update { cur ->
            cur.copy(
                fleetPredictiveRoutes = cur.fleetPredictiveRoutes.map { item ->
                    if (item.id == route.id) {
                        item.copy(
                            status = nextStatus,
                            healthRiskPct = nextRisk,
                            kmToFailure = nextKm
                        )
                    } else item
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Fleet AI Maintenance $nextStatus: ${route.routeCode}",
                        body = "${route.vehiclePlate} routed to ${route.recommendedWorkshop} (${route.detourKm} km detour, est. ${route.downtimeSavedHrs}h downtime saved).",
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
                        action = "FLEET_AI_MAINT_ROUTE_${nextStatus.uppercase().replace(" ", "_")}",
                        target = route.routeCode,
                        scopeCheck = "${route.vehiclePlate} -> ${route.recommendedWorkshop}"
                    )
                ) + cur.auditLogs
            )
        }
        if (nextStatus == "Bay Booked") {
            showSweetAlert(
                SweetAlertState(
                    type = SweetAlertType.SUCCESS,
                    title = BiText("Predictive Bay Reserved", "ຈອງຊ່ອງສ້ອມແປງລ່ວງໜ້າແລ້ວ"),
                    message = BiText(
                        "${route.vehiclePlate} (${route.vehicleModel}) has been routed to ${route.recommendedWorkshop} (+${route.detourKm} km detour), avoiding an estimated ${route.downtimeSavedHrs} hours of unplanned breakdown downtime.",
                        "ສົ່ງລົດ ${route.vehiclePlate} ໄປຍັງ ${route.recommendedWorkshop} (+${route.detourKm} ກມ) ສຳເລັດ, ຊ່ວຍຫຼຸດເວລາລົດເສຍໄດ້ປະມານ ${route.downtimeSavedHrs} ຊົ່ວໂມງ."
                    ),
                    confirmLabel = BiText("Done", "ສຳເລັດ"),
                    cancelLabel = null
                )
            )
        }
    }

    fun executeAutoDispatch(assignment: DemoAutoDispatchAssignment) {
        if (assignment.status == "Completed") return
        val role = _uiState.value.currentRole
        val nextStatus = when (assignment.status) {
            "AI Proposed" -> "Auto-Dispatched"
            "Auto-Dispatched" -> "In Transit"
            else -> "Completed"
        }
        _uiState.update { cur ->
            cur.copy(
                autoDispatchAssignments = cur.autoDispatchAssignments.map { item ->
                    if (item.id == assignment.id) item.copy(status = nextStatus) else item
                },
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Fleet Dispatch $nextStatus: ${assignment.dispatchCode}",
                        body = "${assignment.recommendedDriver} (${assignment.assignedPlate}) • ${assignment.aiMatchScorePct}% AI Match for ${assignment.departmentCode}.",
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
                        action = "FLEET_AI_DISPATCH_${nextStatus.uppercase().replace("-", "_").replace(" ", "_")}",
                        target = assignment.dispatchCode,
                        scopeCheck = "${assignment.recommendedDriver} • ${assignment.assignedPlate} (${assignment.aiMatchScorePct}%)"
                    )
                ) + cur.auditLogs
            )
        }
    }

    fun runAutonomousFleetRebalance() {
        val role = _uiState.value.currentRole
        val pendingCount = _uiState.value.autoDispatchAssignments.count { it.status == "AI Proposed" }
        _uiState.update { cur ->
            cur.copy(
                fleetAutoPilotEnabled = true,
                autoDispatchAssignments = cur.autoDispatchAssignments.map { item ->
                    if (item.status == "AI Proposed") {
                        item.copy(
                            status = "Auto-Dispatched",
                            aiMatchScorePct = (item.aiMatchScorePct + 1).coerceAtMost(99)
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "FLEET_AI_AUTONOMOUS_REBALANCE",
                        target = "LHSE-DISPATCH-SOLVER",
                        scopeCheck = "Auto-dispatched $pendingCount queued missions via VRP solver"
                    )
                ) + cur.auditLogs
            )
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Autonomous Fleet Dispatch Executed", "ຈັດສົ່ງຍານພາຫະນະອັດຕະໂນມັດສຳເລັດ"),
                message = BiText(
                    if (pendingCount > 0) {
                        "$pendingCount queued LHSE transport missions were autonomously matched and dispatched with verified driver rest hours and optimal fuel routing."
                    } else {
                        "All active LHSE fleet assignments are already dispatched and balanced across driver rest windows."
                    },
                    if (pendingCount > 0) {
                        "ລະບົບ AI ໄດ້ຈັບຄູ່ ແລະ ປ່ອຍລົດອັດຕະໂນມັດ $pendingCount ລາຍການ ພ້ອມກວດສອບເວລາພັກຜ່ອນຄົນຂັບ ແລະ ເສັ້ນທາງປະຢັດນ້ຳມັນແລ້ວ."
                    } else {
                        "ລາຍການຈັດສົ່ງທັງໝົດຖືກປ່ອຍລົດ ແລະ ປັບສົມດຸນຄົນຂັບຮຽບຮ້ອຍແລ້ວ."
                    }
                ),
                confirmLabel = BiText("OK", "ຕົກລົງ"),
                cancelLabel = null
            )
        )
    }

    fun applyEcoFuelCoaching(metric: DemoFleetFuelMetric) {
        if (metric.coachingApplied) return
        val role = _uiState.value.currentRole
        val improvedKmL = kotlin.math.round((metric.avgKmPerLiter + 0.9) * 10.0) / 10.0
        val improvedIdle = (metric.idleTimePct - 5).coerceAtLeast(4)
        val improvedEco = (metric.ecoDrivingScore + 7).coerceAtMost(98)
        val improvedCost = kotlin.math.round((metric.monthlyFuelCostMlak * 0.91) * 100.0) / 100.0
        val improvedCo2 = (metric.co2GramsPerKm - 16).coerceAtLeast(95)
        _uiState.update { cur ->
            cur.copy(
                fleetFuelMetrics = cur.fleetFuelMetrics.map { item ->
                    if (item.id == metric.id) {
                        item.copy(
                            avgKmPerLiter = improvedKmL,
                            idleTimePct = improvedIdle,
                            ecoDrivingScore = improvedEco,
                            monthlyFuelCostMlak = improvedCost,
                            co2GramsPerKm = improvedCo2,
                            coachingApplied = true,
                            monthlyTrendKmL = item.monthlyTrendKmL.dropLast(1) + improvedKmL.toFloat()
                        )
                    } else item
                },
                auditLogs = listOf(
                    DemoAuditLog(
                        id = "aud-${System.currentTimeMillis()}",
                        timestamp = "Just now",
                        actor = role.userDemoName,
                        role = role.name,
                        action = "FLEET_AI_ECO_COACHING_PUSHED",
                        target = metric.vehiclePlate,
                        scopeCheck = "Idle ${metric.idleTimePct}% -> $improvedIdle% • ${improvedKmL} km/L"
                    )
                ) + cur.auditLogs
            )
        }
    }

    // -------------------------------------------------------------------------
    // PHASE 0 ENTERPRISE ARCHITECTURE BLUEPRINT (A–R) PDF EXPORT AUDIT
    // -------------------------------------------------------------------------
    fun recordBlueprintPdfExport(
        fileName: String,
        scopeLabel: String,
        pageCount: Int,
        sizeKb: Int,
        sha256Short: String,
        savedToUserStorage: Boolean
    ) {
        val role = _uiState.value.currentRole
        val destination = if (savedToUserStorage) "Device Storage (SAF)" else "App Encrypted Vault"
        _uiState.update { cur ->
            cur.copy(
                notifications = listOf(
                    DemoNotification(
                        id = "n-${System.currentTimeMillis()}",
                        title = "Phase 0 Blueprint PDF Exported",
                        body = "$fileName ($pageCount pages, ${sizeKb} KB) • SHA-256: $sha256Short",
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
                        action = "BLUEPRINT_PDF_EXPORTED",
                        target = fileName,
                        scopeCheck = "$scopeLabel • ${pageCount}p • $destination • #$sha256Short"
                    )
                ) + cur.auditLogs
            )
        }
        syncAuditToCloud(
            action = "BLUEPRINT_PDF_EXPORTED",
            target = fileName,
            scopeCheck = "$scopeLabel • ${pageCount}p • $destination • #$sha256Short"
        )
        cloudRepository?.let { repo ->
            val selectedId = _uiState.value.selectedDeliverable
            val targetDoc = BlueprintDeliverablesJtoR.allDeliverables.firstOrNull { it.id == selectedId }
            if (targetDoc != null) {
                viewModelScope.launch {
                    repo.updateBlueprintDeliverable(
                        deliverable = targetDoc,
                        reviewStatus = "Exported",
                        incrementExport = true,
                        lastExportSha256 = sha256Short
                    )
                }
            }
        }
        showSweetAlert(
            SweetAlertState(
                type = SweetAlertType.SUCCESS,
                title = BiText("Blueprint PDF Generated", "ສ້າງໄຟລ໌ PDF ແຜນແມ່ບົດສຳເລັດ"),
                message = BiText(
                    "$fileName ($pageCount pages • $sizeKb KB) exported to $destination.\nIntegrity Seal: SHA-256 $sha256Short",
                    "ສົ່ງອອກໄຟລ໌ $fileName ($pageCount ໜ້າ • $sizeKb KB) ໄປຍັງ $destination ສຳເລັດ.\nລະຫັດກວດສອບ: SHA-256 $sha256Short"
                ),
                confirmLabel = BiText("Done", "ສຳເລັດ"),
                cancelLabel = null
            )
        )
    }
}











