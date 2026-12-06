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
    ORGANIZATION(4, 2, BiText("Executive & Core", "ບໍລິຫານ ແລະ ຫຼັກ"), BiText("Organization Management", "ໂຄງສ້າງອົງກອນ"), "wf_org"),
    EMPLOYEE_LIST(5, 3, BiText("People & HR", "ບຸກຄະລາກອນ"), BiText("Employee List", "ບັນຊີພະນັກງານ"), "wf_emp_list"),
    EMPLOYEE_PROFILE(6, 3, BiText("People & HR", "ບຸກຄະລາກອນ"), BiText("Employee Profile", "ປະຫວັດພະນັກງານ"), "wf_emp_profile"),
    ATTENDANCE(7, 4, BiText("People & HR", "ບຸກຄະລາກອນ"), BiText("Attendance Monitoring", "ຕິດຕາມການເຂົ້າ-ອອກວຽກ"), "wf_attendance"),
    LEAVE_HR(8, 5, BiText("People & HR", "ບຸກຄະລາກອນ"), BiText("Leave & HR Requests", "ການລາພັກ ແລະ HR"), "wf_leave"),
    PAYROLL(9, 6, BiText("People & HR", "ບຸກຄະລາກອນ"), BiText("Payroll Dashboard", "ບໍລິຫານເງິນເດືອນ"), "wf_payroll"),
    EOFFICE_REGISTRY(10, 7, BiText("E-Office & Workflow", "ຫ້ອງການດິຈິຕອນ"), BiText("E-Office Registry", "ທະບຽນເອກະສານ E-Office"), "wf_eoffice"),
    DOCUMENT_SIGNATURE(11, 7, BiText("E-Office & Workflow", "ຫ້ອງການດິຈິຕອນ"), BiText("Document & Signature", "ລາຍລະອຽດ ແລະ ລາຍເຊັນ"), "wf_doc_sign"),
    WORKFLOW_DESIGNER(12, 8, BiText("E-Office & Workflow", "ຫ້ອງການດິຈິຕອນ"), BiText("Workflow Designer", "ອອກແບບຂັ້ນຕອນອະນຸມັດ"), "wf_workflow"),
    APPROVAL_INBOX(13, 8, BiText("E-Office & Workflow", "ຫ້ອງການດິຈິຕອນ"), BiText("Approval Inbox", "ກ່ອງລໍຖ້າການອະນຸມັດ"), "wf_approvals"),
    BUDGET(14, 9, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Budget Dashboard", "ຄຸ້ມຄອງງົບປະມານ"), "wf_budget"),
    PROCUREMENT(15, 10, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Procurement Management", "ຈັດຊື້-ຈັດຈ້າງ"), "wf_procurement"),
    FLEET(16, 11, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Fleet Dashboard", "ຄຸ້ມຄອງຍານພາຫະນະ"), "wf_fleet"),
    MEETING_ROOMS(17, 12, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Meeting Room Calendar", "ຈອງຫ້ອງປະຊຸມ"), "wf_meetings"),
    ASSETS(18, 13, BiText("Finance & Operations", "ການເງິນ ແລະ ປະຕິບັດການ"), BiText("Asset Registry", "ທະບຽນຊັບສິນ"), "wf_assets"),
    TASKS_PROJECTS(19, 14, BiText("Collaboration & Intelligence", "ການຮ່ວມມື ແລະ ວິເຄາະ"), BiText("Tasks & Projects", "ວຽກງານ ແລະ ໂຄງການ"), "wf_tasks"),
    REPORTS(20, 16, BiText("Collaboration & Intelligence", "ການຮ່ວມມື ແລະ ວິເຄາະ"), BiText("Reports & Analytics", "ລາຍງານ ແລະ ວິເຄາະ"), "wf_reports"),
    AI_ASSISTANT(21, 17, BiText("Collaboration & Intelligence", "ການຮ່ວມມື ແລະ ວິເຄາະ"), BiText("AI Assistant & Quality", "ຜູ້ຊ່ວຍ AI ແລະ ຄຸນນະພາບຂໍ້ມູນ"), "wf_ai"),
    SECURITY_RBAC(22, 18, BiText("Governance & Admin", "ຄວາມປອດໄພ ແລະ ລະບົບ"), BiText("Users, RBAC & Audit", "ຜູ້ໃຊ້, ສິດທິ ແລະ ກວດສອບ"), "wf_security"),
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
    val qrHash: String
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
    val insuranceExpiry: String
)

data class DemoMeetingBooking(
    val id: String,
    val roomName: String,
    val title: String,
    val organizer: String,
    val timeSlot: String,
    val attendees: Int,
    val status: String,
    val qrCheckedIn: Boolean
)

data class DemoAssetItem(
    val id: String,
    val assetTag: String,
    val name: String,
    val category: String,
    val assignedTo: String,
    val departmentCode: String,
    val bookValueMlak: Double,
    val status: String
)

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
