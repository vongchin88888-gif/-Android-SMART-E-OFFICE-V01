const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_lhse_001";
const BOB_UID = "bob_lhse_002";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

// 1. User Workspace Profile Tests
test("UserWorkspaceProfile: unauthenticated denied; owner CRUD & partial updates succeed; cross-user & shadow fields denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const validProfile = {
    userId: ALICE_UID,
    displayName: "Dr. Bounmy Sengsavang",
    email: "bounmy@lhse.gov.la",
    roleId: "EXECUTIVE",
    departmentCode: "EXEC",
    languageCode: "LO",
    darkMode: false,
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated blocked
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());

  // Valid owner create succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update on allowed keys succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleId: "FINANCE_OFFICER",
      departmentCode: "FIN-BDG",
      languageCode: "EN",
      darkMode: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject shadow field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt tamper
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      darkMode: false,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      languageCode: "EN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Listing /users collection is blocked
  await assertFails(aliceDb.collection("users").get());
});

// 2. Append-Only Immutable Audit Logs Tests
test("CloudAuditLogEntry: owner can append & list; update/delete & cross-user strictly denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  const auditPayload = {
    userId: ALICE_UID,
    actor: "Dr. Bounmy Sengsavang",
    role: "EXECUTIVE",
    action: "BLUEPRINT_PDF_EXPORTED",
    target: "LHSE_Phase0_Deliverable_C.pdf",
    scopeCheck: "Backend RBAC Enforced",
    createdAt: ts,
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("auditLogs").doc("aud_001").set(auditPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("auditLogs").get()
  );

  // Immutable: owner cannot modify or delete audit logs
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("auditLogs").doc("aud_001").update({
      action: "TAMPERED",
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("auditLogs").doc("aud_001").delete()
  );

  // Reject @DocumentId `id` field in payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("auditLogs").doc("aud_002").set({
      id: "aud_002",
      ...auditPayload,
    })
  );

  // Cross-user blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("auditLogs").get());
});

// 3. Approval Workflow Records + Terminal State Lock Tests
test("CloudApprovalRecord: owner create/decide succeeds; terminal Approved state locked against mutation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const approvalPayload = {
    userId: ALICE_UID,
    refCode: "PR-2026-0194",
    moduleName: "Procurement",
    title: "Enterprise Cloud Server Upgrade",
    requester: "Phouthone Inthavong",
    departmentCode: "OPS-IT",
    amountMlak: 420.0,
    status: "Pending",
    createdAt: ts,
    updatedAt: ts,
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("approvals").doc("apr_001").set(approvalPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("approvals").get()
  );

  // Transition Pending -> Approved with decisionComment succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("approvals").doc("apr_001").update({
      status: "Approved",
      decisionComment: "Approved per Q4 CAPEX allocation",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: once Approved, cannot change status again
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("approvals").doc("apr_001").update({
      status: "Rejected",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("approvals").doc("apr_001").get()
  );
});

// 4. Enterprise Tasks CRUD Tests
test("CloudEnterpriseTask: owner create, partial update, list, delete succeed; invalid priority & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const taskPayload = {
    userId: ALICE_UID,
    title: "Verify Q4 Consolidated Treasury Reconciliation",
    departmentCode: "FIN-BDG",
    assigneeName: "Sengdao Keomany",
    dueDate: "15 Dec 2026",
    priority: "High",
    status: "Open",
    createdAt: ts,
    updatedAt: ts,
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("tsk_001").set(taskPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );

  // Partial update status -> Completed succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("tsk_001").update({
      status: "Completed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid priority enum rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("tsk_001").update({
      priority: "URGENT_INVALID",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user delete blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tasks").doc("tsk_001").delete()
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("tsk_001").delete()
  );
});

