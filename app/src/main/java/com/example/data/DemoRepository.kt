package com.example.data

import com.example.model.*

/**
 * Clearly labeled DEMO DATA for LHSE SMART-OFFICE-COMPLEX Phase 0 Interactive Prototype.
 * IMPORTANT: Employee headcount is intentionally NOT fixed to 103 or 96; the system supports
 * verified official Excel import. ZKTeco K50 adapter uses configurable placeholders only.
 */
object DemoRepository {

    const val OFFICE_LATITUDE = 17.967233
    const val OFFICE_LONGITUDE = 102.615733
    const val GPS_PERMITTED_RADIUS_METERS = 50.0
    const val WORK_HOURS_LABEL = "08:00 – 16:00"
    const val BREAK_HOURS_LABEL = "12:00 – 13:00"

    val departments = listOf(
        DemoDepartment(
            id = "dept-01", code = "EXEC",
            nameEn = "Executive Board & Strategy Office",
            nameLo = "ຫ້ອງການຄະນະບໍລິຫານ ແລະ ຍຸດທະສາດ",
            headName = "Dr. Bounmy Sengsavang (DEMO)",
            costCenter = "CC-1000", demoStaffCount = 14, budgetAllocatedMlak = 1850.0
        ),
        DemoDepartment(
            id = "dept-02", code = "HR-ADM",
            nameEn = "HR, E-Office & Administration Dept",
            nameLo = "ພະແນກຈັດຕັ້ງ-ພະນັກງານ ແລະ ບໍລິຫານ",
            headName = "Chanthala Sisouvong (DEMO)",
            costCenter = "CC-2000", demoStaffCount = 22, budgetAllocatedMlak = 2400.0
        ),
        DemoDepartment(
            id = "dept-03", code = "FIN-BDG",
            nameEn = "Finance, Payroll & Budget Dept",
            nameLo = "ພະແນກການເງິນ ແລະ ງົບປະມານ",
            headName = "Sengdao Keomany (DEMO)",
            costCenter = "CC-3000", demoStaffCount = 19, budgetAllocatedMlak = 3100.0
        ),
        DemoDepartment(
            id = "dept-04", code = "PRC-FLT",
            nameEn = "Procurement, Assets & Fleet Dept",
            nameLo = "ພະແນກຈັດຊື້, ຊັບສິນ ແລະ ຍານພາຫະນະ",
            headName = "Phouthone Inthavong (DEMO)",
            costCenter = "CC-4000", demoStaffCount = 21, budgetAllocatedMlak = 4200.0
        ),
        DemoDepartment(
            id = "dept-05", code = "OPS-IT",
            nameEn = "Operations, Investments & Digital IT Dept",
            nameLo = "ພະແນກປະຕິບັດການ, ການລົງທຶນ ແລະ ໄອທີ",
            headName = "Souksavanh Phommachanh (DEMO)",
            costCenter = "CC-5000", demoStaffCount = 24, budgetAllocatedMlak = 2950.0
        )
    )

    val employees = listOf(
        DemoEmployee("e1", "LHSE-DEMO-001", "Dr. Bounmy Sengsavang", "ດຣ. ບຸນມີ ແສງສະຫວ່າງ", "EXEC", "Managing Director", "bounmy.demo@lhse.la", "+856 20 5510 0001", "Active", "ZK-1001", "2019-03-01"),
        DemoEmployee("e2", "LHSE-DEMO-014", "Sengdao Keomany", "ແສງດາວ ແກ້ວມະນີ", "FIN-BDG", "Head of Finance & Budget", "sengdao.demo@lhse.la", "+856 20 5510 0014", "Active", "ZK-1014", "2020-01-15"),
        DemoEmployee("e3", "LHSE-DEMO-022", "Chanthala Sisouvong", "ຈັນທະລາ ສີສຸວົງ", "HR-ADM", "Senior HR Officer", "chanthala.demo@lhse.la", "+856 20 5510 0022", "Active", "ZK-1022", "2020-07-01"),
        DemoEmployee("e4", "LHSE-DEMO-035", "Phouthone Inthavong", "ພູທອນ ອິນທະວົງ", "PRC-FLT", "Procurement Lead", "phouthone.demo@lhse.la", "+856 20 5510 0035", "Active", "ZK-1035", "2021-04-12"),
        DemoEmployee("e5", "LHSE-DEMO-048", "Souksavanh Phommachanh", "ສຸກສະຫວັນ ພົມມະຈັນ", "OPS-IT", "Enterprise IT Architect", "souksavanh.demo@lhse.la", "+856 20 5510 0048", "Active", "ZK-1048", "2021-09-01"),
        DemoEmployee("e6", "LHSE-DEMO-061", "Anousone Phengsavat", "ອານຸສອນ ເພັງສະຫວັດ", "OPS-IT", "Investment Analyst", "anousone.demo@lhse.la", "+856 20 5510 0061", "Active", "ZK-1061", "2023-02-10"),
        DemoEmployee("e7", "LHSE-DEMO-074", "Noy Vilayphone", "ນ້ອຍ ວິໄລພອນ", "HR-ADM", "Document Registry Officer", "noy.demo@lhse.la", "+856 20 5510 0074", "On Leave", "ZK-1074", "2022-05-18"),
        DemoEmployee("e8", "LHSE-DEMO-089", "Thongkham Douangmala", "ທອງຄຳ ດວງມາລາ", "EXEC", "Internal Auditor", "thongkham.demo@lhse.la", "+856 20 5510 0089", "Active", "ZK-1089", "2020-11-02")
    )

