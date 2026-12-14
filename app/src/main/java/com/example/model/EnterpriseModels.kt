package com.example.model

import androidx.compose.ui.graphics.vector.ImageVector

enum class AppLanguage(val code: String, val label: String) {
    EN("EN", "English"),
    LO("LO", "ລາວ")
}

data class BiText(val en: String, val lo: String) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.LO) lo else en
}

enum class WorkspaceMode {
    PROTOTYPE,
    BLUEPRINT
}

enum class RbacRole(
    val id: String,
    val title: BiText,
    val defaultScope: DataScope,
    val departmentDemo: String,
    val userDemoName: String
) {
    SUPER_ADMIN(
        "super_admin",
        BiText("Super Administrator", "ຜູ້ບໍລິຫານລະບົບສູງສຸດ"),
        DataScope.SYSTEM,
        "IT & Digital Transformation",
        "Souksavanh Phommachanh (DEMO)"
    ),
    SYSTEM_ADMIN(
        "system_admin",
        BiText("System Administrator", "ຜູ້ດູແລລະບົບ"),
        DataScope.SYSTEM,
        "IT & Digital Transformation",
        "Khamla Vongphachanh (DEMO)"
    ),
    EXECUTIVE(
        "executive",
        BiText("Executive / Management", "ຄະນະບໍລິຫານ / ຜູ້ອຳນວຍການ"),
        DataScope.ORGANIZATION,
        "Executive Board Office",
        "Dr. Bounmy Sengsavang (DEMO)"
    ),
    DEPT_HEAD(
        "dept_head",
        BiText("Department Head", "ຫົວໜ້າພະແນກ"),
        DataScope.DEPARTMENT,
        "Finance & Budget Department",
        "Sengdao Keomany (DEMO)"
    ),
    HR_OFFICER(
        "hr_officer",
        BiText("HR Officer", "ພະນັກງານບໍລິຫານບຸກຄະລາກອນ"),
        DataScope.ORGANIZATION,
        "HR & Administration",
        "Chanthala Sisouvong (DEMO)"
    ),
    FINANCE_OFFICER(
        "finance_officer",
        BiText("Finance / Budget Officer", "ພະນັກງານການເງິນ ແລະ ງົບປະມານ"),
        DataScope.ORGANIZATION,
        "Finance & Budget Department",
        "Vanhxay Luangpraseuth (DEMO)"
    ),
    PROCUREMENT_OFFICER(
        "procurement_officer",
        BiText("Procurement Officer", "ພະນັກງານຈັດຊື້-ຈັດຈ້າງ"),
        DataScope.ORGANIZATION,
        "Procurement & Logistics",
        "Phouthone Inthavong (DEMO)"
    ),
    FLEET_OFFICER(
        "fleet_officer",
        BiText("Fleet Officer", "ພະນັກງານຄຸ້ມຄອງຍານພາຫະນະ"),
        DataScope.ORGANIZATION,
        "Procurement & Logistics",
        "Somchai Xayavong (DEMO)"
    ),
    DOCUMENT_OFFICER(
        "document_officer",
        BiText("Document Officer", "ພະນັກງານສາລະບານ ແລະ ເອກະສານ"),
        DataScope.ORGANIZATION,
        "HR & Administration",
        "Noy Vilayphone (DEMO)"
    ),
    EMPLOYEE(
        "employee",
        BiText("Employee", "ພະນັກງານທົ່ວໄປ"),
        DataScope.OWN,
        "Operations & Investment",
        "Anousone Phengsavat (DEMO)"
    ),
    AUDITOR(
        "auditor",
        BiText("Auditor", "ຜູ້ກວດສອບພາຍໃນ"),
        DataScope.ORGANIZATION,
        "Internal Audit & Compliance",
        "Thongkham Douangmala (DEMO)"
    )
}

enum class DataScope(val code: String, val desc: BiText) {
    OWN("OWN", BiText("Own records only", "ຂໍ້ມູນຂອງຕົນເອງເທົ່ານັ້ນ")),
    DEPARTMENT("DEPARTMENT", BiText("Department isolated scope", "ຂອບເຂດພະແນກຂອງຕົນ")),
    ASSIGNED("ASSIGNED", BiText("Assigned items & tasks", "ລາຍການທີ່ໄດ້ຮັບມອບໝາຍ")),
    ORGANIZATION("ORGANIZATION", BiText("Organization-wide scope", "ທົ່ວອົງກອນ LHSE")),
    SYSTEM("SYSTEM", BiText("Full system & platform scope", "ທົ່ວລະບົບ ແລະ ການຕັ້ງຄ່າ"))
}

enum class PermissionType(val shortCode: String) {
    VIEW("V"),
    CREATE("C"),
    UPDATE("U"),
    DELETE("D"),
    APPROVE("A"),
    EXPORT("E"),
    MANAGE("M")
}

