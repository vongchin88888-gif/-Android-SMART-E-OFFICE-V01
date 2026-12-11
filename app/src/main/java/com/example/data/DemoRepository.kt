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

    val initialItInfraAssets = listOf(
        DemoItInfraAsset(
            id = "it-ast-1",
            assetCode = "IT-SRV-001",
            hostname = "lhse-pg-core-01.internal",
            assetType = "Cloud / DB",
            ipAddress = "10.24.10.11",
            ownerDept = "OPS-IT",
            osFirmware = "Ubuntu 24.04 LTS • PostgreSQL 16.4",
            patchLevel = "2026-12 Current",
            edrStatus = "Protected",
            criticality = "Tier 1",
            lastHeartbeat = "14 sec ago (DEMO)"
        ),
        DemoItInfraAsset(
            id = "it-ast-2",
            assetCode = "IT-FW-002",
            hostname = "fw-hq-perimeter-a.lhse",
            assetType = "Firewall / Net",
            ipAddress = "10.24.0.1",
            ownerDept = "OPS-IT",
            osFirmware = "PAN-OS 11.1.4-h2",
            patchLevel = "Hotfix Pending",
            edrStatus = "Patch Pending",
            criticality = "Tier 1",
            lastHeartbeat = "9 sec ago (DEMO)"
        ),
        DemoItInfraAsset(
            id = "it-ast-3",
            assetCode = "IT-SRV-004",
            hostname = "idp-sso-auth01.lhse",
            assetType = "Server",
            ipAddress = "10.24.10.25",
            ownerDept = "OPS-IT",
            osFirmware = "RHEL 9.4 • Keycloak 25.0",
            patchLevel = "2026-12 Current",
            edrStatus = "Protected",
            criticality = "Tier 1",
            lastHeartbeat = "22 sec ago (DEMO)"
        ),
        DemoItInfraAsset(
            id = "it-ast-4",
            assetCode = "IT-IOT-009",
            hostname = "zk-k50-lobby-gate01",
            assetType = "Biometric IoT",
            ipAddress = "10.24.50.14",
            ownerDept = "HR-ADM",
            osFirmware = "ZKTeco ADMS v8.0.4",
            patchLevel = "Firmware Audit Due",
            edrStatus = "Patch Pending",
            criticality = "Tier 2",
            lastHeartbeat = "1 min ago (DEMO)"
        ),
        DemoItInfraAsset(
            id = "it-ast-5",
            assetCode = "IT-END-118",
            hostname = "exec-mbp-fin07.lhse",
            assetType = "Endpoint",
            ipAddress = "10.24.88.42",
            ownerDept = "FIN-BDG",
            osFirmware = "macOS 15.2 • CrowdStrike EDR",
            patchLevel = "2026-12 Current",
            edrStatus = "Protected",
            criticality = "Tier 2",
            lastHeartbeat = "38 sec ago (DEMO)"
        ),
        DemoItInfraAsset(
            id = "it-ast-6",
            assetCode = "IT-END-204",
            hostname = "prc-ws-tender03.lhse",
            assetType = "Endpoint",
            ipAddress = "10.24.88.109",
            ownerDept = "PRC-FLT",
            osFirmware = "Windows 11 Ent 24H2",
            patchLevel = "KB5048667 Pending",
            edrStatus = "Isolated",
            criticality = "Tier 2",
            lastHeartbeat = "Isolated • 4 min ago"
        )
    )

    val initialVulnerabilityAlerts = listOf(
        DemoVulnerabilityAlert(
            id = "vuln-1",
            cveId = "CVE-2026-41082",
            title = "Perimeter Firewall Management Plane Auth Bypass",
            affectedAssetCode = "IT-FW-002",
            affectedAssetName = "fw-hq-perimeter-a.lhse",
            severity = "Critical",
            cvssScore = 9.4,
            detectedAt = "2026-12-10 08:12",
            remediationAction = "Apply PAN-OS 11.1.4-h7 hotfix & restrict mgmt plane to bastion VLAN 10.24.99.0/24.",
            status = "Open"
        ),
        DemoVulnerabilityAlert(
            id = "vuln-2",
            cveId = "CVE-2026-38914",
            title = "Legacy TLS 1.1 Cipher Fallback on Biometric ADMS Sync Port",
            affectedAssetCode = "IT-IOT-009",
            affectedAssetName = "zk-k50-lobby-gate01",
            severity = "High",
            cvssScore = 7.8,
            detectedAt = "2026-12-09 22:05",
            remediationAction = "Enforce TLS 1.3 via reverse-proxy gateway & isolate IoT VLAN from corporate LAN.",
            status = "Patching"
        ),
        DemoVulnerabilityAlert(
            id = "vuln-3",
            cveId = "CVE-2026-35210",
            title = "Windows SMBv3 Privilege Escalation in Procurement Workstation",
            affectedAssetCode = "IT-END-204",
            affectedAssetName = "prc-ws-tender03.lhse",
            severity = "High",
            cvssScore = 8.1,
            detectedAt = "2026-12-10 07:45",
            remediationAction = "Endpoint quarantined by EDR; deploy KB5048667 security rollup and re-scan.",
            status = "Open"
        ),
        DemoVulnerabilityAlert(
            id = "vuln-4",
            cveId = "CVE-2026-29104",
            title = "OpenSSH Rate-Limit Misconfiguration on DB Maintenance Jumpbox",
            affectedAssetCode = "IT-SRV-001",
            affectedAssetName = "lhse-pg-core-01.internal",
            severity = "Medium",
            cvssScore = 5.6,
            detectedAt = "2026-12-08 18:30",
            remediationAction = "Tighten MaxStartups & enforce hardware FIDO2 key-only SSH certificates.",
            status = "Patched"
        ),
        DemoVulnerabilityAlert(
            id = "vuln-5",
            cveId = "CVE-2026-24011",
            title = "HTTP Security Header (HSTS Preload) Advisory on SSO Portal",
            affectedAssetCode = "IT-SRV-004",
            affectedAssetName = "idp-sso-auth01.lhse",
            severity = "Low",
            cvssScore = 3.7,
            detectedAt = "2026-12-07 14:20",
            remediationAction = "Add Strict-Transport-Security max-age=63072000; includeSubDomains on ingress.",
            status = "Patched"
        )
    )

    val initialAccessControlLogs = listOf(
        DemoAccessControlLog(
            id = "acl-1",
            logCode = "ACL-2026-9914",
            timestamp = "10 Dec • 09:38",
            actorName = "Unknown External Probe",
            roleLabel = "Unauthenticated",
            sourceIp = "185.220.101.44 (External)",
            resourceTarget = "fw-hq-perimeter-a.lhse • Mgmt HTTPS",
            authMethod = "VPN Zero-Trust",
            decision = "Blocked",
            anomalyNote = "42 failed credential-stuffing attempts auto-blocked by GeoIP & WAF policy."
        ),
        DemoAccessControlLog(
            id = "acl-2",
            logCode = "ACL-2026-9911",
            timestamp = "10 Dec • 09:24",
            actorName = "Khamla Vongphachanh",
            roleLabel = "SYSTEM_ADMIN",
            sourceIp = "10.24.99.18 (Bastion)",
            resourceTarget = "lhse-pg-core-01.internal • Privileged PAM",
            authMethod = "SSH Bastion",
            decision = "MFA Challenged",
            anomalyNote = "Elevated DB schema session triggered hardware FIDO2 step-up challenge."
        ),
        DemoAccessControlLog(
            id = "acl-3",
            logCode = "ACL-2026-9907",
            timestamp = "10 Dec • 09:10",
            actorName = "Dr. Bounmy Sengsavang",
            roleLabel = "EXECUTIVE",
            sourceIp = "10.24.12.5 (Vientiane HQ)",
            resourceTarget = "Module 07 E-Office • PKI Signing Vault",
            authMethod = "PKI Smartcard",
            decision = "Allowed",
            anomalyNote = "Valid X.509 executive certificate verified; zero anomalies."
        ),
        DemoAccessControlLog(
            id = "acl-4",
            logCode = "ACL-2026-9899",
            timestamp = "10 Dec • 08:47",
            actorName = "Sengdao Keomany",
            roleLabel = "DEPT_HEAD",
            sourceIp = "10.24.88.42 (FIN-BDG)",
            resourceTarget = "Module 06 Payroll Ledger • Confidential Export",
            authMethod = "SSO + Hardware MFA",
            decision = "Allowed",
            anomalyNote = "RBAC Finance scope verified; encrypted audit trail recorded."
        ),
        DemoAccessControlLog(
            id = "acl-5",
            logCode = "ACL-2026-9892",
            timestamp = "10 Dec • 08:15",
            actorName = "svc-tender-bot (Service Acct)",
            roleLabel = "SERVICE_ACCOUNT",
            sourceIp = "10.24.88.109 (PRC-FLT)",
            resourceTarget = "Module 04 Vendor Bid Vault • Bulk Read",
            authMethod = "VPN Zero-Trust",
            decision = "Blocked",
            anomalyNote = "Out-of-hours bulk query outside approved API token scope; host isolated."
        )
    )

    val initialCyberIncidentTickets = listOf(
        DemoCyberIncidentTicket(
            id = "soc-1",
            ticketCode = "SOC-2026-0419",
            title = "Suspicious Outbound Beacon & Macro Blocked on Tender Workstation",
            category = "Malware / EDR",
            severity = "P1 Critical",
            affectedSystem = "prc-ws-tender03.lhse (IT-END-204)",
            assignedAnalyst = "Souksavanh Phommachanh (SOC Lead)",
            slaTarget = "1h Contain • Active",
            openedAt = "10 Dec • 08:18",
            stage = "Contained",
            playbookSummary = "EDR isolated host from VLAN; forensic memory snapshot captured; awaiting clean OS re-image."
        ),
        DemoCyberIncidentTicket(
            id = "soc-2",
            ticketCode = "SOC-2026-0420",
            title = "Perimeter Firewall Zero-Day Advisory Emergency Patching",
            category = "DDoS / Network",
            severity = "P1 Critical",
            affectedSystem = "fw-hq-perimeter-a.lhse (IT-FW-002)",
            assignedAnalyst = "Khamla Vongphachanh",
            slaTarget = "4h Patch • In Progress",
            openedAt = "10 Dec • 08:30",
            stage = "Triaging",
            playbookSummary = "External mgmt port blocked at ISP edge; change-advisory maintenance window queued for 12:30."
        ),
        DemoCyberIncidentTicket(
            id = "soc-3",
            ticketCode = "SOC-2026-0416",
            title = "Targeted Spear-Phishing Invoice Email Impersonating Vendor",
            category = "Phishing / BEC",
            severity = "P2 High",
            affectedSystem = "FIN-BDG Mail Gateway (M365/Exchange)",
            assignedAnalyst = "Noy Vilayphone (IR Tier 2)",
            slaTarget = "2h Triage • Pending",
            openedAt = "10 Dec • 09:05",
            stage = "New",
            playbookSummary = "Quarantine sender domain, purge 4 delivered copies across FIN-BDG mailboxes, alert staff."
        ),
        DemoCyberIncidentTicket(
            id = "soc-4",
            ticketCode = "SOC-2026-0408",
            title = "Unusual After-Hours VPN Login from Foreign ASN Resolved",
            category = "Unauthorized Access",
            severity = "P3 Medium",
            affectedSystem = "idp-sso-auth01.lhse (IT-SRV-004)",
            assignedAnalyst = "Thongkham Douangmala",
            slaTarget = "SLA Met (34m)",
            openedAt = "08 Dec • 21:14",
            stage = "Resolved",
            playbookSummary = "Confirmed official delegate travel to Bangkok; session token rotated & travel policy logged."
        )
    )

    val initialBoardMeetings = listOf(
        DemoBoardMeeting(
            id = "bm-1",
            meetingCode = "BOD-2026-Q4",
            title = "Q4 Ordinary Board of Directors Session & FY2027 CAPEX Approval",
            committee = "Board of Directors",
            dateLabel = "16 Dec 2026",
            timeWindow = "09:00 – 12:30",
            location = "Boardroom Mekong (Floor 5) + Hybrid PKI",
            chairperson = "Dr. Bounmy Sengsavang (Chairman)",
            quorumPresent = 9,
            quorumRequired = 7,
            boardPackReady = true,
            status = "Scheduled",
            keyAgendaTopics = listOf(
                "FY2027 Consolidated Holding Capital Budget (4,850M LAK)",
                "Ratification of Sovereign Green Bond Refinancing Mandate",
                "Q4 Subsidiary Dividend Remittance & Treasury Forecast"
            )
        ),
        DemoBoardMeeting(
            id = "bm-2",
            meetingCode = "ARC-2026-011",
            title = "Joint Audit, Enterprise Risk & Cyber Security Oversight Briefing",
            committee = "Audit & Risk Committee",
            dateLabel = "10 Dec 2026",
            timeWindow = "14:00 – 16:00",
            location = "Executive Suite A (Floor 5)",
            chairperson = "Thongkham Douangmala (Audit Chair)",
            quorumPresent = 5,
            quorumRequired = 4,
            boardPackReady = true,
            status = "In Session",
            keyAgendaTopics = listOf(
                "Review of FX Hedging KRI Breach & Treasury Mitigation Plan",
                "SOC Perimeter Firewall Patching & Zero-Trust Roadmap",
                "State Audit Organization (SAO) FY2026 Readiness Sign-Off"
            )
        ),
        DemoBoardMeeting(
            id = "bm-3",
            meetingCode = "INV-2026-008",
            title = "Special Investment Committee: Cross-Border Hydropower Grid Expansion",
            committee = "Investment Committee",
            dateLabel = "21 Dec 2026",
            timeWindow = "10:00 – 12:00",
            location = "Boardroom Mekong (Floor 5)",
            chairperson = "Sengdao Keomany (Finance Director)",
            quorumPresent = 6,
            quorumRequired = 5,
            boardPackReady = false,
            status = "Scheduled",
            keyAgendaTopics = listOf(
                "Feasibility & PPA Tariff Review for 500kV Transmission Link",
                "Joint Venture Equity Structure & Ministry of Finance Clearance"
            )
        ),
        DemoBoardMeeting(
            id = "bm-4",
            meetingCode = "ESG-2026-004",
            title = "Annual ESG Disclosure, HSE LTI-Free & Executive KPI Calibration",
            committee = "ESG & Remuneration",
            dateLabel = "04 Dec 2026",
            timeWindow = "13:30 – 15:30",
            location = "Conference Room Champa (Floor 4)",
            chairperson = "Chanthala Sisouvong (HR Lead)",
            quorumPresent = 5,
            quorumRequired = 4,
            boardPackReady = true,
            status = "Completed",
            keyAgendaTopics = listOf(
                "GRI Sustainability Report FY2026 Endorsement (84% Clean Energy)",
                "Senior Management Performance Scorecard & Bonus Pool Allocation"
            )
        )
    )

    val initialCorporateResolutions = listOf(
        DemoCorporateResolution(
            id = "res-1",
            resolutionCode = "RES-LHSE-2026-038",
            title = "Approve FY2027 Holding Consolidated Operating & Capital Budget",
            category = "Budget & Dividend",
            sponsorDept = "FIN-BDG",
            sessionDate = "16 Dec 2026",
            votesFor = 6,
            votesAgainst = 0,
            votesAbstain = 1,
            effectiveDate = "01 Jan 2027",
            status = "In Voting",
            implementationNote = "Requires ≥ 7 affirmative Board votes; linked to Module 09 Atomic Budget Control."
        ),
        DemoCorporateResolution(
            id = "res-2",
            resolutionCode = "RES-LHSE-2026-039",
            title = "Mandate Enterprise PKI Digital Signatures & WORM Archiving Across All Subsidiaries",
            category = "Governance Charter",
            sponsorDept = "OPS-IT",
            sessionDate = "10 Dec 2026",
            votesFor = 8,
            votesAgainst = 0,
            votesAbstain = 1,
            effectiveDate = "01 Feb 2027",
            status = "Ratified",
            implementationNote = "Approved by Board; pending Managing Director official seal and subsidiary circular."
        ),
        DemoCorporateResolution(
            id = "res-3",
            resolutionCode = "RES-LHSE-2026-040",
            title = "Authorize 180M USD Sovereign Clean Energy Refinancing Facility",
            category = "Capital Investment",
            sponsorDept = "EXEC",
            sessionDate = "21 Dec 2026",
            votesFor = 3,
            votesAgainst = 1,
            votesAbstain = 1,
            effectiveDate = "15 Jan 2027",
            status = "Proposed",
            implementationNote = "Investment Committee legal & FX hedging dossier under final review."
        ),
        DemoCorporateResolution(
            id = "res-4",
            resolutionCode = "RES-LHSE-2026-034",
            title = "Enact Revised LHSE Delegation of Authority (DoA) & Procurement Thresholds",
            category = "Governance Charter",
            sponsorDept = "PRC-FLT",
            sessionDate = "18 Nov 2026",
            votesFor = 9,
            votesAgainst = 0,
            votesAbstain = 0,
            effectiveDate = "01 Dec 2026",
            status = "Enacted",
            implementationNote = "Live across Module 04 Procurement & Module 08 Central Approval Workflows."
        ),
        DemoCorporateResolution(
            id = "res-5",
            resolutionCode = "RES-LHSE-2026-031",
            title = "Appoint Chief Information Security Officer (CISO) & SOC Charter",
            category = "Executive Appointment",
            sponsorDept = "HR-ADM",
            sessionDate = "02 Nov 2026",
            votesFor = 8,
            votesAgainst = 0,
            votesAbstain = 1,
            effectiveDate = "15 Nov 2026",
            status = "Enacted",
            implementationNote = "CISO mandate active; quarterly Cyber SOC briefings scheduled with Audit Committee."
        )
    )

    val initialExecutiveReports = listOf(
        DemoExecutiveReport(
            id = "rep-1",
            reportCode = "EXEC-RPT-2026-Q4",
            title = "LHSE Q4 Consolidated Financial Performance & Treasury Liquidity Pack",
            period = "Q4 2026",
            category = "Financial",
            ownerDept = "FIN-BDG",
            preparedBy = "Sengdao Keomany",
            updatedAt = "10 Dec • 09:15",
            classification = "Board Confidential",
            formatLabel = "PDF + XLSX",
            status = "Board Ready",
            executiveSummary = "Holding EBITDA +8.4% YoY; 5-department OPEX utilization within 78% budget ceiling; FX hedging coverage expanding to 70%."
        ),
        DemoExecutiveReport(
            id = "rep-2",
            reportCode = "EXEC-RPT-2026-ERM",
            title = "Enterprise Risk, Legal Litigation & Cyber SOC Quarterly Board Briefing",
            period = "Q4 2026",
            category = "Risk & Compliance",
            ownerDept = "OPS-IT",
            preparedBy = "Thongkham Douangmala",
            updatedAt = "10 Dec • 08:40",
            classification = "Board Confidential",
            formatLabel = "Board Deck",
            status = "Pending Sign-Off",
            executiveSummary = "Consolidates 5 enterprise risks, 1 FX KRI alert, 4 active legal contracts, and 24/7 SOC zero-day perimeter remediation metrics."
        ),
        DemoExecutiveReport(
            id = "rep-3",
            reportCode = "EXEC-RPT-2026-ESG",
            title = "FY2026 Annual Sustainability, Carbon Footprint & GRI Governance Disclosure",
            period = "FY 2026",
            category = "ESG & Board",
            ownerDept = "EXEC",
            preparedBy = "Dr. Bounmy Sengsavang",
            updatedAt = "08 Dec • 16:30",
            classification = "Restricted",
            formatLabel = "PDF",
            status = "Published",
            executiveSummary = "84% clean hydropower & solar mix across LHSE facilities, 148 days LTI-free safety record, and 94% statutory ministry filing compliance."
        ),
        DemoExecutiveReport(
            id = "rep-4",
            reportCode = "EXEC-RPT-2026-OPS",
            title = "Holding Operations, Fleet Telemetry, Procurement & Workforce KPI Digest",
            period = "Dec 2026",
            category = "Operations",
            ownerDept = "HR-ADM",
            preparedBy = "Chanthala Sisouvong",
            updatedAt = "09 Dec • 17:20",
            classification = "Internal",
            formatLabel = "PDF + XLSX",
            status = "Board Ready",
            executiveSummary = "Highlights biometric attendance compliance, Q4 staff KPI average (88.4/100), competitive tender savings, and 96% fleet availability."
        )
    )

    val initialProjectCharters = listOf(
        DemoProjectCharter(
            id = "prj-1",
            projectCode = "PRJ-2026-001",
            title = "Nam Ngum 500kV Substation & Grid Automation Upgrade",
            portfolioCategory = "Energy Infrastructure",
            sponsorName = "Dr. Bounmy Sengsavang",
            projectManager = "Eng. Khamla Vongxay",
            departmentCode = "OPS-IT",
            budgetMlak = 2450.0,
            spentMlak = 1690.0,
            startMonthIdx = 1,
            endMonthIdx = 10,
            progressPct = 72,
            healthStatus = "On Track",
            charterApproved = true,
            objectiveSummary = "Modernize telemetry relays and automated load balancing across northern hydropower transmission corridor."
        ),
        DemoProjectCharter(
            id = "prj-2",
            projectCode = "PRJ-2026-002",
            title = "LHSE SMART-OFFICE-COMPLEX Unified ERP & PKI Rollout",
            portfolioCategory = "Digital Transformation",
            sponsorName = "Dr. Bounmy Sengsavang",
            projectManager = "Souksavanh Phommachanh",
            departmentCode = "OPS-IT",
            budgetMlak = 980.0,
            spentMlak = 795.0,
            startMonthIdx = 0,
            endMonthIdx = 11,
            progressPct = 86,
            healthStatus = "On Track",
            charterApproved = true,
            objectiveSummary = "Consolidate 19 enterprise modules on a single PostgreSQL source of truth with PKI digital signatures and ZKTeco K50 sync."
        ),
        DemoProjectCharter(
            id = "prj-3",
            projectCode = "PRJ-2026-003",
            title = "Vientiane HQ Rooftop Solar Microgrid & Battery Storage",
            portfolioCategory = "ESG & Facilities",
            sponsorName = "Sengdao Keomany",
            projectManager = "Phouthone Inthavong",
            departmentCode = "PRC-FLT",
            budgetMlak = 640.0,
            spentMlak = 410.0,
            startMonthIdx = 3,
            endMonthIdx = 9,
            progressPct = 58,
            healthStatus = "At Risk",
            charterApproved = true,
            objectiveSummary = "Offset 35% of daytime HQ HVAC electricity draw via 420kWp hybrid solar inverters and smart metering."
        ),
        DemoProjectCharter(
            id = "prj-4",
            projectCode = "PRJ-2026-004",
            title = "Subsidiary Treasury Consolidation & FX Hedging Platform",
            portfolioCategory = "Corporate Governance",
            sponsorName = "Sengdao Keomany",
            projectManager = "Vanhxay Luangpraseuth",
            departmentCode = "FIN-BDG",
            budgetMlak = 520.0,
            spentMlak = 140.0,
            startMonthIdx = 5,
            endMonthIdx = 11,
            progressPct = 35,
            healthStatus = "Delayed",
            charterApproved = false,
            objectiveSummary = "Automate multi-currency cash pooling and real-time KRI hedging alerts across 6 holding subsidiaries."
        ),
        DemoProjectCharter(
            id = "prj-5",
            projectCode = "PRJ-2026-005",
            title = "Zero-Trust Perimeter SOC & Immutable Backup Vault",
            portfolioCategory = "Digital Transformation",
            sponsorName = "Thongkham Douangmala",
            projectManager = "Khamla Vongphachanh",
            departmentCode = "OPS-IT",
            budgetMlak = 410.0,
            spentMlak = 395.0,
            startMonthIdx = 2,
            endMonthIdx = 8,
            progressPct = 100,
            healthStatus = "Completed",
            charterApproved = true,
            objectiveSummary = "Deploy hardware FIDO2 MFA, SIEM access telemetry, and WORM off-site disaster recovery snapshots."
        )
    )

    val initialProjectMilestones = listOf(
        DemoProjectMilestone(
            id = "ms-1",
            milestoneCode = "MS-001A",
            projectCode = "PRJ-2026-001",
            projectTitle = "Nam Ngum 500kV Grid Automation",
            title = "SCADA Relay Protection Factory Acceptance Test (FAT)",
            ownerName = "Eng. Khamla Vongxay",
            dueDate = "18 Dec 2026",
            startWeek = 2,
            durationWeeks = 7,
            progressPct = 100,
            isCriticalPath = true,
            status = "Completed"
        ),
        DemoProjectMilestone(
            id = "ms-2",
            milestoneCode = "MS-001B",
            projectCode = "PRJ-2026-001",
            projectTitle = "Nam Ngum 500kV Grid Automation",
            title = "Substation Live Cutover & Redundant Fiber Ring Sign-Off",
            ownerName = "Eng. Khamla Vongxay",
            dueDate = "28 Dec 2026",
            startWeek = 9,
            durationWeeks = 8,
            progressPct = 65,
            isCriticalPath = true,
            status = "In Progress"
        ),
        DemoProjectMilestone(
            id = "ms-3",
            milestoneCode = "MS-002A",
            projectCode = "PRJ-2026-002",
            projectTitle = "SMART-OFFICE-COMPLEX Rollout",
            title = "PKI E-Signature Production Cutover & Staff Training",
            ownerName = "Souksavanh Phommachanh",
            dueDate = "15 Dec 2026",
            startWeek = 5,
            durationWeeks = 9,
            progressPct = 85,
            isCriticalPath = true,
            status = "In Progress"
        ),
        DemoProjectMilestone(
            id = "ms-4",
            milestoneCode = "MS-003A",
            projectCode = "PRJ-2026-003",
            projectTitle = "HQ Rooftop Solar Microgrid",
            title = "Hybrid Inverter Customs Clearance & Roof Mounting",
            ownerName = "Phouthone Inthavong",
            dueDate = "12 Dec 2026",
            startWeek = 8,
            durationWeeks = 6,
            progressPct = 50,
            isCriticalPath = true,
            status = "Delayed"
        ),
        DemoProjectMilestone(
            id = "ms-5",
            milestoneCode = "MS-004A",
            projectCode = "PRJ-2026-004",
            projectTitle = "Treasury & FX Hedging Platform",
            title = "BCEL & Bank of Lao PDR API Integration Blueprint",
            ownerName = "Vanhxay Luangpraseuth",
            dueDate = "08 Jan 2027",
            startWeek = 13,
            durationWeeks = 7,
            progressPct = 25,
            isCriticalPath = false,
            status = "In Progress"
        ),
        DemoProjectMilestone(
            id = "ms-6",
            milestoneCode = "MS-004B",
            projectCode = "PRJ-2026-004",
            projectTitle = "Treasury & FX Hedging Platform",
            title = "Subsidiary UAT & Parallel Multi-Currency Reconciliation",
            ownerName = "Sengdao Keomany",
            dueDate = "28 Jan 2027",
            startWeek = 19,
            durationWeeks = 5,
            progressPct = 0,
            isCriticalPath = false,
            status = "Not Started"
        )
    )

    val initialResourceAllocations = listOf(
        DemoResourceAllocation(
            id = "res-al-1",
            allocationCode = "RES-IT-01",
            resourceName = "Souksavanh Phommachanh",
            roleTitle = "Enterprise Solutions Architect",
            departmentCode = "OPS-IT",
            assignedProjectCode = "PRJ-2026-002",
            assignedProjectTitle = "SMART-OFFICE-COMPLEX Rollout",
            allocatedPct = 115,
            status = "Overallocated"
        ),
        DemoResourceAllocation(
            id = "res-al-2",
            allocationCode = "RES-ENG-02",
            resourceName = "Eng. Khamla Vongxay",
            roleTitle = "Lead Power Systems Engineer",
            departmentCode = "OPS-IT",
            assignedProjectCode = "PRJ-2026-001",
            assignedProjectTitle = "Nam Ngum 500kV Grid Automation",
            allocatedPct = 90,
            status = "Optimal"
        ),
        DemoResourceAllocation(
            id = "res-al-3",
            allocationCode = "RES-PRC-03",
            resourceName = "Phouthone Inthavong",
            roleTitle = "Capital Procurement & Logistics Lead",
            departmentCode = "PRC-FLT",
            assignedProjectCode = "PRJ-2026-003",
            assignedProjectTitle = "HQ Rooftop Solar Microgrid",
            allocatedPct = 105,
            status = "Overallocated"
        ),
        DemoResourceAllocation(
            id = "res-al-4",
            allocationCode = "RES-FIN-04",
            resourceName = "Vanhxay Luangpraseuth",
            roleTitle = "Treasury & Budget Analyst",
            departmentCode = "FIN-BDG",
            assignedProjectCode = "PRJ-2026-004",
            assignedProjectTitle = "Treasury & FX Hedging Platform",
            allocatedPct = 80,
            status = "Optimal"
        ),
        DemoResourceAllocation(
            id = "res-al-5",
            allocationCode = "RES-HR-05",
            resourceName = "Chanthala Sisouvong",
            roleTitle = "Change Management & Training Lead",
            departmentCode = "HR-ADM",
            assignedProjectCode = "PRJ-2026-002",
            assignedProjectTitle = "SMART-OFFICE-COMPLEX Rollout",
            allocatedPct = 55,
            status = "Available"
        )
    )

    val initialCapexProposals = listOf(
        DemoCapexProposal(
            id = "cap-1",
            capexCode = "CAP-2026-001",
            title = "Nam Ngum 500kV Substation Transformer & Relay Upgrade",
            assetCategory = "Grid & Energy",
            departmentCode = "OPS-IT",
            sponsorName = "Dr. Bounmy Sengsavang",
            requestedMlak = 4200.0,
            approvedMlak = 4200.0,
            committedMlak = 3150.0,
            npvMlak = 1480.0,
            irrPct = 18.4,
            fiscalYear = "FY2026",
            stage = "Disbursing",
            status = "Active"
        ),
        DemoCapexProposal(
            id = "cap-2",
            capexCode = "CAP-2026-002",
            title = "Tier-III Sovereign Cloud Storage & Disaster Recovery Cluster",
            assetCategory = "Digital & Cloud",
            departmentCode = "OPS-IT",
            sponsorName = "Souksavanh Phommachanh",
            requestedMlak = 1650.0,
            approvedMlak = 1650.0,
            committedMlak = 980.0,
            npvMlak = 520.0,
            irrPct = 15.2,
            fiscalYear = "FY2026",
            stage = "Board Approved",
            status = "Approved"
        ),
        DemoCapexProposal(
            id = "cap-3",
            capexCode = "CAP-2026-003",
            title = "LHSE Headquarters Phase-2 Rooftop Solar PV & Battery Storage",
            assetCategory = "Facilities & ESG",
            departmentCode = "HR-ADM",
            sponsorName = "Chanthala Sisouvong",
            requestedMlak = 940.0,
            approvedMlak = 0.0,
            committedMlak = 0.0,
            npvMlak = 390.0,
            irrPct = 16.8,
            fiscalYear = "FY2026",
            stage = "CFO Review",
            status = "Pending Review"
        ),
        DemoCapexProposal(
            id = "cap-4",
            capexCode = "CAP-2026-004",
            title = "Executive Hybrid EV Pool & Fast-Charger Bay Expansion",
            assetCategory = "Fleet & Logistics",
            departmentCode = "PRC-FLT",
            sponsorName = "Phouthone Inthavong",
            requestedMlak = 1180.0,
            approvedMlak = 0.0,
            committedMlak = 0.0,
            npvMlak = 285.0,
            irrPct = 13.5,
            fiscalYear = "FY2027",
            stage = "Business Case",
            status = "Pending Review"
        ),
        DemoCapexProposal(
            id = "cap-5",
            capexCode = "CAP-2026-005",
            title = "Savannakhet Regional Logistics Depot Cold-Chain Wing",
            assetCategory = "Fleet & Logistics",
            departmentCode = "FIN-BDG",
            sponsorName = "Sengdao Keomany",
            requestedMlak = 2350.0,
            approvedMlak = 2350.0,
            committedMlak = 1420.0,
            npvMlak = 890.0,
            irrPct = 17.1,
            fiscalYear = "FY2026",
            stage = "Disbursing",
            status = "Active"
        )
    )

    val initialOpexCostCenters = listOf(
        DemoOpexCostCenter(
            id = "opx-1",
            costCenterCode = "CC-EXEC-100",
            departmentCode = "EXEC",
            categoryName = "Corporate Governance, Advisory & Board Ops",
            annualBudgetMlak = 1850.0,
            ytdActualMlak = 1420.0,
            committedMlak = 185.0,
            monthlyRunRateMlak = 142.0,
            variancePct = -6.2,
            alertLevel = "On Budget"
        ),
        DemoOpexCostCenter(
            id = "opx-2",
            costCenterCode = "CC-HR-200",
            departmentCode = "HR-ADM",
            categoryName = "HQ Facilities, Utilities, Welfare & Training",
            annualBudgetMlak = 2400.0,
            ytdActualMlak = 2040.0,
            committedMlak = 210.0,
            monthlyRunRateMlak = 204.0,
            variancePct = 3.8,
            alertLevel = "Watchlist"
        ),
        DemoOpexCostCenter(
            id = "opx-3",
            costCenterCode = "CC-FIN-300",
            departmentCode = "FIN-BDG",
            categoryName = "Treasury, Statutory Audit & ERP Licensing",
            annualBudgetMlak = 2100.0,
            ytdActualMlak = 1610.0,
            committedMlak = 160.0,
            monthlyRunRateMlak = 161.0,
            variancePct = -8.4,
            alertLevel = "On Budget"
        ),
        DemoOpexCostCenter(
            id = "opx-4",
            costCenterCode = "CC-FLT-400",
            departmentCode = "PRC-FLT",
            categoryName = "Fleet Fuel, Preventive Maintenance & Logistics",
            annualBudgetMlak = 2650.0,
            ytdActualMlak = 2510.0,
            committedMlak = 310.0,
            monthlyRunRateMlak = 251.0,
            variancePct = 11.4,
            alertLevel = "Overrun"
        ),
        DemoOpexCostCenter(
            id = "opx-5",
            costCenterCode = "CC-IT-500",
            departmentCode = "OPS-IT",
            categoryName = "Cloud Hosting, SOC Monitoring & Network SLA",
            annualBudgetMlak = 2950.0,
            ytdActualMlak = 2480.0,
            committedMlak = 290.0,
            monthlyRunRateMlak = 248.0,
            variancePct = 4.1,
            alertLevel = "Watchlist"
        )
    )

    val initialCashFlowPeriods = listOf(
        DemoCashFlowPeriod(
            id = "cf-1", periodCode = "2026-10", monthLabel = "Oct",
            operatingInflowMlak = 2150.0, investingOutflowMlak = 1420.0, financingNetMlak = -180.0,
            openingBalanceMlak = 6200.0, closingBalanceMlak = 6750.0, isActual = true
        ),
        DemoCashFlowPeriod(
            id = "cf-2", periodCode = "2026-11", monthLabel = "Nov",
            operatingInflowMlak = 2380.0, investingOutflowMlak = 1650.0, financingNetMlak = -210.0,
            openingBalanceMlak = 6750.0, closingBalanceMlak = 7270.0, isActual = true
        ),
        DemoCashFlowPeriod(
            id = "cf-3", periodCode = "2026-12", monthLabel = "Dec",
            operatingInflowMlak = 2840.0, investingOutflowMlak = 2100.0, financingNetMlak = -250.0,
            openingBalanceMlak = 7270.0, closingBalanceMlak = 7760.0, isActual = true
        ),
        DemoCashFlowPeriod(
            id = "cf-4", periodCode = "2027-01", monthLabel = "Jan '27",
            operatingInflowMlak = 2420.0, investingOutflowMlak = 1980.0, financingNetMlak = -150.0,
            openingBalanceMlak = 7760.0, closingBalanceMlak = 8050.0, isActual = false
        ),
        DemoCashFlowPeriod(
            id = "cf-5", periodCode = "2027-02", monthLabel = "Feb '27",
            operatingInflowMlak = 2590.0, investingOutflowMlak = 1740.0, financingNetMlak = -160.0,
            openingBalanceMlak = 8050.0, closingBalanceMlak = 8740.0, isActual = false
        ),
        DemoCashFlowPeriod(
            id = "cf-6", periodCode = "2027-03", monthLabel = "Mar '27",
            operatingInflowMlak = 3120.0, investingOutflowMlak = 2250.0, financingNetMlak = -300.0,
            openingBalanceMlak = 8740.0, closingBalanceMlak = 9310.0, isActual = false
        )
    )

    val initialLedgerAuditEntries = listOf(
        DemoLedgerAuditEntry(
            id = "gl-1", voucherCode = "JV-2026-8801", postingDate = "09 Dec 2026",
            glAccountCode = "1100", glAccountName = "Cash & Sovereign Treasury (BCEL)",
            departmentCode = "FIN-BDG",
            description = "Q4 Subsidiary Energy Dividend Settlement Receipt",
            debitMlak = 2450.0, creditMlak = 0.0,
            postedBy = "Sengdao Keomany",
            auditStatus = "Verified",
            reconciliationNote = "Matched BCEL swift wire ref #LA-992104"
        ),
        DemoLedgerAuditEntry(
            id = "gl-2", voucherCode = "JV-2026-8802", postingDate = "09 Dec 2026",
            glAccountCode = "4100", glAccountName = "Subsidiary Dividend Revenue",
            departmentCode = "EXEC",
            description = "Dividend Income Recognition — Nam Ngum Holding Stake",
            debitMlak = 0.0, creditMlak = 2450.0,
            postedBy = "Sengdao Keomany",
            auditStatus = "Verified",
            reconciliationNote = "Board Resolution RES-2026-19 supporting schedule attached"
        ),
        DemoLedgerAuditEntry(
            id = "gl-3", voucherCode = "JV-2026-8803", postingDate = "08 Dec 2026",
            glAccountCode = "1520", glAccountName = "Capital Work-in-Progress (CAPEX)",
            departmentCode = "OPS-IT",
            description = "500kV Substation Transformer Milestone #2 Capitalization",
            debitMlak = 1280.0, creditMlak = 0.0,
            postedBy = "Vanhxay Luangpraseuth",
            auditStatus = "Pending Audit",
            reconciliationNote = "Awaiting engineering FAT sign-off voucher verification"
        ),
        DemoLedgerAuditEntry(
            id = "gl-4", voucherCode = "JV-2026-8804", postingDate = "08 Dec 2026",
            glAccountCode = "2110", glAccountName = "CAPEX Contractor Payables",
            departmentCode = "PRC-FLT",
            description = "Accrued Liability — Substation EPC Vendor Milestone #2",
            debitMlak = 0.0, creditMlak = 1280.0,
            postedBy = "Vanhxay Luangpraseuth",
            auditStatus = "Pending Audit",
            reconciliationNote = "Linked to PO-2026-0091 retention clause (10% holdback)"
        ),
        DemoLedgerAuditEntry(
            id = "gl-5", voucherCode = "JV-2026-8805", postingDate = "07 Dec 2026",
            glAccountCode = "5320", glAccountName = "Cloud Hosting & Cybersecurity OPEX",
            departmentCode = "OPS-IT",
            description = "Q4 Managed SOC & Hybrid Cloud SLA Maintenance Billing",
            debitMlak = 315.0, creditMlak = 0.0,
            postedBy = "Souksavanh Phommachanh",
            auditStatus = "Flagged",
            reconciliationNote = "Variance alert: +14.5M above quarterly SLA ceiling; tax invoice review requested"
        ),
        DemoLedgerAuditEntry(
            id = "gl-6", voucherCode = "JV-2026-8806", postingDate = "07 Dec 2026",
            glAccountCode = "1100", glAccountName = "Cash & Sovereign Treasury (BCEL)",
            departmentCode = "FIN-BDG",
            description = "Disbursement Clearing — Managed SOC Q4 Vendor Settlement",
            debitMlak = 0.0, creditMlak = 315.0,
            postedBy = "Sengdao Keomany",
            auditStatus = "Verified",
            reconciliationNote = "Cleared via dual-signature treasury batch #TB-1207"
        )
    )

    val initialSupplierDeliveries = listOf(
        DemoSupplierDelivery(
            id = "sh-1",
            shipmentCode = "SHP-2026-410",
            poRef = "PO-2026-0091",
            supplierName = "ASEAN High-Voltage Equipment Co.",
            itemSummary = "500kV Porcelain Bushings & Protection Relays (14 Crates)",
            originHub = "Laem Chabang Port, TH",
            destinationDepot = "Nam Ngum Substation Yard",
            etaDate = "12 Dec 2026",
            progressPct = 72,
            status = "In Transit",
            customsCleared = true
        ),
        DemoSupplierDelivery(
            id = "sh-2",
            shipmentCode = "SHP-2026-414",
            poRef = "PO-2026-0097",
            supplierName = "Mekong Solar Microgrid Systems",
            itemSummary = "420kWp Hybrid Solar Inverters & Lithium Rack Modules",
            originHub = "Thanaleng Dry Port, VTE",
            destinationDepot = "LHSE HQ Utility Annex",
            etaDate = "11 Dec 2026",
            progressPct = 55,
            status = "Customs Hold",
            customsCleared = false
        ),
        DemoSupplierDelivery(
            id = "sh-3",
            shipmentCode = "SHP-2026-418",
            poRef = "PO-2026-0102",
            supplierName = "Lao Tech Systems Co., Ltd",
            itemSummary = "Enterprise Storage Nodes & Cat6A Fiber Spools (8 Pallets)",
            originHub = "Wattay Air Cargo Hub",
            destinationDepot = "Vientiane Central Depot A",
            etaDate = "10 Dec 2026",
            progressPct = 100,
            status = "Delivered",
            customsCleared = true
        ),
        DemoSupplierDelivery(
            id = "sh-4",
            shipmentCode = "SHP-2026-421",
            poRef = "PO-2026-0105",
            supplierName = "Vientiane Motors & Fleet Parts",
            itemSummary = "Synthetic Oil Filters, Brake Pads & All-Terrain Tires",
            originHub = "Nong Khai Cross-Border Hub",
            destinationDepot = "LHSE Fleet Motor Pool",
            etaDate = "14 Dec 2026",
            progressPct = 30,
            status = "Dispatched",
            customsCleared = false
        ),
        DemoSupplierDelivery(
            id = "sh-5",
            shipmentCode = "SHP-2026-409",
            poRef = "PO-2026-0088",
            supplierName = "Indochina Industrial Safety Ltd.",
            itemSummary = "Arc-Flash PPE Kits, Spill Booms & Gas Detectors",
            originHub = "Vientiane Industrial Park",
            destinationDepot = "Savannakhet Regional Hub",
            etaDate = "09 Dec 2026",
            progressPct = 100,
            status = "Delivered",
            customsCleared = true
        )
    )

    val initialWarehouseFlows = listOf(
        DemoWarehouseFlowMovement(
            id = "whf-1",
            movementCode = "WHF-2026-901",
            skuCode = "SKU-ELC-500",
            itemName = "500kV Surge Arrester & Relay Spare Kit",
            warehouseZone = "Vientiane Central • Zone A1",
            movementType = "Inbound Receipt",
            quantity = 24,
            unit = "Units",
            stockAfter = 42,
            timestampLabel = "Today 09:40",
            handledBy = "Phouthone Inthavong",
            status = "Pending QC"
        ),
        DemoWarehouseFlowMovement(
            id = "whf-2",
            movementCode = "WHF-2026-898",
            skuCode = "SKU-IT-019",
            itemName = "SFP+ 10GbE Optical Transceivers & Patch Cords",
            warehouseZone = "Vientiane Central • Zone B3",
            movementType = "Outbound Issue",
            quantity = 36,
            unit = "Packs",
            stockAfter = 64,
            timestampLabel = "Today 08:25",
            handledBy = "Souksavanh Phommachanh",
            status = "Posted"
        ),
        DemoWarehouseFlowMovement(
            id = "whf-3",
            movementCode = "WHF-2026-894",
            skuCode = "SKU-FLT-008",
            itemName = "4x4 Utility Fleet Preventive Maintenance Filter Set",
            warehouseZone = "Fleet Motor Pool • Bay C2",
            movementType = "Inter-Depot Transfer",
            quantity = 18,
            unit = "Kits",
            stockAfter = 27,
            timestampLabel = "Yesterday 16:10",
            handledBy = "Somchai Xayavong",
            status = "Pending QC"
        ),
        DemoWarehouseFlowMovement(
            id = "whf-4",
            movementCode = "WHF-2026-890",
            skuCode = "SKU-SAF-012",
            itemName = "Hydrocarbon Spill Absorbent Booms (Heavy Duty)",
            warehouseZone = "Savannakhet Hub • Zone D1",
            movementType = "Inbound Receipt",
            quantity = 60,
            unit = "Rolls",
            stockAfter = 85,
            timestampLabel = "Yesterday 11:50",
            handledBy = "Eng. Khamla Vongxay",
            status = "Posted"
        ),
        DemoWarehouseFlowMovement(
            id = "whf-5",
            movementCode = "WHF-2026-887",
            skuCode = "SKU-OFF-014",
            itemName = "Enterprise Archival Boxes & Tamper-Evident Seals",
            warehouseZone = "Vientiane Central • Zone B1",
            movementType = "Outbound Issue",
            quantity = 45,
            unit = "Boxes",
            stockAfter = 112,
            timestampLabel = "08 Dec • 14:15",
            handledBy = "Chanthala Sisouvong",
            status = "Posted"
        )
    )

    val initialLogisticsDispatches = listOf(
        DemoLogisticsDispatch(
            id = "dsp-1",
            dispatchCode = "DSP-2026-301",
            routeTitle = "Vientiane Central → Nam Ngum Substation Corridor",
            originDepot = "Vientiane Central Depot A",
            destinationSite = "Nam Ngum 500kV Substation",
            carrierVehicle = "Hino 10W Flatbed (ກຂ 6410)",
            driverName = "Bounthan Keo",
            departureWindow = "Today 07:30 – 13:00",
            cargoWeightKg = 6400,
            priority = "Urgent",
            status = "En Route"
        ),
        DemoLogisticsDispatch(
            id = "dsp-2",
            dispatchCode = "DSP-2026-302",
            routeTitle = "Thanaleng Dry Port → LHSE HQ Solar Annex",
            originDepot = "Thanaleng Customs Bonded Yard",
            destinationSite = "LHSE HQ Utility Wing",
            carrierVehicle = "Isuzu Box Truck (ກຄ 3309)",
            driverName = "Khamphanh P.",
            departureWindow = "Today 13:30 – 16:00",
            cargoWeightKg = 3200,
            priority = "Urgent",
            status = "Loading"
        ),
        DemoLogisticsDispatch(
            id = "dsp-3",
            dispatchCode = "DSP-2026-303",
            routeTitle = "Route 13 South Trunk → Savannakhet Regional Hub",
            originDepot = "Vientiane Central Depot A",
            destinationSite = "Savannakhet Logistics Park",
            carrierVehicle = "LHSE Freight Liner #04",
            driverName = "Somchai Xayavong",
            departureWindow = "Tomorrow 06:00 – 15:30",
            cargoWeightKg = 8900,
            priority = "Standard",
            status = "Scheduled"
        ),
        DemoLogisticsDispatch(
            id = "dsp-4",
            dispatchCode = "DSP-2026-304",
            routeTitle = "Northern Express → Luang Prabang Operations Branch",
            originDepot = "Vientiane Central Depot B",
            destinationSite = "Luang Prabang Regional Office",
            carrierVehicle = "Ford Ranger 4x4 Cargo (ກຄ 2219)",
            driverName = "Vilayphone S.",
            departureWindow = "Tomorrow 08:00 – 14:30",
            cargoWeightKg = 920,
            priority = "Standard",
            status = "Scheduled"
        ),
        DemoLogisticsDispatch(
            id = "dsp-5",
            dispatchCode = "DSP-2026-298",
            routeTitle = "Wattay Air Cargo → Vientiane Tier-III Data Center",
            originDepot = "Wattay Cargo Terminal",
            destinationSite = "LHSE HQ Floor 4 Server Vault",
            carrierVehicle = "Toyota HiAce Cargo Van (ກຂ 9104)",
            driverName = "Bounthan Keo",
            departureWindow = "Yesterday 10:00 – 11:45",
            cargoWeightKg = 680,
            priority = "Urgent",
            status = "Completed"
        )
    )

    val initialInventoryTurnovers = listOf(
        DemoInventoryTurnoverMetric(
            id = "trn-1",
            categoryCode = "CAT-ELC",
            categoryName = "Grid & Electrical Spares",
            avgInventoryMlak = 1420.0,
            annualCogsMlak = 5964.0,
            turnoverRatio = 4.2,
            daysOnHand = 87,
            targetRatio = 4.5,
            stockoutRisk = "Slow-Moving",
            monthlyTurnoverTrend = listOf(3.6f, 3.8f, 3.9f, 4.0f, 4.1f, 4.2f)
        ),
        DemoInventoryTurnoverMetric(
            id = "trn-2",
            categoryCode = "CAT-IT",
            categoryName = "IT & Network Hardware",
            avgInventoryMlak = 680.0,
            annualCogsMlak = 4624.0,
            turnoverRatio = 6.8,
            daysOnHand = 54,
            targetRatio = 6.0,
            stockoutRisk = "Optimal",
            monthlyTurnoverTrend = listOf(5.8f, 6.0f, 6.2f, 6.5f, 6.7f, 6.8f)
        ),
        DemoInventoryTurnoverMetric(
            id = "trn-3",
            categoryCode = "CAT-FLT",
            categoryName = "Fleet Maintenance Parts",
            avgInventoryMlak = 490.0,
            annualCogsMlak = 4165.0,
            turnoverRatio = 8.5,
            daysOnHand = 43,
            targetRatio = 7.5,
            stockoutRisk = "Low Buffer",
            monthlyTurnoverTrend = listOf(7.2f, 7.5f, 7.9f, 8.1f, 8.3f, 8.5f)
        ),
        DemoInventoryTurnoverMetric(
            id = "trn-4",
            categoryCode = "CAT-HSE",
            categoryName = "Safety & HSE Consumables",
            avgInventoryMlak = 310.0,
            annualCogsMlak = 1798.0,
            turnoverRatio = 5.8,
            daysOnHand = 63,
            targetRatio = 5.5,
            stockoutRisk = "Optimal",
            monthlyTurnoverTrend = listOf(5.1f, 5.2f, 5.4f, 5.5f, 5.7f, 5.8f)
        ),
        DemoInventoryTurnoverMetric(
            id = "trn-5",
            categoryCode = "CAT-OFF",
            categoryName = "Office & Facility Supplies",
            avgInventoryMlak = 240.0,
            annualCogsMlak = 2328.0,
            turnoverRatio = 9.7,
            daysOnHand = 38,
            targetRatio = 8.5,
            stockoutRisk = "Optimal",
            monthlyTurnoverTrend = listOf(8.4f, 8.8f, 9.0f, 9.2f, 9.5f, 9.7f)
        )
    )

    val initialPredictiveForecasts = listOf(
        DemoPredictiveMaintForecast(
            id = "pmf-1",
            forecastCode = "PMF-2026-01",
            assetTag = "LHSE-GRD-502",
            assetName = "Nam Ngum 500kV Step-Up Transformer #2",
            assetClass = "Grid Power",
            siteLocation = "Nam Ngum Substation Bay B",
            healthScorePct = 58,
            failureRiskPct = 74,
            remainingUsefulDays = 19,
            sensorTrigger = "Dissolved Gas (DGA) Acetylene +18 ppm • Winding Temp 84°C",
            recommendedAction = "Schedule off-peak bushing oil filtration & tap-changer contact inspection.",
            priority = "Critical",
            status = "Monitoring"
        ),
        DemoPredictiveMaintForecast(
            id = "pmf-2",
            forecastCode = "PMF-2026-02",
            assetTag = "LHSE-DC-104",
            assetName = "Tier-III Data Center Precision Chiller Unit B",
            assetClass = "Data Center",
            siteLocation = "LHSE HQ Floor 4 Mechanical Vault",
            healthScorePct = 69,
            failureRiskPct = 52,
            remainingUsefulDays = 34,
            sensorTrigger = "Compressor Bearing Vibration 6.4 mm/s RMS (Baseline 3.1)",
            recommendedAction = "Replace drive-end ceramic bearing & rebalance condenser fan rotor.",
            priority = "High",
            status = "Work Order Queued"
        ),
        DemoPredictiveMaintForecast(
            id = "pmf-3",
            forecastCode = "PMF-2026-03",
            assetTag = "LHSE-PWR-209",
            assetName = "HQ 1250kVA Standby Diesel Generator",
            assetClass = "HVAC & Power",
            siteLocation = "LHSE Utility Compound West",
            healthScorePct = 76,
            failureRiskPct = 38,
            remainingUsefulDays = 52,
            sensorTrigger = "Fuel Injector Pressure Drift -7% during ATS load-bank test",
            recommendedAction = "Calibrate common-rail injector nozzle bank & swap secondary fuel filter.",
            priority = "Moderate",
            status = "Monitoring"
        ),
        DemoPredictiveMaintForecast(
            id = "pmf-4",
            forecastCode = "PMF-2026-04",
            assetTag = "LHSE-FLT-311",
            assetName = "Thanaleng 10-Ton Container Forklift #03",
            assetClass = "Heavy Fleet",
            siteLocation = "Thanaleng Regional Depot Yard",
            healthScorePct = 62,
            failureRiskPct = 66,
            remainingUsefulDays = 24,
            sensorTrigger = "Hydraulic Lift Cylinder Seal Micro-Leak & Oil Temp Spike",
            recommendedAction = "Replace mast hydraulic seal kit & flush ISO VG-46 hydraulic fluid.",
            priority = "High",
            status = "Monitoring"
        ),
        DemoPredictiveMaintForecast(
            id = "pmf-5",
            forecastCode = "PMF-2026-05",
            assetTag = "LHSE-DC-008",
            assetName = "Enterprise Core SAN Storage Array #01",
            assetClass = "Data Center",
            siteLocation = "LHSE HQ Tier-III Server Rack A2",
            healthScorePct = 95,
            failureRiskPct = 9,
            remainingUsefulDays = 210,
            sensorTrigger = "SMART Telemetry Nominal • NVMe Wear Leveling 14%",
            recommendedAction = "Continue automated weekly SMART health snapshots; no intervention needed.",
            priority = "Low",
            status = "Mitigated"
        )
    )

    val initialAssetUtilizations = listOf(
        DemoAssetUtilizationRow(
            id = "utl-1",
            assetGroupCode = "GRP-GRD",
            groupName = "500kV Substation Transformers",
            departmentCode = "OPS-IT",
            weeklySlotsPct = listOf(88, 92, 95, 91, 89),
            avgUtilizationPct = 91,
            peakLoadPct = 95,
            idleHoursWeek = 4,
            status = "Over-Utilized"
        ),
        DemoAssetUtilizationRow(
            id = "utl-2",
            assetGroupCode = "GRP-DC",
            groupName = "Tier-III Blade Server Clusters",
            departmentCode = "OPS-IT",
            weeklySlotsPct = listOf(72, 78, 81, 76, 68),
            avgUtilizationPct = 75,
            peakLoadPct = 81,
            idleHoursWeek = 14,
            status = "Optimal"
        ),
        DemoAssetUtilizationRow(
            id = "utl-3",
            assetGroupCode = "GRP-FLT",
            groupName = "Executive & Field 4x4 Fleet",
            departmentCode = "PRC-FLT",
            weeklySlotsPct = listOf(64, 79, 86, 82, 74),
            avgUtilizationPct = 77,
            peakLoadPct = 86,
            idleHoursWeek = 18,
            status = "Optimal"
        ),
        DemoAssetUtilizationRow(
            id = "utl-4",
            assetGroupCode = "GRP-HVC",
            groupName = "HQ Chiller & Solar Hybrid Inverters",
            departmentCode = "HR-ADM",
            weeklySlotsPct = listOf(84, 89, 93, 90, 86),
            avgUtilizationPct = 88,
            peakLoadPct = 93,
            idleHoursWeek = 6,
            status = "Over-Utilized"
        ),
        DemoAssetUtilizationRow(
            id = "utl-5",
            assetGroupCode = "GRP-DEP",
            groupName = "Savannakhet Depot Cranes & Forklifts",
            departmentCode = "PRC-FLT",
            weeklySlotsPct = listOf(34, 42, 48, 39, 32),
            avgUtilizationPct = 39,
            peakLoadPct = 48,
            idleHoursWeek = 49,
            status = "Under-Utilized"
        )
    )

    val initialAssetLifecycleCurves = listOf(
        DemoAssetLifecycleCurve(
            id = "lfc-1",
            curveCode = "DEP-2026-01",
            assetTag = "LHSE-GRD-502",
            assetName = "Nam Ngum 500kV Step-Up Transformer #2",
            departmentCode = "OPS-IT",
            acquisitionMlak = 4200.0,
            salvageMlak = 420.0,
            currentBookMlak = 2688.0,
            usefulLifeYears = 5,
            ageYears = 2,
            method = "Straight-Line",
            yearlyBookValuesMlak = listOf(4200f, 3444f, 2688f, 1932f, 1176f, 420f)
        ),
        DemoAssetLifecycleCurve(
            id = "lfc-2",
            curveCode = "DEP-2026-02",
            assetTag = "LHSE-DC-008",
            assetName = "Tier-III Sovereign Cloud & SAN Cluster",
            departmentCode = "OPS-IT",
            acquisitionMlak = 1650.0,
            salvageMlak = 165.0,
            currentBookMlak = 594.0,
            usefulLifeYears = 5,
            ageYears = 2,
            method = "Double-Declining",
            yearlyBookValuesMlak = listOf(1650f, 990f, 594f, 356f, 214f, 165f)
        ),
        DemoAssetLifecycleCurve(
            id = "lfc-3",
            curveCode = "DEP-2026-03",
            assetTag = "LHSE-PWR-209",
            assetName = "HQ 1250kVA Standby Diesel Generator",
            departmentCode = "HR-ADM",
            acquisitionMlak = 1120.0,
            salvageMlak = 120.0,
            currentBookMlak = 520.0,
            usefulLifeYears = 5,
            ageYears = 3,
            method = "Straight-Line",
            yearlyBookValuesMlak = listOf(1120f, 920f, 720f, 520f, 320f, 120f)
        ),
        DemoAssetLifecycleCurve(
            id = "lfc-4",
            curveCode = "DEP-2026-04",
            assetTag = "LHSE-FLT-311",
            assetName = "Thanaleng 10-Ton Heavy Container Forklift",
            departmentCode = "PRC-FLT",
            acquisitionMlak = 860.0,
            salvageMlak = 110.0,
            currentBookMlak = 310.0,
            usefulLifeYears = 5,
            ageYears = 3,
            method = "Double-Declining",
            yearlyBookValuesMlak = listOf(860f, 516f, 310f, 186f, 130f, 110f)
        )
    )

    val initialAssetAutoAuditLogs = listOf(
        DemoAssetAutoAuditLog(
            id = "aal-1",
            auditEventCode = "AUT-2026-901",
            assetTag = "LHSE-GRD-502",
            assetName = "Nam Ngum 500kV Step-Up Transformer #2",
            triggerSource = "Maintenance Sensor",
            departmentCode = "OPS-IT",
            timestampLabel = "Today 15:48",
            deltaSummary = "DGA sensor flagged acetylene drift (+18 ppm); RUL recalculated 26d → 19d",
            integrityHash = "SHA256:9f2c...81e4",
            verificationState = "Escalated"
        ),
        DemoAssetAutoAuditLog(
            id = "aal-2",
            auditEventCode = "AUT-2026-899",
            assetTag = "LHSE-DC-008",
            assetName = "Tier-III Sovereign Cloud & SAN Cluster",
            triggerSource = "GL Depreciation",
            departmentCode = "FIN-BDG",
            timestampLabel = "Today 12:00",
            deltaSummary = "Monthly Double-Declining depreciation (33.0M LAK) auto-posted to GL-5410",
            integrityHash = "SHA256:4a8b...20c9",
            verificationState = "Auto-Verified"
        ),
        DemoAssetAutoAuditLog(
            id = "aal-3",
            auditEventCode = "AUT-2026-896",
            assetTag = "LHSE-FLT-311",
            assetName = "Thanaleng 10-Ton Container Forklift #03",
            triggerSource = "RFID Gate",
            departmentCode = "PRC-FLT",
            timestampLabel = "Today 09:15",
            deltaSummary = "RFID Gate #2 logged yard exit to Customs Bay C without dispatch tag match",
            integrityHash = "SHA256:7d1e...5b3a",
            verificationState = "Pending Review"
        ),
        DemoAssetAutoAuditLog(
            id = "aal-4",
            auditEventCode = "AUT-2026-892",
            assetTag = "LHSE-DC-104",
            assetName = "Tier-III Data Center Precision Chiller Unit B",
            triggerSource = "IoT Telemetry",
            departmentCode = "OPS-IT",
            timestampLabel = "Yesterday 21:30",
            deltaSummary = "RMS vibration threshold crossed 6.0 mm/s; preventive WO queued automatically",
            integrityHash = "SHA256:3c9f...a712",
            verificationState = "Auto-Verified"
        ),
        DemoAssetAutoAuditLog(
            id = "aal-5",
            auditEventCode = "AUT-2026-888",
            assetTag = "LHSE-PWR-209",
            assetName = "HQ 1250kVA Standby Diesel Generator",
            triggerSource = "IoT Telemetry",
            departmentCode = "HR-ADM",
            timestampLabel = "Yesterday 16:05",
            deltaSummary = "Bi-weekly ATS load test completed (42 mins @ 82% load); runtime ledger synced",
            integrityHash = "SHA256:1e6d...90f5",
            verificationState = "Auto-Verified"
        ),
        DemoAssetAutoAuditLog(
            id = "aal-6",
            auditEventCode = "AUT-2026-883",
            assetTag = "LHSE-AST-0101",
            assetName = "Dell PowerEdge R750 Enterprise Server",
            triggerSource = "RFID Gate",
            departmentCode = "OPS-IT",
            timestampLabel = "08 Dec • 18:20",
            deltaSummary = "Rack A4 physical custodian tag verified against Asset Registry (0 variance)",
            integrityHash = "SHA256:b42a...6c11",
            verificationState = "Pending Review"
        )
    )

    val initialBuildingFloorZones = listOf(
        DemoBuildingFloorZone(
            id = "flr-1",
            floorCode = "F1",
            floorName = "Floor 1 • Main Lobby",
            zoneLabel = "Atrium, Security Gate & Visitor Lounge",
            occupiedCount = 28,
            capacityCount = 60,
            co2Ppm = 510,
            activeBeacons = 12,
            mapNormX = 0.05f, mapNormY = 0.08f, mapNormW = 0.42f, mapNormH = 0.38f,
            status = "Available"
        ),
        DemoBuildingFloorZone(
            id = "flr-2",
            floorCode = "F2",
            floorName = "Floor 2 • E-Office Hub",
            zoneLabel = "Document Registry & HR Service Center",
            occupiedCount = 46,
            capacityCount = 65,
            co2Ppm = 640,
            activeBeacons = 16,
            mapNormX = 0.52f, mapNormY = 0.08f, mapNormW = 0.43f, mapNormH = 0.38f,
            status = "Optimal"
        ),
        DemoBuildingFloorZone(
            id = "flr-3",
            floorCode = "F3",
            floorName = "Floor 3 • Finance Wing",
            zoneLabel = "Treasury, Budget Control & Audit Suites",
            occupiedCount = 54,
            capacityCount = 60,
            co2Ppm = 840,
            activeBeacons = 18,
            mapNormX = 0.05f, mapNormY = 0.54f, mapNormW = 0.28f, mapNormH = 0.38f,
            status = "High Density"
        ),
        DemoBuildingFloorZone(
            id = "flr-4",
            floorCode = "F4",
            floorName = "Floor 4 • IT & SOC",
            zoneLabel = "Operations Command & Server Mezzanine",
            occupiedCount = 38,
            capacityCount = 52,
            co2Ppm = 615,
            activeBeacons = 22,
            mapNormX = 0.36f, mapNormY = 0.54f, mapNormW = 0.29f, mapNormH = 0.38f,
            status = "Optimal"
        ),
        DemoBuildingFloorZone(
            id = "flr-5",
            floorCode = "F5",
            floorName = "Floor 5 • Executive",
            zoneLabel = "Boardroom Mekong & Sovereign Executive Suite",
            occupiedCount = 19,
            capacityCount = 36,
            co2Ppm = 490,
            activeBeacons = 14,
            mapNormX = 0.68f, mapNormY = 0.54f, mapNormW = 0.27f, mapNormH = 0.38f,
            status = "Available"
        )
    )

    val initialHvacZones = listOf(
        DemoHvacClimateZone(
            id = "hvc-1",
            hvacCode = "AHU-F1-01",
            floorCode = "F1",
            zoneName = "Main Lobby Atrium & Cafeteria Annex",
            currentTempC = 24.8,
            targetTempC = 24.5,
            humidityPct = 54,
            airflowMode = "Auto Eco",
            ecoAutomationEnabled = true,
            powerDrawKw = 18.4,
            status = "Eco Saving"
        ),
        DemoHvacClimateZone(
            id = "hvc-2",
            hvacCode = "AHU-F3-02",
            floorCode = "F3",
            zoneName = "Finance, Treasury & Open-Plan Wing",
            currentTempC = 26.2,
            targetTempC = 23.0,
            humidityPct = 61,
            airflowMode = "Cooling Boost",
            ecoAutomationEnabled = false,
            powerDrawKw = 31.6,
            status = "Thermal Alert"
        ),
        DemoHvacClimateZone(
            id = "hvc-3",
            hvacCode = "CRAC-F4-01",
            floorCode = "F4",
            zoneName = "Tier-III Data Center & SOC Operations",
            currentTempC = 21.0,
            targetTempC = 21.0,
            humidityPct = 46,
            airflowMode = "Auto Eco",
            ecoAutomationEnabled = true,
            powerDrawKw = 26.2,
            status = "Optimal"
        ),
        DemoHvacClimateZone(
            id = "hvc-4",
            hvacCode = "VRF-F5-01",
            floorCode = "F5",
            zoneName = "Boardroom Mekong & Executive Offices",
            currentTempC = 23.5,
            targetTempC = 23.5,
            humidityPct = 50,
            airflowMode = "Fresh Air Purge",
            ecoAutomationEnabled = true,
            powerDrawKw = 14.8,
            status = "Optimal"
        )
    )

    val initialLightingSchedules = listOf(
        DemoSmartLightingSchedule(
            id = "lgt-1",
            circuitCode = "DALI-F1-LOB",
            floorCode = "F1",
            zoneName = "Main Lobby Glass Curtain & Reception",
            scheduleWindow = "06:30 – 20:00",
            scenePreset = "Executive Daylight",
            brightnessPct = 70,
            daylightHarvesting = true,
            powerWatts = 1420,
            isOn = true
        ),
        DemoSmartLightingSchedule(
            id = "lgt-2",
            circuitCode = "DALI-F2-EOF",
            floorCode = "F2",
            zoneName = "E-Office Registry & HR Workstations",
            scheduleWindow = "07:30 – 18:00",
            scenePreset = "Focus 4000K",
            brightnessPct = 85,
            daylightHarvesting = true,
            powerWatts = 2180,
            isOn = true
        ),
        DemoSmartLightingSchedule(
            id = "lgt-3",
            circuitCode = "DALI-F3-FIN",
            floorCode = "F3",
            zoneName = "Finance Wing & Conference Pods",
            scheduleWindow = "07:30 – 18:30",
            scenePreset = "Focus 4000K",
            brightnessPct = 90,
            daylightHarvesting = false,
            powerWatts = 2540,
            isOn = true
        ),
        DemoSmartLightingSchedule(
            id = "lgt-4",
            circuitCode = "DALI-F4-SOC",
            floorCode = "F4",
            zoneName = "Cyber SOC Display Wall & Ops Desks",
            scheduleWindow = "24/7 Adaptive",
            scenePreset = "Eco Dim 30%",
            brightnessPct = 45,
            daylightHarvesting = false,
            powerWatts = 960,
            isOn = true
        ),
        DemoSmartLightingSchedule(
            id = "lgt-5",
            circuitCode = "DALI-F5-BRD",
            floorCode = "F5",
            zoneName = "Boardroom Mekong & Executive Terrace",
            scheduleWindow = "08:00 – 19:00",
            scenePreset = "Night Security",
            brightnessPct = 30,
            daylightHarvesting = true,
            powerWatts = 0,
            isOn = false
        )
    )

    val initialIotMaintAlerts = listOf(
        DemoIotMaintenanceAlert(
            id = "iot-al-1",
            alertCode = "BMS-2026-501",
            sensorId = "BACNET-AHU-F302",
            floorCode = "F3",
            equipmentName = "Floor 3 AHU Chilled-Water Actuator Valve",
            faultCategory = "HVAC Chiller",
            severity = "Critical",
            detectedAt = "Today 16:12",
            autoRuleTriggered = "Zone temp > 26.0°C for 20 min with valve command at 100%",
            assignedTechnician = "Eng. Khamla Vongxay",
            status = "Triggered"
        ),
        DemoIotMaintenanceAlert(
            id = "iot-al-2",
            alertCode = "BMS-2026-502",
            sensorId = "IAQ-CO2-F309",
            floorCode = "F3",
            equipmentName = "Finance Wing South Fresh-Air Damper",
            faultCategory = "Air Quality / CO2",
            severity = "High",
            detectedAt = "Today 15:40",
            autoRuleTriggered = "CO2 exceeded 820 ppm threshold during high occupancy",
            assignedTechnician = "Phouthone Inthavong",
            status = "Dispatched"
        ),
        DemoIotMaintenanceAlert(
            id = "iot-al-3",
            alertCode = "BMS-2026-503",
            sensorId = "DALI-DRV-F214",
            floorCode = "F2",
            equipmentName = "North Corridor Smart LED Driver Bank #4",
            faultCategory = "Lighting Ballast",
            severity = "Medium",
            detectedAt = "Today 11:25",
            autoRuleTriggered = "DALI-2 dimming bus reported ballast heartbeat timeout",
            assignedTechnician = "Souksavanh Phommachanh",
            status = "Triggered"
        ),
        DemoIotMaintenanceAlert(
            id = "iot-al-4",
            alertCode = "BMS-2026-498",
            sensorId = "ELV-IOT-02",
            floorCode = "F1",
            equipmentName = "Tower Passenger Elevator #2 Door Optical Array",
            faultCategory = "Access / Elevator",
            severity = "High",
            detectedAt = "Yesterday 17:50",
            autoRuleTriggered = "Door re-open cycle count exceeded 18/hr anomaly limit",
            assignedTechnician = "Eng. Khamla Vongxay",
            status = "Resolved"
        )
    )

    val initialFleetPredictiveRoutes = listOf(
        DemoFleetPredictiveRoute(
            id = "fmr-1",
            routeCode = "PMR-2026-801",
            vehiclePlate = "ກຄ 2219 (DEMO)",
            vehicleModel = "Ford Ranger 4x4 Pickup",
            driverName = "Khamphanh P.",
            subsystemAlert = "Front Brake Pad Wear & ABS Speed Sensor Drift",
            healthRiskPct = 86,
            kmToFailure = 140,
            recommendedWorkshop = "Sikhottabong Authorized Bay #2",
            detourKm = 2.4,
            downtimeSavedHrs = 18,
            vehicleNormX = 0.24f,
            vehicleNormY = 0.28f,
            workshopNormX = 0.34f,
            workshopNormY = 0.44f,
            status = "Routing Suggested"
        ),
        DemoFleetPredictiveRoute(
            id = "fmr-2",
            routeCode = "PMR-2026-802",
            vehiclePlate = "ກກ 4820 (DEMO)",
            vehicleModel = "Toyota Fortuner 4WD",
            driverName = "Somchai Xayavong",
            subsystemAlert = "Turbocharger Boost Solenoid & EGR Thermal Spike",
            healthRiskPct = 71,
            kmToFailure = 380,
            recommendedWorkshop = "Vientiane Motors VIP Express Bay",
            detourKm = 3.1,
            downtimeSavedHrs = 12,
            vehicleNormX = 0.74f,
            vehicleNormY = 0.26f,
            workshopNormX = 0.62f,
            workshopNormY = 0.48f,
            status = "Routing Suggested"
        ),
        DemoFleetPredictiveRoute(
            id = "fmr-3",
            routeCode = "PMR-2026-803",
            vehiclePlate = "ກຂ 9104 (DEMO)",
            vehicleModel = "Toyota HiAce Executive Van",
            driverName = "Bounthan Keo",
            subsystemAlert = "6-Speed AT Fluid Viscosity & Cooling Line Pressure",
            healthRiskPct = 54,
            kmToFailure = 720,
            recommendedWorkshop = "LHSE Central Motor Pool Bay B1",
            detourKm = 0.8,
            downtimeSavedHrs = 8,
            vehicleNormX = 0.50f,
            vehicleNormY = 0.56f,
            workshopNormX = 0.48f,
            workshopNormY = 0.64f,
            status = "Bay Booked"
        ),
        DemoFleetPredictiveRoute(
            id = "fmr-4",
            routeCode = "PMR-2026-804",
            vehiclePlate = "ກງ 7731 (DEMO)",
            vehicleModel = "Toyota Camry Hybrid",
            driverName = "Vilayphone S.",
            subsystemAlert = "Hybrid Inverter Coolant Pump Telemetry Calibration",
            healthRiskPct = 24,
            kmToFailure = 2150,
            recommendedWorkshop = "Wattay Certified Hybrid Center",
            detourKm = 1.9,
            downtimeSavedHrs = 6,
            vehicleNormX = 0.60f,
            vehicleNormY = 0.66f,
            workshopNormX = 0.22f,
            workshopNormY = 0.62f,
            status = "Serviced"
        )
    )

    val initialAutoDispatchAssignments = listOf(
        DemoAutoDispatchAssignment(
            id = "ads-1",
            dispatchCode = "DSP-AI-401",
            tripTitle = "Ministry of Finance Q4 State Enterprise Briefing Shuttle",
            departmentCode = "EXEC",
            originLabel = "LHSE HQ Porch A1",
            destinationLabel = "Ministry of Finance (That Luang)",
            departureWindow = "Today • 17:15 – 19:00",
            distanceKm = 18,
            recommendedDriver = "Vilayphone S.",
            assignedPlate = "ກງ 7731 (DEMO)",
            vehicleModel = "Toyota Camry Hybrid",
            aiMatchScorePct = 97,
            driverProximityKm = 0.4,
            restHoursVerified = 11.5,
            estimatedFuelLiters = 1.1,
            co2SavedKg = 2.8,
            optimizationReason = "Hybrid EV prioritized for urban corridor • 0.4 km deadhead • VIP protocol certified",
            status = "AI Proposed"
        ),
        DemoAutoDispatchAssignment(
            id = "ads-2",
            dispatchCode = "DSP-AI-402",
            tripTitle = "Nam Ngum Substation Telemetry Audit Team Transport",
            departmentCode = "OPS-IT",
            originLabel = "LHSE HQ Motor Pool B2",
            destinationLabel = "Nam Ngum Grid Relay Station",
            departureWindow = "Tomorrow • 07:30 – 15:30",
            distanceKm = 148,
            recommendedDriver = "Bounthan Keo",
            assignedPlate = "ກຂ 9104 (DEMO)",
            vehicleModel = "Toyota HiAce Executive Van",
            aiMatchScorePct = 94,
            driverProximityKm = 0.9,
            restHoursVerified = 10.2,
            estimatedFuelLiters = 14.2,
            co2SavedKg = 6.4,
            optimizationReason = "Consolidated 6 engineers into single van • Avoids high-risk 4x4 pickup pending brake bay",
            status = "AI Proposed"
        ),
        DemoAutoDispatchAssignment(
            id = "ads-3",
            dispatchCode = "DSP-AI-403",
            tripTitle = "Thanaleng Dry Port Customs Document & Parts Courier",
            departmentCode = "PRC-FLT",
            originLabel = "Vientiane Central Depot",
            destinationLabel = "Thanaleng Dry Port Gate 4",
            departureWindow = "Today • 16:45 – 18:30",
            distanceKm = 46,
            recommendedDriver = "Somchai Xayavong",
            assignedPlate = "ກກ 4820 (DEMO)",
            vehicleModel = "Toyota Fortuner 4WD",
            aiMatchScorePct = 91,
            driverProximityKm = 2.1,
            restHoursVerified = 9.0,
            estimatedFuelLiters = 4.4,
            co2SavedKg = 3.1,
            optimizationReason = "En-route backhaul chaining near That Luang cuts empty return leg by 11 km",
            status = "Auto-Dispatched"
        ),
        DemoAutoDispatchAssignment(
            id = "ads-4",
            dispatchCode = "DSP-AI-404",
            tripTitle = "State Audit Organization Sealed Ledger Handover",
            departmentCode = "FIN-BDG",
            originLabel = "LHSE Finance Wing F3",
            destinationLabel = "State Audit Organization HQ",
            departureWindow = "Today • 13:30 – 15:10",
            distanceKm = 22,
            recommendedDriver = "Vilayphone S.",
            assignedPlate = "ກງ 7731 (DEMO)",
            vehicleModel = "Toyota Camry Hybrid",
            aiMatchScorePct = 95,
            driverProximityKm = 0.6,
            restHoursVerified = 12.0,
            estimatedFuelLiters = 1.3,
            co2SavedKg = 2.4,
            optimizationReason = "Zero-idle express slot completed 14 min ahead of SLA window",
            status = "Completed"
        )
    )

    val initialFleetFuelMetrics = listOf(
        DemoFleetFuelMetric(
            id = "ffm-1",
            vehiclePlate = "ກງ 7731 (DEMO)",
            vehicleModel = "Toyota Camry Hybrid",
            powertrain = "Hybrid EV",
            avgKmPerLiter = 18.6,
            targetKmPerLiter = 17.5,
            monthlyFuelLiters = 94.0,
            monthlyFuelCostMlak = 2.18,
            idleTimePct = 6,
            ecoDrivingScore = 95,
            co2GramsPerKm = 104,
            coachingApplied = true,
            monthlyTrendKmL = listOf(17.2f, 17.6f, 17.9f, 18.1f, 18.4f, 18.6f)
        ),
        DemoFleetFuelMetric(
            id = "ffm-2",
            vehiclePlate = "ກກ 4820 (DEMO)",
            vehicleModel = "Toyota Fortuner 4WD",
            powertrain = "Diesel 4WD",
            avgKmPerLiter = 10.8,
            targetKmPerLiter = 11.5,
            monthlyFuelLiters = 264.0,
            monthlyFuelCostMlak = 5.42,
            idleTimePct = 17,
            ecoDrivingScore = 81,
            co2GramsPerKm = 214,
            coachingApplied = false,
            monthlyTrendKmL = listOf(10.1f, 10.3f, 10.4f, 10.6f, 10.5f, 10.8f)
        ),
        DemoFleetFuelMetric(
            id = "ffm-3",
            vehiclePlate = "ກຂ 9104 (DEMO)",
            vehicleModel = "Toyota HiAce Executive Van",
            powertrain = "Diesel Van",
            avgKmPerLiter = 10.4,
            targetKmPerLiter = 10.8,
            monthlyFuelLiters = 298.0,
            monthlyFuelCostMlak = 6.11,
            idleTimePct = 14,
            ecoDrivingScore = 84,
            co2GramsPerKm = 226,
            coachingApplied = false,
            monthlyTrendKmL = listOf(9.8f, 9.9f, 10.1f, 10.2f, 10.3f, 10.4f)
        ),
        DemoFleetFuelMetric(
            id = "ffm-4",
            vehiclePlate = "ກຄ 2219 (DEMO)",
            vehicleModel = "Ford Ranger 4x4 Pickup",
            powertrain = "4x4 Utility",
            avgKmPerLiter = 8.9,
            targetKmPerLiter = 10.2,
            monthlyFuelLiters = 342.0,
            monthlyFuelCostMlak = 7.01,
            idleTimePct = 23,
            ecoDrivingScore = 72,
            co2GramsPerKm = 258,
            coachingApplied = false,
            monthlyTrendKmL = listOf(9.4f, 9.3f, 9.1f, 9.0f, 8.8f, 8.9f)
        )
    )
}


