    val attendanceRecords = listOf(
        DemoAttendanceRecord("att-1", "LHSE-DEMO-014", "Sengdao Keomany", "FIN-BDG", "ZKTeco K50 Adapter", "07:52", "16:04", "On Time", null),
        DemoAttendanceRecord("att-2", "LHSE-DEMO-022", "Chanthala Sisouvong", "HR-ADM", "GPS Mobile/Web", "07:58", "16:15", "On Time", 18.4),
        DemoAttendanceRecord("att-3", "LHSE-DEMO-035", "Phouthone Inthavong", "PRC-FLT", "ZKTeco K50 Adapter", "08:19", "16:02", "Late", null),
        DemoAttendanceRecord("att-4", "LHSE-DEMO-048", "Souksavanh Phommachanh", "OPS-IT", "GPS Mobile/Web", "07:45", "18:10", "Overtime", 12.1),
        DemoAttendanceRecord("att-5", "LHSE-DEMO-061", "Anousone Phengsavat", "OPS-IT", "GPS Mobile/Web", "08:00", "15:25", "Early Out", 34.7)
    )

    val leaveRequests = listOf(
        DemoLeaveRequest("lv-1", "Noy Vilayphone (DEMO)", "HR-ADM", "Annual Leave", "08 Dec – 10 Dec", 3.0, "Approved", "Completed (Step 2/2)"),
        DemoLeaveRequest("lv-2", "Anousone Phengsavat (DEMO)", "OPS-IT", "Sick Leave", "09 Dec – 10 Dec", 2.0, "Pending", "Step 1/2: Dept Head"),
        DemoLeaveRequest("lv-3", "Phouthone Inthavong (DEMO)", "PRC-FLT", "Overtime Claim", "05 Dec (16:30–19:30)", 0.5, "Pending", "Step 2/2: HR Verification")
    )

    val documents = listOf(
        DemoDocument("doc-1", "LHSE/OUT/2026-0412", "Outgoing", "FY2027 State Holding Capital Allocation Directive", "EXEC", "Confidential", "v2.1", "Pending Digital Sign", "Digital PKI", "QR-LHSE-8F4A-91C2"),
        DemoDocument("doc-2", "LHSE/IN/2026-0889", "Incoming", "Ministry of Finance Q4 Reporting Guideline", "FIN-BDG", "Restricted", "v1.0", "Registered & Routed", "Electronic", "QR-LHSE-3C7D-22E1"),
        DemoDocument("doc-3", "LHSE/INT/2026-0215", "Internal", "Updated ZKTeco & GPS Attendance Policy SOP", "HR-ADM", "Internal", "v1.3", "Signed & Archived", "Digital PKI", "QR-LHSE-9A1B-54F0"),
        DemoDocument("doc-4", "LHSE/INT/2026-0220", "Internal", "IT Infrastructure Cloud Security Baseline", "OPS-IT", "Confidential", "v1.0", "In Parallel Review", "Unsigned", "QR-LHSE-7E2D-11B8")
    )

