package com.example.data

import com.example.model.*

/**
 * Phase 0 Technical Blueprint Deliverables J through R:
 * UX Wireframe Spec, Complete 19x11 RBAC Permission Matrix, Department Data Scope Matrix,
 * Central Workflow Architecture, Enterprise Security Architecture, Integration Architecture
 * (including Configurable ZKTeco K50 Adapter), Cloud Deployment, Testing Strategy, and Roadmap.
 */
object BlueprintDeliverablesJtoR {

    // Legend: V=View, C=Create, U=Update, D=Delete(soft), A=Approve, E=Export, M=Manage
    val rbacMatrix: List<RbacMatrixEntry> = listOf(
        RbacMatrixEntry(
            1, "01 Master Dashboard",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,E,M (SYS)",
                RbacRole.SYSTEM_ADMIN to "V,E (SYS)",
                RbacRole.EXECUTIVE to "V,E (ORG)",
                RbacRole.DEPT_HEAD to "V,E (DEPT)",
                RbacRole.HR_OFFICER to "V,E (HR)",
                RbacRole.FINANCE_OFFICER to "V,E (FIN)",
                RbacRole.PROCUREMENT_OFFICER to "V,E (PRC)",
                RbacRole.FLEET_OFFICER to "V,E (FLT)",
                RbacRole.DOCUMENT_OFFICER to "V (DOC)",
                RbacRole.EMPLOYEE to "V (OWN)",
                RbacRole.AUDITOR to "V,E (ORG)"
            ),
            "Widgets and KPI aggregations strictly filtered server-side by caller's role and department_id."
        ),
        RbacMatrixEntry(
            2, "02 Organization",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,D,M",
                RbacRole.SYSTEM_ADMIN to "V,C,U,M",
                RbacRole.EXECUTIVE to "V,A,E",
                RbacRole.DEPT_HEAD to "V (ORG)",
                RbacRole.HR_OFFICER to "V,C,U",
                RbacRole.FINANCE_OFFICER to "V,U (CC)",
                RbacRole.PROCUREMENT_OFFICER to "V",
                RbacRole.FLEET_OFFICER to "V",
                RbacRole.DOCUMENT_OFFICER to "V",
                RbacRole.EMPLOYEE to "V (Public)",
                RbacRole.AUDITOR to "V,E"
            ),
            "Cost centers editable only by Finance Officer / Admins; org changes require audit log."
        ),
        RbacMatrixEntry(
            3, "03 Employee Master",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,D,E,M",
                RbacRole.SYSTEM_ADMIN to "V,U,M",
                RbacRole.EXECUTIVE to "V,E (ORG)",
                RbacRole.DEPT_HEAD to "V (DEPT)",
                RbacRole.HR_OFFICER to "V,C,U,E,M",
                RbacRole.FINANCE_OFFICER to "V (Pay Ref)",
                RbacRole.PROCUREMENT_OFFICER to "V (Dir)",
                RbacRole.FLEET_OFFICER to "V (Dir)",
                RbacRole.DOCUMENT_OFFICER to "V (Dir)",
                RbacRole.EMPLOYEE to "V (OWN)",
                RbacRole.AUDITOR to "V,E (ORG)"
            ),
            "Sensitive PII (ID numbers, medical, salary refs) hidden from directory views; Excel import restricted to HR & Super Admin."
        ),
        RbacMatrixEntry(
            4, "04 Attendance (ZK+GPS)",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,A,E,M",
                RbacRole.SYSTEM_ADMIN to "V,M (Device)",
                RbacRole.EXECUTIVE to "V,A,E (ORG)",
                RbacRole.DEPT_HEAD to "V,A,E (DEPT)",
                RbacRole.HR_OFFICER to "V,U,A,E,M",
                RbacRole.FINANCE_OFFICER to "V,E (Pay)",
                RbacRole.PROCUREMENT_OFFICER to "V,C (OWN)",
                RbacRole.FLEET_OFFICER to "V,C (OWN)",
                RbacRole.DOCUMENT_OFFICER to "V,C (OWN)",
                RbacRole.EMPLOYEE to "V,C (OWN)",
                RbacRole.AUDITOR to "V,E (ORG)"
            ),
            "Raw ZKTeco/GPS logs are immutable; corrections require Adjustment Request + Workflow approval."
        ),
        RbacMatrixEntry(
            5, "05 Leave & HR",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,D,A,E,M",
                RbacRole.SYSTEM_ADMIN to "V,M",
                RbacRole.EXECUTIVE to "V,A,E (ORG)",
                RbacRole.DEPT_HEAD to "V,A (DEPT)",
                RbacRole.HR_OFFICER to "V,C,U,A,E,M",
                RbacRole.FINANCE_OFFICER to "V,C (OWN)",
                RbacRole.PROCUREMENT_OFFICER to "V,C (OWN)",
                RbacRole.FLEET_OFFICER to "V,C (OWN)",
                RbacRole.DOCUMENT_OFFICER to "V,C (OWN)",
                RbacRole.EMPLOYEE to "V,C (OWN)",
                RbacRole.AUDITOR to "V,E (ORG)"
            ),
            "KPI evaluations isolated to OWN + Dept Head + HR + Executive."
        ),
        RbacMatrixEntry(
            6, "06 Payroll (Confidential)",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,M (Audit)",
                RbacRole.SYSTEM_ADMIN to "DENY (PII)",
                RbacRole.EXECUTIVE to "V,A,E (Agg/Run)",
                RbacRole.DEPT_HEAD to "V (OWN Slip)",
                RbacRole.HR_OFFICER to "V,C,U (Inputs)",
                RbacRole.FINANCE_OFFICER to "V,C,U,A,E,M",
                RbacRole.PROCUREMENT_OFFICER to "V (OWN Slip)",
                RbacRole.FLEET_OFFICER to "V (OWN Slip)",
                RbacRole.DOCUMENT_OFFICER to "V (OWN Slip)",
                RbacRole.EMPLOYEE to "V (OWN Slip)",
                RbacRole.AUDITOR to "V,E (Read-Only)"
            ),
            "STRICT PAYROLL CONFIDENTIALITY: System Admin denied salary rows; employees view only their own payslips."
        ),
        RbacMatrixEntry(
            7, "07 E-Office & Signature",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,D,A,E,M",
                RbacRole.SYSTEM_ADMIN to "V,M (Config)",
                RbacRole.EXECUTIVE to "V,A,E (ORG)",
                RbacRole.DEPT_HEAD to "V,C,U,A (DEPT)",
                RbacRole.HR_OFFICER to "V,C,U (DEPT)",
                RbacRole.FINANCE_OFFICER to "V,C,U (DEPT)",
                RbacRole.PROCUREMENT_OFFICER to "V,C,U (DEPT)",
                RbacRole.FLEET_OFFICER to "V,C,U (DEPT)",
                RbacRole.DOCUMENT_OFFICER to "V,C,U,E,M",
                RbacRole.EMPLOYEE to "V,C (ASSIGNED)",
                RbacRole.AUDITOR to "V,E (ORG)"
            ),
            "Confidential/Secret documents enforce explicit ACL + watermarking + mandatory MFA step-up before PKI signing."
        ),
        RbacMatrixEntry(
            8, "08 Workflow Engine",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,D,A,M",
                RbacRole.SYSTEM_ADMIN to "V,C,U,M",
                RbacRole.EXECUTIVE to "V,A,E (ORG)",
                RbacRole.DEPT_HEAD to "V,A (DEPT)",
                RbacRole.HR_OFFICER to "V,A (ASSIGNED)",
                RbacRole.FINANCE_OFFICER to "V,A (ASSIGNED)",
                RbacRole.PROCUREMENT_OFFICER to "V,A (ASSIGNED)",
                RbacRole.FLEET_OFFICER to "V,A (ASSIGNED)",
                RbacRole.DOCUMENT_OFFICER to "V,A (ASSIGNED)",
                RbacRole.EMPLOYEE to "V (OWN)",
                RbacRole.AUDITOR to "V,E (ORG)"
            ),
            "Workflow matrix definitions versioned; modifying active templates never alters in-flight approval instances."
        ),
        RbacMatrixEntry(
            9, "09 Budget Control",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,A,E,M",
                RbacRole.SYSTEM_ADMIN to "V (Config)",
                RbacRole.EXECUTIVE to "V,A,E (ORG)",
                RbacRole.DEPT_HEAD to "V,C,A (DEPT)",
                RbacRole.HR_OFFICER to "V (DEPT)",
                RbacRole.FINANCE_OFFICER to "V,C,U,A,E,M",
                RbacRole.PROCUREMENT_OFFICER to "V (Check)",
                RbacRole.FLEET_OFFICER to "V (DEPT)",
                RbacRole.DOCUMENT_OFFICER to "DENY",
                RbacRole.EMPLOYEE to "DENY",
                RbacRole.AUDITOR to "V,E (ORG)"
            ),
            "Budget transfers & adjustments require Finance verification + Executive approval; overspend blocked at DB level."
        ),
        RbacMatrixEntry(
            10, "10 Procurement",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,D,A,E,M",
                RbacRole.SYSTEM_ADMIN to "V",
                RbacRole.EXECUTIVE to "V,A,E (ORG)",
                RbacRole.DEPT_HEAD to "V,C,A (DEPT)",
                RbacRole.HR_OFFICER to "V,C (DEPT)",
                RbacRole.FINANCE_OFFICER to "V,A,E (Budget)",
                RbacRole.PROCUREMENT_OFFICER to "V,C,U,E,M",
                RbacRole.FLEET_OFFICER to "V,C (DEPT)",
                RbacRole.DOCUMENT_OFFICER to "V,C (DEPT)",
                RbacRole.EMPLOYEE to "V,C (OWN PR)",
                RbacRole.AUDITOR to "V,E (ORG)"
            ),
            "Segregation of Duties (SoD): Requisition creator cannot self-approve PO or Goods Receipt inspection."
        ),
        RbacMatrixEntry(
            11, "11 Fleet & Vehicles",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,D,A,E,M",
                RbacRole.SYSTEM_ADMIN to "V",
                RbacRole.EXECUTIVE to "V,A,E",
                RbacRole.DEPT_HEAD to "V,C,A (DEPT)",
                RbacRole.HR_OFFICER to "V,C (OWN)",
                RbacRole.FINANCE_OFFICER to "V,E (Cost)",
                RbacRole.PROCUREMENT_OFFICER to "V,C",
                RbacRole.FLEET_OFFICER to "V,C,U,D,A,E,M",
                RbacRole.DOCUMENT_OFFICER to "V,C (OWN)",
                RbacRole.EMPLOYEE to "V,C (OWN)",
                RbacRole.AUDITOR to "V,E"
            ),
            "Driver dispatch and fuel reconciliation managed by Fleet Officer; expenses flow to Budget Control."
        ),
        RbacMatrixEntry(
            12, "12 Meeting Rooms",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,D,A,M",
                RbacRole.SYSTEM_ADMIN to "V,M",
                RbacRole.EXECUTIVE to "V,C,A (Priority)",
                RbacRole.DEPT_HEAD to "V,C,U",
                RbacRole.HR_OFFICER to "V,C,U,A,M",
                RbacRole.FINANCE_OFFICER to "V,C",
                RbacRole.PROCUREMENT_OFFICER to "V,C",
                RbacRole.FLEET_OFFICER to "V,C",
                RbacRole.DOCUMENT_OFFICER to "V,C,A",
                RbacRole.EMPLOYEE to "V,C (OWN)",
                RbacRole.AUDITOR to "V"
            ),
            "Executive Boardroom bookings require admin approval; GIST exclusion constraint prevents double-booking."
        ),
        RbacMatrixEntry(
            13, "13 Asset Management",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,D,A,E,M",
                RbacRole.SYSTEM_ADMIN to "V,U (IT)",
                RbacRole.EXECUTIVE to "V,A,E",
                RbacRole.DEPT_HEAD to "V,A (DEPT)",
                RbacRole.HR_OFFICER to "V (DEPT)",
                RbacRole.FINANCE_OFFICER to "V,U,E (Depr)",
                RbacRole.PROCUREMENT_OFFICER to "V,C,U,E,M",
                RbacRole.FLEET_OFFICER to "V (Vehicles)",
                RbacRole.DOCUMENT_OFFICER to "V (OWN)",
                RbacRole.EMPLOYEE to "V (ASSIGNED)",
                RbacRole.AUDITOR to "V,E (ORG)"
            ),
            "Asset disposal requires Finance depreciation sign-off + Executive approval."
        ),
        RbacMatrixEntry(
            14, "14 Tasks & Projects",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,D,M",
                RbacRole.SYSTEM_ADMIN to "V,C,U",
                RbacRole.EXECUTIVE to "V,C,U,E (ORG)",
                RbacRole.DEPT_HEAD to "V,C,U,D (DEPT)",
                RbacRole.HR_OFFICER to "V,C,U (DEPT)",
                RbacRole.FINANCE_OFFICER to "V,C,U (DEPT)",
                RbacRole.PROCUREMENT_OFFICER to "V,C,U (DEPT)",
                RbacRole.FLEET_OFFICER to "V,C,U (DEPT)",
                RbacRole.DOCUMENT_OFFICER to "V,C,U (DEPT)",
                RbacRole.EMPLOYEE to "V,U (ASSIGNED)",
                RbacRole.AUDITOR to "V,E"
            ),
            "Cross-department task visibility scoped to project members and sponsoring department heads."
        ),
        RbacMatrixEntry(
            15, "15 Notifications",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,M (ORG)",
                RbacRole.SYSTEM_ADMIN to "V,C,M",
                RbacRole.EXECUTIVE to "V,C (Announce)",
                RbacRole.DEPT_HEAD to "V,C (DEPT)",
                RbacRole.HR_OFFICER to "V,C (ORG)",
                RbacRole.FINANCE_OFFICER to "V (OWN)",
                RbacRole.PROCUREMENT_OFFICER to "V (OWN)",
                RbacRole.FLEET_OFFICER to "V (OWN)",
                RbacRole.DOCUMENT_OFFICER to "V,C (Dist)",
                RbacRole.EMPLOYEE to "V (OWN)",
                RbacRole.AUDITOR to "V (OWN)"
            ),
            "Enterprise announcements audited; approval alerts automatically dispatched by Workflow Engine."
        ),
        RbacMatrixEntry(
            16, "16 Reports & Analytics",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,E,M (ORG)",
                RbacRole.SYSTEM_ADMIN to "V,E (Sys)",
                RbacRole.EXECUTIVE to "V,E (ORG)",
                RbacRole.DEPT_HEAD to "V,E (DEPT)",
                RbacRole.HR_OFFICER to "V,E (HR)",
                RbacRole.FINANCE_OFFICER to "V,E (FIN)",
                RbacRole.PROCUREMENT_OFFICER to "V,E (PRC)",
                RbacRole.FLEET_OFFICER to "V,E (FLT)",
                RbacRole.DOCUMENT_OFFICER to "V,E (DOC)",
                RbacRole.EMPLOYEE to "V,E (OWN)",
                RbacRole.AUDITOR to "V,E (ORG)"
            ),
            "Every PDF/Excel export watermarks exporter identity & timestamp and writes a sec_audit_logs entry."
        ),
        RbacMatrixEntry(
            17, "17 AI & Data Quality",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,M (Policy)",
                RbacRole.SYSTEM_ADMIN to "V,M (Config)",
                RbacRole.EXECUTIVE to "V (ORG)",
                RbacRole.DEPT_HEAD to "V (DEPT)",
                RbacRole.HR_OFFICER to "V (HR Quality)",
                RbacRole.FINANCE_OFFICER to "V (FIN Quality)",
                RbacRole.PROCUREMENT_OFFICER to "V (PRC)",
                RbacRole.FLEET_OFFICER to "V (FLT)",
                RbacRole.DOCUMENT_OFFICER to "V (Summary)",
                RbacRole.EMPLOYEE to "V (OWN Search)",
                RbacRole.AUDITOR to "V,E (AI Logs)"
            ),
            "GUARDRAIL: AI service account holds READ-ONLY DB access + INSERT on ai_quality_suggestions ONLY. Never mutates official records."
        ),
        RbacMatrixEntry(
            18, "18 Security & Audit",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,M (Full)",
                RbacRole.SYSTEM_ADMIN to "V,C,U (Users)",
                RbacRole.EXECUTIVE to "V,E (Summary)",
                RbacRole.DEPT_HEAD to "DENY",
                RbacRole.HR_OFFICER to "DENY",
                RbacRole.FINANCE_OFFICER to "DENY",
                RbacRole.PROCUREMENT_OFFICER to "DENY",
                RbacRole.FLEET_OFFICER to "DENY",
                RbacRole.DOCUMENT_OFFICER to "DENY",
                RbacRole.EMPLOYEE to "V (OWN Login)",
                RbacRole.AUDITOR to "V,E (Read-Only)"
            ),
            "Audit logs cannot be edited or deleted even by Super Admin (DB-level REVOKE UPDATE, DELETE)."
        ),
        RbacMatrixEntry(
            19, "19 System Admin",
            mapOf(
                RbacRole.SUPER_ADMIN to "V,C,U,D,M",
                RbacRole.SYSTEM_ADMIN to "V,C,U,M",
                RbacRole.EXECUTIVE to "V (Status)",
                RbacRole.DEPT_HEAD to "DENY",
                RbacRole.HR_OFFICER to "DENY",
                RbacRole.FINANCE_OFFICER to "DENY",
                RbacRole.PROCUREMENT_OFFICER to "DENY",
                RbacRole.FLEET_OFFICER to "DENY",
                RbacRole.DOCUMENT_OFFICER to "DENY",
                RbacRole.EMPLOYEE to "DENY",
                RbacRole.AUDITOR to "V,E (Config)"
            ),
            "Controls language packs, backup schedules, ZKTeco adapter config, and global workflow switches."
        )
    )

    val deliverables: List<BlueprintDeliverable> = listOf(
        BlueprintDeliverable(
            id = DeliverableId.J_WIREFRAMES,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "23 complete responsive wireframes with Top Bar, Role-Based Left Sidebar, Breadcrumbs, Bilingual EN/LO labels, DEMO DATA badges, and SweetAlert2 interaction contracts.",
                "ຂໍ້ກຳນົດແບບຈຳລອງໜ້າຈໍທັງ 23 ໜ້າ ພ້ອມແຖບດ້ານເທິງ, ເມນູຂ້າງຕາມສິດທິ ແລະ SweetAlert2."
            ),
            sections = listOf(
                BlueprintSection(
                    "Interactive Wireframe & SweetAlert2 Standards",
                    "Switch to Prototype Mode at the top of this app to test all 23 live interactive wireframes.",
                    listOf(
                        "SweetAlert2 Modal Taxonomy: Success, Error, Warning, Confirmation, Approval (with remark), Rejection (mandatory reason), Return for Correction (step target + note), Delete Confirmation (soft-delete safeguard).",
                        "Zero Dead Controls: Every button, filter, tab, and modal action triggers defined behavior, state transitions, and audit trail logging.",
                        "Explicit DEMO DATA Labeling: Persistent institutional banner ensures reviewers never confuse prototype samples with official LHSE production records."
                    )
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.K_RBAC,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Complete 19-Module × 11-Role RBAC Permission Matrix (View, Create, Update, Delete, Approve, Export, Manage) enforced strictly in the backend API layer.",
                "ຕາຕະລາງສິດທິ RBAC ຄົບ 19 ໂມດູນ × 11 ບົດບາດ ພ້ອມການບັງຄັບໃຊ້ຢູ່ Backend ທຸກ API."
            ),
            sections = listOf(
                BlueprintSection(
                    "Backend Authorization & Segregation of Duties",
                    "Hiding sidebar menus in the frontend is UX convenience only — every `/api/v1` route enforces RBAC middleware + ownership checks.",
                    listOf(
                        "11 Initial Roles: Super Admin, System Admin, Executive, Dept Head, HR Officer, Finance/Budget Officer, Procurement Officer, Fleet Officer, Document Officer, Employee, Auditor.",
                        "Payroll Confidentiality: System Admin explicitly denied individual salary details; Auditor receives read-only compliance visibility.",
                        "Segregation of Duties: Request submitter UUID is compared against approver UUID in backend Workflow Engine — self-approval is rejected with HTTP 403."
                    )
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.L_SCOPE,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "5-tier Data Access Scope enforcement (OWN, DEPARTMENT, ASSIGNED, ORGANIZATION, SYSTEM) guaranteeing department-level data isolation across the 5 LHSE departments.",
                "ມາດຕະຖານການແຍກຂອບເຂດຂໍ້ມູນ 5 ລະດັບ (OWN, DEPARTMENT, ASSIGNED, ORGANIZATION, SYSTEM)."
            ),
            sections = listOf(
                BlueprintSection(
                    "Department Isolation Enforcement Pattern",
                    "Every tenant-scoped SQL query receives an automatic parameterized predicate injected by the Repository Scope Guard (plus optional PostgreSQL RLS).",
                    listOf(
                        "OWN: `WHERE created_by = :userId OR employee_id = :empId` (Employees viewing own attendance, leave, payslips).",
                        "DEPARTMENT: `WHERE department_id = :callerDeptId` (Dept Heads viewing staff, budgets, requisitions, and assets of their own department only).",
                        "ASSIGNED: `WHERE id IN (SELECT entity_id FROM wf_tasks WHERE assignee_user_id = :userId)` (Approvers & document recipients).",
                        "ORGANIZATION: Full read/scoped-write across all 5 LHSE departments (Executive, HR/Finance/Procurement officers within domain, Auditor read-only).",
                        "SYSTEM: Platform configuration, backup, device adapter, and user provisioning (Super Admin & System Admin)."
                    )
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.M_WORKFLOW,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "One central configurable Workflow Engine shared by all 19 modules supporting Sequential, Parallel (ALL / ANY), Delegation, Reassignment, Versioning, and Electronic/Digital Signatures.",
                "ລະບົບ Workflow Engine ລວມສູນ ຮອງຮັບ Sequential, Parallel (ALL/ANY), ມອບສິດແທນ ແລະ ລາຍເຊັນດິຈິຕອນ."
            ),
            sections = listOf(
                BlueprintSection(
                    "Configurable Approval Matrix & Engine Mechanics",
                    "Zero hard-coded approval authorities — LHSE management configures thresholds and steps in the Workflow Designer.",
                    listOf(
                        "Approver Resolution: Dynamic lookup by Specific User, RBAC Role, Job Position, or Requester's Department Head.",
                        "Parallel Rules: `ALL` requires every parallel branch to approve before advancing; `ANY` advances immediately upon first valid approval and cancels peer tasks.",
                        "Lifecycle Actions: Approve, Reject (terminates & releases budget reservation), Return for Correction (routes back to submitter or previous step), Cancel, Delegate (time-bounded OOO), Reassign (Admin override).",
                        "Signature Binding: Final approval steps can require Electronic Signature (MFA-confirmed) or PKI Digital Signature (X.509 certificate + SHA-256 document hash)."
                    ),
                    codeBlock = """
stateDiagram-v2
  [*] --> DRAFT
  DRAFT --> PENDING_STEP_1 : Submit (Spawn wf_instance vN)
  PENDING_STEP_1 --> PARALLEL_REVIEW : Step 1 Approved
  PARALLEL_REVIEW --> RETURNED : Return for Correction
  RETURNED --> PENDING_STEP_1 : Resubmit Revised
  PARALLEL_REVIEW --> REJECTED : Reject (Release Budget Lock)
  PARALLEL_REVIEW --> SIGNED_APPROVED : ALL/ANY Rule Met + Signature
  SIGNED_APPROVED --> [*]
""".trimIndent(),
                    codeLanguage = "MERMAID STATE"
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.N_SECURITY,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Defense-in-depth enterprise security architecture covering MFA, Argon2id, TLS 1.3, AES-256, OWASP Top 10 controls, immutable Audit Trails, and Disaster Recovery.",
                "ສະຖາປັດຕະຍະກຳຄວາມປອດໄພ: MFA, Argon2id, TLS 1.3, ການເຂົ້າລະຫັດ, ປ້ອງກັນ OWASP ແລະ ແຜນກູ້ຄືນລະບົບ."
            ),
            sections = listOf(
                BlueprintSection(
                    "Zero-Trust Controls & Compliance",
                    "Designed around Least Privilege and verifiable non-repudiation for a Lao state enterprise holding.",
                    listOf(
                        "Authentication & Passwords: Argon2id hashing, account lockout after 5 failed attempts, mandatory TOTP MFA (authenticator app / backup codes) with short-lived JWT (15m) + HttpOnly rotated refresh tokens.",
                        "Transport & Storage: Strict TLS 1.3 + HSTS, AES-256-GCM encryption at rest for PostgreSQL volumes and S3 documents, pre-signed 5-minute URLs for file downloads.",
                        "OWASP Protection: Parameterized queries only, strict Zod/OpenAPI schema validation, CSP + SameSite=Strict CSRF protection, malware/MIME magic-byte scanning on uploads.",
                        "Backup & DR: Automated daily full + 15-minute WAL PITR PostgreSQL backups encrypted in geo-redundant storage; quarterly restore drills."
                    )
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.O_INTEGRATION,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Pluggable Integration Service featuring a configurable ZKTeco K50 Attendance Adapter (zero invented device specs), GPS 50m Haversine validator, Excel Employee Import Pipeline, and PKI/Email gateways.",
                "ສະຖາປັດຕະຍະກຳການເຊື່ອມຕໍ່: ZKTeco K50 Adapter ແບບປັບຄ່າໄດ້, GPS 50m, ນຳເຂົ້າ Excel ແລະ PKI/Email."
            ),
            sections = listOf(
                BlueprintSection(
                    "1. Configurable ZKTeco K50 Adapter (No Invented Specs)",
                    "Because K50 port, firmware, communication protocol, and retrieval mode are NOT yet confirmed, the backend isolates hardware specifics behind an adapter contract.",
                    listOf(
                        "Adapter Interface: `AttendanceDeviceAdapter` with pluggable drivers: `ADMS_HTTP_PUSH`, `SDK_PULL_AGENT`, `CSV_BRIDGE_UPLOAD`.",
                        "Runtime Config (`att_devices.config_json`): Host/IP, Port, Firmware Tag, Auth Key, Poll Interval, Timezone (`Asia/Vientiane`), and Idempotent Deduplication Key (`device_id + zk_uid + punch_ts`).",
                        "Resilience: Local retry queue + dead-letter log + device heartbeat alerting to System Admin if sync stalls > 30 minutes."
                    )
                ),
                BlueprintSection(
                    "2. GPS Geofence (50m) & Official Excel Employee Import",
                    "Strict server-side validation for mobile/web check-ins and verified staff onboarding.",
                    listOf(
                        "GPS Validation: Server computes Haversine distance to LHSE HQ `(17.967233, 102.615733)`. Distance > 50.0m rejected (HTTP 422) unless employee holds approved Field Mission order.",
                        "Official Excel Import: Two-phase Staging (`hr_employee_import_batches`) -> Schema & Duplicate Dry-Run -> HR Officer Manual Sign-Off -> Transactional Commit. Supports any official headcount (not hardcoded to 103 or 96)."
                    )
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.P_DEPLOYMENT,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Cloud-native HA deployment topology with WAF, Load Balancer, stateless App containers, Managed HA PostgreSQL, Redis, S3 Object Storage, and CI/CD pipelines.",
                "ສະຖາປັດຕະຍະກຳການຕິດຕັ້ງເທິງ Cloud ແບບ High Availability ພ້ອມ WAF, Load Balancer ແລະ PostgreSQL HA."
            ),
            sections = listOf(
                BlueprintSection(
                    "Cloud Infrastructure Topology",
                    "Isolated VPC with public ingress subnet, private application subnet, and non-routable database subnet.",
                    listOf(
                        "Ingress: Cloud WAF + TLS 1.3 Load Balancer + DDoS Mitigation.",
                        "Compute: Auto-scaling stateless Web/API container replicas (min 2 AZs) + dedicated Background Worker for Workflow reminders, Report exports, and ZKTeco sync.",
                        "Data Tier: Managed PostgreSQL 16 (Primary + Synchronous Standby Replica + Automated PITR), Managed Redis (sessions/rate limits), Private S3 Object Storage.",
                        "Environments: `DEV` -> `UAT` (LHSE stakeholder sign-off) -> `PROD` via signed container images and automated migration gates."
                    )
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.Q_TESTING,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Comprehensive QA & verification strategy prioritizing backend RBAC isolation, concurrent budget reservation locks, workflow edge cases, and bilingual UAT.",
                "ຍຸດທະສາດການທົດສອບ: Unit, API Contract, RBAC Isolation, ການທົດສອບລັອກງົບປະມານພ້ອມກັນ ແລະ UAT."
            ),
            sections = listOf(
                BlueprintSection(
                    "Enterprise Verification Matrix",
                    "Zero-defect release gates required before production cutover.",
                    listOf(
                        "RBAC & Dept Scope Automated Suite: Matrix tests verifying every role cannot read/mutate cross-department records or confidential payroll via direct API calls.",
                        "Budget Concurrency Load Tests: 50 parallel reservation requests against a single department budget line verifying zero overspend and exact idempotency.",
                        "Attendance & ZKTeco Tests: Boundary tests at 49.9m vs 50.1m from `(17.967233, 102.615733)`, 08:00/12:00–13:00/16:00 rules, and mocked K50 push/pull replay deduplication.",
                        "Bilingual UAT: End-to-end scenario sign-off with all 5 LHSE departments in both Lao and English."
                    )
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.R_ROADMAP,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Phased 28-week enterprise rollout plan progressing cleanly from Phase 0 Blueprint Sign-Off through Core Platform, HR/E-Office, Finance/Procurement, Operations, and AI/Go-Live.",
                "ແຜນການພັດທະນາ 5 ໄລຍະ (28 ອາທິດ) ຈາກການຮັບຮອງ Phase 0 ຈົນເຖິງການເປີດໃຊ້ງານຈິງຄົບ 19 ໂມດູນ."
            ),
            sections = listOf(
                BlueprintSection(
                    "Phased Delivery Schedule",
                    "Incremental value delivery with formal LHSE gate sign-offs between phases.",
                    listOf(
                        "Phase 0 (Weeks 1–3) — System Analysis & Architecture [CURRENT]: Complete Deliverables A–R, confirm official Excel employee list & ZKTeco K50 specs, Executive sign-off.",
                        "Phase 1 (Weeks 4–9) — Core Foundation: Central PostgreSQL schema, Auth+MFA, RBAC+Dept Isolation, Organization (M02), Employees+Excel Import (M03), Workflow Engine (M08), Audit/Admin (M18–19).",
                        "Phase 2 (Weeks 10–15) — People & E-Office: Attendance ZKTeco+GPS (M04), Leave & HR (M05), Payroll (M06), E-Office & Electronic/Digital Signatures + QR (M07), Notifications (M15).",
                        "Phase 3 (Weeks 16–21) — Financial Control & Supply Chain: Central Budget Engine (M09), Procurement & RFQ/PO/GRN (M10), Asset Management (M13).",
                        "Phase 4 (Weeks 22–25) — Workplace Operations: Fleet Management (M11), Meeting Rooms (M12), Tasks & Projects (M14), Master Dashboard & Reports (M01, M16).",
                        "Phase 5 (Weeks 26–28) — AI Quality, Hardening & Go-Live: Advisory AI Assistant (M17), Security Penetration Test, Bilingual UAT, Training & Production Cutover."
                    )
                )
            )
        )
    )

    val allDeliverables: List<BlueprintDeliverable>
        get() = BlueprintDeliverablesAtoI.deliverables + deliverables
}
