const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const nowTs = () => new Date(Date.now() - 1000);
const futureTs = () => new Date(Date.now() + 60000);

function validWidget(uid, widgetId = "widget_exec_metrics", order = 0, isEnabled = true) {
  return {
    widgetId,
    title: "1,000x Cyber-Physical Metrics",
    subtitle: "Weekly Time-Saved, Yield & Swarm Capacity",
    category: "SUMMARY_CARDS",
    widgetType: "EXECUTIVE_METRICS",
    isEnabled,
    order,
    userId: uid,
    createdAt: nowTs(),
    updatedAt: nowTs(),
  };
}

function validSession(uid, sessionId = "sess_pixel_9", status = "ONLINE") {
  return {
    sessionId,
    userId: uid,
    deviceName: "Pixel 9 Pro",
    platform: "android",
    status,
    appVersion: "7.0",
    lastHeartbeatAt: nowTs(),
    createdAt: nowTs(),
    updatedAt: nowTs(),
  };
}

function validEvent(uid, eventId = "evt_sync_01", tsMs = 1763200000000, severity = "SYNC") {
  return {
    eventId,
    userId: uid,
    sourceSessionId: "sess_pixel_9",
    deviceLabel: "Pixel 9 Pro",
    pillarId: "sync_mesh",
    nodeName: "SyncNode-01",
    message: "Telemetry checkpoint broadcast across sessions",
    deltaImpact: "+14.2 ops/s",
    severity,
    clientTimestampMs: tsMs,
    timeLabel: "03:30:00",
    syncedAt: nowTs(),
    createdAt: nowTs(),
  };
}

function validSnapshot(uid, snapshotId = "live_kpis") {
  return {
    snapshotId,
    userId: uid,
    sourceSessionId: "sess_pixel_9",
    grossRevenue: 148200.5,
    hoursSaved: 42.6,
    swarmThroughput: 88.4,
    arenaScore: 96.2,
    activeWidgetsCount: 8,
    createdAt: nowTs(),
    updatedAt: nowTs(),
  };
}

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

test("Global default-deny: unknown top-level collection is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("other").doc("doc1").get());
  await assertFails(aliceDb.collection("other").doc("doc1").set({ foo: "bar" }));
});

test("WidgetConfigs: unauthenticated & cross-user access rejected", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).collection("widgetConfigs").doc("widget_exec_metrics").set(validWidget(BOB_UID));
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(BOB_UID).collection("widgetConfigs").get());

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobWidgetRef = aliceDb.collection("users").doc(BOB_UID).collection("widgetConfigs").doc("widget_exec_metrics");
  await assertFails(bobWidgetRef.get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("widgetConfigs").get());
  await assertFails(bobWidgetRef.set(validWidget(ALICE_UID)));
  await assertFails(bobWidgetRef.update({ isEnabled: false, updatedAt: nowTs() }));
  await assertFails(bobWidgetRef.delete());
});

test("WidgetConfigs: owner CRUD, partial updates, ordered & composite queries succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("widgetConfigs");

  await assertSucceeds(col.doc("widget_exec_metrics").set(validWidget(ALICE_UID, "widget_exec_metrics", 0, true)));
  await assertSucceeds(col.doc("widget_kpi_grid").set(validWidget(ALICE_UID, "widget_kpi_grid", 1, false)));

  // Partial toggle & reorder updates
  await assertSucceeds(col.doc("widget_exec_metrics").update({ isEnabled: false, updatedAt: nowTs() }));
  await assertSucceeds(col.doc("widget_kpi_grid").update({ order: 0, updatedAt: nowTs() }));

  // Kotlin queries: ordered+bounded and composite-indexed enabled+order
  await assertSucceeds(col.doc("widget_exec_metrics").get());
  await assertSucceeds(col.orderBy("order", "asc").limit(100).get());
  await assertSucceeds(col.where("isEnabled", "==", true).orderBy("order", "asc").limit(100).get());
  await assertSucceeds(col.doc("widget_kpi_grid").delete());
});

test("WidgetConfigs: ghost fields, invalid IDs, bounds, timestamps & immutable fields rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("widgetConfigs");

  // Missing required fields
  await assertFails(col.doc("invalid_widget").set({ widgetId: "invalid_widget", userId: ALICE_UID }));

  // Ghost / shadow field
  await assertFails(col.doc("ghost_widget").set({ ...validWidget(ALICE_UID, "ghost_widget"), admin: true }));

  // Path ID mismatch & invalid ID characters
  await assertFails(col.doc("widget_a").set(validWidget(ALICE_UID, "widget_b")));
  await assertFails(col.doc("bad.id").set(validWidget(ALICE_UID, "bad.id")));

  // Order out of bounds & future timestamp
  await assertFails(col.doc("widget_neg").set(validWidget(ALICE_UID, "widget_neg", -1)));
  await assertFails(col.doc("widget_hi").set(validWidget(ALICE_UID, "widget_hi", 101)));
  await assertFails(col.doc("widget_fut").set({ ...validWidget(ALICE_UID, "widget_fut"), updatedAt: futureTs() }));

  // Seed valid doc and verify immutable field guards on update
  await assertSucceeds(col.doc("widget_lock").set(validWidget(ALICE_UID, "widget_lock")));
  await assertFails(col.doc("widget_lock").update({ userId: BOB_UID, updatedAt: nowTs() }));
  await assertFails(col.doc("widget_lock").update({ widgetId: "renamed_lock", updatedAt: nowTs() }));
  await assertFails(col.doc("widget_lock").update({ createdAt: new Date(Date.now() - 5000), updatedAt: nowTs() }));
  await assertFails(col.doc("widget_lock").update({ extraFlag: true, updatedAt: nowTs() }));
});