    val approvalItems = listOf(
        DemoApprovalItem(
            id = "ap-1", refCode = "PR-2026-0194", moduleName = "Procurement & Budget",
            title = "Enterprise Server Cluster & Firewall Renewal (DEMO)",
            requester = "Souksavanh Phommachanh", departmentCode = "OPS-IT",
            routingMode = "Sequential", currentStep = "Step 2/3: Finance Budget Control",
            amountLabel = "420.0M LAK", status = "Pending",
            history = listOf("05 Dec 09:15 • Submitted by OPS-IT", "05 Dec 11:40 • Approved by Dept Head (Electronic Sign)")
        ),
        DemoApprovalItem(
            id = "ap-2", refCode = "DOC-2026-0412", moduleName = "E-Office & Signature",
            title = "FY2027 Capital Allocation Directive (DEMO)",
            requester = "Dr. Bounmy Sengsavang", departmentCode = "EXEC",
            routingMode = "Parallel (ALL)", currentStep = "Parallel Legal + Finance Sign-off (1/2 Done)",
            amountLabel = null, status = "Pending",
            history = listOf("06 Dec 08:30 • Routed to Parallel Review", "06 Dec 09:05 • Legal Counsel Signed (PKI)")
        ),
        DemoApprovalItem(
            id = "ap-3", refCode = "BDG-TR-2026-018", moduleName = "Budget Transfer",
            title = "Reallocate Fleet Fuel Surplus to Preventive Maintenance (DEMO)",
            requester = "Phouthone Inthavong", departmentCode = "PRC-FLT",
            routingMode = "Parallel (ANY)", currentStep = "Finance Director / Deputy Director",
            amountLabel = "65.0M LAK", status = "Pending",
            history = listOf("04 Dec 14:20 • Reservation Lock Verified (No Overspend)")
        )
    )

    val budgetLines = listOf(
        DemoBudgetLine("bg-1", "EXEC", "Strategic Advisory & Governance", 1850.0, 1850.0, 210.0, 980.0),
        DemoBudgetLine("bg-2", "HR-ADM", "Training, Welfare & E-Office Ops", 2400.0, 2400.0, 320.0, 1450.0),
        DemoBudgetLine("bg-3", "FIN-BDG", "Audit, Compliance & Financial Systems", 3100.0, 3100.0, 480.0, 1820.0),
        DemoBudgetLine("bg-4", "PRC-FLT", "Fleet Operations & Capital Equipment", 4200.0, 4200.0, 890.0, 2410.0),
        DemoBudgetLine("bg-5", "OPS-IT", "Cloud Hosting, Security & Hardware", 2950.0, 2950.0, 540.0, 1790.0)
    )

    val procurementReqs = listOf(
        DemoProcurementReq("pr-1", "PR-2026-0194", "Server Cluster & HA Firewall Refresh", "OPS-IT", 420.0, "Comparison", true, "LaoTech Enterprise Co. (DEMO)"),
        DemoProcurementReq("pr-2", "PR-2026-0198", "Annual Office Stationery Framework", "HR-ADM", 85.0, "PO Issued", true, "Vientiane Supply Group (DEMO)"),
        DemoProcurementReq("pr-3", "PR-2026-0201", "ZKTeco K50 Spare Biometric Terminal", "HR-ADM", 28.0, "RFQ", false, "Pending 3 Quotes")
    )

    val vehicles = listOf(
        DemoVehicle("v-1", "ກກ 4820 (DEMO)", "Toyota Fortuner 4WD", "Somchai Xayavong", "On Trip", 64210, "2027-06-30"),
        DemoVehicle("v-2", "ກຂ 9104 (DEMO)", "Toyota HiAce Executive Van", "Bounthan Keo", "Available", 41880, "2027-09-15"),
        DemoVehicle("v-3", "ກຄ 2219 (DEMO)", "Ford Ranger Pickup", "Khamphanh P.", "Maintenance", 98540, "2027-03-01")
    )

    val meetingBookings = listOf(
        DemoMeetingBooking("mt-1", "Boardroom Mekong (Floor 5)", "Phase 0 Architecture Sign-Off Review", "Dr. Bounmy Sengsavang", "09:00 – 11:00", 14, "Approved", true),
        DemoMeetingBooking("mt-2", "Conference Room Champa (Floor 3)", "Q4 Budget Reservation Reconciliation", "Sengdao Keomany", "13:30 – 15:00", 8, "Approved", false),
        DemoMeetingBooking("mt-3", "Training Lab A (Floor 2)", "Official Employee Excel Import Dry-Run", "Chanthala Sisouvong", "15:00 – 16:00", 12, "Pending", false)
    )