// 5. All 19 Enterprise Modules Cloud State Tests
test("CloudModuleState: valid module keys M01-M19 CRUD & monotonic revision succeed; invalid module key, rollback & cross-user fail", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const m03Payload = {
    userId: ALICE_UID,
    moduleKey: "M03_FIN_MGMT",
    moduleNumber: 3,
    moduleTitle: "Financial Management & Budgeting",
    recordCount: 14,
    lastAction: "CAPEX_PROPOSAL_SUBMITTED",
    revision: 1,
    payloadJson: "{\"cashFlowScenario\":\"Base Case\",\"capexCount\":4}",
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated blocked
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("modules").doc("M03_FIN_MGMT").set(m03Payload)
  );

  // Valid module create & list succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M03_FIN_MGMT").set(m03Payload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").get()
  );

  // Partial update with incremented revision succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M03_FIN_MGMT").update({
      recordCount: 15,
      lastAction: "OPEX_SUPPLEMENT_APPROVED",
      revision: 2,
      payloadJson: "{\"cashFlowScenario\":\"Conservative\",\"capexCount\":5}",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Revision rollback blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M03_FIN_MGMT").update({
      revision: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Unlisted moduleKey (M99_FAKE) rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M99_FAKE").set({
      ...m03Payload,
      moduleKey: "M99_FAKE",
    })
  );

  // Cross-user read & write blocked; owner delete blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("modules").doc("M03_FIN_MGMT").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M03_FIN_MGMT").delete()
  );
});

// 6. Phase 0 Blueprint Deliverables (A-R) Tests
test("CloudBlueprintDeliverable: valid A-R deliverable create/review/export succeed; invalid code, export rollback & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const blueprintPayload = {
    userId: ALICE_UID,
    deliverableCode: "C",
    titleEn: "System Architecture",
    titleLo: "ສະຖາປັດຕະຍະກຳລະບົບ",
    category: "Architecture",
    version: "v1.0-Phase0",
    reviewStatus: "Draft",
    bookmarked: false,
    signOffNotes: "",
    exportCount: 0,
    sectionCount: 4,
    createdAt: ts,
    updatedAt: ts,
  };

  // Valid create & list succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("blueprints").doc("C").set(blueprintPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("blueprints").get()
  );

  // Update review status, bookmark, sign-off notes, exportCount, and lastExportSha256 succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("blueprints").doc("C").update({
      reviewStatus: "Approved",
      bookmarked: true,
      signOffNotes: "Approved by LHSE Enterprise Architecture Board",
      exportCount: 1,
      lastExportSha256: "9a7e4f2c1b0d",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Decrementing exportCount rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("blueprints").doc("C").update({
      exportCount: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid deliverable code "Z" rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("blueprints").doc("Z").set({
      ...blueprintPayload,
      deliverableCode: "Z",
    })
  );

  // Cross-user read & owner delete blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("blueprints").doc("C").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("blueprints").doc("C").delete()
  );
});

// 7. Automated Daily Backup Schedule & Data Retention Policy Tests
test("CloudBackupRetentionPolicy: singleton 'default' CRUD succeeds; invalid docId, out-of-range hour, shadow fields, delete & cross-user fail", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const policyPayload = {
    userId: ALICE_UID,
    dailyBackupEnabled: true,
    scheduleHour: 2,
    scheduleMinute: 0,
    wifiOnly: true,
    includeBlueprints: true,
    backupRetentionDays: 30,
    maxSnapshotsRetained: 30,
    auditLogRetentionDays: 365,
    approvalRetentionDays: 365,
    taskRetentionDays: 180,
    autoPurgeExpired: true,
    legalHoldEnabled: false,
    complianceTier: "ENTERPRISE_365D",
    lastPurgeSummary: "Initial policy provisioned",
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated blocked
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("backupPolicy").doc("default").set(policyPayload)
  );

  // Valid singleton create & get succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backupPolicy").doc("default").set(policyPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backupPolicy").doc("default").get()
  );

  // Partial update on schedule & legalHoldEnabled succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backupPolicy").doc("default").update({
      scheduleHour: 4,
      scheduleMinute: 30,
      backupRetentionDays: 90,
      legalHoldEnabled: true,
      complianceTier: "SOVEREIGN_7YR",
      lastBackupRunAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-singleton policyId rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("backupPolicy").doc("custom").set(policyPayload)
  );

  // Invalid scheduleHour (> 23) rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("backupPolicy").doc("default").update({
      scheduleHour: 25,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & owner delete blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("backupPolicy").doc("default").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("backupPolicy").doc("default").delete()
  );
});

