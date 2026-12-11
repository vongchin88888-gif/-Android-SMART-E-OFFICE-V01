package com.example.data

import androidx.annotation.Keep
import com.example.model.*
import com.example.viewmodel.SmartOfficeUiState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * Canonical 19 LHSE Smart Office Enterprise Modules synced to `/users/{uid}/modules/{moduleKey}`.
 * Keys match the strict allowlist enforced by `/firestore.rules`.
 */
enum class EnterpriseModuleKey(
    val moduleNumber: Int,
    val titleEn: String,
    val titleLo: String
) {
    M01_EXEC_GOV(1, "Executive & Corporate Governance", "ບໍລິຫານລະດັບສູງ & ທຳມະພິບານ"),
    M02_PPM_ORG(2, "Project & Portfolio Management (PPM)", "ຄຸ້ມຄອງໂຄງການ & ພອດໂຟລິໂອ"),
    M03_FIN_MGMT(3, "Financial Management & Budgeting", "ຄຸ້ມຄອງການເງິນ & ງົບປະມານ"),
    M04_ATTENDANCE(4, "Attendance & ZKTeco Biometrics", "ຕິດຕາມການເຂົ້າ-ອອກວຽກ & ZKTeco"),
    M05_LEAVE_HR(5, "Leave, Overtime & HR Requests", "ການລາພັກ, OT & ປະເມີນຜົນ HR"),
    M06_PAYROLL(6, "Payroll & Compensation", "ບໍລິຫານເງິນເດືອນ & ຄ່າຕອບແທນ"),
    M07_EOFFICE(7, "E-Office Registry & Digital Vault", "ທະບຽນເອກະສານ E-Office & ຄັງເກັບ"),
    M08_WORKFLOW(8, "Workflow Designer & Approvals", "ອອກແບບ Workflow & ອະນຸມັດ"),
    M09_BUDGET_HSE(9, "Budget Control & HSE Safety", "ຄຸ້ມຄອງງົບປະມານ & ຄວາມປອດໄພ HSE"),
    M10_PROC_ESG(10, "Procurement, Vendors & ESG", "ຈັດຊື້-ຈັດຈ້າງ, ຜູ້ສະໜອງ & ESG"),
    M11_FLEET(11, "Enterprise Fleet & GPS Tracking", "ຍານພາຫະນະ & ຕິດຕາມ GPS"),
    M12_MEETINGS_LEGAL(12, "Smart Facilities & Legal Compliance", "ຫ້ອງປະຊຸມ, ອາຄານ & ກົດໝາຍ"),
    M13_ASSETS_ERM(13, "Asset Registry, Warehouse & ERM", "ທະບຽນຊັບສິນ, ສາງ & ຄວາມສ່ຽງ ERM"),
    M14_TASKS_CYBER(14, "Tasks & IT Cyber Security SOC", "ວຽກງານ & ຄວາມປອດໄພໄຊເບີ SOC"),
    M15_HR_NOTIF(15, "Personnel Roster, Shifts & Alerts", "ບັນຊີພະນັກງານ, ກະວຽກ & ແຈ້ງເຕືອນ"),
    M16_SUPPLY_CHAIN(16, "Supply Chain & Logistics", "ຕ່ອງໂສ້ການສະໜອງ & ໂລຈິສຕິກ"),
    M17_ASSET_INTEL(17, "Asset Intelligence & AI Quality", "ວິເຄາະຊັບສິນອັດສະລິຍະ & AI"),
    M18_FLEET_AI(18, "Enterprise Fleet AI & Dispatch", "AI ຍານພາຫະນະ & ຈັດສົ່ງອັດຕະໂນມັດ"),
    M19_SMART_IOT(19, "Smart Building IoT Integration", "ລະບົບອາຄານອັດສະລິຍະ IoT");

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.LO) titleLo else titleEn
}

data class EncodedModuleSnapshot(
    val key: EnterpriseModuleKey,
    val payloadJson: String,
    val recordCount: Int
)

// Typed Moshi payloads for all 19 modules
@Keep data class M01Payload(
    val boardMeetings: List<DemoBoardMeeting> = emptyList(),
    val corporateResolutions: List<DemoCorporateResolution> = emptyList(),
    val executiveReports: List<DemoExecutiveReport> = emptyList(),
    val announcements: List<DemoCorporateAnnouncement> = emptyList()
)

@Keep data class M02Payload(
    val projectCharters: List<DemoProjectCharter> = emptyList(),
    val projectMilestones: List<DemoProjectMilestone> = emptyList(),
    val resourceAllocations: List<DemoResourceAllocation> = emptyList()
)