test("DeviceSessions: owner CRUD, ordered & status-filtered queries; immutability, future ts & cross-user fail", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("deviceSessions").get());

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("deviceSessions");
  const ref = col.doc("sess_pixel_9");

  await assertSucceeds(ref.set(validSession(ALICE_UID)));
  await assertSucceeds(ref.update({ status: "BACKGROUND", lastHeartbeatAt: nowTs(), updatedAt: nowTs() }));
  await assertSucceeds(col.orderBy("lastHeartbeatAt", "desc").limit(10).get());
  await assertSucceeds(col.where("status", "==", "BACKGROUND").orderBy("lastHeartbeatAt", "desc").limit(10).get());

  // Invalid status, ghost field, immutable createdAt & future timestamp fail
  await assertFails(ref.update({ status: "HACKED", updatedAt: nowTs() }));
  await assertFails(ref.update({ isAdmin: true, updatedAt: nowTs() }));
  await assertFails(ref.update({ createdAt: new Date(Date.now() - 9000), updatedAt: nowTs() }));
  await assertFails(ref.update({ lastHeartbeatAt: futureTs(), updatedAt: nowTs() }));

  // Cross-user access fails
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("deviceSessions").doc("sess_pixel_9").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("deviceSessions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("deviceSessions").doc("sess_pixel_9").delete());

  await assertSucceeds(ref.delete());
});

test("TelemetryEvents: append-only, cursor pagination & severity queries; update, future ts & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("telemetryEvents");

  await assertSucceeds(col.doc("evt_sync_01").set(validEvent(ALICE_UID, "evt_sync_01", 1763200000000, "SYNC")));
  await assertSucceeds(col.doc("evt_sync_02").set(validEvent(ALICE_UID, "evt_sync_02", 1763200001000, "INFO")));

  // Future syncedAt fails
  await assertFails(col.doc("evt_future").set({ ...validEvent(ALICE_UID, "evt_future"), syncedAt: futureTs() }));

  // Append-only: client update must fail
  await assertFails(col.doc("evt_sync_01").update({ message: "Tampered message" }));

  // Stream, cursor pagination (startAfter), and composite-indexed severity filter
  await assertSucceeds(col.orderBy("clientTimestampMs", "desc").limit(30).get());
  await assertSucceeds(col.orderBy("clientTimestampMs", "desc").startAfter(1763200001000).limit(30).get());
  await assertSucceeds(col.where("severity", "==", "SYNC").orderBy("clientTimestampMs", "desc").limit(30).get());

  // Cross-user read, write & delete fail
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("telemetryEvents").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("telemetryEvents").doc("evt_sync_01").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("telemetryEvents").doc("evt_spoof").set(validEvent(BOB_UID, "evt_spoof")));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("telemetryEvents").doc("evt_sync_01").delete());

  await assertSucceeds(col.doc("evt_sync_02").delete());
});

test("TelemetrySnapshots: owner CRUD; bounds, immutability, ghost fields, future ts & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const snapRef = aliceDb.collection("users").doc(ALICE_UID).collection("telemetrySnapshots").doc("live_kpis");

  await assertSucceeds(snapRef.set(validSnapshot(ALICE_UID)));
  await assertSucceeds(
    snapRef.update({
      sourceSessionId: "sess_tablet_02",
      grossRevenue: 149500.0,
      hoursSaved: 43.1,
      swarmThroughput: 91.0,
      arenaScore: 96.8,
      activeWidgetsCount: 9,
      updatedAt: nowTs(),
    })
  );

  // Bounds, immutability, ghost field & future timestamp failures
  await assertFails(snapRef.update({ arenaScore: 150.0, updatedAt: nowTs() }));
  await assertFails(snapRef.update({ grossRevenue: -10.0, updatedAt: nowTs() }));
  await assertFails(snapRef.update({ createdAt: new Date(Date.now() - 8000), updatedAt: nowTs() }));
  await assertFails(snapRef.update({ ghostKey: 123, updatedAt: nowTs() }));
  await assertFails(snapRef.update({ updatedAt: futureTs() }));

  // Cross-user access fails
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("telemetrySnapshots").doc("live_kpis").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("telemetrySnapshots").doc("live_kpis").delete());
});