// 8. Cloud Backup Snapshots Vault & Server-Enforced Legal Hold Tests
test("CloudBackupSnapshot: owner create/verify/legal-hold succeed; tampering checksum, deleting held snapshot & cross-user fail", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const snapshotPayload = {
    userId: ALICE_UID,
    triggerType: "SCHEDULED_DAILY",
    status: "COMPLETED",
    moduleCount: 19,
    blueprintCount: 18,
    totalRecords: 312,
    payloadSizeBytes: 18420,
    checksumSha256: "a1b2c3d4e5f60718293a4b5c6d7e8f90",
    retentionDays: 30,
    expiresAtEpochMs: Date.now() + 30 * 86400000,
    legalHold: true,
    manifestJson: "{\"modules\":19,\"blueprints\":18}",
    notes: "Automated 02:00 daily cloud backup",
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated blocked
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("backups").doc("bkp_20261210_0200").set(snapshotPayload)
  );

  // Owner create & list succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("bkp_20261210_0200").set(snapshotPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").get()
  );

  // Verify status update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("bkp_20261210_0200").update({
      status: "VERIFIED",
      notes: "SHA-256 checksum verified",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Tampering immutable checksumSha256 blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("bkp_20261210_0200").update({
      checksumSha256: "ffffffffffffffff",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Server-enforced Legal Hold: deleting while legalHold == true MUST FAIL
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("bkp_20261210_0200").delete()
  );

  // Release legalHold -> then delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("bkp_20261210_0200").update({
      legalHold: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("backups").doc("bkp_20261210_0200").delete()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("bkp_20261210_0200").delete()
  );
});