@Keep data class M03Payload(
    val capexProposals: List<DemoCapexProposal> = emptyList(),
    val opexCostCenters: List<DemoOpexCostCenter> = emptyList(),
    val cashFlowPeriods: List<DemoCashFlowPeriod> = emptyList(),
    val cashFlowScenario: String = "Base Case",
    val ledgerAuditEntries: List<DemoLedgerAuditEntry> = emptyList()
)

@Keep data class M04Payload(
    val attendanceRecords: List<DemoAttendanceRecord> = emptyList(),
    val zktecoAdapterMode: String = "",
    val zktecoLastSyncLabel: String = "",
    val zktecoSyncedCount: Int = 0,
    val zktecoDuplicatesSkipped: Int = 0
)

@Keep data class M05Payload(
    val leaveRequests: List<DemoLeaveRequest> = emptyList(),
    val leaveBalances: List<DemoLeaveBalance> = emptyList(),
    val overtimeRequests: List<DemoOvertimeRequest> = emptyList(),
    val performanceEvals: List<DemoPerformanceEval> = emptyList()
)

@Keep data class M06Payload(
    val salaryStructures: List<DemoSalaryStructure> = emptyList(),
    val payrollComponents: List<DemoPayrollComponent> = emptyList(),
    val payslips: List<DemoPayslip> = emptyList(),
    val payrollCycleStatus: String = ""
)

@Keep data class M07Payload(
    val documents: List<DemoDocument> = emptyList(),
    val archivedDocuments: List<DemoArchivedDocument> = emptyList()
)

@Keep data class M08Payload(
    val workflowTemplates: List<DemoWorkflowTemplate> = emptyList(),
    val approvals: List<DemoApprovalItem> = emptyList()
)

@Keep data class M09Payload(
    val budgetLines: List<DemoBudgetLine> = emptyList(),
    val budgetReservations: List<DemoBudgetReservation> = emptyList(),
    val hseIncidents: List<DemoHseIncident> = emptyList(),
    val hseAudits: List<DemoHseSafetyAudit> = emptyList(),
    val hseCompliance: List<DemoHseComplianceItem> = emptyList(),
    val hseProtocols: List<DemoHseEmergencyProtocol> = emptyList(),
    val hseDaysWithoutLti: Int = 148
)

@Keep data class M10Payload(
    val procurements: List<DemoProcurementReq> = emptyList(),
    val supplierQuotes: List<DemoSupplierQuote> = emptyList(),
    val purchaseOrders: List<DemoPurchaseOrder> = emptyList(),
    val vendors: List<DemoVendor> = emptyList(),
    val tenders: List<DemoTenderNotice> = emptyList(),
    val vendorContracts: List<DemoVendorContract> = emptyList(),
    val smartMeters: List<DemoSmartMeter> = emptyList(),
    val carbonRecords: List<DemoCarbonRecord> = emptyList(),
    val energyAudits: List<DemoEnergyAudit> = emptyList(),
    val esgPillars: List<DemoEsgReportPillar> = emptyList(),
    val esgRenewableSharePct: Int = 84
)

@Keep data class M11Payload(
    val vehicles: List<DemoVehicle> = emptyList(),
    val fleetTrips: List<DemoFleetTripBooking> = emptyList(),
    val fuelLogs: List<DemoFuelLog> = emptyList(),
    val maintenanceRecords: List<DemoMaintenanceRecord> = emptyList(),
    val fleetDrivers: List<DemoFleetDriver> = emptyList(),
    val fleetGpsUnits: List<DemoFleetGpsUnit> = emptyList()
)

@Keep data class M12Payload(
    val meetings: List<DemoMeetingBooking> = emptyList(),
    val meetingRooms: List<DemoMeetingRoom> = emptyList(),
    val equipmentResources: List<DemoEquipmentResource> = emptyList(),
    val equipmentReservations: List<DemoEquipmentReservation> = emptyList(),
    val visitorPasses: List<DemoVisitorPass> = emptyList(),
    val hotDesks: List<DemoHotDesk> = emptyList(),
    val cafeteriaMenu: List<DemoCafeteriaMenuItem> = emptyList(),
    val cafeteriaOrders: List<DemoCafeteriaOrder> = emptyList(),
    val legalContracts: List<DemoLegalContract> = emptyList(),
    val regulatoryFilings: List<DemoRegulatoryFiling> = emptyList(),
    val litigationCases: List<DemoLitigationCase> = emptyList(),
    val complianceChecklists: List<DemoComplianceChecklist> = emptyList()
)