enum class WireframeRoute(
    val number: Int,
    val moduleNumber: Int,
    val sectionGroup: BiText,
    val title: BiText,
    val routeId: String
) {
    LOGIN(1, 0, BiText("Authentication", "ການຢືນຢັນຕົວຕົນ"), BiText("Login Page", "ໜ້າເຂົ້າສູ່ລະບົບ"), "wf_login"),
    MFA(2, 0, BiText("Authentication", "ການຢືນຢັນຕົວຕົນ"), BiText("MFA Verification", "ຢືນຢັນ 2 ຂັ້ນຕອນ (MFA)"), "wf_mfa"),
    MASTER_DASHBOARD(3, 1, BiText("Executive & Core", "ບໍລິຫານ ແລະ ຫຼັກ"), BiText("Master Dashboard", "ແດຊບອດຫຼັກອົງກອນ"), "wf_dashboard"),
    EA_AI_ARCHITECT(39, 1, BiText("Executive & Core", "ບໍລິຫານ ແລະ ຫຼັກ"), BiText("Enterprise Architecture AI", "AI ສະຖາປັດຕະຍະກຳອົງກອນ (EA)"), "wf_ea_ai_architect"),
    PHASE0_BLUEPRINT(37, 0, BiText("Executive & Core", "ບໍລິຫານ ແລະ ຫຼັກ"), BiText("Phase 0 Blueprint (A–R)", "ແຜນແມ່ບົດ Phase 0 (A–R)"), "wf_blueprint_ar"),
    EXECUTIVE_GOVERNANCE(30, 1, BiText("Executive & Core", "ບໍລິຫານ ແລະ ຫຼັກ"), BiText("Executive & Corporate Governance", "ບໍລິຫານລະດັບສູງ & ທຳມະພິບານ"), "wf_exec_gov"),
    PROJECT_PORTFOLIO(31, 2, BiText("Executive & Core", "ບໍລິຫານ ແລະ ຫຼັກ"), BiText("Project & Portfolio Management (PPM)", "ຄຸ້ມຄອງໂຄງການ & ພອດໂຟລິໂອ (PPM)"), "wf_ppm"),
    FINANCIAL_MANAGEMENT(32, 3, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Financial Management & Budgeting", "ຄຸ້ມຄອງການເງິນ & ງົບປະມານ"), "wf_fin_mgmt"),
    ORGANIZATION(4, 2, BiText("Executive & Core", "ບໍລິຫານ ແລະ ຫຼັກ"), BiText("Organization Management", "ໂຄງສ້າງອົງກອນ"), "wf_org"),
    EMPLOYEE_LIST(5, 3, BiText("People & HR", "ບຸກຄະລາກອນ"), BiText("Employee List", "ບັນຊີພະນັກງານ"), "wf_emp_list"),
    EMPLOYEE_PROFILE(6, 3, BiText("People & HR", "ບຸກຄະລາກອນ"), BiText("Employee Profile", "ປະຫວັດພະນັກງານ"), "wf_emp_profile"),
    ATTENDANCE(7, 4, BiText("People & HR", "ບຸກຄະລາກອນ"), BiText("Attendance Monitoring", "ຕິດຕາມການເຂົ້າ-ອອກວຽກ"), "wf_attendance"),
    LEAVE_HR(8, 5, BiText("People & HR", "ບຸກຄະລາກອນ"), BiText("Leave & HR Requests", "ການລາພັກ ແລະ HR"), "wf_leave"),
    PAYROLL(9, 6, BiText("People & HR", "ບຸກຄະລາກອນ"), BiText("Payroll Dashboard", "ບໍລິຫານເງິນເດືອນ"), "wf_payroll"),
    HR_PAYROLL_HUB(29, 15, BiText("People & HR", "ບຸກຄະລາກອນ"), BiText("HR & Payroll Management", "ບໍລິຫານບຸກຄະລາກອນ & ເງິນເດືອນ"), "wf_hr_payroll"),
    EOFFICE_REGISTRY(10, 7, BiText("E-Office & Workflow", "ຫ້ອງການດິຈິຕອນ"), BiText("E-Office Registry", "ທະບຽນເອກະສານ E-Office"), "wf_eoffice"),
    DOCUMENT_SIGNATURE(11, 7, BiText("E-Office & Workflow", "ຫ້ອງການດິຈິຕອນ"), BiText("Document & Signature", "ລາຍລະອຽດ ແລະ ລາຍເຊັນ"), "wf_doc_sign"),
    WORKFLOW_DESIGNER(12, 8, BiText("E-Office & Workflow", "ຫ້ອງການດິຈິຕອນ"), BiText("Workflow Designer", "ອອກແບບຂັ້ນຕອນອະນຸມັດ"), "wf_workflow"),
    APPROVAL_INBOX(13, 8, BiText("E-Office & Workflow", "ຫ້ອງການດິຈິຕອນ"), BiText("Approval Inbox", "ກ່ອງລໍຖ້າການອະນຸມັດ"), "wf_approvals"),
    BUDGET(14, 9, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Budget Dashboard", "ຄຸ້ມຄອງງົບປະມານ"), "wf_budget"),
    PROCUREMENT(15, 10, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Procurement Management", "ຈັດຊື້-ຈັດຈ້າງ"), "wf_procurement"),
    FLEET(16, 11, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Fleet Dashboard", "ຄຸ້ມຄອງຍານພາຫະນະ"), "wf_fleet"),
    MEETING_ROOMS(17, 12, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Meeting Room Calendar", "ຈອງຫ້ອງປະຊຸມ"), "wf_meetings"),
    ASSETS(18, 13, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Asset Registry", "ທະບຽນຊັບສິນ"), "wf_assets"),
    HSE_MANAGEMENT(24, 9, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Health, Safety & Environment (HSE)", "ຄວາມປອດໄພ, ສຸຂະພາບ & ສິ່ງແວດລ້ອມ (HSE)"), "wf_hse"),
    ESG_SUSTAINABILITY(25, 10, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Energy, Sustainability & ESG", "ພະລັງງານ, ຄວາມຍືນຍົງ & ESG"), "wf_esg"),
    SUPPLY_CHAIN_LOGISTICS(33, 16, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Supply Chain & Logistics", "ຕ່ອງໂສ້ການສະໜອງ & ໂລຈິສຕິກ"), "wf_supply_chain"),
    FLEET_AI_DISPATCH(36, 18, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Enterprise Fleet AI & Dispatch", "AI ຍານພາຫະນະ & ຈັດສົ່ງອັດຕະໂນມັດ"), "wf_fleet_ai"),
    SMART_BUILDING_IOT(35, 19, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Smart Building IoT Integration", "ລະບົບອາຄານອັດສະລິຍະ IoT"), "wf_smart_bldg"),
    TASKS_PROJECTS(19, 14, BiText("Collaboration & Intelligence", "ການຮ່ວມມື ແລະ ວິເຄາະ"), BiText("Tasks & Projects", "ວຽກງານ ແລະ ໂຄງການ"), "wf_tasks"),
    REPORTS(20, 16, BiText("Collaboration & Intelligence", "ການຮ່ວມມື ແລະ ວິເຄາະ"), BiText("Reports & Analytics", "ລາຍງານ ແລະ ວິເຄາະ"), "wf_reports"),
    ASSET_INTELLIGENCE(34, 17, BiText("Collaboration & Intelligence", "ການຮ່ວມມື ແລະ ວິເຄາະ"), BiText("Asset Intelligence & Analytics", "ວິເຄາະອັດສະລິຍະຊັບສິນ"), "wf_asset_intel"),
    AI_ASSISTANT(21, 17, BiText("Collaboration & Intelligence", "ການຮ່ວມມື ແລະ ວິເຄາະ"), BiText("AI Assistant & Quality", "ຜູ້ຊ່ວຍ AI ແລະ ຄຸນນະພາບຂໍ້ມູນ"), "wf_ai"),
    SECURITY_RBAC(22, 18, BiText("Governance & Admin", "ຄວາມປອດໄພ ແລະ ລະບົບ"), BiText("Users, RBAC & Audit", "ຜູ້ໃຊ້, ສິດທິ ແລະ ກວດສອບ"), "wf_security"),
    LEGAL_COMPLIANCE(26, 12, BiText("Governance & Admin", "ຄວາມປອດໄພ ແລະ ລະບົບ"), BiText("Legal & Regulatory Compliance", "ກົດໝາຍ & ການປະຕິບັດຕາມລະບຽບ"), "wf_legal"),
    ENTERPRISE_RISK(27, 13, BiText("Governance & Admin", "ຄວາມປອດໄພ ແລະ ລະບົບ"), BiText("Enterprise Risk Management (ERM)", "ບໍລິຫານຄວາມສ່ຽງອົງກອນ (ERM)"), "wf_erm"),
    IT_CYBER_OPS(28, 14, BiText("Governance & Admin", "ຄວາມປອດໄພ ແລະ ລະບົບ"), BiText("IT & Cyber Security Ops (SOC)", "ປະຕິບັດການ IT & ຄວາມປອດໄພໄຊເບີ"), "wf_it_cyber"),
    CLOUD_AUDIT_LOGS(38, 18, BiText("Governance & Admin", "ຄວາມປອດໄພ ແລະ ລະບົບ"), BiText("Centralized Cloud Audit Log", "ບັນທຶກກວດສອບ Cloud ລວມສູນ"), "wf_cloud_audit_logs"),
    SYSTEM_ADMIN(23, 19, BiText("Governance & Admin", "ຄວາມປອດໄພ ແລະ ລະບົບ"), BiText("System Administration", "ຕັ້ງຄ່າລະບົບຫຼັກ"), "wf_sysadmin")
}

enum class DeliverableId(
    val code: String,
    val title: BiText,
    val category: BiText
) {
    A_SRS("A", BiText("System Requirements Spec (SRS)", "ຂໍ້ກຳນົດລະບົບ (SRS)"), BiText("Requirements", "ຄວາມຕ້ອງການ")),
    B_BRD("B", BiText("Business Requirements Doc (BRD)", "ຂໍ້ກຳນົດທຸລະກິດ (BRD)"), BiText("Requirements", "ຄວາມຕ້ອງການ")),
    C_ARCH("C", BiText("System Architecture", "ສະຖາປັດຕະຍະກຳລະບົບ"), BiText("Architecture", "ສະຖາປັດຕະຍະກຳ")),
    D_ERD("D", BiText("Complete Logical Database ERD", "ແຜນຜັງຖານຂໍ້ມູນ (ERD)"), BiText("Database", "ຖານຂໍ້ມູນ")),
    E_SCHEMA("E", BiText("Physical PostgreSQL Schema", "ສະຄີມາ PostgreSQL ຈິງ"), BiText("Database", "ຖານຂໍ້ມູນ")),
    F_DICT("F", BiText("Data Dictionary (16 Domains)", "ວັດຈະນານຸກົມຂໍ້ມູນ"), BiText("Database", "ຖານຂໍ້ມູນ")),
    G_API("G", BiText("REST API Architecture (/api/v1)", "ສະຖາປັດຕະຍະກຳ API"), BiText("API & UX", "API ແລະ UX")),
    H_OPENAPI("H", BiText("OpenAPI 3.1 Specification", "ຂໍ້ກຳນົດ OpenAPI 3.1"), BiText("API & UX", "API ແລະ UX")),
    I_SITEMAP("I", BiText("UX/UI Sitemap (19 Modules)", "ແຜນຜັງໜ້າຈໍ UX/UI"), BiText("API & UX", "API ແລະ UX")),
    J_WIREFRAMES("J", BiText("UX/UI Wireframe & SweetAlert2 Spec", "ແບບຈຳລອງໜ້າຈໍ 23 ໜ້າ"), BiText("API & UX", "API ແລະ UX")),
    K_RBAC("K", BiText("RBAC Permission Matrix (19×11)", "ຕາຕະລາງສິດທິ RBAC"), BiText("Governance", "ການກຳກັບດູແລ")),
    L_SCOPE("L", BiText("Department Data Scope Matrix", "ຂອບເຂດຂໍ້ມູນຕາມພະແນກ"), BiText("Governance", "ການກຳກັບດູແລ")),
    M_WORKFLOW("M", BiText("Central Workflow Architecture", "ສະຖາປັດຕະຍະກຳ Workflow"), BiText("Governance", "ການກຳກັບດູແລ")),
    N_SECURITY("N", BiText("Enterprise Security Architecture", "ຄວາມປອດໄພລະດັບອົງກອນ"), BiText("Governance", "ການກຳກັບດູແລ")),
    O_INTEGRATION("O", BiText("Integration & ZKTeco K50 Adapter", "ການເຊື່ອມຕໍ່ & ZKTeco K50"), BiText("Operations", "ການປະຕິບັດງານ")),
    P_DEPLOYMENT("P", BiText("Cloud Deployment Architecture", "ສະຖາປັດຕະຍະກຳ Cloud"), BiText("Operations", "ການປະຕິບັດງານ")),
    Q_TESTING("Q", BiText("Enterprise Testing Strategy", "ຍຸດທະສາດການທົດສອບ"), BiText("Operations", "ການປະຕິບັດງານ")),
    R_ROADMAP("R", BiText("Phase Development Roadmap", "ແຜນການພັດທະນາແຕ່ລະໄລຍະ"), BiText("Operations", "ການປະຕິບັດງານ"))
}

enum class SweetAlertType {
    SUCCESS,
    ERROR,
    WARNING,
    CONFIRMATION,
    APPROVAL,
    REJECTION,
    RETURN_CORRECTION,
    DELETE_CONFIRM
}

data class SweetAlertState(
    val type: SweetAlertType,
    val title: BiText,
    val message: BiText,
    val confirmLabel: BiText = BiText("Confirm", "ຢືນຢັນ"),
    val cancelLabel: BiText? = BiText("Cancel", "ຍົກເລີກ"),
    val requireComment: Boolean = false,
    val commentPlaceholder: BiText = BiText("Enter official remark / reason...", "ປ້ອນເຫດຜົນ ຫຼື ຄຳເຫັນ..."),
    val onConfirm: (String) -> Unit = {}
)

// Blueprint technical specification structures
data class BlueprintSection(
    val heading: String,
    val summary: String,
    val bullets: List<String> = emptyList(),
    val codeBlock: String? = null,
    val codeLanguage: String? = null
)

data class BlueprintDeliverable(
    val id: DeliverableId,
    val version: String,
    val executiveSummary: BiText,
    val sections: List<BlueprintSection>
)

data class DatabaseTableSpec(
    val domainNumber: Int,
    val domainName: String,
    val tableName: String,
    val purpose: String,
    val columns: List<ColumnSpec>,
    val indexes: List<String>,
    val relationships: List<String>
)

data class ColumnSpec(
    val name: String,
    val dataType: String,
    val keyConstraint: String,
    val nullable: Boolean,
    val defaultVal: String
)

data class ApiEndpointSpec(
    val moduleNumber: Int,
    val moduleName: String,
    val method: String,
    val path: String,
    val description: String,
    val permission: String,
    val scope: String,
    val requestSummary: String,
    val responseSummary: String,
    val errorCodes: String
)

data class RbacMatrixEntry(
    val moduleNumber: Int,
    val moduleName: String,
    val rolePermissions: Map<RbacRole, String>,
    val confidentialityNote: String
)

// Interactive DEMO DATA domain models (clearly marked DEMO DATA)
data class DemoDepartment(
    val id: String,
    val code: String,
    val nameEn: String,
    val nameLo: String,
    val headName: String,
    val costCenter: String,
    val demoStaffCount: Int,
    val budgetAllocatedMlak: Double
)

data class DemoEmployee(
    val id: String,
    val empCode: String,
    val fullNameEn: String,
    val fullNameLo: String,
    val departmentCode: String,
    val position: String,
    val email: String,
    val phone: String,
    val status: String,
    val zkDevicePin: String,
    val hireDate: String
)

data class DemoAttendanceRecord(
    val id: String,
    val empCode: String,
    val empName: String,
    val departmentCode: String,
    val source: String, // "GPS Mobile/Web" or "ZKTeco K50 Adapter"
    val checkIn: String,
    val checkOut: String,
    val status: String, // "On Time", "Late", "Early Out", "Overtime"
    val distanceMeters: Double?
)

data class DemoLeaveRequest(
    val id: String,
    val empName: String,
    val departmentCode: String,
    val leaveType: String,
    val dateRange: String,
    val days: Double,
    val status: String,
    val approverStep: String
)

data class DemoDocument(
    val id: String,
    val docNumber: String,
    val direction: String, // Incoming, Outgoing, Internal
    val title: String,
    val departmentCode: String,
    val classification: String,
    val version: String,
    val status: String,
    val signatureType: String, // Electronic, Digital PKI, Unsigned
    val qrHash: String,
    val counterparty: String = "LHSE Internal Office",
    val registeredDate: String = "06 Dec 2026",
    val signedBy: String? = null,
    val stampApplied: Boolean = false,
    val sha256Digest: String = "8f4a91c2d7e0b3a6...41e9",
    val versionNotes: List<String> = listOf("v1.0 • Registered in LHSE E-Office")
)

data class DemoApprovalItem(
    val id: String,
    val refCode: String,
    val moduleName: String,
    val title: String,
    val requester: String,
    val departmentCode: String,
    val routingMode: String, // "Sequential", "Parallel (ALL)", "Parallel (ANY)"
    val currentStep: String,
    val amountLabel: String?,
    val status: String, // Pending, Approved, Rejected, Returned
    val history: List<String>
)

data class DemoBudgetLine(
    val id: String,
    val departmentCode: String,
    val category: String,
    val approvedMlak: Double,
    val allocatedMlak: Double,
    val reservedMlak: Double,
    val actualMlak: Double
) {
    val remainingMlak: Double get() = (allocatedMlak - reservedMlak - actualMlak).coerceAtLeast(0.0)
    val utilizationPct: Float get() = if (allocatedMlak > 0) ((reservedMlak + actualMlak) / allocatedMlak).toFloat().coerceIn(0f, 1f) else 0f
}

data class DemoProcurementReq(
    val id: String,
    val prNumber: String,
    val title: String,
    val departmentCode: String,
    val estimatedMlak: Double,
    val stage: String, // Requisition, RFQ, Comparison, PO Issued, Goods Receipt
    val budgetReserved: Boolean,
    val supplierSelected: String
)

data class DemoVehicle(
    val id: String,
    val plate: String,
    val model: String,
    val driver: String,
    val status: String, // Available, On Trip, Maintenance
    val mileageKm: Int,
    val insuranceExpiry: String,
    val vehicleType: String = "Executive SUV",
    val fuelType: String = "Diesel",
    val seats: Int = 7,
    val departmentCode: String = "PRC-FLT",
    val nextServiceKm: Int = mileageKm + 5000,
    val fuelLevelPct: Int = 80
) {
    val kmToService: Int get() = (nextServiceKm - mileageKm).coerceAtLeast(0)
}

data class DemoMeetingBooking(
    val id: String,
    val roomName: String,
    val title: String,
    val organizer: String,
    val timeSlot: String,
    val attendees: Int,
    val status: String,
    val qrCheckedIn: Boolean,
    val dateLabel: String = "2026-12-08",
    val startHour: Int = 9,
    val endHour: Int = 11,
    val departmentCode: String = "EXEC",
    val equipmentReserved: List<String> = emptyList(),
    val cateringRequested: Boolean = false,
    val qrToken: String = "QR-MTG-DEMO"
)

data class DemoAssetItem(
    val id: String,
    val assetTag: String,
    val name: String,
    val category: String,
    val assignedTo: String,
    val departmentCode: String,
    val bookValueMlak: Double,
    val status: String,
    val purchaseCostMlak: Double = bookValueMlak,
    val usefulLifeYears: Int = 5,
    val accumulatedDepMlak: Double = 0.0,
    val acquisitionDate: String = "2024-06-15",
    val location: String = "LHSE HQ Vientiane",
    val serialNumber: String = "SN-LHSE-DEMO",
    val tags: List<String> = listOf("Capitalized")
) {
    val monthlyDepMlak: Double
        get() = if (usefulLifeYears > 0) purchaseCostMlak / (usefulLifeYears * 12.0) else 0.0
    val bookValueRatio: Float
        get() = if (purchaseCostMlak > 0.0) (bookValueMlak / purchaseCostMlak).toFloat().coerceIn(0f, 1f) else 0f
}

data class DemoProjectTask(
    val id: String,
    val projectCode: String,
    val title: String,
    val owner: String,
    val departmentCode: String,
    val milestone: String,
    val progress: Float,
    val status: String
)

data class DemoAiSuggestion(
    val id: String,
    val category: String, // Duplicate Detection, Data Quality, Document Summary, Budget Anomaly
    val moduleSource: String,
    val title: String,
    val detail: String,
    val confidencePct: Int,
    val reviewStatus: String // Advisory Only, Reviewed by Officer, Dismissed
)

data class DemoAuditLog(
    val id: String,
    val timestamp: String,
    val actor: String,
    val role: String,
    val action: String,
    val target: String,
    val scopeCheck: String
)

data class DemoNotification(
    val id: String,
    val title: String,
    val body: String,
    val channel: String, // System, Approval, Email
    val timestamp: String,
    val unread: Boolean
)

data class DemoLeaveBalance(
    val code: String,
    val nameEn: String,
    val nameLo: String,
    val entitledDays: Double,
    val usedDays: Double,
    val pendingDays: Double
) {
    val remainingDays: Double get() = (entitledDays - usedDays - pendingDays).coerceAtLeast(0.0)
    val usedFraction: Float get() = if (entitledDays > 0) (usedDays / entitledDays).toFloat().coerceIn(0f, 1f) else 0f
    val committedFraction: Float get() = if (entitledDays > 0) ((usedDays + pendingDays) / entitledDays).toFloat().coerceIn(0f, 1f) else 0f
}

data class DemoOvertimeRequest(
    val id: String,
    val refCode: String,
    val empName: String,
    val departmentCode: String,
    val workDate: String,
    val timeRange: String,
    val hours: Double,
    val rateLabel: String, // "1.5x Weekday" or "2.0x Weekend/Holiday"
    val reason: String,
    val status: String,
    val approverStep: String
)

data class DemoPerformanceEval(
    val id: String,
    val empCode: String,
    val empName: String,
    val departmentCode: String,
    val period: String,
    val kpiScore: Int,          // Weight 50%
    val competencyScore: Int,   // Weight 30%
    val attendanceScore: Int,   // Weight 20%
    val finalScore: Double,
    val ratingBand: String,
    val status: String,
    val reviewerNote: String
)

enum class PayrollComponentCategory {
    ALLOWANCE,
    DEDUCTION
}

data class DemoSalaryStructure(
    val id: String,
    val gradeCode: String,
    val bandTitleEn: String,
    val bandTitleLo: String,
    val linkedPositions: String,
    val minBaseMlak: Double,
    val midBaseMlak: Double,
    val maxBaseMlak: Double,
    val positionAllowancePct: Double,
    val statutoryLssEligible: Boolean
)

data class DemoPayrollComponent(
    val id: String,
    val code: String,
    val nameEn: String,
    val nameLo: String,
    val category: PayrollComponentCategory,
    val calculationRule: String, // e.g. "Fixed 1.2M LAK", "5.5% (Statutory Cap)", "Module 04/05 Sync"
    val defaultAmountMlak: Double,
    val taxable: Boolean,
    val sourceModule: String,
    val active: Boolean = true
)

data class DemoPayslipLine(
    val labelEn: String,
    val labelLo: String,
    val amountMlak: Double,
    val note: String = ""
)

data class DemoPayslip(
    val id: String,
    val slipNumber: String,
    val period: String, // e.g. "2026-12", "2026-11"
    val empId: String,
    val empCode: String,
    val empNameEn: String,
    val empNameLo: String,
    val departmentCode: String,
    val costCenter: String,
    val position: String,
    val gradeCode: String,
    val bankAccountMasked: String,
    val baseSalaryMlak: Double,
    val allowances: List<DemoPayslipLine>,
    val deductions: List<DemoPayslipLine>,
    val status: String, // "Calculated", "Pending Approval", "Paid"
    val qrVerificationHash: String
) {
    val totalAllowancesMlak: Double get() = allowances.sumOf { it.amountMlak }
    val grossPayMlak: Double get() = baseSalaryMlak + totalAllowancesMlak
    val totalDeductionsMlak: Double get() = deductions.sumOf { it.amountMlak }
    val netPayMlak: Double get() = (grossPayMlak - totalDeductionsMlak).coerceAtLeast(0.0)
}

data class DemoBudgetReservation(
    val id: String,
    val refCode: String,
    val budgetLineId: String,
    val departmentCode: String,
    val purpose: String,
    val amountMlak: Double,
    val status: String, // "Reserved (Locked)", "Committed Actual", "Released"
    val createdBy: String,
    val createdAt: String
)

data class DemoSupplierQuote(
    val id: String,
    val prNumber: String,
    val supplierName: String,
    val quoteRef: String,
    val quotedMlak: Double,
    val deliveryDays: Int,
    val warrantyMonths: Int,
    val technicalScore: Int,   // 0..100 (Weight 60%)
    val commercialScore: Int,  // 0..100 (Weight 40%)
    val compliancePassed: Boolean = true,
    val selected: Boolean = false
) {
    val weightedScore: Double get() = (technicalScore * 0.60) + (commercialScore * 0.40)
}

data class DemoPurchaseOrder(
    val id: String,
    val poNumber: String,
    val prNumber: String,
    val supplierName: String,
    val departmentCode: String,
    val title: String,
    val amountMlak: Double,
    val budgetLockRef: String,
    val deliveryDeadline: String,
    val status: String, // "Pending Approval", "PO Issued", "Goods Received"
    val goodsReceiptNote: String? = null
)

data class DemoAssetAssignmentLog(
    val id: String,
    val assetTag: String,
    val assetName: String,
    val fromCustodian: String,
    val toCustodian: String,
    val departmentCode: String,
    val location: String,
    val transferDate: String,
    val status: String, // "Active Custody", "Pending Handover", "Completed"
    val note: String
)

data class DemoDepreciationLog(
    val id: String,
    val period: String, // e.g. "2026-12", "2026-11"
    val assetTag: String,
    val assetName: String,
    val method: String, // "Straight-Line"
    val monthlyExpenseMlak: Double,
    val accumulatedMlak: Double,
    val closingBookValueMlak: Double,
    val postedBy: String
)

data class DemoMeetingRoom(
    val id: String,
    val name: String,
    val floor: String,
    val capacity: Int,
    val amenities: List<String>,
    val requiresExecApproval: Boolean = false,
    val status: String = "Available"
)

data class DemoEquipmentResource(
    val id: String,
    val code: String,
    val name: String,
    val category: String,
    val totalUnits: Int,
    val availableUnits: Int,
    val location: String,
    val status: String // "Available", "Low Stock", "Checked Out"
)

data class DemoEquipmentReservation(
    val id: String,
    val reservationCode: String,
    val equipmentCode: String,
    val equipmentName: String,
    val bookedBy: String,
    val departmentCode: String,
    val dateLabel: String,
    val timeSlot: String,
    val linkedRoom: String,
    val quantity: Int,
    val status: String // "Reserved", "Checked Out", "Returned"
)

data class DemoFleetTripBooking(
    val id: String,
    val tripCode: String,
    val vehicleId: String,
    val plate: String,
    val vehicleModel: String,
    val driver: String,
    val requester: String,
    val departmentCode: String,
    val destination: String,
    val dateLabel: String, // e.g. "2026-12-08"
    val timeSlot: String,  // e.g. "08:00 – 12:00"
    val startHour: Int,
    val endHour: Int,
    val estimatedKm: Int,
    val status: String // "Scheduled", "Dispatched", "Completed", "Cancelled"
)

data class DemoFuelLog(
    val id: String,
    val voucherCode: String,
    val vehicleId: String,
    val plate: String,
    val vehicleModel: String,
    val dateLabel: String,
    val liters: Double,
    val costMlak: Double,
    val odometerKm: Int,
    val station: String,
    val fuelType: String,
    val loggedBy: String
) {
    val kipPerLiter: Int
        get() = if (liters > 0.0) ((costMlak * 1_000_000.0) / liters).toInt() else 0
}

data class DemoMaintenanceRecord(
    val id: String,
    val workOrderCode: String,
    val vehicleId: String,
    val plate: String,
    val vehicleModel: String,
    val serviceType: String,
    val scheduledDate: String,
    val dueOdometerKm: Int,
    val estimatedCostMlak: Double,
    val workshop: String,
    val status: String, // "Scheduled", "In Service", "Completed"
    val notes: String
)

data class DemoWorkflowStep(
    val id: String,
    val stepOrder: Int,
    val title: String,
    val stepType: String, // "Sequential", "Parallel (ALL)", "Parallel (ANY)", "Final PKI Sign"
    val approverRoles: List<String>,
    val resolverStrategy: String, // "By Position + Department", "By Role", "Specific User"
    val slaHours: Int = 24,
    val allowReturn: Boolean = true,
    val requireSignature: Boolean = false
)

data class DemoWorkflowTemplate(
    val id: String,
    val code: String,
    val name: String,
    val moduleScope: String,
    val version: Int,
    val status: String, // "Active", "Draft"
    val inFlightInstances: Int,
    val steps: List<DemoWorkflowStep>
)

data class DemoCorporateAnnouncement(
    val id: String,
    val refCode: String,
    val category: String, // "Executive Directive", "Governance", "HR & Welfare", "IT & Security"
    val titleEn: String,
    val titleLo: String,
    val summaryEn: String,
    val summaryLo: String,
    val author: String,
    val departmentCode: String,
    val publishedAt: String,
    val priority: String, // "High", "Normal"
    val pinned: Boolean = false,
    val acknowledged: Boolean = false
)

data class DemoStaffShiftSchedule(
    val id: String,
    val empCode: String,
    val empName: String,
    val departmentCode: String,
    val zkDevicePin: String,
    val shiftName: String, // "Standard Office", "Early Operations", "IT Standby", "Executive Fleet"
    val timeWindow: String, // e.g. "08:00 – 17:00"
    val workDays: String,   // e.g. "Mon–Fri", "Mon–Sat"
    val graceMinutes: Int = 15,
    val status: String = "Active" // "Active", "Rotation", "On Leave"
)

data class DemoVendor(
    val id: String,
    val vendorCode: String,
    val name: String,
    val category: String, // "IT & Infrastructure", "Fleet & Auto", "Office & Facilities", "Advisory & Audit"
    val taxId: String,
    val contactPerson: String,
    val email: String,
    val phone: String,
    val complianceScore: Int, // 0..100
    val activeContractsCount: Int,
    val status: String // "Preferred", "Approved", "Under Review", "Suspended"
)

data class DemoTenderNotice(
    val id: String,
    val tenderCode: String,
    val title: String,
    val linkedPrNumber: String,
    val departmentCode: String,
    val procurementMethod: String, // "Open Competitive Bidding", "Selective 3-Bid RFQ", "Direct Contracting"
    val ceilingMlak: Double,
    val closingDate: String,
    val bidsReceived: Int,
    val techWeightPct: Int = 60,
    val commercialWeightPct: Int = 40,
    val stage: String, // "Published", "Sealed Bids Open", "Technical Eval", "Awarded"
    val awardedVendor: String? = null
)

data class DemoVendorContract(
    val id: String,
    val contractNumber: String,
    val title: String,
    val vendorName: String,
    val departmentCode: String,
    val linkedRef: String, // Tender or PO reference
    val valueMlak: Double,
    val disbursedMlak: Double,
    val startDate: String,
    val endDate: String,
    val renewalNoticeDays: Int,
    val milestonesCompleted: Int,
    val totalMilestones: Int,
    val status: String // "Active", "Expiring Soon", "Pending Sign", "Completed"
) {
    val disbursedRatio: Float
        get() = if (valueMlak > 0.0) (disbursedMlak / valueMlak).toFloat().coerceIn(0f, 1f) else 0f
}

data class DemoArchivedDocument(
    val id: String,
    val archiveCode: String,
    val docNumber: String,
    val title: String,
    val departmentCode: String,
    val classification: String,
    val finalVersion: String,
    val retentionPolicy: String, // "Permanent Charter", "10-Year State Audit", "5-Year Operational"
    val retentionUntil: String,
    val archivedDate: String,
    val archivedBy: String,
    val sha256Checksum: String,
    val encryptionStandard: String = "AES-256-GCM + WORM Lock",
    val legalHold: Boolean = false
)

data class DemoAssetQrAuditLog(
    val id: String,
    val auditCode: String,
    val assetTag: String,
    val assetName: String,
    val departmentCode: String,
    val verifiedLocation: String,
    val condition: String, // "Verified OK", "Needs Service", "Relocated", "Missing"
    val auditedBy: String,
    val auditedAt: String,
    val notes: String
)

data class DemoWarehouseStockItem(
    val id: String,
    val skuCode: String,
    val name: String,
    val category: String, // "IT Consumables", "Office Supplies", "Fleet Spare Parts", "Safety & Facility"
    val warehouseBin: String,
    val unit: String,
    val quantityOnHand: Int,
    val reorderPoint: Int,
    val unitCostMlak: Double,
    val lastMovementNote: String
) {
    val isLowStock: Boolean get() = quantityOnHand <= reorderPoint
    val totalValueMlak: Double get() = quantityOnHand * unitCostMlak
}

data class DemoVisitorPass(
    val id: String,
    val passCode: String,
    val visitorName: String,
    val organization: String,
    val hostName: String,
    val departmentCode: String,
    val purpose: String,
    val visitWindow: String,
    val idDocSuffix: String,
    val qrBadgeToken: String,
    val status: String // "Pre-Registered", "Checked In", "Checked Out"
)

data class DemoHotDesk(
    val id: String,
    val deskCode: String,
    val floorZone: String, // "Floor 3 • Finance & Admin", "Floor 4 • Operations & IT", "Floor 5 • Executive Flex"
    val amenities: List<String>,
    val status: String, // "Available", "Booked", "Occupied"
    val bookedBy: String? = null,
    val timeWindow: String = "08:00 – 17:00"
)

data class DemoCafeteriaMenuItem(
    val id: String,
    val code: String,
    val nameEn: String,
    val nameLo: String,
    val category: String, // "Lao Signatures", "Healthy Bowls", "Coffee & Tea", "Executive Catering"
    val priceKip: Int,
    val prepMinutes: Int,
    val dietaryTag: String,
    val available: Boolean = true
)

data class DemoCafeteriaOrder(
    val id: String,
    val orderCode: String,
    val itemName: String,
    val quantity: Int,
    val totalKip: Int,
    val orderedBy: String,
    val pickupSlot: String,
    val deliveryTarget: String,
    val status: String // "Preparing", "Ready for Pickup", "Completed"
)

data class DemoFleetDriver(
    val id: String,
    val driverCode: String,
    val fullName: String,
    val phone: String,
    val licenseClass: String, // "Class B (Passenger)", "Class C (Commercial Van)"
    val licenseExpiry: String,
    val assignedPlate: String,
    val status: String, // "Available", "On Duty", "Off Duty"
    val tripsCompletedMonth: Int,
    val rating: Double
)

data class DemoFleetGpsUnit(
    val id: String,
    val vehicleId: String,
    val plate: String,
    val vehicleModel: String,
    val driverName: String,
    val lat: Double,
    val lng: Double,
    val speedKmh: Int,
    val heading: String, // "NE", "NW", "E", "Parked"
    val zoneLabel: String,
    val ignitionOn: Boolean,
    val geofenceStatus: String, // "Inside Vientiane HQ", "Authorized Route", "Geofence Alert"
    val lastPingLabel: String,
    val mapNormX: Float,
    val mapNormY: Float
)

data class DemoHseIncident(
    val id: String,
    val incidentCode: String,
    val title: String,
    val category: String, // "Near Miss", "Workplace Injury", "Environmental Spill", "Electrical / Fire Hazard"
    val severity: String, // "Critical", "High", "Medium", "Low"
    val siteLocation: String,
    val reportedBy: String,
    val departmentCode: String,
    val reportedAt: String,
    val status: String, // "Reported", "Investigating", "Mitigated", "Closed"
    val correctiveAction: String
)

data class DemoHseSafetyAudit(
    val id: String,
    val auditCode: String,
    val title: String,
    val siteLocation: String,
    val inspector: String,
    val scheduledDate: String,
    val scorePct: Int,
    val openFindings: Int,
    val checklistItems: List<String>,
    val status: String // "Scheduled", "In Progress", "Passed", "Action Required"
)

data class DemoHseComplianceItem(
    val id: String,
    val regulationCode: String,
    val standardName: String,
    val authority: String,
    val ownerDept: String,
    val expiryDate: String,
    val compliancePct: Int,
    val status: String // "Compliant", "Expiring Soon", "Non-Compliant"
)

data class DemoHseEmergencyProtocol(
    val id: String,
    val protocolCode: String,
    val titleEn: String,
    val titleLo: String,
    val category: String, // "Fire & Evacuation", "Medical Emergency", "Environmental Spill", "Grid & Storm Alert"
    val hotlineNumber: String,
    val assemblyPoint: String,
    val wardenName: String,
    val lastDrillDate: String,
    val drillStatus: String, // "Verified", "Drill Due"
    val steps: List<String>
)

data class DemoSmartMeter(
    val id: String,
    val meterCode: String,
    val facilityName: String,
    val zoneTag: String,
    val currentKw: Double,
    val dailyKwh: Double,
    val solarOffsetPct: Int,
    val powerFactor: Double,
    val tariffBand: String, // "Hydro Grid • Off-Peak", "Hydro Grid • Peak", "Solar Hybrid"
    val status: String, // "Normal", "Peak Load", "Anomaly"
    val lastSyncLabel: String,
    val loadHistoryKw: List<Float>
)

data class DemoCarbonRecord(
    val id: String,
    val recordCode: String,
    val periodLabel: String,
    val scope: String, // "Scope 1", "Scope 2", "Scope 3"
    val sourceName: String,
    val departmentCode: String,
    val emissionsTco2e: Double,
    val targetTco2e: Double,
    val verificationStatus: String // "Verified", "Pending Audit"
)

data class DemoEnergyAudit(
    val id: String,
    val auditCode: String,
    val title: String,
    val facilityName: String,
    val auditor: String,
    val scheduledDate: String,
    val efficiencyScorePct: Int,
    val estimatedSavingsMlak: Double,
    val recommendedActions: List<String>,
    val status: String // "Scheduled", "In Review", "Implemented"
)

data class DemoEsgReportPillar(
    val id: String,
    val pillarCode: String, // "E", "S", "G"
    val titleEn: String,
    val titleLo: String,
    val frameworkRef: String,
    val scorePct: Int,
    val targetPct: Int,
    val highlightMetric: String,
    val reportingStatus: String // "Board Ready", "In Review", "Published"
)

data class DemoLegalContract(
    val id: String,
    val contractCode: String,
    val title: String,
    val counterparty: String,
    val category: String, // "Concession / PPA", "Joint Venture", "Vendor MSA", "Facility Lease"
    val valueMlak: Double,
    val ownerDept: String,
    val effectiveDate: String,
    val expiryDate: String,
    val stage: String, // "Drafting", "Legal Review", "Executed", "Renewal Due"
    val riskLevel: String // "Low", "Medium", "High"
)

data class DemoRegulatoryFiling(
    val id: String,
    val filingCode: String,
    val title: String,
    val regulator: String,
    val filingType: String, // "Statutory Return", "License Renewal", "Tax & Royalty", "Board Disclosure"
    val dueDate: String,
    val submittedBy: String,
    val status: String, // "Filed", "Under Review", "Pending Submission"
    val referenceHash: String
)

data class DemoLitigationCase(
    val id: String,
    val caseCode: String,
    val title: String,
    val counterparty: String,
    val forum: String,
    val claimExposureMlak: Double,
    val leadCounsel: String,
    val nextHearingDate: String,
    val status: String, // "Active", "Mediation", "Settled", "Closed"
    val summaryNote: String
)

data class DemoChecklistPoint(
    val id: String,
    val label: String,
    val checked: Boolean
)

data class DemoComplianceChecklist(
    val id: String,
    val checklistCode: String,
    val title: String,
    val regulationRef: String,
    val ownerDept: String,
    val lastAuditDate: String,
    val items: List<DemoChecklistPoint>
)

data class DemoEnterpriseRisk(
    val id: String,
    val riskCode: String,
    val title: String,
    val category: String, // "Financial & FX", "Operational", "Cyber & IT", "Regulatory & ESG"
    val ownerDept: String,
    val riskOwner: String,
    val inherentLikelihood: Int, // 1..5
    val inherentImpact: Int, // 1..5
    val residualLikelihood: Int, // 1..5
    val residualImpact: Int, // 1..5
    val status: String, // "Open", "Mitigating", "Monitored", "Closed"
    val treatmentStrategy: String, // "Mitigate", "Transfer", "Accept", "Avoid"
    val lastReviewed: String
)

data class DemoRiskMitigationPlan(
    val id: String,
    val planCode: String,
    val linkedRiskCode: String,
    val title: String,
    val ownerName: String,
    val departmentCode: String,
    val targetDate: String,
    val progressPct: Int,
    val budgetMlak: Double,
    val status: String // "Planned", "In Progress", "Completed"
)

data class DemoRiskKriMonitor(
    val id: String,
    val kriCode: String,
    val indicatorName: String,
    val linkedCategory: String,
    val currentValueLabel: String,
    val thresholdLabel: String,
    val status: String, // "Within Appetite", "Warning", "Breach"
    val trendHistory: List<Float>,
    val lastCheckedLabel: String
)

data class DemoItInfraAsset(
    val id: String,
    val assetCode: String,
    val hostname: String,
    val assetType: String, // "Server", "Firewall / Net", "Endpoint", "Cloud / DB", "Biometric IoT"
    val ipAddress: String,
    val ownerDept: String,
    val osFirmware: String,
    val patchLevel: String,
    val edrStatus: String, // "Protected", "Patch Pending", "Isolated"
    val criticality: String, // "Tier 1", "Tier 2", "Tier 3"
    val lastHeartbeat: String
)

data class DemoVulnerabilityAlert(
    val id: String,
    val cveId: String,
    val title: String,
    val affectedAssetCode: String,
    val affectedAssetName: String,
    val severity: String, // "Critical", "High", "Medium", "Low"
    val cvssScore: Double,
    val detectedAt: String,
    val remediationAction: String,
    val status: String // "Open", "Patching", "Patched"
)

data class DemoAccessControlLog(
    val id: String,
    val logCode: String,
    val timestamp: String,
    val actorName: String,
    val roleLabel: String,
    val sourceIp: String,
    val resourceTarget: String,
    val authMethod: String, // "SSO + Hardware MFA", "PKI Smartcard", "VPN Zero-Trust", "SSH Bastion"
    val decision: String, // "Allowed", "MFA Challenged", "Blocked"
    val anomalyNote: String
)

data class DemoCyberIncidentTicket(
    val id: String,
    val ticketCode: String,
    val title: String,
    val category: String, // "Phishing / BEC", "Malware / EDR", "Unauthorized Access", "DDoS / Network"
    val severity: String, // "P1 Critical", "P2 High", "P3 Medium"
    val affectedSystem: String,
    val assignedAnalyst: String,
    val slaTarget: String,
    val openedAt: String,
    val stage: String, // "New", "Triaging", "Contained", "Resolved"
    val playbookSummary: String
)

data class DemoBoardMeeting(
    val id: String,
    val meetingCode: String,
    val title: String,
    val committee: String, // "Board of Directors", "Audit & Risk Committee", "Investment Committee", "ESG & Remuneration"
    val dateLabel: String,
    val timeWindow: String,
    val location: String,
    val chairperson: String,
    val quorumPresent: Int,
    val quorumRequired: Int,
    val boardPackReady: Boolean,
    val status: String, // "Scheduled", "In Session", "Completed"
    val keyAgendaTopics: List<String>
)

data class DemoCorporateResolution(
    val id: String,
    val resolutionCode: String,
    val title: String,
    val category: String, // "Capital Investment", "Governance Charter", "Budget & Dividend", "Executive Appointment"
    val sponsorDept: String,
    val sessionDate: String,
    val votesFor: Int,
    val votesAgainst: Int,
    val votesAbstain: Int,
    val effectiveDate: String,
    val status: String, // "Proposed", "In Voting", "Ratified", "Enacted"
    val implementationNote: String
)

data class DemoExecutiveReport(
    val id: String,
    val reportCode: String,
    val title: String,
    val period: String,
    val category: String, // "Financial", "Operations", "Risk & Compliance", "ESG & Board"
    val ownerDept: String,
    val preparedBy: String,
    val updatedAt: String,
    val classification: String, // "Board Confidential", "Restricted", "Internal"
    val formatLabel: String, // "PDF + XLSX", "PDF", "Board Deck"
    val status: String, // "Board Ready", "Pending Sign-Off", "Published"
    val executiveSummary: String
)

data class DemoProjectCharter(
    val id: String,
    val projectCode: String,
    val title: String,
    val portfolioCategory: String, // "Energy Infrastructure", "Digital Transformation", "Corporate Governance", "ESG & Facilities"
    val sponsorName: String,
    val projectManager: String,
    val departmentCode: String,
    val budgetMlak: Double,
    val spentMlak: Double,
    val startMonthIdx: Int, // 0..11 (Jan..Dec)
    val endMonthIdx: Int,   // 0..11 (Jan..Dec)
    val progressPct: Int,
    val healthStatus: String, // "On Track", "At Risk", "Delayed", "Completed"
    val charterApproved: Boolean,
    val objectiveSummary: String
)

data class DemoProjectMilestone(
    val id: String,
    val milestoneCode: String,
    val projectCode: String,
    val projectTitle: String,
    val title: String,
    val ownerName: String,
    val dueDate: String,
    val startWeek: Int,    // 1..24
    val durationWeeks: Int, // 1..10
    val progressPct: Int,
    val isCriticalPath: Boolean,
    val status: String // "Not Started", "In Progress", "Delayed", "Completed"
)

data class DemoResourceAllocation(
    val id: String,
    val allocationCode: String,
    val resourceName: String,
    val roleTitle: String,
    val departmentCode: String,
    val assignedProjectCode: String,
    val assignedProjectTitle: String,
    val allocatedPct: Int, // e.g. 60, 85, 115
    val capacityPct: Int = 100,
    val status: String // "Optimal", "Overallocated", "Available"
)

data class DemoCapexProposal(
    val id: String,
    val capexCode: String,
    val title: String,
    val assetCategory: String, // "Grid & Energy", "Digital & Cloud", "Facilities & ESG", "Fleet & Logistics"
    val departmentCode: String,
    val sponsorName: String,
    val requestedMlak: Double,
    val approvedMlak: Double,
    val committedMlak: Double,
    val npvMlak: Double,
    val irrPct: Double,
    val fiscalYear: String,
    val stage: String, // "Business Case", "CFO Review", "Board Approved", "Disbursing"
    val status: String // "Pending Review", "Approved", "Active"
)

data class DemoOpexCostCenter(
    val id: String,
    val costCenterCode: String,
    val departmentCode: String,
    val categoryName: String,
    val annualBudgetMlak: Double,
    val ytdActualMlak: Double,
    val committedMlak: Double,
    val monthlyRunRateMlak: Double,
    val variancePct: Double, // negative = under budget, positive = overrun risk
    val alertLevel: String // "On Budget", "Watchlist", "Overrun"
)

data class DemoCashFlowPeriod(
    val id: String,
    val periodCode: String,
    val monthLabel: String,
    val operatingInflowMlak: Double,
    val investingOutflowMlak: Double,
    val financingNetMlak: Double,
    val openingBalanceMlak: Double,
    val closingBalanceMlak: Double,
    val isActual: Boolean
)

data class DemoLedgerAuditEntry(
    val id: String,
    val voucherCode: String,
    val postingDate: String,
    val glAccountCode: String,
    val glAccountName: String,
    val departmentCode: String,
    val description: String,
    val debitMlak: Double,
    val creditMlak: Double,
    val postedBy: String,
    val auditStatus: String, // "Pending Audit", "Verified", "Flagged"
    val reconciliationNote: String
)

data class DemoSupplierDelivery(
    val id: String,
    val shipmentCode: String,
    val poRef: String,
    val supplierName: String,
    val itemSummary: String,
    val originHub: String,
    val destinationDepot: String,
    val etaDate: String,
    val progressPct: Int,
    val status: String, // "Dispatched", "In Transit", "Customs Hold", "Delivered"
    val customsCleared: Boolean
)

data class DemoWarehouseFlowMovement(
    val id: String,
    val movementCode: String,
    val skuCode: String,
    val itemName: String,
    val warehouseZone: String,
    val movementType: String, // "Inbound Receipt", "Outbound Issue", "Inter-Depot Transfer"
    val quantity: Int,
    val unit: String,
    val stockAfter: Int,
    val timestampLabel: String,
    val handledBy: String,
    val status: String // "Pending QC", "Posted"
)

data class DemoLogisticsDispatch(
    val id: String,
    val dispatchCode: String,
    val routeTitle: String,
    val originDepot: String,
    val destinationSite: String,
    val carrierVehicle: String,
    val driverName: String,
    val departureWindow: String,
    val cargoWeightKg: Int,
    val priority: String, // "Urgent", "Standard"
    val status: String // "Scheduled", "Loading", "En Route", "Completed"
)

data class DemoInventoryTurnoverMetric(
    val id: String,
    val categoryCode: String,
    val categoryName: String,
    val avgInventoryMlak: Double,
    val annualCogsMlak: Double,
    val turnoverRatio: Double,
    val daysOnHand: Int,
    val targetRatio: Double,
    val stockoutRisk: String, // "Optimal", "Slow-Moving", "Low Buffer"
    val monthlyTurnoverTrend: List<Float>
)

data class DemoPredictiveMaintForecast(
    val id: String,
    val forecastCode: String,
    val assetTag: String,
    val assetName: String,
    val assetClass: String, // "Grid Power", "Data Center", "HVAC & Power", "Heavy Fleet"
    val siteLocation: String,
    val healthScorePct: Int,
    val failureRiskPct: Int,
    val remainingUsefulDays: Int,
    val sensorTrigger: String,
    val recommendedAction: String,
    val priority: String, // "Critical", "High", "Moderate", "Low"
    val status: String // "Monitoring", "Work Order Queued", "Mitigated"
)

data class DemoAssetUtilizationRow(
    val id: String,
    val assetGroupCode: String,
    val groupName: String,
    val departmentCode: String,
    val weeklySlotsPct: List<Int>, // 5 weekdays Mon..Fri utilization %
    val avgUtilizationPct: Int,
    val peakLoadPct: Int,
    val idleHoursWeek: Int,
    val status: String // "Optimal", "Over-Utilized", "Under-Utilized"
)

data class DemoAssetLifecycleCurve(
    val id: String,
    val curveCode: String,
    val assetTag: String,
    val assetName: String,
    val departmentCode: String,
    val acquisitionMlak: Double,
    val salvageMlak: Double,
    val currentBookMlak: Double,
    val usefulLifeYears: Int,
    val ageYears: Int,
    val method: String, // "Straight-Line", "Double-Declining"
    val yearlyBookValuesMlak: List<Float> // Yr 0..Yr 5
)

data class DemoAssetAutoAuditLog(
    val id: String,
    val auditEventCode: String,
    val assetTag: String,
    val assetName: String,
    val triggerSource: String, // "RFID Gate", "IoT Telemetry", "GL Depreciation", "Maintenance Sensor"
    val departmentCode: String,
    val timestampLabel: String,
    val deltaSummary: String,
    val integrityHash: String,
    val verificationState: String // "Auto-Verified", "Pending Review", "Escalated"
)

data class DemoBuildingFloorZone(
    val id: String,
    val floorCode: String, // "F1", "F2", "F3", "F4", "F5"
    val floorName: String,
    val zoneLabel: String,
    val occupiedCount: Int,
    val capacityCount: Int,
    val co2Ppm: Int,
    val activeBeacons: Int,
    val mapNormX: Float,
    val mapNormY: Float,
    val mapNormW: Float,
    val mapNormH: Float,
    val status: String // "Available", "Optimal", "High Density"
)

data class DemoHvacClimateZone(
    val id: String,
    val hvacCode: String,
    val floorCode: String,
    val zoneName: String,
    val currentTempC: Double,
    val targetTempC: Double,
    val humidityPct: Int,
    val airflowMode: String, // "Auto Eco", "Cooling Boost", "Fresh Air Purge"
    val ecoAutomationEnabled: Boolean,
    val powerDrawKw: Double,
    val status: String // "Optimal", "Eco Saving", "Thermal Alert"
)

data class DemoSmartLightingSchedule(
    val id: String,
    val circuitCode: String,
    val floorCode: String,
    val zoneName: String,
    val scheduleWindow: String,
    val scenePreset: String, // "Executive Daylight", "Focus 4000K", "Eco Dim 30%", "Night Security"
    val brightnessPct: Int,
    val daylightHarvesting: Boolean,
    val powerWatts: Int,
    val isOn: Boolean
)

data class DemoIotMaintenanceAlert(
    val id: String,
    val alertCode: String,
    val sensorId: String,
    val floorCode: String,
    val equipmentName: String,
    val faultCategory: String, // "HVAC Chiller", "Lighting Ballast", "Air Quality / CO2", "Access / Elevator"
    val severity: String, // "Critical", "High", "Medium"
    val detectedAt: String,
    val autoRuleTriggered: String,
    val assignedTechnician: String,
    val status: String // "Triggered", "Dispatched", "Resolved"
)

data class DemoFleetPredictiveRoute(
    val id: String,
    val routeCode: String,
    val vehiclePlate: String,
    val vehicleModel: String,
    val driverName: String,
    val subsystemAlert: String,
    val healthRiskPct: Int,
    val kmToFailure: Int,
    val recommendedWorkshop: String,
    val detourKm: Double,
    val downtimeSavedHrs: Int,
    val vehicleNormX: Float,
    val vehicleNormY: Float,
    val workshopNormX: Float,
    val workshopNormY: Float,
    val status: String // "Routing Suggested", "Bay Booked", "Serviced"
)

data class DemoAutoDispatchAssignment(
    val id: String,
    val dispatchCode: String,
    val tripTitle: String,
    val departmentCode: String,
    val originLabel: String,
    val destinationLabel: String,
    val departureWindow: String,
    val distanceKm: Int,
    val recommendedDriver: String,
    val assignedPlate: String,
    val vehicleModel: String,
    val aiMatchScorePct: Int,
    val driverProximityKm: Double,
    val restHoursVerified: Double,
    val estimatedFuelLiters: Double,
    val co2SavedKg: Double,
    val optimizationReason: String,
    val status: String // "AI Proposed", "Auto-Dispatched", "In Transit", "Completed"
)

data class DemoFleetFuelMetric(
    val id: String,
    val vehiclePlate: String,
    val vehicleModel: String,
    val powertrain: String, // "Diesel 4WD", "Hybrid EV", "Diesel Van", "4x4 Utility"
    val avgKmPerLiter: Double,
    val targetKmPerLiter: Double,
    val monthlyFuelLiters: Double,
    val monthlyFuelCostMlak: Double,
    val idleTimePct: Int,
    val ecoDrivingScore: Int,
    val co2GramsPerKm: Int,
    val coachingApplied: Boolean,
    val monthlyTrendKmL: List<Float> // 6 months Jul..Dec
)


