    val assets = listOf(
        DemoAssetItem("as-1", "LHSE-AST-0104", "Dell PowerEdge R760 Server", "IT Infrastructure", "OPS-IT Server Room", "OPS-IT", 310.0, "In Use"),
        DemoAssetItem("as-2", "LHSE-AST-0288", "ZKTeco K50 Biometric Terminal", "Attendance Hardware", "HQ Main Lobby", "HR-ADM", 8.5, "Active (Adapter Pending)"),
        DemoAssetItem("as-3", "LHSE-AST-0412", "Polycom Studio Boardroom Video", "AV Equipment", "Boardroom Mekong", "EXEC", 42.0, "In Use")
    )

    val tasks = listOf(
        DemoProjectTask("tk-1", "PRJ-SOC-00", "Approve Phase 0 Architecture & ERD Blueprint", "Souksavanh Phommachanh", "OPS-IT", "Phase 0 Gate", 0.92f, "In Progress"),
        DemoProjectTask("tk-2", "PRJ-HR-01", "Verify Official LHSE Employee Master Excel List", "Chanthala Sisouvong", "HR-ADM", "Pre-Migration", 0.65f, "Pending Verification"),
        DemoProjectTask("tk-3", "PRJ-SEC-02", "Confirm ZKTeco K50 Firmware & Network Protocol", "Khamla Vongphachanh", "OPS-IT", "Device Discovery", 0.40f, "Awaiting Hardware Spec")
    )

    val aiSuggestions = listOf(
        DemoAiSuggestion(
            id = "ai-1", category = "Duplicate Detection", moduleSource = "Module 03 • Employee Staging",
            title = "Potential Duplicate Supplier / Employee Record (Advisory Only)",
            detail = "Staging Excel import rows #42 & #88 share phone +856 20 5510 0074 with different Lao spelling. AI flagged for HR Officer manual review — no record merged or deleted.",
            confidencePct = 91, reviewStatus = "Advisory Only"
        ),
        DemoAiSuggestion(
            id = "ai-2", category = "Document Summary", moduleSource = "Module 07 • E-Office",
            title = "Executive Summary Draft for LHSE/IN/2026-0889",
            detail = "Ministry of Finance circular mandates quarterly variance reporting within 10 business days of quarter close, with digital seal verification on summary sheets.",
            confidencePct = 96, reviewStatus = "Advisory Only"
        ),
        DemoAiSuggestion(
            id = "ai-3", category = "Data Quality", moduleSource = "Module 09 • Budget Control",
            title = "High Q4 Budget Utilization Velocity in PRC-FLT (78.6%)",
            detail = "Fleet maintenance plus pending PR-2026-0194 reservation approaches 80% threshold. Recommend Finance Officer review before approving additional transfers.",
            confidencePct = 88, reviewStatus = "Advisory Only"
        )
    )

    val initialAuditLogs = listOf(
        DemoAuditLog("aud-1", "06 Dec 08:01:12", "Dr. Bounmy (DEMO)", "EXECUTIVE", "MFA_VERIFIED", "TOTP Session #8821", "ORG Scope Verified"),
        DemoAuditLog("aud-2", "06 Dec 08:14:45", "Sengdao (DEMO)", "DEPT_HEAD", "BUDGET_RESERVE_LOCK", "CC-4000 / PR-2026-0194", "Row Lock SERIALIZABLE"),
        DemoAuditLog("aud-3", "06 Dec 08:42:03", "Chanthala (DEMO)", "HR_OFFICER", "EXCEL_VALIDATE", "employee_staging_v1.xlsx", "Dry-run: 0 auto-writes")
    )

    val initialNotifications = listOf(
        DemoNotification("n-1", "Approval Required: PR-2026-0194", "420.0M LAK Server Refresh awaits Finance Budget Control step.", "Approval", "12m ago", true),
        DemoNotification("n-2", "Parallel Sign-Off Update", "Legal Counsel applied PKI Digital Signature to LHSE/OUT/2026-0412.", "System", "35m ago", true),
        DemoNotification("n-3", "AI Data Quality Advisory", "2 potential staging Excel anomalies flagged for manual HR review.", "Email", "1h ago", false)
    )
}