@Keep data class M13Payload(
    val assets: List<DemoAssetItem> = emptyList(),
    val assetAssignments: List<DemoAssetAssignmentLog> = emptyList(),
    val depreciationLogs: List<DemoDepreciationLog> = emptyList(),
    val assetQrAuditLogs: List<DemoAssetQrAuditLog> = emptyList(),
    val warehouseStock: List<DemoWarehouseStockItem> = emptyList(),
    val enterpriseRisks: List<DemoEnterpriseRisk> = emptyList(),
    val riskMitigationPlans: List<DemoRiskMitigationPlan> = emptyList(),
    val riskKriMonitors: List<DemoRiskKriMonitor> = emptyList()
)

@Keep data class M14Payload(
    val tasks: List<DemoProjectTask> = emptyList(),
    val itInfraAssets: List<DemoItInfraAsset> = emptyList(),
    val vulnerabilityAlerts: List<DemoVulnerabilityAlert> = emptyList(),
    val accessControlLogs: List<DemoAccessControlLog> = emptyList(),
    val cyberIncidentTickets: List<DemoCyberIncidentTicket> = emptyList(),
    val lastCyberScanLabel: String = ""
)

@Keep data class M15Payload(
    val employees: List<DemoEmployee> = emptyList(),
    val staffShifts: List<DemoStaffShiftSchedule> = emptyList(),
    val notifications: List<DemoNotification> = emptyList(),
    val excelImportCountSimulated: Int = 0
)

@Keep data class M16Payload(
    val supplierDeliveries: List<DemoSupplierDelivery> = emptyList(),
    val warehouseFlows: List<DemoWarehouseFlowMovement> = emptyList(),
    val logisticsDispatches: List<DemoLogisticsDispatch> = emptyList(),
    val inventoryTurnovers: List<DemoInventoryTurnoverMetric> = emptyList()
)

@Keep data class M17Payload(
    val predictiveForecasts: List<DemoPredictiveMaintForecast> = emptyList(),
    val assetUtilizations: List<DemoAssetUtilizationRow> = emptyList(),
    val assetLifecycleCurves: List<DemoAssetLifecycleCurve> = emptyList(),
    val assetAutoAuditLogs: List<DemoAssetAutoAuditLog> = emptyList(),
    val aiSuggestions: List<DemoAiSuggestion> = emptyList()
)

@Keep data class M18Payload(
    val fleetPredictiveRoutes: List<DemoFleetPredictiveRoute> = emptyList(),
    val autoDispatchAssignments: List<DemoAutoDispatchAssignment> = emptyList(),
    val fleetFuelMetrics: List<DemoFleetFuelMetric> = emptyList(),
    val fleetAutoPilotEnabled: Boolean = true
)

@Keep data class M19Payload(
    val buildingFloorZones: List<DemoBuildingFloorZone> = emptyList(),
    val hvacClimateZones: List<DemoHvacClimateZone> = emptyList(),
    val smartLightingSchedules: List<DemoSmartLightingSchedule> = emptyList(),
    val iotMaintenanceAlerts: List<DemoIotMaintenanceAlert> = emptyList(),
    val bmsEcoModeEnabled: Boolean = false
)

/**
 * Lossless JSON codec bridging all 19 enterprise modules in `SmartOfficeUiState`
 * to Cloud Firestore `/users/{uid}/modules/{moduleKey}` documents.
 */
object ModuleCloudCodec {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val m01Adapter = moshi.adapter(M01Payload::class.java)
    private val m02Adapter = moshi.adapter(M02Payload::class.java)
    private val m03Adapter = moshi.adapter(M03Payload::class.java)
    private val m04Adapter = moshi.adapter(M04Payload::class.java)
    private val m05Adapter = moshi.adapter(M05Payload::class.java)
    private val m06Adapter = moshi.adapter(M06Payload::class.java)
    private val m07Adapter = moshi.adapter(M07Payload::class.java)
    private val m08Adapter = moshi.adapter(M08Payload::class.java)
    private val m09Adapter = moshi.adapter(M09Payload::class.java)
    private val m10Adapter = moshi.adapter(M10Payload::class.java)
    private val m11Adapter = moshi.adapter(M11Payload::class.java)
    private val m12Adapter = moshi.adapter(M12Payload::class.java)
    private val m13Adapter = moshi.adapter(M13Payload::class.java)
    private val m14Adapter = moshi.adapter(M14Payload::class.java)
    private val m15Adapter = moshi.adapter(M15Payload::class.java)
    private val m16Adapter = moshi.adapter(M16Payload::class.java)
    private val m17Adapter = moshi.adapter(M17Payload::class.java)
    private val m18Adapter = moshi.adapter(M18Payload::class.java)
    private val m19Adapter = moshi.adapter(M19Payload::class.java)

