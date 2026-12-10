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
        DemoDocument(
            id = "doc-1",
            docNumber = "LHSE/OUT/2026-0412",
            direction = "Outgoing",
            title = "FY2027 State Holding Capital Allocation Directive",
            departmentCode = "EXEC",
            classification = "Confidential",
            version = "v2.1",
            status = "Pending Digital Sign",
            signatureType = "Digital PKI",
            qrHash = "QR-LHSE-8F4A-91C2",
            counterparty = "Ministry of Finance • State Enterprise Dept",
            registeredDate = "06 Dec 2026",
            signedBy = null,
            stampApplied = false,
            sha256Digest = "8f4a91c2a91b03ef...77d2",
            versionNotes = listOf(
                "v1.0 • Drafted by Executive Strategy Office",
                "v2.0 • Finance & Budget figures reconciled",
                "v2.1 • Legal Counsel parallel review complete"
            )
        ),
        DemoDocument(
            id = "doc-2",
            docNumber = "LHSE/IN/2026-0889",
            direction = "Incoming",
            title = "Ministry of Finance Q4 Reporting Guideline",
            departmentCode = "FIN-BDG",
            classification = "Restricted",
            version = "v1.0",
            status = "Registered & Routed",
            signatureType = "Electronic",
            qrHash = "QR-LHSE-3C7D-22E1",
            counterparty = "Ministry of Finance (Lao PDR)",
            registeredDate = "05 Dec 2026",
            signedBy = "Noy Vilayphone (Intake Registry)",
            stampApplied = true,
            sha256Digest = "3c7d22e1f408c112...9b04",
            versionNotes = listOf("v1.0 • Incoming circular scanned & auto-numbered")
        ),
        DemoDocument(
            id = "doc-3",
            docNumber = "LHSE/INT/2026-0215",
            direction = "Internal",
            title = "Updated ZKTeco & GPS Attendance Policy SOP",
            departmentCode = "HR-ADM",
            classification = "Internal",
            version = "v1.3",
            status = "Signed & Archived",
            signatureType = "Digital PKI",
            qrHash = "QR-LHSE-9A1B-54F0",
            counterparty = "All 5 LHSE Departments",
            registeredDate = "02 Dec 2026",
            signedBy = "Dr. Bounmy Sengsavang (DEMO)",
            stampApplied = true,
            sha256Digest = "9a1b54f0e817d23c...52a8",
            versionNotes = listOf(
                "v1.0 • HR Policy draft (08:00–16:00 shift)",
                "v1.2 • Added 50m GPS HQ geofence rule",
                "v1.3 • Signed with PKI + Official LHSE Digital Seal"
            )
        ),
        DemoDocument(
            id = "doc-4",
            docNumber = "LHSE/INT/2026-0220",
            direction = "Internal",
            title = "IT Infrastructure Cloud Security Baseline",
            departmentCode = "OPS-IT",
            classification = "Confidential",
            version = "v1.0",
            status = "In Parallel Review",
            signatureType = "Unsigned",
            qrHash = "QR-LHSE-7E2D-11B8",
            counterparty = "IT & Internal Audit Joint Committee",
            registeredDate = "06 Dec 2026",
            signedBy = null,
            stampApplied = false,
            sha256Digest = "7e2d11b8c604a990...31f5",
            versionNotes = listOf("v1.0 • Submitted by OPS-IT for MFA & RBAC audit")
        ),
        DemoDocument(
            id = "doc-5",
            docNumber = "LHSE/OUT/2026-0418",
            direction = "Outgoing",
            title = "Q4 Subsidiary Dividend Confirmation Notice",
            departmentCode = "FIN-BDG",
            classification = "Confidential",
            version = "v1.0",
            status = "Pending Electronic Sign",
            signatureType = "Unsigned",
            qrHash = "QR-LHSE-5B90-64D3",
            counterparty = "EDL-Generation & Portfolio Subsidiaries",
            registeredDate = "07 Dec 2026",
            signedBy = null,
            stampApplied = false,
            sha256Digest = "5b9064d3e12f807c...68a1",
            versionNotes = listOf("v1.0 • Prepared by Finance Dept for executive signature")
        )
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
        DemoVehicle(
            id = "v-1", plate = "ກກ 4820 (DEMO)", model = "Toyota Fortuner 4WD",
            driver = "Somchai Xayavong", status = "On Trip", mileageKm = 64210,
            insuranceExpiry = "2027-06-30", vehicleType = "Executive SUV",
            fuelType = "Diesel", seats = 7, departmentCode = "EXEC",
            nextServiceKm = 65000, fuelLevelPct = 68
        ),
        DemoVehicle(
            id = "v-2", plate = "ກຂ 9104 (DEMO)", model = "Toyota HiAce Executive Van",
            driver = "Bounthan Keo", status = "Available", mileageKm = 41880,
            insuranceExpiry = "2027-09-15", vehicleType = "Delegation Van",
            fuelType = "Diesel", seats = 12, departmentCode = "PRC-FLT",
            nextServiceKm = 45000, fuelLevelPct = 92
        ),
        DemoVehicle(
            id = "v-3", plate = "ກຄ 2219 (DEMO)", model = "Ford Ranger 4x4 Pickup",
            driver = "Khamphanh P.", status = "Maintenance", mileageKm = 98540,
            insuranceExpiry = "2027-03-01", vehicleType = "Field Utility 4x4",
            fuelType = "Diesel", seats = 5, departmentCode = "OPS-IT",
            nextServiceKm = 100000, fuelLevelPct = 45
        ),
        DemoVehicle(
            id = "v-4", plate = "ກງ 7731 (DEMO)", model = "Toyota Camry Hybrid",
            driver = "Vilayphone S.", status = "Available", mileageKm = 27420,
            insuranceExpiry = "2027-11-20", vehicleType = "Executive Sedan",
            fuelType = "Gasoline 95 / Hybrid", seats = 5, departmentCode = "FIN-BDG",
            nextServiceKm = 30000, fuelLevelPct = 86
        )
    )

    val meetingBookings = listOf(
        DemoMeetingBooking(
            id = "mt-1",
            roomName = "Boardroom Mekong (Floor 5)",
            title = "Phase 0 Architecture Sign-Off Review",
            organizer = "Dr. Bounmy Sengsavang",
            timeSlot = "09:00 – 11:00",
            attendees = 14,
            status = "Approved",
            qrCheckedIn = true,
            dateLabel = "2026-12-08",
            startHour = 9,
            endHour = 11,
            departmentCode = "EXEC",
            equipmentReserved = listOf("Lao-EN Interpretation Set", "Wireless Mic Kit"),
            cateringRequested = true,
            qrToken = "QR-MTG-0809-MK"
        ),
        DemoMeetingBooking(
            id = "mt-2",
            roomName = "Conference Room Champa (Floor 3)",
            title = "Q4 Budget Reservation Reconciliation",
            organizer = "Sengdao Keomany",
            timeSlot = "13:00 – 15:00",
            attendees = 8,
            status = "Approved",
            qrCheckedIn = false,
            dateLabel = "2026-12-08",
            startHour = 13,
            endHour = 15,
            departmentCode = "FIN-BDG",
            equipmentReserved = listOf("4K Laser Projector"),
            cateringRequested = false,
            qrToken = "QR-MTG-0813-CP"
        ),
        DemoMeetingBooking(
            id = "mt-3",
            roomName = "Training Lab A (Floor 2)",
            title = "Official Employee Excel Import Dry-Run",
            organizer = "Chanthala Sisouvong",
            timeSlot = "15:00 – 17:00",
            attendees = 12,
            status = "Pending",
            qrCheckedIn = false,
            dateLabel = "2026-12-08",
            startHour = 15,
            endHour = 17,
            departmentCode = "HR-ADM",
            equipmentReserved = listOf("Wireless Mic Kit"),
            cateringRequested = true,
            qrToken = "QR-MTG-0815-TL"
        ),
        DemoMeetingBooking(
            id = "mt-4",
            roomName = "Huddle Room Dok Champa (Floor 4)",
            title = "ZKTeco K50 Network Protocol Review",
            organizer = "Souksavanh Phommachanh",
            timeSlot = "10:00 – 11:00",
            attendees = 5,
            status = "Approved",
            qrCheckedIn = false,
            dateLabel = "2026-12-09",
            startHour = 10,
            endHour = 11,
            departmentCode = "OPS-IT",
            equipmentReserved = listOf("Logitech Rally Bar Kit"),
            cateringRequested = false,
            qrToken = "QR-MTG-0910-DC"
        )
    )

    val assets = listOf(
        DemoAssetItem(
            id = "as-1", assetTag = "LHSE-AST-0104",
            name = "Dell PowerEdge R760 Server",
            category = "IT Infrastructure",
            assignedTo = "Souksavanh Phommachanh (OPS-IT)",
            departmentCode = "OPS-IT",
            bookValueMlak = 310.0, status = "In Use",
            purchaseCostMlak = 420.0, usefulLifeYears = 5, accumulatedDepMlak = 110.0,
            acquisitionDate = "2025-07-01", location = "HQ Server Room (Floor 4)",
            serialNumber = "DL-R760-88412",
            tags = listOf("Critical", "Capitalized", "Warranty2028")
        ),
        DemoAssetItem(
            id = "as-2", assetTag = "LHSE-AST-0288",
            name = "ZKTeco K50 Biometric Terminal",
            category = "Attendance Hardware",
            assignedTo = "Chanthala Sisouvong (HR-ADM)",
            departmentCode = "HR-ADM",
            bookValueMlak = 8.5, status = "Active (Adapter Pending)",
            purchaseCostMlak = 12.0, usefulLifeYears = 4, accumulatedDepMlak = 3.5,
            acquisitionDate = "2025-09-10", location = "HQ Main Lobby Entrance",
            serialNumber = "ZK-K50-PENDING-AUDIT",
            tags = listOf("Biometric", "Module04", "AuditReady")
        ),
        DemoAssetItem(
            id = "as-3", assetTag = "LHSE-AST-0412",
            name = "Polycom Studio Boardroom Video System",
            category = "AV Equipment",
            assignedTo = "Dr. Bounmy Sengsavang Office",
            departmentCode = "EXEC",
            bookValueMlak = 42.0, status = "In Use",
            purchaseCostMlak = 60.0, usefulLifeYears = 5, accumulatedDepMlak = 18.0,
            acquisitionDate = "2025-04-18", location = "Boardroom Mekong (Floor 5)",
            serialNumber = "PL-X70-55091",
            tags = listOf("Boardroom", "Capitalized")
        ),
        DemoAssetItem(
            id = "as-4", assetTag = "LHSE-AST-0519",
            name = "Toyota Fortuner 4WD Executive Pool",
            category = "Fleet & Mobility",
            assignedTo = "Somchai Xayavong (Fleet)",
            departmentCode = "PRC-FLT",
            bookValueMlak = 685.0, status = "In Use",
            purchaseCostMlak = 920.0, usefulLifeYears = 7, accumulatedDepMlak = 235.0,
            acquisitionDate = "2024-03-01", location = "HQ Motor Pool Bay A",
            serialNumber = "TY-FTN-4820-LA",
            tags = listOf("Insured", "Capitalized", "Fleet")
        ),
        DemoAssetItem(
            id = "as-5", assetTag = "LHSE-AST-0603",
            name = "Enterprise Firewall & Core Switch Pair",
            category = "IT Infrastructure",
            assignedTo = "Khamla Vongphachanh (IT Sec)",
            departmentCode = "FIN-BDG",
            bookValueMlak = 148.0, status = "In Use",
            purchaseCostMlak = 195.0, usefulLifeYears = 5, accumulatedDepMlak = 47.0,
            acquisitionDate = "2025-08-12", location = "Finance Core Rack (Floor 3)",
            serialNumber = "FG-200F-33094",
            tags = listOf("Critical", "Security", "AuditReady")
        )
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

    val initialLeaveBalances = listOf(
        DemoLeaveBalance("ANNUAL", "Annual Leave", "ລາພັກປະຈຳປີ", 15.0, 3.0, 0.0),
        DemoLeaveBalance("SICK", "Sick Leave", "ລາປ່ວຍ", 30.0, 2.0, 2.0),
        DemoLeaveBalance("PERSONAL", "Personal / Family Leave", "ລາກິດສ່ວນຕົວ", 5.0, 1.0, 0.0),
        DemoLeaveBalance("STUDY", "Training & Study Leave", "ລາຝຶກອົບຮົມ / ສຶກສາ", 7.0, 2.0, 0.0)
    )

    val initialOvertimeRequests = listOf(
        DemoOvertimeRequest(
            id = "ot-1", refCode = "OT-2026-0084",
            empName = "Souksavanh Phommachanh (DEMO)", departmentCode = "OPS-IT",
            workDate = "05 Dec 2026", timeRange = "16:30 – 19:30", hours = 3.0,
            rateLabel = "1.5x Weekday", reason = "Phase 0 PostgreSQL schema security hardening & review",
            status = "Approved", approverStep = "Completed (Dept Head + HR Verified)"
        ),
        DemoOvertimeRequest(
            id = "ot-2", refCode = "OT-2026-0089",
            empName = "Sengdao Keomany (DEMO)", departmentCode = "FIN-BDG",
            workDate = "06 Dec 2026", timeRange = "08:30 – 12:30", hours = 4.0,
            rateLabel = "2.0x Weekend/Holiday", reason = "Q4 State Holding consolidated budget reconciliation",
            status = "Pending", approverStep = "Step 1/2: Executive / Dept Head Approval"
        )
    )

    val initialPerformanceEvals = listOf(
        DemoPerformanceEval(
            id = "ev-1", empCode = "LHSE-DEMO-014", empName = "Sengdao Keomany",
            departmentCode = "FIN-BDG", period = "2026-Q4",
            kpiScore = 94, competencyScore = 91, attendanceScore = 96,
            finalScore = 93.5, ratingBand = "A+ Outstanding",
            status = "Finalized", reviewerNote = "Zero budget overruns and timely Q4 Ministry reporting."
        ),
        DemoPerformanceEval(
            id = "ev-2", empCode = "LHSE-DEMO-048", empName = "Souksavanh Phommachanh",
            departmentCode = "OPS-IT", period = "2026-Q4",
            kpiScore = 92, competencyScore = 90, attendanceScore = 94,
            finalScore = 91.8, ratingBand = "A+ Outstanding",
            status = "Finalized", reviewerNote = "Delivered complete 19-module Phase 0 enterprise blueprint ahead of gate."
        ),
        DemoPerformanceEval(
            id = "ev-3", empCode = "LHSE-DEMO-061", empName = "Anousone Phengsavat",
            departmentCode = "OPS-IT", period = "2026-Q4",
            kpiScore = 84, competencyScore = 82, attendanceScore = 88,
            finalScore = 84.2, ratingBand = "A Exceeds",
            status = "HR Review", reviewerNote = "Strong investment modeling; continue cross-department coordination."
        )
    )

    val initialSalaryStructures = listOf(
        DemoSalaryStructure(
            id = "ss-g9", gradeCode = "G9 • EXEC",
            bandTitleEn = "Executive Board & Managing Director",
            bandTitleLo = "ຄະນະບໍລິຫານ ແລະ ຜູ້ອຳນວຍການໃຫຍ່",
            linkedPositions = "Managing Director, Deputy MD (EXEC)",
            minBaseMlak = 22.0, midBaseMlak = 26.5, maxBaseMlak = 31.0,
            positionAllowancePct = 20.0, statutoryLssEligible = true
        ),
        DemoSalaryStructure(
            id = "ss-g7", gradeCode = "G7 • HEAD",
            bandTitleEn = "Department Head & Chief Auditor",
            bandTitleLo = "ຫົວໜ້າພະແນກ ແລະ ຫົວໜ້າກວດສອບ",
            linkedPositions = "Head of Finance, Procurement Lead, Internal Auditor",
            minBaseMlak = 14.5, midBaseMlak = 17.5, maxBaseMlak = 20.5,
            positionAllowancePct = 15.0, statutoryLssEligible = true
        ),
        DemoSalaryStructure(
            id = "ss-g5", gradeCode = "G5 • SPEC",
            bandTitleEn = "Senior Officer & Enterprise Specialist",
            bandTitleLo = "ພະນັກງານອາວຸໂສ ແລະ ຊ່ຽວຊານສະເພາະດ້ານ",
            linkedPositions = "Enterprise IT Architect, Senior HR Officer",
            minBaseMlak = 10.5, midBaseMlak = 13.0, maxBaseMlak = 15.5,
            positionAllowancePct = 10.0, statutoryLssEligible = true
        ),
        DemoSalaryStructure(
            id = "ss-g3", gradeCode = "G3 • OFF",
            bandTitleEn = "Analyst & Administrative Officer",
            bandTitleLo = "ນັກວິເຄາະ ແລະ ພະນັກງານວິຊາການ",
            linkedPositions = "Investment Analyst, Document Registry Officer",
            minBaseMlak = 7.5, midBaseMlak = 9.4, maxBaseMlak = 11.2,
            positionAllowancePct = 6.0, statutoryLssEligible = true
        )
    )

    val initialPayrollComponents = listOf(
        DemoPayrollComponent(
            id = "pc-alw-pos", code = "ALW-POS",
            nameEn = "Position & Responsibility Allowance",
            nameLo = "ເງິນອຸດໜູນຕຳແໜ່ງ ແລະ ຄວາມຮັບຜິດຊອບ",
            category = PayrollComponentCategory.ALLOWANCE,
            calculationRule = "6%–20% of Base by Grade",
            defaultAmountMlak = 2.1, taxable = true,
            sourceModule = "Module 02 • Positions"
        ),
        DemoPayrollComponent(
            id = "pc-alw-trn", code = "ALW-TRN",
            nameEn = "Fuel & Commute Allowance",
            nameLo = "ເງິນອຸດໜູນນ້ຳມັນ ແລະ ການເດີນທາງ",
            category = PayrollComponentCategory.ALLOWANCE,
            calculationRule = "Fixed Monthly Stipend",
            defaultAmountMlak = 1.2, taxable = false,
            sourceModule = "Module 06 • Policy"
        ),
        DemoPayrollComponent(
            id = "pc-alw-mel", code = "ALW-MEL",
            nameEn = "Attendance & Meal Stipend",
            nameLo = "ເງິນອຸດໜູນອາຫານ ແລະ ການມາວຽກ",
            category = PayrollComponentCategory.ALLOWANCE,
            calculationRule = "Synced w/ ZKTeco + GPS Days",
            defaultAmountMlak = 0.85, taxable = false,
            sourceModule = "Module 04 • Attendance"
        ),
        DemoPayrollComponent(
            id = "pc-alw-ot", code = "ALW-OT",
            nameEn = "Approved Overtime Payout (1.5x / 2.0x)",
            nameLo = "ເງິນລ່ວງເວລາ OT (1.5x / 2.0x)",
            category = PayrollComponentCategory.ALLOWANCE,
            calculationRule = "Approved OT Hours > 16:00",
            defaultAmountMlak = 0.95, taxable = true,
            sourceModule = "Module 05 • Leave & HR"
        ),
        DemoPayrollComponent(
            id = "pc-ded-lsso", code = "DED-LSSO",
            nameEn = "Social Security (LSSO Employee 5.5%)",
            nameLo = "ປະກັນສັງຄົມພາກພະນັກງານ (5.5%)",
            category = PayrollComponentCategory.DEDUCTION,
            calculationRule = "5.5% Statutory Cap (Employer 6.0%)",
            defaultAmountMlak = 0.25, taxable = false,
            sourceModule = "Statutory • Lao LSSO"
        ),
        DemoPayrollComponent(
            id = "pc-ded-pit", code = "DED-PIT",
            nameEn = "Personal Income Tax (Progressive PIT)",
            nameLo = "ອາກອນລາຍໄດ້ສ່ວນບຸກຄົນ (ຂັ້ນໄດ)",
            category = PayrollComponentCategory.DEDUCTION,
            calculationRule = "Lao Tax Brackets (0%–25%)",
            defaultAmountMlak = 1.45, taxable = false,
            sourceModule = "Statutory • MOF Lao PDR"
        ),
        DemoPayrollComponent(
            id = "pc-ded-wlf", code = "DED-WLF",
            nameEn = "LHSE Staff Welfare & Union Fund",
            nameLo = "ກອງທຶນສະຫວັດດີການພະນັກງານ LHSE",
            category = PayrollComponentCategory.DEDUCTION,
            calculationRule = "Fixed Monthly Contribution",
            defaultAmountMlak = 0.15, taxable = false,
            sourceModule = "Module 06 • Welfare"
        ),
        DemoPayrollComponent(
            id = "pc-ded-att", code = "DED-LATE",
            nameEn = "Late Arrival / Unpaid Leave Adjustment",
            nameLo = "ຫັກເງິນມາຊ້າ / ລາພັກບໍ່ຮັບເງິນເດືອນ",
            category = PayrollComponentCategory.DEDUCTION,
            calculationRule = "Auto-Computed from ZKTeco/GPS",
            defaultAmountMlak = 0.0, taxable = false,
            sourceModule = "Module 04 • Attendance"
        )
    )

    val initialPayslips = listOf(
        DemoPayslip(
            id = "ps-2026-12-e1", slipNumber = "PAY-2026-12-001", period = "2026-12",
            empId = "e1", empCode = "LHSE-DEMO-001",
            empNameEn = "Dr. Bounmy Sengsavang", empNameLo = "ດຣ. ບຸນມີ ແສງສະຫວ່າງ",
            departmentCode = "EXEC", costCenter = "CC-1000",
            position = "Managing Director", gradeCode = "G9 • EXEC",
            bankAccountMasked = "BCEL •••• 1001",
            baseSalaryMlak = 26.50,
            allowances = listOf(
                DemoPayslipLine("Position Allowance (20%)", "ອຸດໜູນຕຳແໜ່ງ (20%)", 5.30, "Grade G9"),
                DemoPayslipLine("Fuel & Executive Transport", "ອຸດໜູນນ້ຳມັນ ແລະ ພາຫະນະ", 2.00, "Fixed"),
                DemoPayslipLine("Attendance & Meal Stipend", "ອຸດໜູນອາຫານ/ການມາວຽກ", 0.85, "22/22 days")
            ),
            deductions = listOf(
                DemoPayslipLine("Lao Social Security (LSSO 5.5%)", "ປະກັນສັງຄົມ (5.5%)", 0.25, "Statutory cap"),
                DemoPayslipLine("Personal Income Tax (PIT)", "ອາກອນລາຍໄດ້ສ່ວນບຸກຄົນ", 4.15, "Progressive"),
                DemoPayslipLine("LHSE Welfare Fund", "ກອງທຶນສະຫວັດດີການ", 0.20, "Monthly")
            ),
            status = "Pending Approval",
            qrVerificationHash = "PAY-QR-91E4-88A1"
        ),
        DemoPayslip(
            id = "ps-2026-12-e2", slipNumber = "PAY-2026-12-014", period = "2026-12",
            empId = "e2", empCode = "LHSE-DEMO-014",
            empNameEn = "Sengdao Keomany", empNameLo = "ແສງດາວ ແກ້ວມະນີ",
            departmentCode = "FIN-BDG", costCenter = "CC-3000",
            position = "Head of Finance & Budget", gradeCode = "G7 • HEAD",
            bankAccountMasked = "BCEL •••• 3014",
            baseSalaryMlak = 17.50,
            allowances = listOf(
                DemoPayslipLine("Position Allowance (15%)", "ອຸດໜູນຕຳແໜ່ງ (15%)", 2.63, "Grade G7"),
                DemoPayslipLine("Fuel & Commute Allowance", "ອຸດໜູນນ້ຳມັນ", 1.20, "Fixed"),
                DemoPayslipLine("Attendance & Meal Stipend", "ອຸດໜູນອາຫານ", 0.85, "ZKTeco K50"),
                DemoPayslipLine("Overtime Payout (4.0h @ 2.0x)", "ເງິນ OT (4.0 ຊມ)", 0.82, "OT-2026-0089")
            ),
            deductions = listOf(
                DemoPayslipLine("Lao Social Security (LSSO 5.5%)", "ປະກັນສັງຄົມ (5.5%)", 0.25, "Statutory cap"),
                DemoPayslipLine("Personal Income Tax (PIT)", "ອາກອນລາຍໄດ້ສ່ວນບຸກຄົນ", 2.15, "Progressive"),
                DemoPayslipLine("LHSE Welfare Fund", "ກອງທຶນສະຫວັດດີການ", 0.15, "Monthly")
            ),
            status = "Pending Approval",
            qrVerificationHash = "PAY-QR-44C2-71F0"
        ),
        DemoPayslip(
            id = "ps-2026-12-e5", slipNumber = "PAY-2026-12-048", period = "2026-12",
            empId = "e5", empCode = "LHSE-DEMO-048",
            empNameEn = "Souksavanh Phommachanh", empNameLo = "ສຸກສະຫວັນ ພົມມະຈັນ",
            departmentCode = "OPS-IT", costCenter = "CC-5000",
            position = "Enterprise IT Architect", gradeCode = "G5 • SPEC",
            bankAccountMasked = "LDB •••• 5048",
            baseSalaryMlak = 13.80,
            allowances = listOf(
                DemoPayslipLine("Position Allowance (10%)", "ອຸດໜູນຕຳແໜ່ງ (10%)", 1.38, "Grade G5"),
                DemoPayslipLine("Fuel & Commute Allowance", "ອຸດໜູນນ້ຳມັນ", 1.20, "Fixed"),
                DemoPayslipLine("Attendance & Meal Stipend", "ອຸດໜູນອາຫານ", 0.85, "GPS 50m"),
                DemoPayslipLine("Overtime Payout (3.0h @ 1.5x)", "ເງິນ OT (3.0 ຊມ)", 0.54, "OT-2026-0084")
            ),
            deductions = listOf(
                DemoPayslipLine("Lao Social Security (LSSO 5.5%)", "ປະກັນສັງຄົມ (5.5%)", 0.25, "Statutory cap"),
                DemoPayslipLine("Personal Income Tax (PIT)", "ອາກອນລາຍໄດ້ສ່ວນບຸກຄົນ", 1.42, "Progressive"),
                DemoPayslipLine("LHSE Welfare Fund", "ກອງທຶນສະຫວັດດີການ", 0.15, "Monthly")
            ),
            status = "Calculated",
            qrVerificationHash = "PAY-QR-78B0-33D9"
        ),
        DemoPayslip(
            id = "ps-2026-12-e6", slipNumber = "PAY-2026-12-061", period = "2026-12",
            empId = "e6", empCode = "LHSE-DEMO-061",
            empNameEn = "Anousone Phengsavat", empNameLo = "ອານຸສອນ ເພັງສະຫວັດ",
            departmentCode = "OPS-IT", costCenter = "CC-5000",
            position = "Investment Analyst", gradeCode = "G3 • OFF",
            bankAccountMasked = "BCEL •••• 6061",
            baseSalaryMlak = 9.80,
            allowances = listOf(
                DemoPayslipLine("Position Allowance (6%)", "ອຸດໜູນຕຳແໜ່ງ (6%)", 0.59, "Grade G3"),
                DemoPayslipLine("Fuel & Commute Allowance", "ອຸດໜູນນ້ຳມັນ", 1.00, "Fixed"),
                DemoPayslipLine("Attendance & Meal Stipend", "ອຸດໜູນອາຫານ", 0.85, "GPS 50m")
            ),
            deductions = listOf(
                DemoPayslipLine("Lao Social Security (LSSO 5.5%)", "ປະກັນສັງຄົມ (5.5%)", 0.25, "Statutory cap"),
                DemoPayslipLine("Personal Income Tax (PIT)", "ອາກອນລາຍໄດ້ສ່ວນບຸກຄົນ", 0.64, "Progressive"),
                DemoPayslipLine("LHSE Welfare Fund", "ກອງທຶນສະຫວັດດີການ", 0.15, "Monthly")
            ),
            status = "Calculated",
            qrVerificationHash = "PAY-QR-55A9-12E4"
        ),
        DemoPayslip(
            id = "ps-2026-12-e3", slipNumber = "PAY-2026-12-022", period = "2026-12",
            empId = "e3", empCode = "LHSE-DEMO-022",
            empNameEn = "Chanthala Sisouvong", empNameLo = "ຈັນທະລາ ສີສຸວົງ",
            departmentCode = "HR-ADM", costCenter = "CC-2000",
            position = "Senior HR Officer", gradeCode = "G5 • SPEC",
            bankAccountMasked = "BCEL •••• 2022",
            baseSalaryMlak = 12.80,
            allowances = listOf(
                DemoPayslipLine("Position Allowance (10%)", "ອຸດໜູນຕຳແໜ່ງ (10%)", 1.28, "Grade G5"),
                DemoPayslipLine("Fuel & Commute Allowance", "ອຸດໜູນນ້ຳມັນ", 1.20, "Fixed"),
                DemoPayslipLine("Attendance & Meal Stipend", "ອຸດໜູນອາຫານ", 0.85, "GPS 50m")
            ),
            deductions = listOf(
                DemoPayslipLine("Lao Social Security (LSSO 5.5%)", "ປະກັນສັງຄົມ (5.5%)", 0.25, "Statutory cap"),
                DemoPayslipLine("Personal Income Tax (PIT)", "ອາກອນລາຍໄດ້ສ່ວນບຸກຄົນ", 1.18, "Progressive"),
                DemoPayslipLine("LHSE Welfare Fund", "ກອງທຶນສະຫວັດດີການ", 0.15, "Monthly")
            ),
            status = "Pending Approval",
            qrVerificationHash = "PAY-QR-62F1-90B7"
        ),
        DemoPayslip(
            id = "ps-2026-11-e6", slipNumber = "PAY-2026-11-061", period = "2026-11",
            empId = "e6", empCode = "LHSE-DEMO-061",
            empNameEn = "Anousone Phengsavat", empNameLo = "ອານຸສອນ ເພັງສະຫວັດ",
            departmentCode = "OPS-IT", costCenter = "CC-5000",
            position = "Investment Analyst", gradeCode = "G3 • OFF",
            bankAccountMasked = "BCEL •••• 6061",
            baseSalaryMlak = 9.80,
            allowances = listOf(
                DemoPayslipLine("Position Allowance (6%)", "ອຸດໜູນຕຳແໜ່ງ (6%)", 0.59, "Grade G3"),
                DemoPayslipLine("Fuel & Commute Allowance", "ອຸດໜູນນ້ຳມັນ", 1.00, "Fixed"),
                DemoPayslipLine("Attendance & Meal Stipend", "ອຸດໜູນອາຫານ", 0.85, "21/21 days")
            ),
            deductions = listOf(
                DemoPayslipLine("Lao Social Security (LSSO 5.5%)", "ປະກັນສັງຄົມ (5.5%)", 0.25, "Statutory cap"),
                DemoPayslipLine("Personal Income Tax (PIT)", "ອາກອນລາຍໄດ້ສ່ວນບຸກຄົນ", 0.64, "Progressive"),
                DemoPayslipLine("LHSE Welfare Fund", "ກອງທຶນສະຫວັດດີການ", 0.15, "Monthly")
            ),
            status = "Paid",
            qrVerificationHash = "PAY-QR-19D3-48C0"
        ),
        DemoPayslip(
            id = "ps-2026-11-e2", slipNumber = "PAY-2026-11-014", period = "2026-11",
            empId = "e2", empCode = "LHSE-DEMO-014",
            empNameEn = "Sengdao Keomany", empNameLo = "ແສງດາວ ແກ້ວມະນີ",
            departmentCode = "FIN-BDG", costCenter = "CC-3000",
            position = "Head of Finance & Budget", gradeCode = "G7 • HEAD",
            bankAccountMasked = "BCEL •••• 3014",
            baseSalaryMlak = 17.50,
            allowances = listOf(
                DemoPayslipLine("Position Allowance (15%)", "ອຸດໜູນຕຳແໜ່ງ (15%)", 2.63, "Grade G7"),
                DemoPayslipLine("Fuel & Commute Allowance", "ອຸດໜູນນ້ຳມັນ", 1.20, "Fixed"),
                DemoPayslipLine("Attendance & Meal Stipend", "ອຸດໜູນອາຫານ", 0.85, "ZKTeco K50")
            ),
            deductions = listOf(
                DemoPayslipLine("Lao Social Security (LSSO 5.5%)", "ປະກັນສັງຄົມ (5.5%)", 0.25, "Statutory cap"),
                DemoPayslipLine("Personal Income Tax (PIT)", "ອາກອນລາຍໄດ້ສ່ວນບຸກຄົນ", 1.98, "Progressive"),
                DemoPayslipLine("LHSE Welfare Fund", "ກອງທຶນສະຫວັດດີການ", 0.15, "Monthly")
            ),
            status = "Paid",
            qrVerificationHash = "PAY-QR-31E8-64A2"
        )
    )

    val initialBudgetReservations = listOf(
        DemoBudgetReservation(
            id = "res-1",
            refCode = "PR-2026-0194",
            budgetLineId = "bg-5",
            departmentCode = "OPS-IT",
            purpose = "Enterprise Server Cluster & HA Firewall Refresh (DEMO)",
            amountMlak = 420.0,
            status = "Reserved (Locked)",
            createdBy = "Souksavanh Phommachanh (DEMO)",
            createdAt = "05 Dec 2026"
        ),
        DemoBudgetReservation(
            id = "res-2",
            refCode = "PR-2026-0198",
            budgetLineId = "bg-2",
            departmentCode = "HR-ADM",
            purpose = "Annual Office Stationery Framework PO (DEMO)",
            amountMlak = 85.0,
            status = "Committed Actual",
            createdBy = "Chanthala Sisouvong (DEMO)",
            createdAt = "04 Dec 2026"
        ),
        DemoBudgetReservation(
            id = "res-3",
            refCode = "FLT-MNT-2026-044",
            budgetLineId = "bg-4",
            departmentCode = "PRC-FLT",
            purpose = "Q4 Fleet Preventive Maintenance & Tire Contract (DEMO)",
            amountMlak = 290.0,
            status = "Reserved (Locked)",
            createdBy = "Phouthone Inthavong (DEMO)",
            createdAt = "03 Dec 2026"
        ),
        DemoBudgetReservation(
            id = "res-4",
            refCode = "FIN-AUD-2026-012",
            budgetLineId = "bg-3",
            departmentCode = "FIN-BDG",
            purpose = "External Statutory Audit Retainer (DEMO)",
            amountMlak = 180.0,
            status = "Reserved (Locked)",
            createdBy = "Sengdao Keomany (DEMO)",
            createdAt = "02 Dec 2026"
        )
    )

    val initialSupplierQuotes = listOf(
        DemoSupplierQuote(
            id = "qt-1", prNumber = "PR-2026-0194",
            supplierName = "LaoTech Enterprise Co. (DEMO)",
            quoteRef = "RFQ-2026-194-A", quotedMlak = 412.0,
            deliveryDays = 14, warrantyMonths = 36,
            technicalScore = 95, commercialScore = 93,
            compliancePassed = true, selected = false
        ),
        DemoSupplierQuote(
            id = "qt-2", prNumber = "PR-2026-0194",
            supplierName = "Mekong Systems Integration (DEMO)",
            quoteRef = "RFQ-2026-194-B", quotedMlak = 438.0,
            deliveryDays = 21, warrantyMonths = 24,
            technicalScore = 88, commercialScore = 84,
            compliancePassed = true, selected = false
        ),
        DemoSupplierQuote(
            id = "qt-3", prNumber = "PR-2026-0194",
            supplierName = "Vientiane IT Solutions (DEMO)",
            quoteRef = "RFQ-2026-194-C", quotedMlak = 445.0,
            deliveryDays = 18, warrantyMonths = 24,
            technicalScore = 84, commercialScore = 80,
            compliancePassed = true, selected = false
        ),
        DemoSupplierQuote(
            id = "qt-4", prNumber = "PR-2026-0201",
            supplierName = "Lao Biometrics & Security Co. (DEMO)",
            quoteRef = "RFQ-2026-201-A", quotedMlak = 26.5,
            deliveryDays = 7, warrantyMonths = 24,
            technicalScore = 92, commercialScore = 91,
            compliancePassed = true, selected = false
        ),
        DemoSupplierQuote(
            id = "qt-5", prNumber = "PR-2026-0201",
            supplierName = "Champa Office Tech (DEMO)",
            quoteRef = "RFQ-2026-201-B", quotedMlak = 29.0,
            deliveryDays = 10, warrantyMonths = 12,
            technicalScore = 81, commercialScore = 79,
            compliancePassed = true, selected = false
        ),
        DemoSupplierQuote(
            id = "qt-6", prNumber = "PR-2026-0198",
            supplierName = "Vientiane Supply Group (DEMO)",
            quoteRef = "RFQ-2026-198-A", quotedMlak = 82.0,
            deliveryDays = 5, warrantyMonths = 12,
            technicalScore = 91, commercialScore = 94,
            compliancePassed = true, selected = true
        )
    )

    val initialPurchaseOrders = listOf(
        DemoPurchaseOrder(
            id = "po-1", poNumber = "PO-2026-0118",
            prNumber = "PR-2026-0198",
            supplierName = "Vientiane Supply Group (DEMO)",
            departmentCode = "HR-ADM",
            title = "Annual Office Stationery Framework",
            amountMlak = 82.0,
            budgetLockRef = "RES-PR-2026-0198 (No Dupe)",
            deliveryDeadline = "18 Dec 2026",
            status = "PO Issued",
            goodsReceiptNote = null
        ),
        DemoPurchaseOrder(
            id = "po-2", poNumber = "PO-2026-0109",
            prNumber = "PR-2026-0177",
            supplierName = "Vientiane Commercial Fleet Parts (DEMO)",
            departmentCode = "PRC-FLT",
            title = "Executive Fleet Annual Tire & Service Kit",
            amountMlak = 114.5,
            budgetLockRef = "RES-FLT-2026-044 (Actual)",
            deliveryDeadline = "01 Dec 2026",
            status = "Goods Received",
            goodsReceiptNote = "GRN-2026-0092 • Inspected & Accepted"
        )
    )

    val initialAssetAssignments = listOf(
        DemoAssetAssignmentLog(
            id = "asg-1", assetTag = "LHSE-AST-0104",
            assetName = "Dell PowerEdge R760 Server",
            fromCustodian = "Procurement GRN Intake",
            toCustodian = "Souksavanh Phommachanh (OPS-IT)",
            departmentCode = "OPS-IT",
            location = "HQ Server Room (Floor 4)",
            transferDate = "01 Jul 2025",
            status = "Active Custody",
            note = "Tagged directly from PO-2025-0084 Goods Receipt"
        ),
        DemoAssetAssignmentLog(
            id = "asg-2", assetTag = "LHSE-AST-0288",
            assetName = "ZKTeco K50 Biometric Terminal",
            fromCustodian = "IT Hardware Staging",
            toCustodian = "Chanthala Sisouvong (HR-ADM)",
            departmentCode = "HR-ADM",
            location = "HQ Main Lobby Entrance",
            transferDate = "15 Sep 2025",
            status = "Active Custody",
            note = "Installed at lobby; network protocol pending IT audit"
        ),
        DemoAssetAssignmentLog(
            id = "asg-3", assetTag = "LHSE-AST-0412",
            assetName = "Polycom Studio Boardroom Video System",
            fromCustodian = "HR-ADM Facility Store",
            toCustodian = "Dr. Bounmy Sengsavang Office",
            departmentCode = "EXEC",
            location = "Boardroom Mekong (Floor 5)",
            transferDate = "22 Apr 2025",
            status = "Completed",
            note = "Executive boardroom upgrade handover signed"
        )
    )

    val initialDepreciationLogs = listOf(
        DemoDepreciationLog(
            id = "dep-1", period = "2026-11",
            assetTag = "LHSE-AST-0104", assetName = "Dell PowerEdge R760 Server",
            method = "Straight-Line (5y)",
            monthlyExpenseMlak = 7.00, accumulatedMlak = 110.00, closingBookValueMlak = 310.00,
            postedBy = "Vanhxay Luangpraseuth (DEMO)"
        ),
        DemoDepreciationLog(
            id = "dep-2", period = "2026-11",
            assetTag = "LHSE-AST-0519", assetName = "Toyota Fortuner 4WD Executive Pool",
            method = "Straight-Line (7y)",
            monthlyExpenseMlak = 10.95, accumulatedMlak = 235.00, closingBookValueMlak = 685.00,
            postedBy = "Vanhxay Luangpraseuth (DEMO)"
        ),
        DemoDepreciationLog(
            id = "dep-3", period = "2026-11",
            assetTag = "LHSE-AST-0603", assetName = "Enterprise Firewall & Core Switch Pair",
            method = "Straight-Line (5y)",
            monthlyExpenseMlak = 3.25, accumulatedMlak = 47.00, closingBookValueMlak = 148.00,
            postedBy = "Vanhxay Luangpraseuth (DEMO)"
        ),
        DemoDepreciationLog(
            id = "dep-4", period = "2026-11",
            assetTag = "LHSE-AST-0412", assetName = "Polycom Studio Boardroom Video System",
            method = "Straight-Line (5y)",
            monthlyExpenseMlak = 1.00, accumulatedMlak = 18.00, closingBookValueMlak = 42.00,
            postedBy = "Vanhxay Luangpraseuth (DEMO)"
        )
    )

    val meetingRooms = listOf(
        DemoMeetingRoom(
            id = "rm-1",
            name = "Boardroom Mekong (Floor 5)",
            floor = "Floor 5 • Executive Wing",
            capacity = 18,
            amenities = listOf("Polycom 4K VC", "Dual 85\" Displays", "Executive Catering", "QR Door Tablet"),
            requiresExecApproval = true,
            status = "Occupied"
        ),
        DemoMeetingRoom(
            id = "rm-2",
            name = "Conference Room Champa (Floor 3)",
            floor = "Floor 3 • Finance & Admin",
            capacity = 12,
            amenities = listOf("4K Projector", "Wireless Cast", "Glass Whiteboard", "QR Check-In"),
            requiresExecApproval = false,
            status = "Available"
        ),
        DemoMeetingRoom(
            id = "rm-3",
            name = "Training Lab A (Floor 2)",
            floor = "Floor 2 • Learning Center",
            capacity = 24,
            amenities = listOf("Dual Projectors", "PA Audio System", "24 Power Outlets"),
            requiresExecApproval = false,
            status = "Available"
        ),
        DemoMeetingRoom(
            id = "rm-4",
            name = "Huddle Room Dok Champa (Floor 4)",
            floor = "Floor 4 • Operations & IT",
            capacity = 6,
            amenities = listOf("55\" Smart Display", "USB-C Dock", "Acoustic Glass"),
            requiresExecApproval = false,
            status = "Available"
        )
    )

    val initialEquipmentResources = listOf(
        DemoEquipmentResource(
            id = "eq-1", code = "EQ-AV-01",
            name = "4K Laser Portable Projector",
            category = "AV & Projection",
            totalUnits = 3, availableUnits = 2,
            location = "IT Media Store (Floor 2)",
            status = "Available"
        ),
        DemoEquipmentResource(
            id = "eq-2", code = "EQ-VC-02",
            name = "Logitech Rally Bar Mobile Kit",
            category = "Conferencing",
            totalUnits = 2, availableUnits = 1,
            location = "IT Media Store (Floor 2)",
            status = "Low Stock"
        ),
        DemoEquipmentResource(
            id = "eq-3", code = "EQ-INT-03",
            name = "Lao-EN Interpretation Set (20x)",
            category = "Interpretation",
            totalUnits = 2, availableUnits = 1,
            location = "Executive Secretariat (Floor 5)",
            status = "Low Stock"
        ),
        DemoEquipmentResource(
            id = "eq-4", code = "EQ-MIC-04",
            name = "Wireless Dual Lapel & Podium Mic Kit",
            category = "Audio & PA",
            totalUnits = 4, availableUnits = 3,
            location = "Facilities Desk (Floor 1)",
            status = "Available"
        ),
        DemoEquipmentResource(
            id = "eq-5", code = "EQ-TAB-05",
            name = "Executive E-Sign Tablet Kiosk",
            category = "Presentation",
            totalUnits = 3, availableUnits = 3,
            location = "E-Office Vault (Floor 3)",
            status = "Available"
        )
    )

    val initialEquipmentReservations = listOf(
        DemoEquipmentReservation(
            id = "eqr-1", reservationCode = "RES-EQ-2026-041",
            equipmentCode = "EQ-INT-03", equipmentName = "Lao-EN Interpretation Set (20x)",
            bookedBy = "Dr. Bounmy Sengsavang", departmentCode = "EXEC",
            dateLabel = "2026-12-08", timeSlot = "09:00 – 11:00",
            linkedRoom = "Boardroom Mekong (Floor 5)", quantity = 1, status = "Checked Out"
        ),
        DemoEquipmentReservation(
            id = "eqr-2", reservationCode = "RES-EQ-2026-042",
            equipmentCode = "EQ-AV-01", equipmentName = "4K Laser Portable Projector",
            bookedBy = "Sengdao Keomany", departmentCode = "FIN-BDG",
            dateLabel = "2026-12-08", timeSlot = "13:00 – 15:00",
            linkedRoom = "Conference Room Champa (Floor 3)", quantity = 1, status = "Reserved"
        ),
        DemoEquipmentReservation(
            id = "eqr-3", reservationCode = "RES-EQ-2026-043",
            equipmentCode = "EQ-VC-02", equipmentName = "Logitech Rally Bar Mobile Kit",
            bookedBy = "Souksavanh Phommachanh", departmentCode = "OPS-IT",
            dateLabel = "2026-12-09", timeSlot = "10:00 – 11:00",
            linkedRoom = "Huddle Room Dok Champa (Floor 4)", quantity = 1, status = "Reserved"
        )
    )

    val initialFleetTrips = listOf(
        DemoFleetTripBooking(
            id = "trp-1", tripCode = "FLT-2026-0318",
            vehicleId = "v-1", plate = "ກກ 4820 (DEMO)", vehicleModel = "Toyota Fortuner 4WD",
            driver = "Somchai Xayavong", requester = "Dr. Bounmy Sengsavang",
            departmentCode = "EXEC", destination = "Ministry of Finance HQ, That Luang",
            dateLabel = "2026-12-08", timeSlot = "08:00 – 12:00", startHour = 8, endHour = 12,
            estimatedKm = 34, status = "Dispatched"
        ),
        DemoFleetTripBooking(
            id = "trp-2", tripCode = "FLT-2026-0319",
            vehicleId = "v-2", plate = "ກຂ 9104 (DEMO)", vehicleModel = "Toyota HiAce Executive Van",
            driver = "Bounthan Keo", requester = "Sengdao Keomany",
            departmentCode = "FIN-BDG", destination = "EDL-Generation Subsidiary Audit Site",
            dateLabel = "2026-12-08", timeSlot = "13:00 – 16:00", startHour = 13, endHour = 16,
            estimatedKm = 52, status = "Scheduled"
        ),
        DemoFleetTripBooking(
            id = "trp-3", tripCode = "FLT-2026-0320",
            vehicleId = "v-4", plate = "ກງ 7731 (DEMO)", vehicleModel = "Toyota Camry Hybrid",
            driver = "Vilayphone S.", requester = "Chanthala Sisouvong",
            departmentCode = "HR-ADM", destination = "Social Security Office Vientiane",
            dateLabel = "2026-12-09", timeSlot = "09:00 – 11:00", startHour = 9, endHour = 11,
            estimatedKm = 22, status = "Scheduled"
        ),
        DemoFleetTripBooking(
            id = "trp-4", tripCode = "FLT-2026-0314",
            vehicleId = "v-1", plate = "ກກ 4820 (DEMO)", vehicleModel = "Toyota Fortuner 4WD",
            driver = "Somchai Xayavong", requester = "Phouthone Inthavong",
            departmentCode = "PRC-FLT", destination = "Wattay International Airport Protocol",
            dateLabel = "2026-12-07", timeSlot = "14:00 – 17:00", startHour = 14, endHour = 17,
            estimatedKm = 28, status = "Completed"
        )
    )

    val initialFuelLogs = listOf(
        DemoFuelLog(
            id = "fl-1", voucherCode = "FUEL-2026-0891",
            vehicleId = "v-1", plate = "ກກ 4820 (DEMO)", vehicleModel = "Toyota Fortuner 4WD",
            dateLabel = "2026-12-07", liters = 62.5, costMlak = 1.38,
            odometerKm = 64180, station = "PTT Lane Xang Avenue",
            fuelType = "Diesel", loggedBy = "Somchai Xayavong"
        ),
        DemoFuelLog(
            id = "fl-2", voucherCode = "FUEL-2026-0887",
            vehicleId = "v-2", plate = "ກຂ 9104 (DEMO)", vehicleModel = "Toyota HiAce Executive Van",
            dateLabel = "2026-12-06", liters = 58.0, costMlak = 1.28,
            odometerKm = 41850, station = "Lao State Fuel Co. Station #2",
            fuelType = "Diesel", loggedBy = "Bounthan Keo"
        ),
        DemoFuelLog(
            id = "fl-3", voucherCode = "FUEL-2026-0882",
            vehicleId = "v-4", plate = "ກງ 7731 (DEMO)", vehicleModel = "Toyota Camry Hybrid",
            dateLabel = "2026-12-04", liters = 40.0, costMlak = 1.04,
            odometerKm = 27390, station = "PTT Phonxay",
            fuelType = "Gasoline 95", loggedBy = "Vilayphone S."
        ),
        DemoFuelLog(
            id = "fl-4", voucherCode = "FUEL-2026-0875",
            vehicleId = "v-3", plate = "ກຄ 2219 (DEMO)", vehicleModel = "Ford Ranger 4x4 Pickup",
            dateLabel = "2026-12-02", liters = 70.0, costMlak = 1.54,
            odometerKm = 98490, station = "Lao State Fuel Co. Station #1",
            fuelType = "Diesel", loggedBy = "Khamphanh P."
        )
    )

    val initialMaintenanceRecords = listOf(
        DemoMaintenanceRecord(
            id = "mnt-1", workOrderCode = "WO-FLT-2026-044",
            vehicleId = "v-3", plate = "ກຄ 2219 (DEMO)", vehicleModel = "Ford Ranger 4x4 Pickup",
            serviceType = "100,000 km Major Service & Brake Pads",
            scheduledDate = "2026-12-08", dueOdometerKm = 100000,
            estimatedCostMlak = 14.5, workshop = "Lao Ford City Service Center",
            status = "In Service", notes = "Front suspension bushings + timing belt inspection"
        ),
        DemoMaintenanceRecord(
            id = "mnt-2", workOrderCode = "WO-FLT-2026-046",
            vehicleId = "v-1", plate = "ກກ 4820 (DEMO)", vehicleModel = "Toyota Fortuner 4WD",
            serviceType = "65,000 km Preventive Oil & Filter Service",
            scheduledDate = "2026-12-14", dueOdometerKm = 65000,
            estimatedCostMlak = 4.2, workshop = "Lao Toyota Service Vientiane",
            status = "Scheduled", notes = "Due within 790 km; linked to PRC-FLT budget"
        ),
        DemoMaintenanceRecord(
            id = "mnt-3", workOrderCode = "WO-FLT-2026-039",
            vehicleId = "v-2", plate = "ກຂ 9104 (DEMO)", vehicleModel = "Toyota HiAce Executive Van",
            serviceType = "A/C Compressor & 4-Tire Rotation",
            scheduledDate = "2026-11-26", dueOdometerKm = 40000,
            estimatedCostMlak = 6.8, workshop = "Lao Toyota Service Vientiane",
            status = "Completed", notes = "Passed roadworthiness & passenger safety check"
        ),
        DemoMaintenanceRecord(
            id = "mnt-4", workOrderCode = "WO-FLT-2026-035",
            vehicleId = "v-4", plate = "ກງ 7731 (DEMO)", vehicleModel = "Toyota Camry Hybrid",
            serviceType = "Hybrid Battery Cooling & 25,000 km Check",
            scheduledDate = "2026-11-12", dueOdometerKm = 25000,
            estimatedCostMlak = 3.6, workshop = "Lao Toyota Service Vientiane",
            status = "Completed", notes = "Hybrid inverter diagnostics normal"
        )
    )

    val initialWorkflowTemplates = listOf(
        DemoWorkflowTemplate(
            id = "wft-1",
            code = "WF-PRC-CAPEX",
            name = "Capital Procurement & PO Release",
            moduleScope = "Module 10 • Procurement & Budget",
            version = 2,
            status = "Active",
            inFlightInstances = 4,
            steps = listOf(
                DemoWorkflowStep(
                    id = "wfs-1a", stepOrder = 1,
                    title = "Department Scope Verification",
                    stepType = "Sequential",
                    approverRoles = listOf("Department Head"),
                    resolverStrategy = "By Position + Department",
                    slaHours = 24, allowReturn = true, requireSignature = false
                ),
                DemoWorkflowStep(
                    id = "wfs-1b", stepOrder = 2,
                    title = "Budget Lock & Compliance Review",
                    stepType = "Parallel (ALL)",
                    approverRoles = listOf("Finance Budget Officer", "Legal & Compliance"),
                    resolverStrategy = "By Role",
                    slaHours = 48, allowReturn = true, requireSignature = false
                ),
                DemoWorkflowStep(
                    id = "wfs-1c", stepOrder = 3,
                    title = "Executive Final Sign-Off & QR Seal",
                    stepType = "Final PKI Sign",
                    approverRoles = listOf("Managing Director (Executive)"),
                    resolverStrategy = "By Role",
                    slaHours = 24, allowReturn = false, requireSignature = true
                )
            )
        ),
        DemoWorkflowTemplate(
            id = "wft-2",
            code = "WF-EOFFICE-DIR",
            name = "Executive Official Directive & Seal",
            moduleScope = "Module 07 • E-Office & Docs",
            version = 3,
            status = "Active",
            inFlightInstances = 2,
            steps = listOf(
                DemoWorkflowStep(
                    id = "wfs-2a", stepOrder = 1,
                    title = "Registry & Format Validation",
                    stepType = "Sequential",
                    approverRoles = listOf("Document Officer"),
                    resolverStrategy = "By Role",
                    slaHours = 12, allowReturn = true, requireSignature = false
                ),
                DemoWorkflowStep(
                    id = "wfs-2b", stepOrder = 2,
                    title = "Director Counter-Review (First Approver)",
                    stepType = "Parallel (ANY)",
                    approverRoles = listOf("Deputy Director Operations", "Finance Director"),
                    resolverStrategy = "By Position + Department",
                    slaHours = 24, allowReturn = true, requireSignature = false
                ),
                DemoWorkflowStep(
                    id = "wfs-2c", stepOrder = 3,
                    title = "PKI Digital Signature & Official Stamp",
                    stepType = "Final PKI Sign",
                    approverRoles = listOf("Managing Director (Executive)"),
                    resolverStrategy = "Specific User",
                    slaHours = 12, allowReturn = false, requireSignature = true
                )
            )
        ),
        DemoWorkflowTemplate(
            id = "wft-3",
            code = "WF-BDG-XFER",
            name = "Cross-Department Budget Transfer",
            moduleScope = "Module 09 • Budget Control",
            version = 2,
            status = "Active",
            inFlightInstances = 1,
            steps = listOf(
                DemoWorkflowStep(
                    id = "wfs-3a", stepOrder = 1,
                    title = "Sending Dept Head Endorsement",
                    stepType = "Sequential",
                    approverRoles = listOf("Department Head"),
                    resolverStrategy = "By Position + Department",
                    slaHours = 24, allowReturn = true, requireSignature = false
                ),
                DemoWorkflowStep(
                    id = "wfs-3b", stepOrder = 2,
                    title = "Finance & Receiving Dept Parallel Gate",
                    stepType = "Parallel (ALL)",
                    approverRoles = listOf("Finance Budget Officer", "Receiving Dept Head"),
                    resolverStrategy = "By Position + Department",
                    slaHours = 24, allowReturn = true, requireSignature = false
                ),
                DemoWorkflowStep(
                    id = "wfs-3c", stepOrder = 3,
                    title = "Executive Fiscal Authorization",
                    stepType = "Final PKI Sign",
                    approverRoles = listOf("Managing Director (Executive)"),
                    resolverStrategy = "By Role",
                    slaHours = 48, allowReturn = true, requireSignature = true
                )
            )
        )
    )

    val initialCorporateAnnouncements = listOf(
        DemoCorporateAnnouncement(
            id = "ann-1",
            refCode = "ANN-2026-041",
            category = "Executive Directive",
            titleEn = "FY2027 Capital Budget & Atomic Reservation Mandate",
            titleLo = "ຄຳສັ່ງແນະນຳການຄຸ້ມຄອງງົບປະມານລົງທຶນປີ 2027",
            summaryEn = "All five LHSE departments must route capital requisitions through Module 09 Atomic Budget Lock prior to issuing RFQs or Purchase Orders.",
            summaryLo = "ທັງ 5 ພະແນກຕ້ອງຈອງງົບປະມານຜ່ານໂມດູນ 09 ກ່ອນອອກໃບສະເໜີລາຄາ ຫຼື ໃບສັ່ງຊື້ທຸກຄັ້ງ.",
            author = "Dr. Bounmy Sengsavang",
            departmentCode = "EXEC",
            publishedAt = "08 Dec 2026",
            priority = "High",
            pinned = true,
            acknowledged = false
        ),
        DemoCorporateAnnouncement(
            id = "ann-2",
            refCode = "ANN-2026-039",
            category = "Governance",
            titleEn = "Mandatory E-Signature & QR Seal on Official Directives",
            titleLo = "ບັງຄັບໃຊ້ລາຍເຊັນເອເລັກໂຕຣນິກ ແລະ QR ກວດສອບເອກະສານ",
            summaryEn = "Effective Q1 2027, outgoing holding directives and board minutes require verified digital seals via Module 07 E-Office Registry.",
            summaryLo = "ເລີ່ມແຕ່ໄຕມາດ 1 ປີ 2027 ເອກະສານຂາອອກທາງການທຸກສະບັບຕ້ອງມີລາຍເຊັນດິຈິຕອນ ແລະ ລະຫັດ QR.",
            author = "Sengdao Keomany",
            departmentCode = "FIN-BDG",
            publishedAt = "06 Dec 2026",
            priority = "High",
            pinned = true,
            acknowledged = false
        ),
        DemoCorporateAnnouncement(
            id = "ann-3",
            refCode = "ANN-2026-036",
            category = "HR & Welfare",
            titleEn = "Official Employee Master Excel Verification Window",
            titleLo = "ກຳນົດເວລາກວດສອບບັນຊີລາຍຊື່ພະນັກງານທາງການ (Excel)",
            summaryEn = "Department Heads are invited to review staging staff rosters in Module 03 before the final payroll & leave entitlement cutover.",
            summaryLo = "ຫົວໜ້າພະແນກກວດສອບລາຍຊື່ພະນັກງານໃນໂມດູນ 03 ກ່ອນເຊື່ອມຕໍ່ລະບົບເງິນເດືອນ ແລະ ສິດລາພັກ.",
            author = "Chanthala Sisouvong",
            departmentCode = "HR-ADM",
            publishedAt = "04 Dec 2026",
            priority = "Normal",
            pinned = false,
            acknowledged = true
        ),
        DemoCorporateAnnouncement(
            id = "ann-4",
            refCode = "ANN-2026-033",
            category = "IT & Security",
            titleEn = "ZKTeco K50 Lobby Terminal Protocol Audit & GPS Backup",
            titleLo = "ການກວດສອບເຄື່ອງສະແກນ ZKTeco K50 ແລະ ລະບົບ GPS 50m",
            summaryEn = "OPS-IT is completing firmware & network discovery for the lobby K50 terminal. Staff may continue using verified 50m GPS check-in.",
            summaryLo = "ພະແນກ IT ກຳລັງກວດສອບໂປຣໂຕຄໍເຄື່ອງ ZKTeco K50; ພະນັກງານສາມາດເຊັກອິນຜ່ານ GPS 50m ໄດ້ຕາມປົກກະຕິ.",
            author = "Souksavanh Phommachanh",
            departmentCode = "OPS-IT",
            publishedAt = "02 Dec 2026",
            priority = "Normal",
            pinned = false,
            acknowledged = false
        )
    )

    val initialStaffShifts = listOf(
        DemoStaffShiftSchedule(
            id = "sh-1", empCode = "LHSE-0001", empName = "Dr. Bounmy Sengsavang",
            departmentCode = "EXEC", zkDevicePin = "ZK-1001",
            shiftName = "Standard Office", timeWindow = "08:00 – 17:00",
            workDays = "Mon–Fri", graceMinutes = 15, status = "Active"
        ),
        DemoStaffShiftSchedule(
            id = "sh-2", empCode = "LHSE-0012", empName = "Chanthala Sisouvong",
            departmentCode = "HR-ADM", zkDevicePin = "ZK-1012",
            shiftName = "Early Operations", timeWindow = "07:30 – 16:30",
            workDays = "Mon–Fri", graceMinutes = 10, status = "Active"
        ),
        DemoStaffShiftSchedule(
            id = "sh-3", empCode = "LHSE-0018", empName = "Sengdao Keomany",
            departmentCode = "FIN-BDG", zkDevicePin = "ZK-1018",
            shiftName = "Standard Office", timeWindow = "08:00 – 17:00",
            workDays = "Mon–Fri", graceMinutes = 15, status = "Active"
        ),
        DemoStaffShiftSchedule(
            id = "sh-4", empCode = "LHSE-0024", empName = "Phouthone Inthavong",
            departmentCode = "PRC-FLT", zkDevicePin = "ZK-1024",
            shiftName = "Executive Fleet", timeWindow = "07:00 – 18:00 (Flex)",
            workDays = "Mon–Sat", graceMinutes = 15, status = "Rotation"
        ),
        DemoStaffShiftSchedule(
            id = "sh-5", empCode = "LHSE-0031", empName = "Souksavanh Phommachanh",
            departmentCode = "OPS-IT", zkDevicePin = "ZK-1031",
            shiftName = "IT Standby", timeWindow = "09:00 – 18:00",
            workDays = "Mon–Sat", graceMinutes = 15, status = "Active"
        ),
        DemoStaffShiftSchedule(
            id = "sh-6", empCode = "LHSE-0037", empName = "Khamla Vongphachanh",
            departmentCode = "OPS-IT", zkDevicePin = "ZK-1037",
            shiftName = "IT Standby", timeWindow = "08:30 – 17:30",
            workDays = "Mon–Fri", graceMinutes = 10, status = "Active"
        )
    )

    val initialVendors = listOf(
        DemoVendor(
            id = "vnd-1", vendorCode = "VND-LHSE-001",
            name = "Lao Tech Systems Co., Ltd",
            category = "IT & Infrastructure",
            taxId = "LA-TIN-2019-88412",
            contactPerson = "Somsack Phoummavong",
            email = "tenders@laotechsys.la",
            phone = "+856 21 264 110",
            complianceScore = 96,
            activeContractsCount = 2,
            status = "Preferred"
        ),
        DemoVendor(
            id = "vnd-2", vendorCode = "VND-LHSE-002",
            name = "Mekong Enterprise IT Solutions",
            category = "IT & Infrastructure",
            taxId = "LA-TIN-2020-44109",
            contactPerson = "Nithya Chanthavong",
            email = "sales@mekongit.la",
            phone = "+856 21 415 890",
            complianceScore = 91,
            activeContractsCount = 1,
            status = "Approved"
        ),
        DemoVendor(
            id = "vnd-3", vendorCode = "VND-LHSE-003",
            name = "Vientiane Motors & Fleet Service",
            category = "Fleet & Auto",
            taxId = "LA-TIN-2017-10954",
            contactPerson = "Khamphanh Keomixay",
            email = "fleet@vtemotors.la",
            phone = "+856 21 312 500",
            complianceScore = 94,
            activeContractsCount = 2,
            status = "Preferred"
        ),
        DemoVendor(
            id = "vnd-4", vendorCode = "VND-LHSE-004",
            name = "Lane Xang Facilities & Engineering",
            category = "Office & Facilities",
            taxId = "LA-TIN-2021-65230",
            contactPerson = "Bounpheng Sisoulith",
            email = "contracts@lanexangfac.la",
            phone = "+856 21 228 740",
            complianceScore = 88,
            activeContractsCount = 1,
            status = "Approved"
        ),
        DemoVendor(
            id = "vnd-5", vendorCode = "VND-LHSE-005",
            name = "Champa Financial & Legal Advisory",
            category = "Advisory & Audit",
            taxId = "LA-TIN-2023-99018",
            contactPerson = "Dr. Vilaykham P.",
            email = "advisory@champalegal.la",
            phone = "+856 21 251 330",
            complianceScore = 82,
            activeContractsCount = 0,
            status = "Under Review"
        )
    )

    val initialTenders = listOf(
        DemoTenderNotice(
            id = "tnd-1", tenderCode = "TND-LHSE-2026-014",
            title = "Enterprise Hybrid Cloud Server & Firewall Cluster Upgrade",
            linkedPrNumber = "PR-2026-0194",
            departmentCode = "OPS-IT",
            procurementMethod = "Open Competitive Bidding",
            ceilingMlak = 420.0,
            closingDate = "15 Dec 2026",
            bidsReceived = 3,
            techWeightPct = 60,
            commercialWeightPct = 40,
            stage = "Technical Eval",
            awardedVendor = null
        ),
        DemoTenderNotice(
            id = "tnd-2", tenderCode = "TND-LHSE-2026-015",
            title = "Annual HQ Facility HVAC & Solar Backup Maintenance",
            linkedPrNumber = "PR-2026-0198",
            departmentCode = "HR-ADM",
            procurementMethod = "Selective 3-Bid RFQ",
            ceilingMlak = 185.0,
            closingDate = "22 Dec 2026",
            bidsReceived = 2,
            techWeightPct = 50,
            commercialWeightPct = 50,
            stage = "Sealed Bids Open",
            awardedVendor = null
        ),
        DemoTenderNotice(
            id = "tnd-3", tenderCode = "TND-LHSE-2026-011",
            title = "Executive Fleet Preventive Maintenance & Tire Supply FY2026",
            linkedPrNumber = "PR-2026-0182",
            departmentCode = "PRC-FLT",
            procurementMethod = "Open Competitive Bidding",
            ceilingMlak = 260.0,
            closingDate = "01 Dec 2026",
            bidsReceived = 4,
            techWeightPct = 60,
            commercialWeightPct = 40,
            stage = "Awarded",
            awardedVendor = "Vientiane Motors & Fleet Service"
        )
    )

    val initialVendorContracts = listOf(
        DemoVendorContract(
            id = "cnt-1", contractNumber = "CTR-LHSE-2026-041",
            title = "Smart Office Core Network & Cybersecurity SLA (12 Months)",
            vendorName = "Lao Tech Systems Co., Ltd",
            departmentCode = "OPS-IT",
            linkedRef = "PO-2026-0088",
            valueMlak = 385.0,
            disbursedMlak = 288.75,
            startDate = "01 Jan 2026",
            endDate = "31 Dec 2026",
            renewalNoticeDays = 22,
            milestonesCompleted = 3,
            totalMilestones = 4,
            status = "Expiring Soon"
        ),
        DemoVendorContract(
            id = "cnt-2", contractNumber = "CTR-LHSE-2026-052",
            title = "Executive Fleet Maintenance & Parts Framework Agreement",
            vendorName = "Vientiane Motors & Fleet Service",
            departmentCode = "PRC-FLT",
            linkedRef = "TND-LHSE-2026-011",
            valueMlak = 248.0,
            disbursedMlak = 124.0,
            startDate = "01 Jun 2026",
            endDate = "31 May 2027",
            renewalNoticeDays = 173,
            milestonesCompleted = 2,
            totalMilestones = 4,
            status = "Active"
        ),
        DemoVendorContract(
            id = "cnt-3", contractNumber = "CTR-LHSE-2026-063",
            title = "LHSE HQ Building Security, Power & Cleaning Services",
            vendorName = "Lane Xang Facilities & Engineering",
            departmentCode = "HR-ADM",
            linkedRef = "PO-2026-0094",
            valueMlak = 192.0,
            disbursedMlak = 96.0,
            startDate = "01 Jul 2026",
            endDate = "30 Jun 2027",
            renewalNoticeDays = 203,
            milestonesCompleted = 2,
            totalMilestones = 4,
            status = "Active"
        ),
        DemoVendorContract(
            id = "cnt-4", contractNumber = "CTR-LHSE-2026-069",
            title = "Boardroom Audio-Visual & E-Sign Kiosk Supply",
            vendorName = "Mekong Enterprise IT Solutions",
            departmentCode = "EXEC",
            linkedRef = "PO-2026-0102",
            valueMlak = 145.0,
            disbursedMlak = 0.0,
            startDate = "10 Dec 2026",
            endDate = "09 Dec 2027",
            renewalNoticeDays = 365,
            milestonesCompleted = 0,
            totalMilestones = 3,
            status = "Pending Sign"
        )
    )

    val initialArchivedDocuments = listOf(
        DemoArchivedDocument(
            id = "arc-1",
            archiveCode = "ARC-LHSE-2026-001",
            docNumber = "OUT-LHSE-2025-0412",
            title = "FY2025 Audited Consolidated Financial Statements & Board Resolution",
            departmentCode = "FIN-BDG",
            classification = "Confidential",
            finalVersion = "v3.0",
            retentionPolicy = "10-Year State Audit",
            retentionUntil = "31 Dec 2035",
            archivedDate = "15 Jan 2026",
            archivedBy = "Noy Vilayphone (DEMO)",
            sha256Checksum = "a92f4c18e7b03d55...8c01",
            legalHold = true
        ),
        DemoArchivedDocument(
            id = "arc-2",
            archiveCode = "ARC-LHSE-2026-002",
            docNumber = "INT-LHSE-2025-0189",
            title = "LHSE Enterprise Corporate Governance & Delegation of Authority Charter",
            departmentCode = "EXEC",
            classification = "Restricted",
            finalVersion = "v2.1",
            retentionPolicy = "Permanent Charter",
            retentionUntil = "Permanent (WORM)",
            archivedDate = "02 Feb 2026",
            archivedBy = "Dr. Bounmy Sengsavang (DEMO)",
            sha256Checksum = "c71e80b4f2a69012...3f4e",
            legalHold = true
        ),
        DemoArchivedDocument(
            id = "arc-3",
            archiveCode = "ARC-LHSE-2026-003",
            docNumber = "IN-MOF-2026-0044",
            title = "Ministry of Finance Directive on State Enterprise Procurement Thresholds",
            departmentCode = "PRC-FLT",
            classification = "Restricted",
            finalVersion = "v1.0",
            retentionPolicy = "5-Year Operational",
            retentionUntil = "31 Mar 2031",
            archivedDate = "28 Mar 2026",
            archivedBy = "Noy Vilayphone (DEMO)",
            sha256Checksum = "5d3a79c1b8e240f7...19a2",
            legalHold = false
        )
    )

    val initialAssetQrAudits = listOf(
        DemoAssetQrAuditLog(
            id = "qra-1",
            auditCode = "AUD-QR-2026-081",
            assetTag = "LHSE-AST-0101",
            assetName = "Dell PowerEdge R750 Enterprise Server",
            departmentCode = "OPS-IT",
            verifiedLocation = "LHSE HQ Server Room (Floor 4)",
            condition = "Verified OK",
            auditedBy = "Thongkham Douangmala (DEMO)",
            auditedAt = "08 Dec 2026 • 10:15",
            notes = "QR seal intact, rack serial matched registry"
        ),
        DemoAssetQrAuditLog(
            id = "qra-2",
            auditCode = "AUD-QR-2026-082",
            assetTag = "LHSE-AST-0205",
            assetName = "ZKTeco K50 Biometric Lobby Terminal",
            departmentCode = "HR-ADM",
            verifiedLocation = "Main Lobby Entrance (Floor 1)",
            condition = "Needs Service",
            auditedBy = "Souksavanh Phommachanh (DEMO)",
            auditedAt = "08 Dec 2026 • 14:30",
            notes = "QR verified; firmware & ADMS port discovery scheduled"
        ),
        DemoAssetQrAuditLog(
            id = "qra-3",
            auditCode = "AUD-QR-2026-083",
            assetTag = "LHSE-AST-0412",
            assetName = "Polycom Studio Boardroom Video System",
            departmentCode = "EXEC",
            verifiedLocation = "Boardroom Mekong (Floor 5)",
            condition = "Verified OK",
            auditedBy = "Thongkham Douangmala (DEMO)",
            auditedAt = "09 Dec 2026 • 09:05",
            notes = "Boardroom physical audit passed"
        )
    )

    val initialWarehouseStock = listOf(
        DemoWarehouseStockItem(
            id = "wh-1",
            skuCode = "SKU-IT-001",
            name = "HP LaserJet Enterprise Toner Cartridge (89A)",
            category = "IT Consumables",
            warehouseBin = "HQ-WH-A02",
            unit = "Cartridge",
            quantityOnHand = 6,
            reorderPoint = 8,
            unitCostMlak = 1.45,
            lastMovementNote = "Issued 2 units to FIN-BDG (07 Dec)"
        ),
        DemoWarehouseStockItem(
            id = "wh-2",
            skuCode = "SKU-OFF-014",
            name = "Double-A A4 Copy Paper (80gsm, 5-Ream Box)",
            category = "Office Supplies",
            warehouseBin = "HQ-WH-B01",
            unit = "Box",
            quantityOnHand = 42,
            reorderPoint = 15,
            unitCostMlak = 0.42,
            lastMovementNote = "Restocked 30 boxes via PO-2026-0094"
        ),
        DemoWarehouseStockItem(
            id = "wh-3",
            skuCode = "SKU-FLT-008",
            name = "Toyota Fortuner / HiAce Synthetic Oil Filter Kit",
            category = "Fleet Spare Parts",
            warehouseBin = "FLT-DEPOT-C04",
            unit = "Kit",
            quantityOnHand = 4,
            reorderPoint = 5,
            unitCostMlak = 0.85,
            lastMovementNote = "Issued 2 kits for Fleet PM Service"
        ),
        DemoWarehouseStockItem(
            id = "wh-4",
            skuCode = "SKU-IT-019",
            name = "Cat6A Shielded Patch Cord (5m) & SFP+ Transceiver",
            category = "IT Consumables",
            warehouseBin = "HQ-WH-A05",
            unit = "Pack",
            quantityOnHand = 18,
            reorderPoint = 10,
            unitCostMlak = 0.65,
            lastMovementNote = "Received 10 packs for Floor 4 rack"
        ),
        DemoWarehouseStockItem(
            id = "wh-5",
            skuCode = "SKU-SAF-003",
            name = "ABC Dry Powder Fire Extinguisher Refill (6kg)",
            category = "Safety & Facility",
            warehouseBin = "HQ-WH-D01",
            unit = "Cylinder",
            quantityOnHand = 3,
            reorderPoint = 4,
            unitCostMlak = 0.95,
            lastMovementNote = "Annual HQ safety compliance check"
        )
    )

    val initialVisitorPasses = listOf(
        DemoVisitorPass(
            id = "vis-1", passCode = "VIS-2026-401",
            visitorName = "Mr. Phonesavanh Lattanavong",
            organization = "Ministry of Finance (State Enterprise Dept)",
            hostName = "Dr. Bounmy Sengsavang",
            departmentCode = "EXEC",
            purpose = "Q4 Consolidated Budget Review Briefing",
            visitWindow = "09 Dec • 09:30 – 11:30",
            idDocSuffix = "ID-•••8841",
            qrBadgeToken = "QR-VIS-401A",
            status = "Checked In"
        ),
        DemoVisitorPass(
            id = "vis-2", passCode = "VIS-2026-402",
            visitorName = "Ms. Somsri Phanthavong",
            organization = "Lao Tech Systems Co., Ltd",
            hostName = "Souksavanh Phommachanh",
            departmentCode = "OPS-IT",
            purpose = "ZKTeco K50 Protocol Discovery & Rack Inspection",
            visitWindow = "09 Dec • 13:30 – 16:00",
            idDocSuffix = "ID-•••3190",
            qrBadgeToken = "QR-VIS-402B",
            status = "Pre-Registered"
        ),
        DemoVisitorPass(
            id = "vis-3", passCode = "VIS-2026-398",
            visitorName = "Mr. Anoulack Keobounpha",
            organization = "State Audit Organization (SAO)",
            hostName = "Sengdao Keomany",
            departmentCode = "FIN-BDG",
            purpose = "Annual Asset & Depreciation Audit Entrance Meeting",
            visitWindow = "09 Dec • 08:30 – 10:00",
            idDocSuffix = "ID-•••7724",
            qrBadgeToken = "QR-VIS-398C",
            status = "Checked Out"
        )
    )

    val initialHotDesks = listOf(
        DemoHotDesk(
            id = "dsk-1", deskCode = "F4-IT-01",
            floorZone = "Floor 4 • Operations & IT",
            amenities = listOf("Dual 27\" 4K", "USB-C 90W Dock", "Ergonomic Chair"),
            status = "Available",
            bookedBy = null
        ),
        DemoHotDesk(
            id = "dsk-2", deskCode = "F4-IT-04",
            floorZone = "Floor 4 • Operations & IT",
            amenities = listOf("Standing Desk", "Ultrawide 34\"", "Quiet Zone"),
            status = "Booked",
            bookedBy = "Khamla Vongphachanh",
            timeWindow = "08:30 – 17:00"
        ),
        DemoHotDesk(
            id = "dsk-3", deskCode = "F3-FIN-02",
            floorZone = "Floor 3 • Finance & Admin",
            amenities = listOf("27\" Display", "Privacy Screen", "Power Strip"),
            status = "Available",
            bookedBy = null
        ),
        DemoHotDesk(
            id = "dsk-4", deskCode = "F3-FIN-07",
            floorZone = "Floor 3 • Finance & Admin",
            amenities = listOf("Quiet Focus Pod", "Acoustic Panel", "USB-C Dock"),
            status = "Occupied",
            bookedBy = "Vanhxay Luangpraseuth",
            timeWindow = "09:00 – 16:30"
        ),
        DemoHotDesk(
            id = "dsk-5", deskCode = "F5-EX-03",
            floorZone = "Floor 5 • Executive Flex",
            amenities = listOf("Executive Lounge Desk", "4K Display", "Mekong View"),
            status = "Available",
            bookedBy = null
        )
    )

    val initialCafeteriaMenu = listOf(
        DemoCafeteriaMenuItem(
            id = "caf-1", code = "MENU-01",
            nameEn = "Khao Piak Sen (Lao Chicken Noodle Soup)",
            nameLo = "ເຂົ້າປຽກເສັ້ນໄກ່ລາດ",
            category = "Lao Signatures",
            priceKip = 45000,
            prepMinutes = 10,
            dietaryTag = "Chef Special"
        ),
        DemoCafeteriaMenuItem(
            id = "caf-2", code = "MENU-02",
            nameEn = "Grilled Mekong Fish & Sticky Rice Set",
            nameLo = "ປີ້ງປານ້ຳຂອງ + ເຂົ້າໜຽວ",
            category = "Lao Signatures",
            priceKip = 65000,
            prepMinutes = 15,
            dietaryTag = "High Protein"
        ),
        DemoCafeteriaMenuItem(
            id = "caf-3", code = "MENU-03",
            nameEn = "Bolaven Organic Quinoa & Herb Salad Bowl",
            nameLo = "ສະຫຼັດຄວີນົວຜັກອໍແກນິກພູພຽງບໍລະເວນ",
            category = "Healthy Bowls",
            priceKip = 55000,
            prepMinutes = 8,
            dietaryTag = "Low Cal • Vegan"
        ),
        DemoCafeteriaMenuItem(
            id = "caf-4", code = "MENU-04",
            nameEn = "Iced Bolaven Arabica Espresso Latte",
            nameLo = "ກາເຟລາເຕ້ເຢັນ (ພູພຽງບໍລະເວນ)",
            category = "Coffee & Tea",
            priceKip = 32000,
            prepMinutes = 5,
            dietaryTag = "Single Origin"
        ),
        DemoCafeteriaMenuItem(
            id = "caf-5", code = "MENU-05",
            nameEn = "Boardroom VIP Refreshment & Fruit Platter (6 Pax)",
            nameLo = "ຊຸດອາຫານວ່າງ ແລະ ໝາກໄມ້ຫ້ອງປະຊຸມ (6 ທ່ານ)",
            category = "Executive Catering",
            priceKip = 240000,
            prepMinutes = 25,
            dietaryTag = "Room Delivery"
        )
    )

    val initialCafeteriaOrders = listOf(
        DemoCafeteriaOrder(
            id = "ord-1", orderCode = "CAF-2026-812",
            itemName = "Iced Bolaven Arabica Espresso Latte",
            quantity = 2,
            totalKip = 64000,
            orderedBy = "Dr. Bounmy Sengsavang",
            pickupSlot = "11:30",
            deliveryTarget = "Boardroom Mekong (Floor 5)",
            status = "Ready for Pickup"
        ),
        DemoCafeteriaOrder(
            id = "ord-2", orderCode = "CAF-2026-815",
            itemName = "Khao Piak Sen (Lao Chicken Noodle Soup)",
            quantity = 1,
            totalKip = 45000,
            orderedBy = "Chanthala Sisouvong",
            pickupSlot = "12:00",
            deliveryTarget = "Cafeteria Counter B",
            status = "Preparing"
        )
    )

    val initialFleetDrivers = listOf(
        DemoFleetDriver(
            id = "drv-1",
            driverCode = "DRV-014",
            fullName = "Somchai Xayavong",
            phone = "+856 20 5541 2810",
            licenseClass = "Class B • VIP Protocol",
            licenseExpiry = "2028-04-15",
            assignedPlate = "ກກ 4820 (DEMO)",
            status = "On Duty",
            tripsCompletedMonth = 19,
            rating = 4.9
        ),
        DemoFleetDriver(
            id = "drv-2",
            driverCode = "DRV-019",
            fullName = "Bounthan Keo",
            phone = "+856 20 5582 9034",
            licenseClass = "Class C • Delegation Van",
            licenseExpiry = "2027-11-30",
            assignedPlate = "ກຂ 9104 (DEMO)",
            status = "Available",
            tripsCompletedMonth = 14,
            rating = 4.8
        ),
        DemoFleetDriver(
            id = "drv-3",
            driverCode = "DRV-023",
            fullName = "Vilayphone S.",
            phone = "+856 20 5219 4412",
            licenseClass = "Class B • Executive Sedan",
            licenseExpiry = "2028-08-22",
            assignedPlate = "ກງ 7731 (DEMO)",
            status = "Available",
            tripsCompletedMonth = 16,
            rating = 4.9
        ),
        DemoFleetDriver(
            id = "drv-4",
            driverCode = "DRV-028",
            fullName = "Khamphanh P.",
            phone = "+856 20 5490 7721",
            licenseClass = "Class C • 4x4 Field Utility",
            licenseExpiry = "2027-05-10",
            assignedPlate = "ກຄ 2219 (DEMO)",
            status = "Off Duty",
            tripsCompletedMonth = 11,
            rating = 4.7
        )
    )

    val initialFleetGpsUnits = listOf(
        DemoFleetGpsUnit(
            id = "gps-1",
            vehicleId = "v-1",
            plate = "ກກ 4820 (DEMO)",
            vehicleModel = "Toyota Fortuner 4WD",
            driverName = "Somchai Xayavong",
            lat = 17.9759,
            lng = 102.6348,
            speedKmh = 42,
            heading = "NE • 054°",
            zoneLabel = "That Luang Blvd • Ministry Corridor",
            ignitionOn = true,
            geofenceStatus = "Authorized Route",
            lastPingLabel = "12 sec ago (DEMO)",
            mapNormX = 0.72f,
            mapNormY = 0.28f
        ),
        DemoFleetGpsUnit(
            id = "gps-2",
            vehicleId = "v-2",
            plate = "ກຂ 9104 (DEMO)",
            vehicleModel = "Toyota HiAce Executive Van",
            driverName = "Bounthan Keo",
            lat = 17.9667,
            lng = 102.6131,
            speedKmh = 0,
            heading = "Parked",
            zoneLabel = "LHSE HQ Motor Pool Bay B2",
            ignitionOn = false,
            geofenceStatus = "Inside Vientiane HQ",
            lastPingLabel = "1 min ago (DEMO)",
            mapNormX = 0.48f,
            mapNormY = 0.52f
        ),
        DemoFleetGpsUnit(
            id = "gps-3",
            vehicleId = "v-3",
            plate = "ກຄ 2219 (DEMO)",
            vehicleModel = "Ford Ranger 4x4 Pickup",
            driverName = "Khamphanh P.",
            lat = 17.9894,
            lng = 102.5821,
            speedKmh = 14,
            heading = "NW • 312°",
            zoneLabel = "Sikhottabong Authorized Workshop Test",
            ignitionOn = true,
            geofenceStatus = "Geofence Alert",
            lastPingLabel = "45 sec ago (DEMO)",
            mapNormX = 0.22f,
            mapNormY = 0.26f
        ),
        DemoFleetGpsUnit(
            id = "gps-4",
            vehicleId = "v-4",
            plate = "ກງ 7731 (DEMO)",
            vehicleModel = "Toyota Camry Hybrid",
            driverName = "Vilayphone S.",
            lat = 17.9672,
            lng = 102.6140,
            speedKmh = 0,
            heading = "Parked",
            zoneLabel = "LHSE HQ Executive Porch A1",
            ignitionOn = false,
            geofenceStatus = "Inside Vientiane HQ",
            lastPingLabel = "2 min ago (DEMO)",
            mapNormX = 0.54f,
            mapNormY = 0.56f
        )
    )

    val initialHseIncidents = listOf(
        DemoHseIncident(
            id = "hse-inc-1",
            incidentCode = "INC-2026-0142",
            title = "Switchgear Room B Thermal Overload Warning",
            category = "Electrical / Fire Hazard",
            severity = "High",
            siteLocation = "LHSE HQ Basement Utility Wing",
            reportedBy = "Souksavanh Phommachanh",
            departmentCode = "OPS-IT",
            reportedAt = "2026-12-09 09:15",
            status = "Investigating",
            correctiveAction = "Isolated feeder breaker #3; infrared thermography inspection scheduled with facility engineers."
        ),
        DemoHseIncident(
            id = "hse-inc-2",
            incidentCode = "INC-2026-0139",
            title = "Diesel Containment Drip at Generator Refuel Pad",
            category = "Environmental Spill",
            severity = "Medium",
            siteLocation = "LHSE Backup Power Yard, Vientiane",
            reportedBy = "Somchai Xayavong",
            departmentCode = "PRC-FLT",
            reportedAt = "2026-12-08 14:40",
            status = "Mitigated",
            correctiveAction = "Absorbent booms deployed within 10 mins; secondary bund valve replaced and soil swab cleared."
        ),
        DemoHseIncident(
            id = "hse-inc-3",
            incidentCode = "INC-2026-0135",
            title = "Wet Marble Corridor Slip Near North Elevator",
            category = "Near Miss",
            severity = "Low",
            siteLocation = "LHSE HQ Floor 3 Lobby",
            reportedBy = "Chanthala Sisouvong",
            departmentCode = "HR-ADM",
            reportedAt = "2026-12-07 10:20",
            status = "Closed",
            correctiveAction = "Anti-slip mat installed and housekeeping wet-floor signage protocol reinforced."
        ),
        DemoHseIncident(
            id = "hse-inc-4",
            incidentCode = "INC-2026-0144",
            title = "Missing Fall-Arrest Harness During Roof HVAC Check",
            category = "Near Miss",
            severity = "Critical",
            siteLocation = "LHSE Tower Rooftop Mechanical Deck",
            reportedBy = "Phouthone Inthavong",
            departmentCode = "OPS-IT",
            reportedAt = "2026-12-09 11:05",
            status = "Reported",
            correctiveAction = "Work immediately halted under Stop-Work Authority; contractor safety briefing mandatory before resume."
        )
    )

    val initialHseAudits = listOf(
        DemoHseSafetyAudit(
            id = "hse-aud-1",
            auditCode = "AUD-HSE-2026-Q4A",
            title = "Q4 Fire Suppression & Emergency Exit Audit",
            siteLocation = "LHSE Headquarters Tower (Floors 1–6)",
            inspector = "Eng. Khamla Vongxay (HSE Lead)",
            scheduledDate = "2026-12-08",
            scorePct = 94,
            openFindings = 1,
            checklistItems = listOf(
                "CO2 & ABC extinguishers pressure verified (42/42 units)",
                "Emergency exit signage & backup battery tested",
                "Stairwell B door closer tension adjustment logged"
            ),
            status = "Passed"
        ),
        DemoHseSafetyAudit(
            id = "hse-aud-2",
            auditCode = "AUD-HSE-2026-Q4B",
            title = "Electrical Substation & Backup Generator Inspection",
            siteLocation = "LHSE Vientiane Utility Compound",
            inspector = "Souksavanh Phommachanh",
            scheduledDate = "2026-12-10",
            scorePct = 78,
            openFindings = 3,
            checklistItems = listOf(
                "Arc-flash PPE kit & insulated gloves inventory",
                "Lockout/Tagout (LOTO) register reconciliation",
                "Diesel bund spill-kit restock required"
            ),
            status = "Action Required"
        ),
        DemoHseSafetyAudit(
            id = "hse-aud-3",
            auditCode = "AUD-HSE-2026-Q4C",
            title = "Subsidiary Field Fleet & First-Aid Readiness Check",
            siteLocation = "LHSE Motor Pool & Dispatch Bay",
            inspector = "Phouthone Inthavong",
            scheduledDate = "2026-12-11",
            scorePct = 88,
            openFindings = 1,
            checklistItems = listOf(
                "In-vehicle fire extinguishers & reflective triangles",
                "First-aid kit expiry audit across 4 official vehicles",
                "Driver fatigue & defensive driving log check"
            ),
            status = "In Progress"
        ),
        DemoHseSafetyAudit(
            id = "hse-aud-4",
            auditCode = "AUD-HSE-2026-Q4D",
            title = "Office Ergonomics, Indoor Air & Drinking Water Audit",
            siteLocation = "LHSE HQ Floors 3–5 & Cafeteria",
            inspector = "Chanthala Sisouvong",
            scheduledDate = "2026-12-15",
            scorePct = 91,
            openFindings = 0,
            checklistItems = listOf(
                "HVAC particulate filter & CO2 sensor calibration",
                "Cafeteria hygiene & cold-chain log verification",
                "Workstation ergonomic assessment checklist"
            ),
            status = "Scheduled"
        )
    )

    val initialHseCompliance = listOf(
        DemoHseComplianceItem(
            id = "hse-cmp-1",
            regulationCode = "ISO-45001-LHSE",
            standardName = "ISO 45001:2018 Occupational Health & Safety",
            authority = "International Cert. / LHSE Board",
            ownerDept = "HR-ADM",
            expiryDate = "2027-08-30",
            compliancePct = 96,
            status = "Compliant"
        ),
        DemoHseComplianceItem(
            id = "hse-cmp-2",
            regulationCode = "MONRE-EIA-2026",
            standardName = "Environmental Management & Waste Disposal Permit",
            authority = "MoNRE Lao PDR",
            ownerDept = "OPS-IT",
            expiryDate = "2026-12-28",
            compliancePct = 82,
            status = "Expiring Soon"
        ),
        DemoHseComplianceItem(
            id = "hse-cmp-3",
            regulationCode = "MOLSW-OSH-114",
            standardName = "Lao Labour Law Occupational Safety Certificate",
            authority = "Ministry of Labour & Social Welfare",
            ownerDept = "HR-ADM",
            expiryDate = "2027-06-15",
            compliancePct = 98,
            status = "Compliant"
        ),
        DemoHseComplianceItem(
            id = "hse-cmp-4",
            regulationCode = "FIRE-VTE-2026-09",
            standardName = "Vientiane Fire Department High-Rise Clearance",
            authority = "Vientiane Fire Prevention Dept",
            ownerDept = "PRC-FLT",
            expiryDate = "2026-12-18",
            compliancePct = 68,
            status = "Non-Compliant"
        )
    )

    val initialHseProtocols = listOf(
        DemoHseEmergencyProtocol(
            id = "hse-pro-1",
            protocolCode = "ERP-01",
            titleEn = "HQ Fire Alarm & Full Tower Evacuation",
            titleLo = "ແຜນສຸກເສີນອັກຄີໄພ ແລະ ອົບພະຍົບອາຄານສຳນັກງານ",
            category = "Fire & Evacuation",
            hotlineNumber = "1190 (Fire) • Ext. 911",
            assemblyPoint = "North Flagpole Courtyard (Zone A)",
            wardenName = "Eng. Khamla Vongxay",
            lastDrillDate = "2026-10-14",
            drillStatus = "Verified",
            steps = listOf(
                "Activate nearest manual call point & alert LHSE Security Desk (Ext. 911).",
                "Do NOT use elevators — escort staff & visitors via Stairwells A & B.",
                "Floor Wardens sweep restrooms & meeting rooms and close fire doors.",
                "Complete digital headcount at North Flagpole Courtyard within 4 minutes."
            )
        ),
        DemoHseEmergencyProtocol(
            id = "hse-pro-2",
            protocolCode = "ERP-02",
            titleEn = "Workplace Medical & Cardiac Emergency",
            titleLo = "ແຜນຊ່ວຍເຫຼືອສຸກເສີນທາງການແພດ ແລະ ປະຖົມພະຍາບານ",
            category = "Medical Emergency",
            hotlineNumber = "1195 (EMS) • Mittaphab Hosp.",
            assemblyPoint = "Ground Floor First-Aid Bay",
            wardenName = "Chanthala Sisouvong",
            lastDrillDate = "2026-11-05",
            drillStatus = "Verified",
            steps = listOf(
                "Call 1195 Ambulance & notify Ground Floor First-Aid Responder immediately.",
                "Retrieve wall-mounted AED unit from Floor 1 or Floor 5 elevator lobby.",
                "Clear access lane at Main Porch for ambulance arrival & escort paramedics.",
                "Log incident in Module 09 HSE Registry & notify HR Welfare Officer."
            )
        ),
        DemoHseEmergencyProtocol(
            id = "hse-pro-3",
            protocolCode = "ERP-03",
            titleEn = "Fuel / Transformer Oil Environmental Spill Containment",
            titleLo = "ແຜນຄວບຄຸມການຮົ່ວໄຫຼຂອງນ້ຳມັນ ແລະ ສານເຄມີ",
            category = "Environmental Spill",
            hotlineNumber = "LHSE HSE Command • +856 21 214900",
            assemblyPoint = "Utility Yard Upwind Perimeter (Zone C)",
            wardenName = "Phouthone Inthavong",
            lastDrillDate = "2026-07-22",
            drillStatus = "Drill Due",
            steps = listOf(
                "Isolate source valve & eliminate all ignition sources within 15 meters.",
                "Deploy yellow hydrocarbon absorbent booms around storm-drain grates.",
                "Don chemical-resistant nitrile gloves, goggles & spill PPE from Yellow Locker.",
                "Notify MoNRE liaison & log hazardous waste manifest before disposal."
            )
        ),
        DemoHseEmergencyProtocol(
            id = "hse-pro-4",
            protocolCode = "ERP-04",
            titleEn = "Monsoon Flood, Grid Outage & Severe Storm Protocol",
            titleLo = "ແຜນຮັບມືພາຍຸຝົນ, ນ້ຳຖ້ວມ ແລະ ໄຟຟ້າດັບສຸກເສີນ",
            category = "Grid & Storm Alert",
            hotlineNumber = "EDL 1199 • LHSE Ops Desk",
            assemblyPoint = "Floor 2 Elevated Command Lounge",
            wardenName = "Souksavanh Phommachanh",
            lastDrillDate = "2026-09-18",
            drillStatus = "Drill Due",
            steps = listOf(
                "Verify automatic transfer switch (ATS) & backup diesel generator runtime.",
                "Relocate basement archive boxes & mobile fleet vehicles to elevated lot.",
                "Broadcast SMS/App advisory to all subsidiary teams & remote staff.",
                "Inspect server room UPS & groundwater sump pumps every 30 minutes."
            )
        )
    )

    val initialSmartMeters = listOf(
        DemoSmartMeter(
            id = "mtr-1",
            meterCode = "SM-VTE-HQ01",
            facilityName = "LHSE Headquarters Tower (Main Chiller & Floors 1–6)",
            zoneTag = "HQ Tower",
            currentKw = 142.6,
            dailyKwh = 1840.0,
            solarOffsetPct = 34,
            powerFactor = 0.96,
            tariffBand = "Solar Hybrid",
            status = "Normal",
            lastSyncLabel = "15 sec ago (DEMO)",
            loadHistoryKw = listOf(74f, 88f, 126f, 148f, 152f, 142.6f, 134f, 118f)
        ),
        DemoSmartMeter(
            id = "mtr-2",
            meterCode = "SM-VTE-DC02",
            facilityName = "Tier-III Enterprise Data Center & UPS Vault",
            zoneTag = "Data Center",
            currentKw = 68.4,
            dailyKwh = 1592.0,
            solarOffsetPct = 18,
            powerFactor = 0.98,
            tariffBand = "Hydro Grid • Peak",
            status = "Peak Load",
            lastSyncLabel = "10 sec ago (DEMO)",
            loadHistoryKw = listOf(62f, 64f, 65f, 67f, 69f, 68.4f, 67.5f, 66f)
        ),
        DemoSmartMeter(
            id = "mtr-3",
            meterCode = "SM-VTE-EV03",
            facilityName = "LHSE Fleet Motor Pool & EV Charging Bay",
            zoneTag = "Motor Pool",
            currentKw = 29.8,
            dailyKwh = 312.5,
            solarOffsetPct = 62,
            powerFactor = 0.94,
            tariffBand = "Solar Hybrid",
            status = "Normal",
            lastSyncLabel = "30 sec ago (DEMO)",
            loadHistoryKw = listOf(12f, 18f, 24f, 36f, 34f, 29.8f, 22f, 16f)
        ),
        DemoSmartMeter(
            id = "mtr-4",
            meterCode = "SM-VTE-UT04",
            facilityName = "Backup Generator & Utility Pumping Annex",
            zoneTag = "Utility Wing",
            currentKw = 46.2,
            dailyKwh = 524.0,
            solarOffsetPct = 8,
            powerFactor = 0.83,
            tariffBand = "Hydro Grid • Peak",
            status = "Anomaly",
            lastSyncLabel = "25 sec ago (DEMO)",
            loadHistoryKw = listOf(18f, 20f, 22f, 25f, 41f, 46.2f, 44f, 38f)
        )
    )

    val initialCarbonRecords = listOf(
        DemoCarbonRecord(
            id = "co2-1",
            recordCode = "CO2-2026-Q401",
            periodLabel = "Q4 2026",
            scope = "Scope 1",
            sourceName = "Official Fleet Diesel & Backup Generator Fuel",
            departmentCode = "PRC-FLT",
            emissionsTco2e = 48.6,
            targetTco2e = 45.0,
            verificationStatus = "Verified"
        ),
        DemoCarbonRecord(
            id = "co2-2",
            recordCode = "CO2-2026-Q402",
            periodLabel = "Q4 2026",
            scope = "Scope 2",
            sourceName = "Purchased EDL Hydro Grid Electricity (LHSE HQ)",
            departmentCode = "OPS-IT",
            emissionsTco2e = 19.4,
            targetTco2e = 24.0,
            verificationStatus = "Verified"
        ),
        DemoCarbonRecord(
            id = "co2-3",
            recordCode = "CO2-2026-Q403",
            periodLabel = "Q4 2026",
            scope = "Scope 3",
            sourceName = "Executive Air Travel, Supply Chain & Waste Logistics",
            departmentCode = "EXEC",
            emissionsTco2e = 31.2,
            targetTco2e = 30.0,
            verificationStatus = "Pending Audit"
        ),
        DemoCarbonRecord(
            id = "co2-4",
            recordCode = "CO2-2026-Q404",
            periodLabel = "Q4 2026",
            scope = "Scope 1",
            sourceName = "Chiller HVAC Refrigerant Maintenance Top-Up",
            departmentCode = "HR-ADM",
            emissionsTco2e = 6.8,
            targetTco2e = 8.0,
            verificationStatus = "Pending Audit"
        )
    )

    val initialEnergyAudits = listOf(
        DemoEnergyAudit(
            id = "eaud-1",
            auditCode = "EAUD-2026-101",
            title = "HQ Tower HVAC Variable Frequency Drive (VFD) Retrofit",
            facilityName = "LHSE Headquarters Tower (Floors 1–6)",
            auditor = "Eng. Khamla Vongxay (Energy Lead)",
            scheduledDate = "2026-12-06",
            efficiencyScorePct = 91,
            estimatedSavingsMlak = 42.5,
            recommendedActions = listOf(
                "Tune chiller setpoint to 24.5°C during afternoon peak",
                "Install smart occupancy dimmers in Floors 3–5 corridors",
                "Clean rooftop solar PV arrays (+7% yield recovery)"
            ),
            status = "Implemented"
        ),
        DemoEnergyAudit(
            id = "eaud-2",
            auditCode = "EAUD-2026-102",
            title = "Data Center Hot-Aisle Containment & PUE Optimization",
            facilityName = "Tier-III Enterprise Data Center",
            auditor = "Souksavanh Phommachanh",
            scheduledDate = "2026-12-10",
            efficiencyScorePct = 82,
            estimatedSavingsMlak = 34.0,
            recommendedActions = listOf(
                "Seal blanking panels across Server Racks B1–B6",
                "Consolidate legacy 2019 host servers to reduce idle draw",
                "Target PUE reduction from 1.62 to 1.45"
            ),
            status = "In Review"
        ),
        DemoEnergyAudit(
            id = "eaud-3",
            auditCode = "EAUD-2026-103",
            title = "Utility Annex Power Factor Capacitor Bank Upgrade",
            facilityName = "Backup Generator & Utility Wing",
            auditor = "Phouthone Inthavong",
            scheduledDate = "2026-12-14",
            efficiencyScorePct = 71,
            estimatedSavingsMlak = 28.4,
            recommendedActions = listOf(
                "Correct lagging 0.83 power factor to ≥ 0.95 to avoid EDL penalty",
                "Replace 36 fluorescent fixtures with smart LED motion tubes",
                "Schedule pump cycles during off-peak hydro tariff window"
            ),
            status = "Scheduled"
        )
    )

    val initialEsgPillars = listOf(
        DemoEsgReportPillar(
            id = "esg-e",
            pillarCode = "E",
            titleEn = "Environmental Stewardship & Clean Energy",
            titleLo = "ສິ່ງແວດລ້ອມ ແລະ ພະລັງງານສະອາດ (E)",
            frameworkRef = "GRI 302 / 305 • ASEAN Taxonomy",
            scorePct = 88,
            targetPct = 90,
            highlightMetric = "84% Hydro + Solar Mix • -12.4% YoY Carbon Intensity",
            reportingStatus = "Board Ready"
        ),
        DemoEsgReportPillar(
            id = "esg-s",
            pillarCode = "S",
            titleEn = "Social Responsibility, Safety & Workforce",
            titleLo = "ສັງຄົມ, ຄວາມປອດໄພ ແລະ ບຸກຄະລາກອນ (S)",
            frameworkRef = "GRI 403 / 405 • ISO 45001",
            scorePct = 92,
            targetPct = 90,
            highlightMetric = "148 LTI-Free Days • 44% Women in Leadership",
            reportingStatus = "Published"
        ),
        DemoEsgReportPillar(
            id = "esg-g",
            pillarCode = "G",
            titleEn = "Sovereign Governance, Ethics & Audit Transparency",
            titleLo = "ທຳມະພິບານ, ຈັນຍາບັນ ແລະ ຄວາມໂປ່ງໃສ (G)",
            frameworkRef = "GRI 205 • State Enterprise Charter",
            scorePct = 95,
            targetPct = 92,
            highlightMetric = "100% Immutable Audit Trail • 11-Role RBAC Controls",
            reportingStatus = "Board Ready"
        )
    )

    val initialLegalContracts = listOf(
        DemoLegalContract(
            id = "lgl-ctr-1",
            contractCode = "LGL-CTR-2026-081",
            title = "Nam Ngum Hydropower Subsidiary Power Purchase Addendum",
            counterparty = "EDL-Generation Public Company",
            category = "Concession / PPA",
            valueMlak = 18500.0,
            ownerDept = "EXEC",
            effectiveDate = "2026-01-15",
            expiryDate = "2031-01-14",
            stage = "Executed",
            riskLevel = "Low"
        ),
        DemoLegalContract(
            id = "lgl-ctr-2",
            contractCode = "LGL-CTR-2026-094",
            title = "Enterprise Cloud & Biometric Infrastructure Master Agreement",
            counterparty = "Lao Telecom Infrastructure JV",
            category = "Vendor MSA",
            valueMlak = 2450.0,
            ownerDept = "OPS-IT",
            effectiveDate = "2026-12-15",
            expiryDate = "2028-12-14",
            stage = "Legal Review",
            riskLevel = "Medium"
        ),
        DemoLegalContract(
            id = "lgl-ctr-3",
            contractCode = "LGL-CTR-2024-042",
            title = "Vientiane Logistics Park Regional Warehouse Lease",
            counterparty = "Vientiane Industrial Estate Authority",
            category = "Facility Lease",
            valueMlak = 960.0,
            ownerDept = "PRC-FLT",
            effectiveDate = "2024-01-01",
            expiryDate = "2026-12-31",
            stage = "Renewal Due",
            riskLevel = "High"
        ),
        DemoLegalContract(
            id = "lgl-ctr-4",
            contractCode = "LGL-CTR-2026-099",
            title = "Cross-Border Green Bond Advisory & Underwriting Mandate",
            counterparty = "Mekong Sovereign Capital Partners",
            category = "Joint Venture",
            valueMlak = 4200.0,
            ownerDept = "FIN-BDG",
            effectiveDate = "2027-01-05",
            expiryDate = "2029-01-04",
            stage = "Drafting",
            riskLevel = "Medium"
        )
    )

    val initialRegulatoryFilings = listOf(
        DemoRegulatoryFiling(
            id = "reg-fil-1",
            filingCode = "FIL-MOF-2026-Q4",
            title = "Q4 State Enterprise Holding Consolidated Financial & Dividend Return",
            regulator = "Ministry of Finance (MoF)",
            filingType = "Statutory Return",
            dueDate = "2026-12-20",
            submittedBy = "Sengdao Keomany",
            status = "Pending Submission",
            referenceHash = "PENDING-SIGN-OFF"
        ),
        DemoRegulatoryFiling(
            id = "reg-fil-2",
            filingCode = "FIL-MOIC-2026-112",
            title = "Annual Enterprise Registration Certificate & Charter Update",
            regulator = "MoIC Enterprise Registry",
            filingType = "License Renewal",
            dueDate = "2026-12-15",
            submittedBy = "Dr. Bounmy Sengsavang",
            status = "Under Review",
            referenceHash = "SHA256-8F4A-91C2"
        ),
        DemoRegulatoryFiling(
            id = "reg-fil-3",
            filingCode = "FIL-BOL-2026-088",
            title = "Foreign Currency Debt & Cross-Border Remittance Compliance Pack",
            regulator = "Bank of the Lao PDR (BOL)",
            filingType = "Board Disclosure",
            dueDate = "2026-11-30",
            submittedBy = "Sengdao Keomany",
            status = "Filed",
            referenceHash = "SHA256-3D7E-44B1"
        ),
        DemoRegulatoryFiling(
            id = "reg-fil-4",
            filingCode = "FIL-TAX-2026-Q3",
            title = "Subsidiary Royalty, VAT & Withholding Tax Reconciliation",
            regulator = "Lao Tax Department",
            filingType = "Tax & Royalty",
            dueDate = "2026-11-25",
            submittedBy = "Thongkham Douangmala",
            status = "Filed",
            referenceHash = "SHA256-A910-7C2F"
        )
    )

    val initialLitigationCases = listOf(
        DemoLitigationCase(
            id = "lit-1",
            caseCode = "CASE-VTE-2026-014",
            title = "Subcontractor Delay Penalty & Milestone Claim (Substation Phase 2)",
            counterparty = "Xayaboury Civil Works Co., Ltd.",
            forum = "Lao Center for Economic Dispute Resolution",
            claimExposureMlak = 640.0,
            leadCounsel = "Atty. Vilayvanh Phommasone",
            nextHearingDate = "2026-12-22",
            status = "Mediation",
            summaryNote = "Independent engineering assessment supports LHSE liquidated damages counter-claim; settlement draft under review."
        ),
        DemoLitigationCase(
            id = "lit-2",
            caseCode = "CASE-VTE-2026-019",
            title = "Commercial Land Boundary Easement Dispute — Savannakhet Depot",
            counterparty = "Adjacent Industrial Plot Lessee",
            forum = "Vientiane People's Commercial Court",
            claimExposureMlak = 310.0,
            leadCounsel = "Atty. Khamphouy S.",
            nextHearingDate = "2027-01-12",
            status = "Active",
            summaryNote = "Cadastral survey map certified by provincial land office submitted as Exhibit A."
        ),
        DemoLitigationCase(
            id = "lit-3",
            caseCode = "CASE-VTE-2025-072",
            title = "Legacy Fleet Maintenance Warranty Reimbursement Claim",
            counterparty = "Vientiane Commercial Motors",
            forum = "Administrative Arbitration Panel",
            claimExposureMlak = 85.0,
            leadCounsel = "Atty. Vilayvanh Phommasone",
            nextHearingDate = "Closed • 2026-10-18",
            status = "Settled",
            summaryNote = "Full 85M LAK credit memo recovered and credited to LHSE Fleet Maintenance ledger."
        )
    )

    val initialComplianceChecklists = listOf(
        DemoComplianceChecklist(
            id = "chk-1",
            checklistCode = "CHK-SOE-2026-01",
            title = "Lao State Enterprise Governance & Anti-Corruption Audit",
            regulationRef = "State Enterprise Law No. 58/NA • Anti-Corruption Law",
            ownerDept = "EXEC",
            lastAuditDate = "2026-12-08",
            items = listOf(
                DemoChecklistPoint("p1", "Board conflict-of-interest declarations signed for FY2026", true),
                DemoChecklistPoint("p2", "Procurement tenders > 50M LAK have 3-quote competitive bids", true),
                DemoChecklistPoint("p3", "Immutable RBAC audit logs archived for Q4 statutory inspection", true),
                DemoChecklistPoint("p4", "Quarterly subsidiary dividend remittance report filed with MoF", false)
            )
        ),
        DemoComplianceChecklist(
            id = "chk-2",
            checklistCode = "CHK-DATA-2026-02",
            title = "Lao Electronic Data Protection & Cybersecurity Controls",
            regulationRef = "Law on Electronic Data Protection No. 25/NA",
            ownerDept = "OPS-IT",
            lastAuditDate = "2026-12-06",
            items = listOf(
                DemoChecklistPoint("p5", "Payroll & employee PII encrypted at rest (AES-256) & TLS 1.3", true),
                DemoChecklistPoint("p6", "Multi-Factor Authentication (MFA) enforced for Executive & Admin roles", true),
                DemoChecklistPoint("p7", "Annual penetration test & disaster recovery failover certified", false)
            )
        ),
        DemoComplianceChecklist(
            id = "chk-3",
            checklistCode = "CHK-LAB-2026-03",
            title = "Lao Labour Law & Social Security Compliance Checklist",
            regulationRef = "Labour Law No. 43/NA • LSSO Directive",
            ownerDept = "HR-ADM",
            lastAuditDate = "2026-12-04",
            items = listOf(
                DemoChecklistPoint("p8", "All permanent staff enrolled in Lao Social Security (5.5%/6.0%)", true),
                DemoChecklistPoint("p9", "Overtime hours capped within statutory monthly thresholds", true),
                DemoChecklistPoint("p10", "Updated bilingual employment contracts archived in E-Registry", true)
            )
        )
    )

    val initialEnterpriseRisks = listOf(
        DemoEnterpriseRisk(
            id = "erm-1",
            riskCode = "ERM-2026-001",
            title = "LAK Foreign Exchange Volatility on Cross-Border Debt Service",
            category = "Financial & FX",
            ownerDept = "FIN-BDG",
            riskOwner = "Sengdao Keomany",
            inherentLikelihood = 5,
            inherentImpact = 5,
            residualLikelihood = 4,
            residualImpact = 4,
            status = "Mitigating",
            treatmentStrategy = "Mitigate",
            lastReviewed = "2026-12-09"
        ),
        DemoEnterpriseRisk(
            id = "erm-2",
            riskCode = "ERM-2026-002",
            title = "Dry-Season Hydropower Reservoir Hydrology Shortfall",
            category = "Operational",
            ownerDept = "EXEC",
            riskOwner = "Dr. Bounmy Sengsavang",
            inherentLikelihood = 4,
            inherentImpact = 5,
            residualLikelihood = 3,
            residualImpact = 4,
            status = "Monitored",
            treatmentStrategy = "Transfer",
            lastReviewed = "2026-12-08"
        ),
        DemoEnterpriseRisk(
            id = "erm-3",
            riskCode = "ERM-2026-003",
            title = "Ransomware & Credential Compromise on ERP / Payroll Cluster",
            category = "Cyber & IT",
            ownerDept = "OPS-IT",
            riskOwner = "Souksavanh Phommachanh",
            inherentLikelihood = 4,
            inherentImpact = 5,
            residualLikelihood = 2,
            residualImpact = 4,
            status = "Mitigating",
            treatmentStrategy = "Mitigate",
            lastReviewed = "2026-12-09"
        ),
        DemoEnterpriseRisk(
            id = "erm-4",
            riskCode = "ERM-2026-004",
            title = "Delayed Statutory Dividend & Environmental Permit Renewal",
            category = "Regulatory & ESG",
            ownerDept = "HR-ADM",
            riskOwner = "Thongkham Douangmala",
            inherentLikelihood = 3,
            inherentImpact = 4,
            residualLikelihood = 2,
            residualImpact = 3,
            status = "Open",
            treatmentStrategy = "Avoid",
            lastReviewed = "2026-12-07"
        ),
        DemoEnterpriseRisk(
            id = "erm-5",
            riskCode = "ERM-2026-005",
            title = "Single-Source Critical Substation Spare Parts Disruption",
            category = "Operational",
            ownerDept = "PRC-FLT",
            riskOwner = "Phouthone Inthavong",
            inherentLikelihood = 4,
            inherentImpact = 4,
            residualLikelihood = 3,
            residualImpact = 3,
            status = "Mitigating",
            treatmentStrategy = "Mitigate",
            lastReviewed = "2026-12-06"
        )
    )

    val initialRiskMitigationPlans = listOf(
        DemoRiskMitigationPlan(
            id = "mit-1",
            planCode = "MIT-2026-11",
            linkedRiskCode = "ERM-2026-001",
            title = "Execute USD/THB Natural Revenue Hedge & BOL Reserve Buffer",
            ownerName = "Sengdao Keomany",
            departmentCode = "FIN-BDG",
            targetDate = "2026-12-30",
            progressPct = 75,
            budgetMlak = 420.0,
            status = "In Progress"
        ),
        DemoRiskMitigationPlan(
            id = "mit-2",
            planCode = "MIT-2026-12",
            linkedRiskCode = "ERM-2026-003",
            title = "Deploy Immutable Off-Site Backups & Hardware MFA Keys",
            ownerName = "Souksavanh Phommachanh",
            departmentCode = "OPS-IT",
            targetDate = "2026-12-20",
            progressPct = 85,
            budgetMlak = 185.0,
            status = "In Progress"
        ),
        DemoRiskMitigationPlan(
            id = "mit-3",
            planCode = "MIT-2026-13",
            linkedRiskCode = "ERM-2026-005",
            title = "Pre-Qualify 3 ASEAN Secondary Transformer & Switchgear Vendors",
            ownerName = "Phouthone Inthavong",
            departmentCode = "PRC-FLT",
            targetDate = "2027-01-15",
            progressPct = 40,
            budgetMlak = 95.0,
            status = "Planned"
        ),
        DemoRiskMitigationPlan(
            id = "mit-4",
            planCode = "MIT-2026-14",
            linkedRiskCode = "ERM-2026-002",
            title = "Parametric Weather & Generation Continuity Insurance Renewal",
            ownerName = "Dr. Bounmy Sengsavang",
            departmentCode = "EXEC",
            targetDate = "2026-12-01",
            progressPct = 100,
            budgetMlak = 610.0,
            status = "Completed"
        )
    )

    val initialRiskKriMonitors = listOf(
        DemoRiskKriMonitor(
            id = "kri-1",
            kriCode = "KRI-FX-01",
            indicatorName = "Unhedged Foreign Currency Debt Ratio",
            linkedCategory = "Financial & FX",
            currentValueLabel = "34.2%",
            thresholdLabel = "Cap ≤ 30.0%",
            status = "Breach",
            trendHistory = listOf(26f, 27.5f, 29f, 31f, 32.8f, 34.2f),
            lastCheckedLabel = "5 min ago (DEMO)"
        ),
        DemoRiskKriMonitor(
            id = "kri-2",
            kriCode = "KRI-OPS-02",
            indicatorName = "Nam Ngum Reservoir Active Storage Index",
            linkedCategory = "Operational",
            currentValueLabel = "72.4%",
            thresholdLabel = "Min ≥ 70.0%",
            status = "Warning",
            trendHistory = listOf(81f, 79f, 77f, 75f, 73.5f, 72.4f),
            lastCheckedLabel = "12 min ago (DEMO)"
        ),
        DemoRiskKriMonitor(
            id = "kri-3",
            kriCode = "KRI-CYB-03",
            indicatorName = "Critical Unpatched CVEs & Blocked Intrusion Rate",
            linkedCategory = "Cyber & IT",
            currentValueLabel = "0 CVEs • 99.8%",
            thresholdLabel = "Target 0 Crit",
            status = "Within Appetite",
            trendHistory = listOf(3f, 2f, 1f, 1f, 0f, 0f),
            lastCheckedLabel = "2 min ago (DEMO)"
        ),
        DemoRiskKriMonitor(
            id = "kri-4",
            kriCode = "KRI-REG-04",
            indicatorName = "On-Time Ministry & Statutory Filing Compliance",
            linkedCategory = "Regulatory & ESG",
            currentValueLabel = "94.0%",
            thresholdLabel = "Target ≥ 95.0%",
            status = "Warning",
            trendHistory = listOf(91f, 92f, 93f, 93f, 94f, 94f),
            lastCheckedLabel = "18 min ago (DEMO)"
        )
    )
}














