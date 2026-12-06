package com.example.data

import com.example.model.*

/**
 * Phase 0 Technical Blueprint Deliverables A through I:
 * SRS, BRD, System Architecture, Complete Logical ERD, Physical PostgreSQL Schema,
 * Data Dictionary (16 Domains), REST API Architecture (/api/v1), OpenAPI 3.1 Spec, and UX Sitemap.
 */
object BlueprintDeliverablesAtoI {

    val databaseTables: List<DatabaseTableSpec> = listOf(
        // Domain 1: Core and Organization
        DatabaseTableSpec(
            domainNumber = 1, domainName = "1. Core & Organization",
            tableName = "org_departments",
            purpose = "Single master registry of the 5 LHSE departments & hierarchy for department-level data isolation.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("code", "VARCHAR(32)", "UNIQUE", false, "-"),
                ColumnSpec("name_en", "VARCHAR(200)", "-", false, "-"),
                ColumnSpec("name_lo", "VARCHAR(200)", "-", false, "-"),
                ColumnSpec("parent_department_id", "UUID", "FK -> org_departments(id)", true, "NULL"),
                ColumnSpec("cost_center_id", "UUID", "FK -> org_cost_centers(id)", true, "NULL"),
                ColumnSpec("head_employee_id", "UUID", "FK -> hr_employees(id)", true, "NULL"),
                ColumnSpec("is_active", "BOOLEAN", "-", false, "TRUE"),
                ColumnSpec("deleted_at", "TIMESTAMPTZ", "-", true, "NULL"),
                ColumnSpec("created_at / updated_at", "TIMESTAMPTZ", "-", false, "NOW()")
            ),
            indexes = listOf("idx_org_dept_code (UNIQUE)", "idx_org_dept_parent", "idx_org_dept_active"),
            relationships = listOf("1:N to hr_employees", "1:N to bdg_department_allocations", "1:N to doc_documents (scope isolation)")
        ),
        DatabaseTableSpec(
            domainNumber = 1, domainName = "1. Core & Organization",
            tableName = "org_positions & org_cost_centers",
            purpose = "Job positions, approval authority grades, and financial cost centers shared across HR, Workflow, and Budget.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("department_id", "UUID", "FK -> org_departments(id)", false, "-"),
                ColumnSpec("code", "VARCHAR(40)", "UNIQUE", false, "-"),
                ColumnSpec("title_en / title_lo", "VARCHAR(200)", "-", false, "-"),
                ColumnSpec("grade_level", "SMALLINT", "-", false, "1"),
                ColumnSpec("is_active", "BOOLEAN", "-", false, "TRUE")
            ),
            indexes = listOf("idx_org_pos_dept", "idx_cost_center_code (UNIQUE)"),
            relationships = listOf("Referenced by hr_employees and wf_step_rules (approver by position)")
        ),
        // Domain 2: Users and Security
        DatabaseTableSpec(
            domainNumber = 2, domainName = "2. Users & Security",
            tableName = "sec_users, sec_roles, sec_permissions, sec_user_roles",
            purpose = "Central RBAC + MFA identity store linked 1:1 with hr_employees. Backend authorization enforces scope on every query.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("employee_id", "UUID", "FK UNIQUE -> hr_employees(id)", true, "NULL"),
                ColumnSpec("username / email", "VARCHAR(160)", "UNIQUE", false, "-"),
                ColumnSpec("password_hash", "TEXT", "-", false, "Argon2id"),
                ColumnSpec("mfa_enabled", "BOOLEAN", "-", false, "TRUE"),
                ColumnSpec("mfa_secret_enc", "BYTEA", "-", true, "AES-256-GCM"),
                ColumnSpec("data_scope", "VARCHAR(24)", "CHECK", false, "'OWN'"),
                ColumnSpec("locked_until", "TIMESTAMPTZ", "-", true, "NULL")
            ),
            indexes = listOf("idx_sec_users_email (UNIQUE)", "idx_sec_user_roles_composite"),
            relationships = listOf("M:N sec_roles <-> sec_permissions", "1:N to sec_sessions & sec_audit_logs")
        ),
        DatabaseTableSpec(
            domainNumber = 2, domainName = "2. Users & Security",
            tableName = "sec_audit_logs & sec_login_history",
            purpose = "Append-only immutable audit trail recording actor, role, department scope, IP, old/new JSONB snapshot, and MFA verification.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("actor_user_id", "UUID", "FK -> sec_users(id)", true, "NULL"),
                ColumnSpec("department_id", "UUID", "FK -> org_departments(id)", true, "NULL"),
                ColumnSpec("module_code", "VARCHAR(40)", "-", false, "-"),
                ColumnSpec("action_code", "VARCHAR(64)", "-", false, "-"),
                ColumnSpec("entity_table / entity_id", "VARCHAR / UUID", "-", false, "-"),
                ColumnSpec("before_data / after_data", "JSONB", "-", true, "NULL"),
                ColumnSpec("created_at", "TIMESTAMPTZ", "-", false, "NOW()")
            ),
            indexes = listOf("idx_audit_created_desc", "idx_audit_entity", "idx_audit_actor_module"),
            relationships = listOf("Partitioned monthly by created_at; REVOKE UPDATE/DELETE for app role")
        ),
        // Domain 3: HR and Attendance
        DatabaseTableSpec(
            domainNumber = 3, domainName = "3. HR & Attendance",
            tableName = "hr_employees & hr_employee_import_batches",
            purpose = "Single source of truth for all LHSE employees. Supports staging & validating official Excel master lists without fixed headcount assumptions.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("employee_code", "VARCHAR(40)", "UNIQUE", false, "-"),
                ColumnSpec("department_id", "UUID", "FK -> org_departments(id)", false, "-"),
                ColumnSpec("position_id", "UUID", "FK -> org_positions(id)", false, "-"),
                ColumnSpec("full_name_en / full_name_lo", "VARCHAR(200)", "-", false, "-"),
                ColumnSpec("zk_device_user_id", "VARCHAR(64)", "UNIQUE", true, "NULL"),
                ColumnSpec("employment_status", "VARCHAR(24)", "-", false, "'ACTIVE'"),
                ColumnSpec("deleted_at", "TIMESTAMPTZ", "-", true, "NULL")
            ),
            indexes = listOf("idx_hr_emp_dept", "idx_hr_emp_zk_uid", "idx_hr_emp_status"),
            relationships = listOf("Referenced by all 19 modules; zero duplicate employee tables")
        ),
        DatabaseTableSpec(
            domainNumber = 3, domainName = "3. HR & Attendance",
            tableName = "att_devices, att_raw_punches, att_daily_records, hr_leave_requests",
            purpose = "Configurable ZKTeco K50 adapter registry + GPS 50m geofence logs (17.967233, 102.615733) + daily 08:00-16:00 calculations & leave balances.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("employee_id", "UUID", "FK -> hr_employees(id)", false, "-"),
                ColumnSpec("department_id", "UUID", "FK -> org_departments(id)", false, "-"),
                ColumnSpec("punch_source", "VARCHAR(24)", "CHECK (ZKTECO|GPS|ADJ)", false, "-"),
                ColumnSpec("latitude / longitude", "NUMERIC(10,7)", "-", true, "NULL"),
                ColumnSpec("distance_from_office_m", "NUMERIC(8,2)", "-", true, "NULL"),
                ColumnSpec("work_date", "DATE", "-", false, "-"),
                ColumnSpec("late_minutes / ot_minutes", "INTEGER", "-", false, "0")
            ),
            indexes = listOf("uq_att_daily_emp_date (UNIQUE)", "idx_att_raw_emp_time", "idx_leave_dept_status"),
            relationships = listOf("Links to wf_instances for Attendance Adjustment & Leave/OT Approvals")
        ),
        // Domain 4: Payroll
        DatabaseTableSpec(
            domainNumber = 4, domainName = "4. Payroll",
            tableName = "pay_structures, pay_runs, pay_slips, pay_slip_items",
            purpose = "Confidential payroll computation with encrypted net-pay snapshots, allowances/deductions, and strict Finance/HR/OWN isolation.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("payroll_run_id", "UUID", "FK -> pay_runs(id)", false, "-"),
                ColumnSpec("employee_id", "UUID", "FK -> hr_employees(id)", false, "-"),
                ColumnSpec("period_ym", "CHAR(7)", "-", false, "'2026-12'"),
                ColumnSpec("gross_lak / deductions_lak / net_lak", "NUMERIC(16,2)", "-", false, "0.00"),
                ColumnSpec("status", "VARCHAR(24)", "-", false, "'DRAFT'")
            ),
            indexes = listOf("uq_payslip_run_emp (UNIQUE)", "idx_pay_runs_period"),
            relationships = listOf("Reads att_daily_records & hr_leave_requests; routed through wf_instances")
        ),
        // Domain 5: E-Office & Documents
        DatabaseTableSpec(
            domainNumber = 5, domainName = "5. E-Office & Documents",
            tableName = "doc_documents, doc_versions, doc_signatures, doc_qr_verifications",
            purpose = "Central E-Office registry (Incoming/Outgoing/Internal), auto-numbering, versioning, Electronic + PKI Digital Signatures, and QR Seal verification.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("document_number", "VARCHAR(80)", "UNIQUE", false, "-"),
                ColumnSpec("direction", "VARCHAR(16)", "IN|OUT|INTERNAL", false, "-"),
                ColumnSpec("department_id", "UUID", "FK -> org_departments(id)", false, "-"),
                ColumnSpec("classification", "VARCHAR(24)", "-", false, "'INTERNAL'"),
                ColumnSpec("current_file_id", "UUID", "FK -> fs_files(id)", true, "NULL"),
                ColumnSpec("signature_mode", "VARCHAR(24)", "ELECTRONIC|DIGITAL_PKI", true, "NULL"),
                ColumnSpec("qr_verification_token", "VARCHAR(128)", "UNIQUE", false, "-")
            ),
            indexes = listOf("idx_doc_number (UNIQUE)", "idx_doc_dept_dir", "idx_doc_qr_token"),
            relationships = listOf("Linked to fs_files, wf_instances, and sec_audit_logs")
        ),
        // Domain 6: Workflow & Approvals
        DatabaseTableSpec(
            domainNumber = 6, domainName = "6. Workflow & Approvals",
            tableName = "wf_definitions, wf_steps, wf_instances, wf_tasks, wf_delegations",
            purpose = "One central engine supporting Sequential & Parallel (ALL/ANY), approver by user/role/position/dept, delegation, reassignment, and versioning.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("definition_id", "UUID", "FK -> wf_definitions(id)", false, "-"),
                ColumnSpec("definition_version", "INTEGER", "-", false, "1"),
                ColumnSpec("module_code / entity_id", "VARCHAR / UUID", "-", false, "-"),
                ColumnSpec("execution_mode", "VARCHAR(16)", "SEQ|PAR_ALL|PAR_ANY", false, "'SEQ'"),
                ColumnSpec("status", "VARCHAR(24)", "PENDING|APPROVED|REJECTED|RETURNED|CANCELLED", false, "'PENDING'"),
                ColumnSpec("acted_by_user_id", "UUID", "FK -> sec_users(id)", true, "NULL")
            ),
            indexes = listOf("idx_wf_inst_module_entity", "idx_wf_tasks_assignee_status"),
            relationships = listOf("Shared across Leave, Payroll, E-Office, Budget, Procurement, Fleet, Meetings, Assets")
        ),
        // Domain 7: Budget & Finance
        DatabaseTableSpec(
            domainNumber = 7, domainName = "7. Budget & Finance",
            tableName = "bdg_annual_budgets, bdg_allocations, bdg_reservations, bdg_expenditures, bdg_transfers",
            purpose = "Transaction-safe central budget engine with row-level SELECT FOR UPDATE locking to prevent overspending and concurrent double-reservation.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("fiscal_year", "SMALLINT", "-", false, "2026"),
                ColumnSpec("department_id", "UUID", "FK -> org_departments(id)", false, "-"),
                ColumnSpec("approved_amount", "NUMERIC(18,2)", "CHECK >= 0", false, "0"),
                ColumnSpec("reserved_amount", "NUMERIC(18,2)", "CHECK >= 0", false, "0"),
                ColumnSpec("actual_amount", "NUMERIC(18,2)", "CHECK >= 0", false, "0"),
                ColumnSpec("idempotency_key", "VARCHAR(128)", "UNIQUE on reservations", false, "-")
            ),
            indexes = listOf("uq_bdg_alloc_fy_dept_cat", "uq_bdg_res_idempotency (prevents duplicates)"),
            relationships = listOf("CHECK (reserved_amount + actual_amount <= allocated_amount) enforced at DB layer")
        ),
        // Domain 8: Procurement
        DatabaseTableSpec(
            domainNumber = 8, domainName = "8. Procurement",
            tableName = "prc_plans, prc_requisitions, prc_suppliers, prc_rfqs, prc_quotations, prc_purchase_orders, prc_goods_receipts",
            purpose = "End-to-end procurement integrated tightly with bdg_reservations and wf_instances.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("pr_number / po_number", "VARCHAR(64)", "UNIQUE", false, "-"),
                ColumnSpec("department_id", "UUID", "FK -> org_departments(id)", false, "-"),
                ColumnSpec("budget_reservation_id", "UUID", "FK -> bdg_reservations(id)", true, "NULL"),
                ColumnSpec("supplier_id", "UUID", "FK -> prc_suppliers(id)", true, "NULL"),
                ColumnSpec("total_amount_lak", "NUMERIC(18,2)", "-", false, "0")
            ),
            indexes = listOf("idx_prc_req_dept_status", "idx_prc_po_supplier"),
            relationships = listOf("PO approval triggers budget reservation; Goods Receipt converts to actual expenditure & optional Asset")
        ),
        // Domain 9-12: Fleet, Meetings, Assets, Projects
        DatabaseTableSpec(
            domainNumber = 9, domainName = "9. Fleet Management",
            tableName = "flt_vehicles, flt_bookings, flt_trips, flt_fuel_logs, flt_maintenance",
            purpose = "Vehicle registry, booking calendar, driver assignment, mileage, fuel, maintenance, insurance, and expense tracking.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("plate_number", "VARCHAR(32)", "UNIQUE", false, "-"),
                ColumnSpec("assigned_driver_id", "UUID", "FK -> hr_employees(id)", true, "NULL"),
                ColumnSpec("odometer_km", "INTEGER", "-", false, "0"),
                ColumnSpec("insurance_expiry", "DATE", "-", false, "-")
            ),
            indexes = listOf("idx_flt_booking_range", "idx_flt_vehicle_status"),
            relationships = listOf("Expenses link to bdg_expenditures; bookings use wf_instances")
        ),
        DatabaseTableSpec(
            domainNumber = 10, domainName = "10. Meetings & Resources",
            tableName = "mtg_rooms, mtg_bookings, mtg_attendees, mtg_equipment_requests",
            purpose = "Room availability with PostgreSQL EXCLUDE GIST overlap prevention, catering, QR check-in, and maintenance holds.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("room_id", "UUID", "FK -> mtg_rooms(id)", false, "-"),
                ColumnSpec("organizer_emp_id", "UUID", "FK -> hr_employees(id)", false, "-"),
                ColumnSpec("time_range", "TSTZRANGE", "EXCLUDE GIST", false, "-"),
                ColumnSpec("qr_checkin_token", "VARCHAR(96)", "UNIQUE", false, "-")
            ),
            indexes = listOf("excl_mtg_room_no_overlap (GIST)", "idx_mtg_organizer"),
            relationships = listOf("Links to hr_employees & ntf_notifications for reminders")
        ),
        DatabaseTableSpec(
            domainNumber = 11, domainName = "11. Asset Management",
            tableName = "ast_assets, ast_assignments, ast_transfers, ast_maintenance, ast_depreciation",
            purpose = "Full asset lifecycle from procurement receipt to assignment, department transfer, straight-line depreciation, and disposal.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("asset_tag", "VARCHAR(64)", "UNIQUE", false, "-"),
                ColumnSpec("department_id", "UUID", "FK -> org_departments(id)", false, "-"),
                ColumnSpec("custodian_emp_id", "UUID", "FK -> hr_employees(id)", true, "NULL"),
                ColumnSpec("purchase_cost_lak / book_value_lak", "NUMERIC(16,2)", "-", false, "0")
            ),
            indexes = listOf("idx_ast_dept_cat", "idx_ast_custodian"),
            relationships = listOf("Optional FK to prc_goods_receipts; disposal requires wf_instances approval")
        ),
        DatabaseTableSpec(
            domainNumber = 12, domainName = "12. Tasks & Projects",
            tableName = "prj_projects, prj_milestones, prj_tasks, prj_task_assignees",
            purpose = "Cross-department initiatives, milestones, task timelines, and progress KPIs.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("department_id", "UUID", "FK -> org_departments(id)", false, "-"),
                ColumnSpec("project_code", "VARCHAR(40)", "UNIQUE", false, "-"),
                ColumnSpec("progress_pct", "SMALLINT", "CHECK 0..100", false, "0"),
                ColumnSpec("due_date", "DATE", "-", true, "NULL")
            ),
            indexes = listOf("idx_prj_dept_status", "idx_task_assignee_due"),
            relationships = listOf("Links to hr_employees, doc_documents, and ntf_notifications")
        ),
        // Domain 13-16: Notifications, Files, AI Quality, System Admin
        DatabaseTableSpec(
            domainNumber = 13, domainName = "13–16. Notifications, Files, AI & Admin",
            tableName = "ntf_notifications, fs_files, ai_quality_suggestions, sys_settings",
            purpose = "Central notification outbox, encrypted S3/MinIO file metadata, read-only AI advisory suggestions (zero auto-mutation), and bilingual system master settings.",
            columns = listOf(
                ColumnSpec("id", "UUID", "PK", false, "gen_random_uuid()"),
                ColumnSpec("storage_key / sha256_hash", "VARCHAR(256)", "-", false, "-"),
                ColumnSpec("ai_action_policy", "VARCHAR(32)", "CHECK = 'SUGGEST_ONLY'", false, "'SUGGEST_ONLY'"),
                ColumnSpec("reviewed_by_user_id", "UUID", "FK -> sec_users(id)", true, "NULL"),
                ColumnSpec("setting_key / setting_json", "VARCHAR / JSONB", "UNIQUE", false, "'{}'")
            ),
            indexes = listOf("idx_ntf_recipient_unread", "idx_fs_sha256", "idx_ai_status_module"),
            relationships = listOf("fs_files serves all 19 modules; ai_quality_suggestions has NO FK cascade delete")
        )
    )

    val apiEndpoints: List<ApiEndpointSpec> = listOf(
        ApiEndpointSpec(0, "Authentication", "POST", "/api/v1/auth/login", "Authenticate credentials & trigger MFA challenge", "Public", "SYSTEM", "{ username, password }", "{ challengeId, mfaRequired: true }", "401, 423, 429"),
        ApiEndpointSpec(0, "Authentication", "POST", "/api/v1/auth/mfa/verify", "Verify TOTP/OTP MFA code and issue JWT + Refresh cookie", "MFA Token", "OWN", "{ challengeId, totpCode }", "{ accessToken, expiresIn, user, roles }", "401, 429"),
        ApiEndpointSpec(1, "Master Dashboard", "GET", "/api/v1/dashboard/overview", "Role-scoped KPI summary across HR, Finance, Procurement, Fleet, E-Office", "dashboard.view", "Role Scope", "Query: ?period=2026-Q4", "{ kpis, pendingApprovals, alerts }", "401, 403"),
        ApiEndpointSpec(2, "Organization", "GET", "/api/v1/organization/departments", "List the 5 LHSE departments, positions, cost centers & org chart", "org.view", "ORGANIZATION", "Query: ?includeChart=true", "{ data: [Department], meta }", "401, 403"),
        ApiEndpointSpec(3, "Employees", "POST", "/api/v1/employees/import-excel", "Stage & validate official LHSE Excel employee roster (dry-run first)", "employee.manage", "ORGANIZATION", "multipart/form-data (.xlsx, dryRun=true)", "{ batchId, validRows, duplicateWarnings }", "400, 403, 422"),
        ApiEndpointSpec(4, "Attendance", "POST", "/api/v1/attendance/gps-checkin", "GPS check-in/out validated within 50m of 17.967233, 102.615733", "attendance.create", "OWN", "{ latitude, longitude, accuracyM, type }", "{ recordId, distanceM, status, workRule }", "400, 403, 422"),
        ApiEndpointSpec(4, "Attendance", "POST", "/api/v1/attendance/zkteco/sync", "Trigger configurable ZKTeco K50 adapter pull/push ingestion", "attendance.manage", "ORGANIZATION", "{ deviceId, adapterMode }", "{ syncedCount, duplicatesSkipped }", "403, 502"),
        ApiEndpointSpec(5, "Leave & HR", "POST", "/api/v1/leaves/requests", "Submit leave or overtime request and spawn central Workflow instance", "leave.create", "OWN", "{ leaveTypeId, startDate, endDate, reason }", "{ requestId, workflowInstanceId, balanceAfter }", "400, 409"),
        ApiEndpointSpec(6, "Payroll", "POST", "/api/v1/payroll/runs", "Generate confidential monthly payroll batch & route for approval", "payroll.manage", "ORGANIZATION", "{ periodYm, departmentIds }", "{ runId, employeeCount, totalNetLak }", "403, 409"),
        ApiEndpointSpec(7, "E-Office", "POST", "/api/v1/documents/{id}/sign", "Apply Electronic or PKI Digital Signature + QR Seal hash", "document.approve", "ASSIGNED", "{ signatureType, pinOrCertToken, remarks }", "{ signedAt, qrToken, versionHash }", "403, 409, 422"),
        ApiEndpointSpec(8, "Workflow Engine", "POST", "/api/v1/workflows/tasks/{taskId}/action", "Execute Approve, Reject, Return for Correction, or Delegate", "workflow.approve", "ASSIGNED", "{ action, comment, delegateUserId? }", "{ taskStatus, instanceStatus, nextStep }", "403, 409, 422"),
        ApiEndpointSpec(9, "Budget Control", "POST", "/api/v1/budgets/reservations", "Transaction-safe budget reservation with idempotencyKey & row lock", "budget.create", "DEPARTMENT", "{ allocationId, amountLak, refId, idempotencyKey }", "{ reservationId, remainingAfterLak }", "403, 409 (Overspend)"),
        ApiEndpointSpec(10, "Procurement", "POST", "/api/v1/procurement/requisitions", "Create Purchase Requisition linked to verified budget reservation", "procurement.create", "DEPARTMENT", "{ title, items[], budgetAllocationId }", "{ prNumber, budgetReservationId, workflowId }", "400, 409"),
        ApiEndpointSpec(11, "Fleet", "POST", "/api/v1/fleet/bookings", "Book vehicle & request driver assignment with overlap check", "fleet.create", "DEPARTMENT", "{ vehicleId, startAt, endAt, destination }", "{ bookingId, driverAssigned, workflowId }", "409"),
        ApiEndpointSpec(12, "Meeting Rooms", "POST", "/api/v1/meetings/bookings", "Reserve meeting room (DB GIST prevents double-booking) & generate QR", "meeting.create", "ORGANIZATION", "{ roomId, startAt, endAt, attendees[] }", "{ bookingId, qrCheckinToken }", "409"),
        ApiEndpointSpec(13, "Assets", "POST", "/api/v1/assets/{id}/transfer", "Initiate department asset custody transfer via approval workflow", "asset.update", "DEPARTMENT", "{ toDepartmentId, custodianEmpId, reason }", "{ transferId, workflowInstanceId }", "403, 409"),
        ApiEndpointSpec(14, "Tasks & Projects", "GET", "/api/v1/projects/{id}/tasks", "Fetch department-scoped project milestones, timelines & KPIs", "project.view", "DEPARTMENT", "Query: ?status=IN_PROGRESS&sort=dueDate", "{ data: [Task], pagination }", "403"),
        ApiEndpointSpec(15, "Notifications", "GET", "/api/v1/notifications", "List user notifications across System, Approval & Email channels", "notification.view", "OWN", "Query: ?unreadOnly=true", "{ unreadCount, items[] }", "401"),
        ApiEndpointSpec(16, "Reports", "POST", "/api/v1/reports/export", "Generate permission-scoped PDF or Excel export with audit log entry", "report.export", "Role Scope", "{ reportCode, format: PDF|XLSX, filters }", "{ jobId, signedDownloadUrl }", "403, 422"),
        ApiEndpointSpec(17, "AI & Data Quality", "POST", "/api/v1/ai/suggestions/{id}/review", "Human officer reviews/dismisses AI suggestion (AI never auto-mutates)", "ai.review", "DEPARTMENT", "{ decision: REVIEWED|DISMISSED, note }", "{ suggestionId, reviewedBy, audited: true }", "403"),
        ApiEndpointSpec(18, "Security & Audit", "GET", "/api/v1/audit/logs", "Read-only query of immutable audit trail & login/MFA history", "audit.view", "ORGANIZATION", "Query: ?module=BUDGET&from=2026-12-01", "{ data: [AuditLog], pagination }", "403"),
        ApiEndpointSpec(19, "System Admin", "PUT", "/api/v1/admin/settings/{key}", "Update system parameters (languages, geofence, ZKTeco adapter config)", "system.manage", "SYSTEM", "{ valueJson, changeReason }", "{ updated: true, auditLogId }", "403")
    )

    val physicalPostgresDdl = """
-- SMART-OFFICE-COMPLEX (LHSE) — PHYSICAL POSTGRESQL 16 SCHEMA EXCERPT
-- Core Principles: UUID PKs, Soft Delete, Audit Trail, Dept Isolation, Safe Budget Locks

CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE org_departments (
  id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  code                 VARCHAR(32)  NOT NULL UNIQUE,
  name_en              VARCHAR(200) NOT NULL,
  name_lo              VARCHAR(200) NOT NULL,
  parent_department_id UUID REFERENCES org_departments(id),
  is_active            BOOLEAN      NOT NULL DEFAULT TRUE,
  deleted_at           TIMESTAMPTZ,
  created_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
  updated_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
  created_by           UUID,
  updated_by           UUID
);

CREATE TABLE hr_employees (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_code     VARCHAR(40)  NOT NULL UNIQUE,
  department_id     UUID         NOT NULL REFERENCES org_departments(id),
  full_name_en      VARCHAR(200) NOT NULL,
  full_name_lo      VARCHAR(200) NOT NULL,
  zk_device_user_id VARCHAR(64)  UNIQUE,
  employment_status VARCHAR(24)  NOT NULL DEFAULT 'ACTIVE',
  deleted_at        TIMESTAMPTZ,
  created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
  updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_hr_employees_dept ON hr_employees(department_id) WHERE deleted_at IS NULL;

CREATE TABLE bdg_allocations (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  fiscal_year      SMALLINT      NOT NULL,
  department_id    UUID          NOT NULL REFERENCES org_departments(id),
  category_code    VARCHAR(40)   NOT NULL,
  allocated_amount NUMERIC(18,2) NOT NULL CHECK (allocated_amount >= 0),
  reserved_amount  NUMERIC(18,2) NOT NULL DEFAULT 0 CHECK (reserved_amount >= 0),
  actual_amount    NUMERIC(18,2) NOT NULL DEFAULT 0 CHECK (actual_amount >= 0),
  CONSTRAINT uq_bdg_fy_dept_cat UNIQUE (fiscal_year, department_id, category_code),
  CONSTRAINT chk_no_overspend CHECK (reserved_amount + actual_amount <= allocated_amount)
);

CREATE TABLE bdg_reservations (
  id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  allocation_id   UUID          NOT NULL REFERENCES bdg_allocations(id),
  department_id   UUID          NOT NULL REFERENCES org_departments(id),
  source_module   VARCHAR(32)   NOT NULL,
  source_entity_id UUID         NOT NULL,
  amount          NUMERIC(18,2) NOT NULL CHECK (amount > 0),
  idempotency_key VARCHAR(128)  NOT NULL UNIQUE,
  status          VARCHAR(24)   NOT NULL DEFAULT 'RESERVED',
  created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
  created_by      UUID          NOT NULL
);

CREATE TABLE mtg_bookings (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  room_id          UUID        NOT NULL,
  organizer_emp_id UUID        NOT NULL REFERENCES hr_employees(id),
  time_range       TSTZRANGE   NOT NULL,
  status           VARCHAR(24) NOT NULL DEFAULT 'PENDING',
  EXCLUDE USING gist (room_id WITH =, time_range WITH &&) WHERE (status IN ('PENDING','APPROVED'))
);
""".trimIndent()

    val openApiSpecYaml = """
openapi: 3.1.0
info:
  title: LHSE SMART-OFFICE-COMPLEX Enterprise API
  version: 1.0.0-phase0
  description: Central REST API (/api/v1) for 19 integrated modules of Lao State Enterprise Holding (LHSE).
servers:
  - url: https://api.smartoffice.lhse.la/api/v1
security:
  - BearerAuth: []
paths:
  /auth/mfa/verify:
    post:
      summary: Verify TOTP MFA & Issue Scoped Session
      tags: [Authentication]
      requestBody:
        required: true
        content:
          application/json:
            schema:
              type: object
              required: [challengeId, totpCode]
              properties:
                challengeId: { type: string, format: uuid }
                totpCode: { type: string, pattern: '^[0-9]{6}$' }
      responses:
        '200': { description: Authenticated with RBAC scopes }
        '401': { description: Invalid or expired MFA code }
  /attendance/gps-checkin:
    post:
      summary: GPS Attendance Check-in/out (50m Radius of 17.967233, 102.615733)
      tags: [Module 04 Attendance]
      responses:
        '201': { description: Punch recorded within 50m geofence }
        '422': { description: Outside permitted 50m radius }
  /budgets/reservations:
    post:
      summary: Transaction-Safe Budget Reservation (Idempotent Row Lock)
      tags: [Module 09 Budget]
      responses:
        '201': { description: Budget reserved atomically }
        '409': { description: Insufficient remaining budget or duplicate key }
  /workflows/tasks/{taskId}/action:
    post:
      summary: Execute Sequential / Parallel (ALL/ANY) Approval Action
      tags: [Module 08 Workflow]
      responses:
        '200': { description: Step transitioned & audit logged }
components:
  securitySchemes:
    BearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT
""".trimIndent()

    val deliverables: List<BlueprintDeliverable> = listOf(
        BlueprintDeliverable(
            id = DeliverableId.A_SRS,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Formal functional & non-functional requirements for LHSE's 19-module central platform, bilingual Lao/English support, GPS 50m geofencing, and configurable ZKTeco K50 integration.",
                "ຂໍ້ກຳນົດລະບົບ (SRS) ສຳລັບ 19 ໂມດູນລວມສູນຂອງ LHSE, ຮອງຮັບພາສາລາວ-ອັງກິດ, GPS ລັດສະໝີ 50 ແມັດ ແລະ ການເຊື່ອມຕໍ່ ZKTeco K50."
            ),
            sections = listOf(
                BlueprintSection(
                    "1. Functional Baseline (19 Integrated Modules)",
                    "Single multi-department enterprise system sharing 1 PostgreSQL database and 13 shared services.",
                    listOf(
                        "Central master records: Organization (5 Departments), Employees (Excel import ready; headcount NOT hardcoded to 103 or 96), Users/RBAC+MFA.",
                        "Attendance rules: Working hours 08:00–16:00, Break 12:00–13:00, GPS HQ coordinate 17.967233, 102.615733 with strict 50m permitted radius.",
                        "ZKTeco K50 integration designed via pluggable adapter interface (port, firmware, and pull/push protocol configured post hardware discovery).",
                        "E-Office with Electronic Signature, PKI Digital Signature, Digital Seal, and public/internal QR Verification.",
                        "Central Workflow Engine (Sequential + Parallel ALL/ANY) & Transaction-Safe Budget Reservation shared across Procurement & Expenditure.",
                        "AI Assistant (Module 17) strictly advisory-only: suggests duplicates, summaries, and anomalies; prohibited from autonomous delete/merge/approve."
                    )
                ),
                BlueprintSection(
                    "2. Non-Functional Requirements (NFRs)",
                    "Enterprise-grade SLA, bilingual UX, auditability, and security posture.",
                    listOf(
                        "Availability: >= 99.5% Cloud SLA with RPO <= 15 minutes and RTO <= 2 hours.",
                        "Performance: P95 API response < 350ms for standard queries; < 2s for executive dashboard aggregations.",
                        "Localization: 100% UI labels, validation errors, reports, and master data bilingual in Lao (Noto Sans Lao) and English.",
                        "Compliance: Immutable append-only audit trail retained >= 7 years; TLS 1.3 in transit; AES-256 encryption at rest."
                    )
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.B_BRD,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Business objectives, governance goals, KPI outcomes, and stakeholder alignment across all 5 LHSE departments.",
                "ເປົ້າໝາຍທຸລະກິດ, ຕົວຊີ້ວັດ KPI ແລະ ຄວາມຕ້ອງການຂອງຜູ້ມີສ່ວນຮ່ວມທັງ 5 ພະແນກໃນ LHSE."
            ),
            sections = listOf(
                BlueprintSection(
                    "1. Strategic Objectives for LHSE",
                    "Eliminate paper silos, manual spreadsheets, and disconnected trackers by establishing One Source of Truth.",
                    listOf(
                        "Cut document routing and executive sign-off cycle time by 60% through E-Office + Sequential/Parallel digital workflows.",
                        "Prevent 100% of budget overruns and duplicate commitments via atomic budget reservation prior to PO issuance.",
                        "Unify biometric (ZKTeco K50) and mobile/web GPS attendance into automated monthly payroll inputs.",
                        "Provide Executive Board real-time visibility into HR, Budget Utilization, Procurement Pipeline, Fleet, and Assets."
                    )
                ),
                BlueprintSection(
                    "2. Confirmed Scope Boundaries & Open Discovery Items",
                    "Explicit assumptions tracked before Phase 1 development begins.",
                    listOf(
                        "Employee Count Discovery: Previous estimates mention 103 and ~96 staff. Official count will be established via HR-verified Excel roster import.",
                        "ZKTeco K50 Discovery: Port, firmware version, and SDK/push protocol will be confirmed during on-site IT audit; adapter remains fully configurable.",
                        "Approval Authority Matrix: Thresholds (LAK tiers & signatories) are data-driven so LHSE Executive Board can approve and adjust without code changes."
                    )
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.C_ARCH,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "5-Layer Modular Enterprise Architecture (Modular Monolith with clean domain boundaries) powered by 13 Shared Business Services and 1 PostgreSQL database.",
                "ສະຖາປັດຕະຍະກຳ 5 ຊັ້ນແບບ Modular ພ້ອມ 13 ບໍລິການຫຼັກຮ່ວມກັນ ແລະ ຖານຂໍ້ມູນ PostgreSQL ດຽວ."
            ),
            sections = listOf(
                BlueprintSection(
                    "1. Five Architectural Layers",
                    "Modular Monolith chosen over premature microservices for ACID financial transactions, simpler Cloud operations, and single-source-of-truth integrity.",
                    listOf(
                        "Layer 1 — Presentation Layer: Responsive Web App (Desktop/Tablet/Mobile) + Bilingual EN/LO i18n + Role-Based Shell + SweetAlert2 feedback.",
                        "Layer 2 — Application & API Gateway Layer: REST `/api/v1`, JWT+MFA Auth Filter, Backend RBAC + Dept Scope Guard, Rate Limiter, OpenAPI Validator.",
                        "Layer 3 — Business Workflow & 13 Shared Services: Auth, User/Employee, Organization, RBAC, Workflow Engine, Document, Signature, Notification, File Storage, Audit, Budget Control, Reporting, Integration.",
                        "Layer 4 — Data Layer: Single Central PostgreSQL 16 (Primary + Streaming Replica), Redis Cache/Rate-Limit, S3-compatible Encrypted Object Storage.",
                        "Layer 5 — Security & Infrastructure Layer: WAF, TLS 1.3, Secrets Vault, Prometheus/Grafana Observability, Automated Encrypted Backups."
                    ),
                    codeBlock = """
graph TD
  UI[Presentation: Responsive Web EN/LO] --> GW[API Gateway /api/v1 + WAF + Rate Limit]
  GW --> SEC[Auth + MFA + RBAC + Dept Scope Guard]
  SEC --> MOD[19 Integrated Domain Modules]
  MOD --> SRV[13 Shared Services: Workflow, Budget, Doc/Sign, Audit, Notify]
  SRV --> PG[(Central PostgreSQL 16 - One Source of Truth)]
  SRV --> OBJ[(Encrypted Object Storage S3)]
  SRV --> INT[Integration Service: ZKTeco K50 Adapter / Email / PKI]
""".trimIndent(),
                    codeLanguage = "MERMAID"
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.D_ERD,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Unified Logical ERD across all 16 database domains connecting all 19 modules to shared master tables with zero duplicated employee, department, or workflow entities.",
                "ແຜນຜັງ ERD ທັງ 16 ກຸ່ມຂໍ້ມູນທີ່ເຊື່ອມໂຍງ 19 ໂມດູນເຂົ້າກັບຕາຕະລາງຫຼັກດຽວກັນ."
            ),
            sections = listOf(
                BlueprintSection(
                    "Cross-Module Core Entity Relationship Diagram",
                    "All 19 modules reference org_departments, hr_employees, sec_users, wf_instances, fs_files, and sec_audit_logs.",
                    listOf(
                        "org_departments (1) ---> (N) hr_employees, bdg_allocations, doc_documents, prc_requisitions, ast_assets, prj_projects",
                        "hr_employees (1) ---> (0..1) sec_users; (1) ---> (N) att_daily_records, hr_leave_requests, pay_slips, flt_bookings",
                        "wf_instances (1) ---> (N) wf_tasks; polymorphic link (module_code, entity_id) serves all approval-driven modules",
                        "bdg_allocations (1) ---> (N) bdg_reservations (1) ---> (0..1) prc_requisitions / prc_purchase_orders"
                    ),
                    codeBlock = """
erDiagram
  ORG_DEPARTMENTS ||--o{ HR_EMPLOYEES : employs
  HR_EMPLOYEES ||--o| SEC_USERS : authenticates
  ORG_DEPARTMENTS ||--o{ BDG_ALLOCATIONS : budgets
  BDG_ALLOCATIONS ||--o{ BDG_RESERVATIONS : locks
  BDG_RESERVATIONS ||--o| PRC_REQUISITIONS : funds
  HR_EMPLOYEES ||--o{ ATT_DAILY_RECORDS : logs
  DOC_DOCUMENTS ||--o{ DOC_SIGNATURES : signed_by
  WF_DEFINITIONS ||--o{ WF_INSTANCES : spawns
  WF_INSTANCES ||--o{ WF_TASKS : routes
  SEC_USERS ||--o{ SEC_AUDIT_LOGS : records
""".trimIndent(),
                    codeLanguage = "MERMAID ERD"
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.E_SCHEMA,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Production-ready PostgreSQL 16 physical schema standards: UUID PKs, soft deletes, GIST overlap exclusions, CHECK constraints, migration & 7-year retention policies.",
                "ໂຄງສ້າງ PostgreSQL 16 ຈິງ: UUID, ການລຶບແບບ Soft Delete, ກົນໄກລັອກງົບປະມານ ແລະ ແຜນ Migration."
            ),
            sections = listOf(
                BlueprintSection(
                    "Physical PostgreSQL DDL & Migration Strategy",
                    "Managed via versioned forward-only SQL migrations (Flyway / Prisma Migrate) with zero-downtime expand-contract deploys.",
                    listOf(
                        "Primary keys: UUID v4/v7 (`gen_random_uuid()`) across all tables to prevent sequential ID enumeration.",
                        "Financial Integrity: `NUMERIC(18,2)` for LAK amounts + `CHECK (reserved_amount + actual_amount <= allocated_amount)` + `SELECT ... FOR UPDATE` transactions.",
                        "Retention Strategy: Active operational records 7 years online; Audit Logs partitioned monthly and archived cold to immutable object storage for 10 years."
                    ),
                    codeBlock = physicalPostgresDdl,
                    codeLanguage = "POSTGRESQL DDL"
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.F_DICT,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Complete Data Dictionary organized across all 16 logical domains detailing columns, data types, keys, defaults, indexes, and relationships.",
                "ວັດຈະນານຸກົມຂໍ້ມູນຄົບ 16 ໂດເມນ ລະບຸຊື່ຖັນ, ປະເພດຂໍ້ມູນ, Primary/Foreign Keys ແລະ Indexes."
            ),
            sections = listOf(
                BlueprintSection(
                    "16 Logical Database Domains",
                    "Explore the interactive table-by-table Data Dictionary directly in the Database tab of this Blueprint Hub.",
                    listOf(
                        "Domains 1–4: Core & Organization, Users & Security, HR & Attendance, Payroll.",
                        "Domains 5–8: E-Office & Documents, Workflow & Approvals, Budget & Finance, Procurement.",
                        "Domains 9–12: Fleet, Meetings & Resources, Assets, Tasks & Projects.",
                        "Domains 13–16: Notifications, Files & Storage, AI & Data Quality (SUGGEST_ONLY constraint), System Admin."
                    )
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.G_API,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "RESTful JSON API architecture under `/api/v1` with unified pagination, filtering, sorting, rate limiting, RFC 7807 error envelopes, and mandatory backend RBAC + Audit interceptors.",
                "ສະຖາປັດຕະຍະກຳ REST API `/api/v1` ພ້ອມມາດຕະຖານ Pagination, Validation, Error Codes ແລະ Audit Logging."
            ),
            sections = listOf(
                BlueprintSection(
                    "API Governance Standards",
                    "Every protected endpoint passes through: TLS -> Rate Limit -> JWT/MFA Verify -> Permission Check -> Dept Scope Filter -> Input Schema Validation -> Controller -> Audit Outbox.",
                    listOf(
                        "Standard Envelope: `{ success, data, meta: { page, pageSize, total, sort }, requestId }`.",
                        "Error Envelope (RFC 7807): `{ type, title, status, errorCode, detail, fieldErrors[], traceId }`.",
                        "Rate Limiting: 10 req/min on Auth/MFA endpoints; 120 req/min per authenticated user; strict idempotency header `Idempotency-Key` on financial writes."
                    )
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.H_OPENAPI,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Reviewable OpenAPI 3.1 contract ready for Swagger UI documentation, automated contract testing, and TypeScript/Kotlin SDK generation.",
                "ຂໍ້ກຳນົດ OpenAPI 3.1 ສຳລັບສ້າງເອກະສານ Swagger ແລະ ກວດສອບສັນຍາ API."
            ),
            sections = listOf(
                BlueprintSection(
                    "OpenAPI 3.1 Specification Contract",
                    "Covers Authentication, Employee Excel Import, GPS/ZKTeco Attendance, E-Office Signature, Workflow Engine, and Budget Reservations.",
                    codeBlock = openApiSpecYaml,
                    codeLanguage = "YAML (OPENAPI 3.1)"
                )
            )
        ),
        BlueprintDeliverable(
            id = DeliverableId.I_SITEMAP,
            version = "v1.0 • Phase 0",
            executiveSummary = BiText(
                "Information architecture mapping all 19 modules into 6 clean collapsible navigation groups plus Authentication and Executive overlays.",
                "ແຜນຜັງໂຄງສ້າງໜ້າຈໍ (Sitemap) ຈັດກຸ່ມ 19 ໂມດູນ ແລະ 23 ໜ້າຈໍຫຼັກໃຫ້ເຂົ້າເຖິງງ່າຍຕາມສິດທິ."
            ),
            sections = listOf(
                BlueprintSection(
                    "Hierarchical Enterprise Sitemap",
                    "Designed for zero cognitive overload across Desktop, Tablet, and Mobile.",
                    listOf(
                        "0. Auth Flow: Login -> MFA Verification -> Role-Scoped Landing Dashboard.",
                        "1. Executive & Core: Module 01 Master Dashboard, Module 02 Organization & Cost Centers.",
                        "2. People & HR: Module 03 Employees (List + Profile + Excel Import), Module 04 Attendance (ZKTeco + GPS), Module 05 Leave/HR, Module 06 Payroll.",
                        "3. E-Office & Workflow: Module 07 E-Office Registry & Digital Signature, Module 08 Visual Workflow Designer & Approval Inbox.",
                        "4. Finance & Operations: Module 09 Budget, Module 10 Procurement, Module 11 Fleet, Module 12 Meeting Rooms, Module 13 Assets.",
                        "5. Collaboration & Intelligence: Module 14 Tasks/Projects, Module 15 Notifications (Top Bar Drawer), Module 16 Reports, Module 17 AI Data Quality.",
                        "6. Governance & Admin: Module 18 Users/RBAC/Audit Logs, Module 19 System Administration."
                    )
                )
            )
        )
    )
}