    fun encodeModule(key: EnterpriseModuleKey, state: SmartOfficeUiState): EncodedModuleSnapshot {
        return when (key) {
            EnterpriseModuleKey.M01_EXEC_GOV -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m01Adapter.toJson(
                    M01Payload(
                        boardMeetings = state.boardMeetings,
                        corporateResolutions = state.corporateResolutions,
                        executiveReports = state.executiveReports,
                        announcements = state.announcements
                    )
                ),
                recordCount = state.boardMeetings.size + state.corporateResolutions.size +
                    state.executiveReports.size + state.announcements.size
            )
            EnterpriseModuleKey.M02_PPM_ORG -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m02Adapter.toJson(
                    M02Payload(
                        projectCharters = state.projectCharters,
                        projectMilestones = state.projectMilestones,
                        resourceAllocations = state.resourceAllocations
                    )
                ),
                recordCount = state.projectCharters.size + state.projectMilestones.size +
                    state.resourceAllocations.size
            )
            EnterpriseModuleKey.M03_FIN_MGMT -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m03Adapter.toJson(
                    M03Payload(
                        capexProposals = state.capexProposals,
                        opexCostCenters = state.opexCostCenters,
                        cashFlowPeriods = state.cashFlowPeriods,
                        cashFlowScenario = state.cashFlowScenario,
                        ledgerAuditEntries = state.ledgerAuditEntries
                    )
                ),
                recordCount = state.capexProposals.size + state.opexCostCenters.size +
                    state.cashFlowPeriods.size + state.ledgerAuditEntries.size
            )
            EnterpriseModuleKey.M04_ATTENDANCE -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m04Adapter.toJson(
                    M04Payload(
                        attendanceRecords = state.attendanceRecords,
                        zktecoAdapterMode = state.zktecoAdapterMode,
                        zktecoLastSyncLabel = state.zktecoLastSyncLabel,
                        zktecoSyncedCount = state.zktecoSyncedCount,
                        zktecoDuplicatesSkipped = state.zktecoDuplicatesSkipped
                    )
                ),
                recordCount = state.attendanceRecords.size
            )
            EnterpriseModuleKey.M05_LEAVE_HR -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m05Adapter.toJson(
                    M05Payload(
                        leaveRequests = state.leaveRequests,
                        leaveBalances = state.leaveBalances,
                        overtimeRequests = state.overtimeRequests,
                        performanceEvals = state.performanceEvals
                    )
                ),
                recordCount = state.leaveRequests.size + state.leaveBalances.size +
                    state.overtimeRequests.size + state.performanceEvals.size
            )
            EnterpriseModuleKey.M06_PAYROLL -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m06Adapter.toJson(
                    M06Payload(
                        salaryStructures = state.salaryStructures,
                        payrollComponents = state.payrollComponents,
                        payslips = state.payslips,
                        payrollCycleStatus = state.payrollCycleStatus
                    )
                ),
                recordCount = state.salaryStructures.size + state.payrollComponents.size +
                    state.payslips.size
            )
            EnterpriseModuleKey.M07_EOFFICE -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m07Adapter.toJson(
                    M07Payload(
                        documents = state.documents,
                        archivedDocuments = state.archivedDocuments
                    )
                ),
                recordCount = state.documents.size + state.archivedDocuments.size
            )
            EnterpriseModuleKey.M08_WORKFLOW -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m08Adapter.toJson(
                    M08Payload(
                        workflowTemplates = state.workflowTemplates,
                        approvals = state.approvals
                    )
                ),
                recordCount = state.workflowTemplates.size + state.approvals.size
            )
            EnterpriseModuleKey.M09_BUDGET_HSE -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m09Adapter.toJson(
                    M09Payload(
                        budgetLines = state.budgetLines,
                        budgetReservations = state.budgetReservations,
                        hseIncidents = state.hseIncidents,
                        hseAudits = state.hseAudits,
                        hseCompliance = state.hseCompliance,
                        hseProtocols = state.hseProtocols,
                        hseDaysWithoutLti = state.hseDaysWithoutLti
                    )
                ),
                recordCount = state.budgetLines.size + state.budgetReservations.size +
                    state.hseIncidents.size + state.hseAudits.size +
                    state.hseCompliance.size + state.hseProtocols.size
            )
            EnterpriseModuleKey.M10_PROC_ESG -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m10Adapter.toJson(
                    M10Payload(
                        procurements = state.procurements,
                        supplierQuotes = state.supplierQuotes,
                        purchaseOrders = state.purchaseOrders,
                        vendors = state.vendors,
                        tenders = state.tenders,
                        vendorContracts = state.vendorContracts,
                        smartMeters = state.smartMeters,
                        carbonRecords = state.carbonRecords,
                        energyAudits = state.energyAudits,
                        esgPillars = state.esgPillars,
                        esgRenewableSharePct = state.esgRenewableSharePct
                    )
                ),
                recordCount = state.procurements.size + state.supplierQuotes.size +
                    state.purchaseOrders.size + state.vendors.size + state.tenders.size +
                    state.vendorContracts.size + state.smartMeters.size + state.carbonRecords.size +
                    state.energyAudits.size + state.esgPillars.size
            )
            EnterpriseModuleKey.M11_FLEET -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m11Adapter.toJson(
                    M11Payload(
                        vehicles = state.vehicles,
                        fleetTrips = state.fleetTrips,
                        fuelLogs = state.fuelLogs,
                        maintenanceRecords = state.maintenanceRecords,
                        fleetDrivers = state.fleetDrivers,
                        fleetGpsUnits = state.fleetGpsUnits
                    )
                ),
                recordCount = state.vehicles.size + state.fleetTrips.size + state.fuelLogs.size +
                    state.maintenanceRecords.size + state.fleetDrivers.size + state.fleetGpsUnits.size
            )
            EnterpriseModuleKey.M12_MEETINGS_LEGAL -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m12Adapter.toJson(
                    M12Payload(
                        meetings = state.meetings,
                        meetingRooms = state.meetingRooms,
                        equipmentResources = state.equipmentResources,
                        equipmentReservations = state.equipmentReservations,
                        visitorPasses = state.visitorPasses,
                        hotDesks = state.hotDesks,
                        cafeteriaMenu = state.cafeteriaMenu,
                        cafeteriaOrders = state.cafeteriaOrders,
                        legalContracts = state.legalContracts,
                        regulatoryFilings = state.regulatoryFilings,
                        litigationCases = state.litigationCases,
                        complianceChecklists = state.complianceChecklists
                    )
                ),
                recordCount = state.meetings.size + state.meetingRooms.size +
                    state.equipmentResources.size + state.equipmentReservations.size +
                    state.visitorPasses.size + state.hotDesks.size + state.cafeteriaMenu.size +
                    state.cafeteriaOrders.size + state.legalContracts.size +
                    state.regulatoryFilings.size + state.litigationCases.size +
                    state.complianceChecklists.size
            )
            EnterpriseModuleKey.M13_ASSETS_ERM -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m13Adapter.toJson(
                    M13Payload(
                        assets = state.assets,
                        assetAssignments = state.assetAssignments,
                        depreciationLogs = state.depreciationLogs,
                        assetQrAuditLogs = state.assetQrAuditLogs,
                        warehouseStock = state.warehouseStock,
                        enterpriseRisks = state.enterpriseRisks,
                        riskMitigationPlans = state.riskMitigationPlans,
                        riskKriMonitors = state.riskKriMonitors
                    )
                ),
                recordCount = state.assets.size + state.assetAssignments.size +
                    state.depreciationLogs.size + state.assetQrAuditLogs.size +
                    state.warehouseStock.size + state.enterpriseRisks.size +
                    state.riskMitigationPlans.size + state.riskKriMonitors.size
            )
            EnterpriseModuleKey.M14_TASKS_CYBER -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m14Adapter.toJson(
                    M14Payload(
                        tasks = state.tasks,
                        itInfraAssets = state.itInfraAssets,
                        vulnerabilityAlerts = state.vulnerabilityAlerts,
                        accessControlLogs = state.accessControlLogs,
                        cyberIncidentTickets = state.cyberIncidentTickets,
                        lastCyberScanLabel = state.lastCyberScanLabel
                    )
                ),
                recordCount = state.tasks.size + state.itInfraAssets.size +
                    state.vulnerabilityAlerts.size + state.accessControlLogs.size +
                    state.cyberIncidentTickets.size
            )
            EnterpriseModuleKey.M15_HR_NOTIF -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m15Adapter.toJson(
                    M15Payload(
                        employees = state.employees,
                        staffShifts = state.staffShifts,
                        notifications = state.notifications,
                        excelImportCountSimulated = state.excelImportCountSimulated
                    )
                ),
                recordCount = state.employees.size + state.staffShifts.size + state.notifications.size
            )
            EnterpriseModuleKey.M16_SUPPLY_CHAIN -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m16Adapter.toJson(
                    M16Payload(
                        supplierDeliveries = state.supplierDeliveries,
                        warehouseFlows = state.warehouseFlows,
                        logisticsDispatches = state.logisticsDispatches,
                        inventoryTurnovers = state.inventoryTurnovers
                    )
                ),
                recordCount = state.supplierDeliveries.size + state.warehouseFlows.size +
                    state.logisticsDispatches.size + state.inventoryTurnovers.size
            )
            EnterpriseModuleKey.M17_ASSET_INTEL -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m17Adapter.toJson(
                    M17Payload(
                        predictiveForecasts = state.predictiveForecasts,
                        assetUtilizations = state.assetUtilizations,
                        assetLifecycleCurves = state.assetLifecycleCurves,
                        assetAutoAuditLogs = state.assetAutoAuditLogs,
                        aiSuggestions = state.aiSuggestions
                    )
                ),
                recordCount = state.predictiveForecasts.size + state.assetUtilizations.size +
                    state.assetLifecycleCurves.size + state.assetAutoAuditLogs.size +
                    state.aiSuggestions.size
            )
            EnterpriseModuleKey.M18_FLEET_AI -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m18Adapter.toJson(
                    M18Payload(
                        fleetPredictiveRoutes = state.fleetPredictiveRoutes,
                        autoDispatchAssignments = state.autoDispatchAssignments,
                        fleetFuelMetrics = state.fleetFuelMetrics,
                        fleetAutoPilotEnabled = state.fleetAutoPilotEnabled
                    )
                ),
                recordCount = state.fleetPredictiveRoutes.size + state.autoDispatchAssignments.size +
                    state.fleetFuelMetrics.size
            )
            EnterpriseModuleKey.M19_SMART_IOT -> EncodedModuleSnapshot(
                key = key,
                payloadJson = m19Adapter.toJson(
                    M19Payload(
                        buildingFloorZones = state.buildingFloorZones,
                        hvacClimateZones = state.hvacClimateZones,
                        smartLightingSchedules = state.smartLightingSchedules,
                        iotMaintenanceAlerts = state.iotMaintenanceAlerts,
                        bmsEcoModeEnabled = state.bmsEcoModeEnabled
                    )
                ),
                recordCount = state.buildingFloorZones.size + state.hvacClimateZones.size +
                    state.smartLightingSchedules.size + state.iotMaintenanceAlerts.size
            )
        }
    }

    fun applyModulePayload(
        key: EnterpriseModuleKey,
        state: SmartOfficeUiState,
        payloadJson: String
    ): SmartOfficeUiState {
        return runCatching {
            when (key) {
                EnterpriseModuleKey.M01_EXEC_GOV -> m01Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        boardMeetings = p.boardMeetings.ifEmpty { state.boardMeetings },
                        corporateResolutions = p.corporateResolutions.ifEmpty { state.corporateResolutions },
                        executiveReports = p.executiveReports.ifEmpty { state.executiveReports },
                        announcements = p.announcements.ifEmpty { state.announcements }
                    )
                } ?: state
                EnterpriseModuleKey.M02_PPM_ORG -> m02Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        projectCharters = p.projectCharters.ifEmpty { state.projectCharters },
                        projectMilestones = p.projectMilestones.ifEmpty { state.projectMilestones },
                        resourceAllocations = p.resourceAllocations.ifEmpty { state.resourceAllocations }
                    )
                } ?: state
                EnterpriseModuleKey.M03_FIN_MGMT -> m03Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        capexProposals = p.capexProposals.ifEmpty { state.capexProposals },
                        opexCostCenters = p.opexCostCenters.ifEmpty { state.opexCostCenters },
                        cashFlowPeriods = p.cashFlowPeriods.ifEmpty { state.cashFlowPeriods },
                        cashFlowScenario = p.cashFlowScenario.ifBlank { state.cashFlowScenario },
                        ledgerAuditEntries = p.ledgerAuditEntries.ifEmpty { state.ledgerAuditEntries }
                    )
                } ?: state
                EnterpriseModuleKey.M04_ATTENDANCE -> m04Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        attendanceRecords = p.attendanceRecords.ifEmpty { state.attendanceRecords },
                        zktecoAdapterMode = p.zktecoAdapterMode.ifBlank { state.zktecoAdapterMode },
                        zktecoLastSyncLabel = p.zktecoLastSyncLabel.ifBlank { state.zktecoLastSyncLabel },
                        zktecoSyncedCount = p.zktecoSyncedCount,
                        zktecoDuplicatesSkipped = p.zktecoDuplicatesSkipped
                    )
                } ?: state
                EnterpriseModuleKey.M05_LEAVE_HR -> m05Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        leaveRequests = p.leaveRequests.ifEmpty { state.leaveRequests },
                        leaveBalances = p.leaveBalances.ifEmpty { state.leaveBalances },
                        overtimeRequests = p.overtimeRequests.ifEmpty { state.overtimeRequests },
                        performanceEvals = p.performanceEvals.ifEmpty { state.performanceEvals }
                    )
                } ?: state
                EnterpriseModuleKey.M06_PAYROLL -> m06Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        salaryStructures = p.salaryStructures.ifEmpty { state.salaryStructures },
                        payrollComponents = p.payrollComponents.ifEmpty { state.payrollComponents },
                        payslips = p.payslips.ifEmpty { state.payslips },
                        payrollCycleStatus = p.payrollCycleStatus.ifBlank { state.payrollCycleStatus }
                    )
                } ?: state
                EnterpriseModuleKey.M07_EOFFICE -> m07Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        documents = p.documents.ifEmpty { state.documents },
                        archivedDocuments = p.archivedDocuments.ifEmpty { state.archivedDocuments }
                    )
                } ?: state
                EnterpriseModuleKey.M08_WORKFLOW -> m08Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        workflowTemplates = p.workflowTemplates.ifEmpty { state.workflowTemplates },
                        approvals = p.approvals.ifEmpty { state.approvals }
                    )
                } ?: state
                EnterpriseModuleKey.M09_BUDGET_HSE -> m09Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        budgetLines = p.budgetLines.ifEmpty { state.budgetLines },
                        budgetReservations = p.budgetReservations.ifEmpty { state.budgetReservations },
                        hseIncidents = p.hseIncidents.ifEmpty { state.hseIncidents },
                        hseAudits = p.hseAudits.ifEmpty { state.hseAudits },
                        hseCompliance = p.hseCompliance.ifEmpty { state.hseCompliance },
                        hseProtocols = p.hseProtocols.ifEmpty { state.hseProtocols },
                        hseDaysWithoutLti = p.hseDaysWithoutLti
                    )
                } ?: state
                EnterpriseModuleKey.M10_PROC_ESG -> m10Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        procurements = p.procurements.ifEmpty { state.procurements },
                        supplierQuotes = p.supplierQuotes.ifEmpty { state.supplierQuotes },
                        purchaseOrders = p.purchaseOrders.ifEmpty { state.purchaseOrders },
                        vendors = p.vendors.ifEmpty { state.vendors },
                        tenders = p.tenders.ifEmpty { state.tenders },
                        vendorContracts = p.vendorContracts.ifEmpty { state.vendorContracts },
                        smartMeters = p.smartMeters.ifEmpty { state.smartMeters },
                        carbonRecords = p.carbonRecords.ifEmpty { state.carbonRecords },
                        energyAudits = p.energyAudits.ifEmpty { state.energyAudits },
                        esgPillars = p.esgPillars.ifEmpty { state.esgPillars },
                        esgRenewableSharePct = p.esgRenewableSharePct
                    )
                } ?: state
                EnterpriseModuleKey.M11_FLEET -> m11Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        vehicles = p.vehicles.ifEmpty { state.vehicles },
                        fleetTrips = p.fleetTrips.ifEmpty { state.fleetTrips },
                        fuelLogs = p.fuelLogs.ifEmpty { state.fuelLogs },
                        maintenanceRecords = p.maintenanceRecords.ifEmpty { state.maintenanceRecords },
                        fleetDrivers = p.fleetDrivers.ifEmpty { state.fleetDrivers },
                        fleetGpsUnits = p.fleetGpsUnits.ifEmpty { state.fleetGpsUnits }
                    )
                } ?: state
                EnterpriseModuleKey.M12_MEETINGS_LEGAL -> m12Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        meetings = p.meetings.ifEmpty { state.meetings },
                        meetingRooms = p.meetingRooms.ifEmpty { state.meetingRooms },
                        equipmentResources = p.equipmentResources.ifEmpty { state.equipmentResources },
                        equipmentReservations = p.equipmentReservations.ifEmpty { state.equipmentReservations },
                        visitorPasses = p.visitorPasses.ifEmpty { state.visitorPasses },
                        hotDesks = p.hotDesks.ifEmpty { state.hotDesks },
                        cafeteriaMenu = p.cafeteriaMenu.ifEmpty { state.cafeteriaMenu },
                        cafeteriaOrders = p.cafeteriaOrders.ifEmpty { state.cafeteriaOrders },
                        legalContracts = p.legalContracts.ifEmpty { state.legalContracts },
                        regulatoryFilings = p.regulatoryFilings.ifEmpty { state.regulatoryFilings },
                        litigationCases = p.litigationCases.ifEmpty { state.litigationCases },
                        complianceChecklists = p.complianceChecklists.ifEmpty { state.complianceChecklists }
                    )
                } ?: state
                EnterpriseModuleKey.M13_ASSETS_ERM -> m13Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        assets = p.assets.ifEmpty { state.assets },
                        assetAssignments = p.assetAssignments.ifEmpty { state.assetAssignments },
                        depreciationLogs = p.depreciationLogs.ifEmpty { state.depreciationLogs },
                        assetQrAuditLogs = p.assetQrAuditLogs.ifEmpty { state.assetQrAuditLogs },
                        warehouseStock = p.warehouseStock.ifEmpty { state.warehouseStock },
                        enterpriseRisks = p.enterpriseRisks.ifEmpty { state.enterpriseRisks },
                        riskMitigationPlans = p.riskMitigationPlans.ifEmpty { state.riskMitigationPlans },
                        riskKriMonitors = p.riskKriMonitors.ifEmpty { state.riskKriMonitors }
                    )
                } ?: state
                EnterpriseModuleKey.M14_TASKS_CYBER -> m14Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        tasks = p.tasks.ifEmpty { state.tasks },
                        itInfraAssets = p.itInfraAssets.ifEmpty { state.itInfraAssets },
                        vulnerabilityAlerts = p.vulnerabilityAlerts.ifEmpty { state.vulnerabilityAlerts },
                        accessControlLogs = p.accessControlLogs.ifEmpty { state.accessControlLogs },
                        cyberIncidentTickets = p.cyberIncidentTickets.ifEmpty { state.cyberIncidentTickets },
                        lastCyberScanLabel = p.lastCyberScanLabel.ifBlank { state.lastCyberScanLabel }
                    )
                } ?: state
                EnterpriseModuleKey.M15_HR_NOTIF -> m15Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        employees = p.employees.ifEmpty { state.employees },
                        staffShifts = p.staffShifts.ifEmpty { state.staffShifts },
                        notifications = p.notifications.ifEmpty { state.notifications },
                        excelImportCountSimulated = p.excelImportCountSimulated
                    )
                } ?: state
                EnterpriseModuleKey.M16_SUPPLY_CHAIN -> m16Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        supplierDeliveries = p.supplierDeliveries.ifEmpty { state.supplierDeliveries },
                        warehouseFlows = p.warehouseFlows.ifEmpty { state.warehouseFlows },
                        logisticsDispatches = p.logisticsDispatches.ifEmpty { state.logisticsDispatches },
                        inventoryTurnovers = p.inventoryTurnovers.ifEmpty { state.inventoryTurnovers }
                    )
                } ?: state
                EnterpriseModuleKey.M17_ASSET_INTEL -> m17Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        predictiveForecasts = p.predictiveForecasts.ifEmpty { state.predictiveForecasts },
                        assetUtilizations = p.assetUtilizations.ifEmpty { state.assetUtilizations },
                        assetLifecycleCurves = p.assetLifecycleCurves.ifEmpty { state.assetLifecycleCurves },
                        assetAutoAuditLogs = p.assetAutoAuditLogs.ifEmpty { state.assetAutoAuditLogs },
                        aiSuggestions = p.aiSuggestions.ifEmpty { state.aiSuggestions }
                    )
                } ?: state
                EnterpriseModuleKey.M18_FLEET_AI -> m18Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        fleetPredictiveRoutes = p.fleetPredictiveRoutes.ifEmpty { state.fleetPredictiveRoutes },
                        autoDispatchAssignments = p.autoDispatchAssignments.ifEmpty { state.autoDispatchAssignments },
                        fleetFuelMetrics = p.fleetFuelMetrics.ifEmpty { state.fleetFuelMetrics },
                        fleetAutoPilotEnabled = p.fleetAutoPilotEnabled
                    )
                } ?: state
                EnterpriseModuleKey.M19_SMART_IOT -> m19Adapter.fromJson(payloadJson)?.let { p ->
                    state.copy(
                        buildingFloorZones = p.buildingFloorZones.ifEmpty { state.buildingFloorZones },
                        hvacClimateZones = p.hvacClimateZones.ifEmpty { state.hvacClimateZones },
                        smartLightingSchedules = p.smartLightingSchedules.ifEmpty { state.smartLightingSchedules },
                        iotMaintenanceAlerts = p.iotMaintenanceAlerts.ifEmpty { state.iotMaintenanceAlerts },
                        bmsEcoModeEnabled = p.bmsEcoModeEnabled
                    )
                } ?: state
            }
        }.getOrDefault(state)
    }
}