// 9. Firestore RBAC Security Rules Policy & Server-Side Executive vs Staff Module Enforcement
test("CloudRbacSecurityPolicy & Module RBAC: Executive allowed on all 19 modules; Staff blocked from Executive-only modules & policy edits; Auditor read-only", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "vongchin88888@gmail.com",
    email_verified: false,
  }).firestore();
  const verifiedAdminDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "vongchin88888@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 5000);

  // Seed Executive profile for Alice
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Dr. Bounmy Sengsavang",
      email: "bounmy@lhse.gov.la",
      roleId: "EXECUTIVE",
      departmentCode: "EXEC",
      languageCode: "EN",
      darkMode: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  const policyPayload = {
    userId: ALICE_UID,
    enforceRoleRestrictions: true,
    strictExecutiveWriteOnly: false,
    requireMfaForSensitiveModules: true,
    allowStaffExportReports: false,
    executiveOnlyModules: ["M01_EXEC_GOV", "M03_FIN_MGMT", "M06_PAYROLL", "M09_BUDGET_HSE"],
    staffReadableModules: ["M04_ATTENDANCE", "M05_LEAVE_HR", "M07_EOFFICE", "M12_MEETINGS_LEGAL"],
    staffWritableModules: ["M04_ATTENDANCE", "M05_LEAVE_HR"],
    rulesRevision: 1,
    policyNotes: "LHSE Sovereign Executive Governance Baseline",
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated & invalid configId blocked
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("securityConfig").doc("rbac_policy").set(policyPayload)
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("securityConfig").doc("other_doc").set(policyPayload)
  );

  // Executive creates singleton rbac_policy
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("securityConfig").doc("rbac_policy").set(policyPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("securityConfig").doc("rbac_policy").get()
  );

  // Executive CAN create/read/update Executive-only M06_PAYROLL and Staff M04_ATTENDANCE
  const payrollDoc = {
    userId: ALICE_UID,
    moduleKey: "M06_PAYROLL",
    moduleNumber: 6,
    moduleTitle: "Payroll",
    recordCount: 28,
    lastAction: "EXEC_PAYROLL_SYNC",
    revision: 1,
    payloadJson: "{\"cycle\":\"Dec-2026\"}",
    createdAt: ts,
    updatedAt: ts,
  };
  const attendanceDoc = {
    userId: ALICE_UID,
    moduleKey: "M04_ATTENDANCE",
    moduleNumber: 4,
    moduleTitle: "Attendance",
    recordCount: 45,
    lastAction: "ATTENDANCE_CHECK_IN",
    revision: 1,
    payloadJson: "{\"gps\":\"17.9672,102.6157\"}",
    createdAt: ts,
    updatedAt: ts,
  };
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M06_PAYROLL").set(payrollDoc)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M04_ATTENDANCE").set(attendanceDoc)
  );

  // Switch Alice to Staff (EMPLOYEE) role
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleId: "EMPLOYEE",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Staff MUST be denied reading & updating Executive-only M06_PAYROLL
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M06_PAYROLL").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M06_PAYROLL").update({
      revision: 2,
      lastAction: "STAFF_TAMPER",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Staff MUST still be allowed reading & updating permitted M04_ATTENDANCE
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M04_ATTENDANCE").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M04_ATTENDANCE").update({
      revision: 2,
      lastAction: "STAFF_GPS_PUNCH",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Staff MUST be denied modifying rbac_policy (even with spoofed unverified admin email!)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("securityConfig").doc("rbac_policy").update({
      enforceRoleRestrictions: false,
      rulesRevision: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    spoofedAdminDb.collection("users").doc(ALICE_UID).collection("securityConfig").doc("rbac_policy").update({
      enforceRoleRestrictions: false,
      rulesRevision: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Verified bootstrapped admin email CAN update rbac_policy safely
  await assertSucceeds(
    verifiedAdminDb.collection("users").doc(ALICE_UID).collection("securityConfig").doc("rbac_policy").update({
      policyNotes: "Updated by verified enterprise admin",
      rulesRevision: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Switch Alice to AUDITOR: can READ M06_PAYROLL, but DENIED writing M06_PAYROLL
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleId: "AUDITOR",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M06_PAYROLL").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M06_PAYROLL").update({
      revision: 2,
      lastAction: "AUDITOR_WRITE_DENIED",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Cross-user access & deletion blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("securityConfig").doc("rbac_policy").get()
  );
  await assertFails(
    verifiedAdminDb.collection("users").doc(ALICE_UID).collection("securityConfig").doc("rbac_policy").delete()
  );
});

// 10. Managed Enterprise User Permissions Directory Tests
test("CloudUserPermission: Executive manages user permissions CRUD; Staff & cross-user writes strictly denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Seed Executive profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Dr. Bounmy Sengsavang",
      email: "bounmy@lhse.gov.la",
      roleId: "EXECUTIVE",
      departmentCode: "EXEC",
      languageCode: "EN",
      darkMode: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  const memberPayload = {
    userId: ALICE_UID,
    memberEmail: "anousone@lhse.gov.la",
    memberName: "Anousone Phengsavat",
    roleId: "EMPLOYEE",
    roleTier: "STAFF",
    departmentCode: "OPS-IT",
    allowedModules: ["M04_ATTENDANCE", "M05_LEAVE_HR", "M07_EOFFICE"],
    canApprove: false,
    canExportReports: false,
    activeStatus: "ACTIVE",
    assignedBy: "Dr. Bounmy Sengsavang",
    createdAt: ts,
    updatedAt: ts,
  };

  // Executive creates, lists, and updates user permission
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPermissions").doc("usr_anousone").set(memberPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPermissions").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPermissions").doc("usr_anousone").update({
      roleId: "FINANCE_OFFICER",
      roleTier: "OFFICER",
      allowedModules: ["M03_FIN_MGMT", "M04_ATTENDANCE", "M09_BUDGET_HSE"],
      canApprove: true,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Reject invalid module key injection in allowedModules
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPermissions").doc("usr_anousone").update({
      allowedModules: ["M99_HACK"],
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Switch Alice to EMPLOYEE -> cannot create, update, or delete userPermissions
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleId: "EMPLOYEE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPermissions").doc("usr_anousone").update({
      roleId: "SUPER_ADMIN",
      roleTier: "EXECUTIVE_ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPermissions").doc("usr_anousone").delete()
  );

  // Cross-user read blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("userPermissions").get()
  );

  // Switch back to EXECUTIVE -> delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleId: "EXECUTIVE",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPermissions").doc("usr_anousone").delete()
  );
});

// 11. Interactive Visual RBAC Matrix Overrides (roleModuleMatrix) Direct Firestore Rules Enforcement
test("CloudRbacSecurityPolicy roleModuleMatrix: per-role per-module cells enforce READ/RW/DENY directly in Firestore rules; invalid values rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Seed Executive profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Dr. Bounmy Sengsavang",
      email: "bounmy@lhse.gov.la",
      roleId: "EXECUTIVE",
      departmentCode: "EXEC",
      languageCode: "EN",
      darkMode: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Seed rbac_policy with explicit Role x Module matrix overrides
  const policyWithMatrix = {
    userId: ALICE_UID,
    enforceRoleRestrictions: true,
    strictExecutiveWriteOnly: false,
    requireMfaForSensitiveModules: true,
    allowStaffExportReports: false,
    executiveOnlyModules: ["M01_EXEC_GOV", "M06_PAYROLL"],
    staffReadableModules: ["M04_ATTENDANCE", "M05_LEAVE_HR"],
    staffWritableModules: ["M04_ATTENDANCE"],
    roleModuleMatrix: {
      "EMPLOYEE__M06_PAYROLL": "READ",
      "EMPLOYEE__M04_ATTENDANCE": "DENY",
      "FINANCE_OFFICER__M13_ASSETS_ERM": "RW",
      "AUDITOR__M19_SMART_IOT": "DENY",
      "EXECUTIVE__M14_TASKS_CYBER": "READ",
    },
    rulesRevision: 3,
    policyNotes: "Visual RBAC Matrix Editor direct Firestore policy",
    createdAt: ts,
    updatedAt: ts,
  };
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("securityConfig").doc("rbac_policy").set(policyWithMatrix)
  );

  // Reject invalid matrix permission code ("ADMIN" not in ['DENY','READ','RW'])
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("securityConfig").doc("rbac_policy").update({
      roleModuleMatrix: {
        "EMPLOYEE__M06_PAYROLL": "ADMIN",
      },
      rulesRevision: 4,
      updatedAt: new Date(Date.now() - 4000),
    })
  );

  // Seed module docs as SUPER_ADMIN (always immune to matrix lockout)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleId: "SUPER_ADMIN",
      updatedAt: new Date(Date.now() - 3500),
    })
  );
  const makeModuleDoc = (key, num, title) => ({
    userId: ALICE_UID,
    moduleKey: key,
    moduleNumber: num,
    moduleTitle: title,
    recordCount: 12,
    lastAction: "SEED",
    revision: 1,
    payloadJson: "{\"ok\":true}",
    createdAt: ts,
    updatedAt: ts,
  });
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M06_PAYROLL").set(makeModuleDoc("M06_PAYROLL", 6, "Payroll"))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M04_ATTENDANCE").set(makeModuleDoc("M04_ATTENDANCE", 4, "Attendance"))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M13_ASSETS_ERM").set(makeModuleDoc("M13_ASSETS_ERM", 13, "Assets"))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M14_TASKS_CYBER").set(makeModuleDoc("M14_TASKS_CYBER", 14, "Tasks"))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M19_SMART_IOT").set(makeModuleDoc("M19_SMART_IOT", 19, "IoT"))
  );

  // Test EMPLOYEE overrides:
  // 1) EMPLOYEE__M06_PAYROLL = READ -> can get M06_PAYROLL even though it's in executiveOnlyModules, but CANNOT update!
  // 2) EMPLOYEE__M04_ATTENDANCE = DENY -> CANNOT get M04_ATTENDANCE even though it's in staffWritableModules!
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleId: "EMPLOYEE",
      updatedAt: new Date(Date.now() - 2500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M06_PAYROLL").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M06_PAYROLL").update({
      revision: 2,
      lastAction: "STAFF_WRITE_BLOCKED",
      updatedAt: new Date(Date.now() - 2000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M04_ATTENDANCE").get()
  );

  // Test FINANCE_OFFICER override: FINANCE_OFFICER__M13_ASSETS_ERM = RW -> CAN read & write M13_ASSETS_ERM!
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleId: "FINANCE_OFFICER",
      updatedAt: new Date(Date.now() - 1800),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M13_ASSETS_ERM").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M13_ASSETS_ERM").update({
      revision: 2,
      lastAction: "FIN_OFFICER_MATRIX_RW",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Test AUDITOR override: AUDITOR__M19_SMART_IOT = DENY -> blocked from reading M19!
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleId: "AUDITOR",
      updatedAt: new Date(Date.now() - 1200),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M19_SMART_IOT").get()
  );

  // Test EXECUTIVE override: EXECUTIVE__M14_TASKS_CYBER = READ -> can get M14, denied write on M14!
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      roleId: "EXECUTIVE",
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M14_TASKS_CYBER").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("modules").doc("M14_TASKS_CYBER").update({
      revision: 2,
      lastAction: "EXEC_MATRIX_READONLY_BLOCKED",
      updatedAt: new Date(Date.now() - 600),
    })
  );
});



