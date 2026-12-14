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

test("Unauthenticated user: cannot read widget configs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("widgetConfigs").get());
});

test("Authenticated user: cannot read another user's widget configs", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).collection("widgetConfigs").doc("widget_exec_metrics").set({
      widgetId: "widget_exec_metrics",
      title: "Bob Metrics",
      subtitle: "Weekly Time-Saved",
      category: "SUMMARY_CARDS",
      widgetType: "EXECUTIVE_METRICS",
      isEnabled: true,
      order: 0,
      userId: BOB_UID,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("widgetConfigs").doc("widget_exec_metrics").get());
});

test("Authenticated user: can read and write their own widget config", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceWidgetRef = aliceDb.collection("users").doc(ALICE_UID).collection("widgetConfigs").doc("widget_exec_metrics");

  await assertSucceeds(
    aliceWidgetRef.set({
      widgetId: "widget_exec_metrics",
      title: "1,000x Cyber-Physical Metrics",
      subtitle: "Weekly Time-Saved, Yield & Swarm Capacity",
      category: "SUMMARY_CARDS",
      widgetType: "EXECUTIVE_METRICS",
      isEnabled: true,
      order: 0,
      userId: ALICE_UID,
    })
  );

  await assertSucceeds(aliceWidgetRef.get());
});

test("Authenticated user: cannot write invalid widget config", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceWidgetRef = aliceDb.collection("users").doc(ALICE_UID).collection("widgetConfigs").doc("invalid_widget");

  // Missing required fields
  await assertFails(
    aliceWidgetRef.set({
      widgetId: "invalid_widget",
      userId: ALICE_UID,
    })
  );
});

const nowTs = () => new Date(Date.now() - 1000);

test("DeviceSessions: owner can create, update heartbeat, and list; unauthenticated & cross-user fail", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("deviceSessions").get());

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceSessionRef = aliceDb.collection("users").doc(ALICE_UID).collection("deviceSessions").doc("sess_pixel_9");

  await assertSucceeds(
    aliceSessionRef.set({
      sessionId: "sess_pixel_9",
      userId: ALICE_UID,
      deviceName: "Pixel 9 Pro",
      platform: "android",
      status: "ONLINE",
      appVersion: "1.0",
      lastHeartbeatAt: nowTs(),
      createdAt: nowTs(),
      updatedAt: nowTs(),
    })
  );

  // Valid partial update of heartbeat + status
  await assertSucceeds(
    aliceSessionRef.update({
      status: "BACKGROUND",
      lastHeartbeatAt: nowTs(),
      updatedAt: nowTs(),
    })
  );

  // Ghost field & invalid status must fail
  await assertFails(
    aliceSessionRef.update({
      status: "HACKED",
      updatedAt: nowTs(),
    })
  );
  await assertFails(
    aliceSessionRef.update({
      isAdmin: true,
      updatedAt: nowTs(),
    })
  );

  // Cross-user access must fail
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("deviceSessions").doc("sess_pixel_9").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("deviceSessions").get());
});

test("TelemetryEvents: owner can create and list immutable telemetry events; update & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceEventRef = aliceDb.collection("users").doc(ALICE_UID).collection("telemetryEvents").doc("evt_sync_01");

  await assertSucceeds(
    aliceEventRef.set({
      eventId: "evt_sync_01",
      userId: ALICE_UID,
      sourceSessionId: "sess_pixel_9",
      deviceLabel: "Pixel 9 Pro",
      pillarId: "sync_mesh",
      nodeName: "SyncNode-01",
      message: "Telemetry checkpoint broadcast across sessions",
      deltaImpact: "+14.2 ops/s",
      severity: "SYNC",
      clientTimestampMs: 1763200000000,
      timeLabel: "03:30:00",
      syncedAt: nowTs(),
      createdAt: nowTs(),
    })
  );

  // Telemetry events are append-only: client update must fail
  await assertFails(
    aliceEventRef.update({
      message: "Tampered message",
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("telemetryEvents").get());

  // Cross-user read & write fail
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("telemetryEvents").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("telemetryEvents").doc("evt_spoof").set({
      eventId: "evt_spoof",
      userId: BOB_UID,
      sourceSessionId: "sess_bob",
      deviceLabel: "Bob Phone",
      pillarId: "spoof",
      nodeName: "Spoof",
      message: "Spoofed event",
      deltaImpact: "0",
      severity: "INFO",
      clientTimestampMs: 1763200000000,
      timeLabel: "03:30:00",
      syncedAt: nowTs(),
      createdAt: nowTs(),
    })
  );
});

test("TelemetrySnapshots: owner can create and update live KPI snapshots; invalid bounds & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const snapRef = aliceDb.collection("users").doc(ALICE_UID).collection("telemetrySnapshots").doc("live_kpis");

  await assertSucceeds(
    snapRef.set({
      snapshotId: "live_kpis",
      userId: ALICE_UID,
      sourceSessionId: "sess_pixel_9",
      grossRevenue: 148200.5,
      hoursSaved: 42.6,
      swarmThroughput: 88.4,
      arenaScore: 96.2,
      activeWidgetsCount: 8,
      createdAt: nowTs(),
      updatedAt: nowTs(),
    })
  );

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

  // ArenaScore out of bounds (>100) must fail
  await assertFails(
    snapRef.update({
      arenaScore: 150.0,
      updatedAt: nowTs(),
    })
  );

  // Cross-user access fails
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("telemetrySnapshots").doc("live_kpis").get());
});
