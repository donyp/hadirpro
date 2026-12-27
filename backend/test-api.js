const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const { createServer } = require("./server");

const DATA_FILE = path.join(__dirname, "data.json");

async function runTests() {
  if (fs.existsSync(DATA_FILE)) fs.unlinkSync(DATA_FILE);

  const server = createServer();
  await new Promise((resolve) => server.listen(0, resolve));
  const { port } = server.address();
  const baseUrl = `http://127.0.0.1:${port}`;

  try {
    // 1. Health check
    const healthRes = await fetch(`${baseUrl}/api/v1/health`);
    assert.equal(healthRes.status, 200);
    const health = await healthRes.json();
    assert.equal(health.status, "ok");

    // 2. Login + Device Binding
    const loginRes = await fetch(`${baseUrl}/api/v1/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ identifier: "budi@hadirpro.id", password: "secret123", deviceId: "dev-A" })
    });
    assert.equal(loginRes.status, 200);
    const loginData = await loginRes.json();
    assert.equal(loginData.role, "EMPLOYEE");

    // 3. Device Mismatch blocked
    const mismatchRes = await fetch(`${baseUrl}/api/v1/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ identifier: "budi@hadirpro.id", password: "secret123", deviceId: "dev-B" })
    });
    assert.equal(mismatchRes.status, 403);

    // 4. Idempotent Attendance Sync
    const txPayload = {
      clientTransactionId: "11111111-1111-4111-8111-111111111111",
      type: "CLOCK_IN",
      timestampEpochMillis: Date.now(),
      latitude: -6.2088,
      longitude: 106.8456,
      verificationMethod: "GPS"
    };
    const sync1 = await fetch(`${baseUrl}/api/v1/attendance/sync`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(txPayload)
    });
    assert.equal(sync1.status, 200);

    const sync2 = await fetch(`${baseUrl}/api/v1/attendance/sync`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(txPayload)
    });
    assert.equal(sync2.status, 200);

    const listRes = await fetch(`${baseUrl}/api/v1/attendance`);
    const list = await listRes.json();
    assert.equal(list.length, 1);

    console.log("ALL_BACKEND_API_TESTS_PASSED");
  } finally {
    server.close();
    if (fs.existsSync(DATA_FILE)) fs.unlinkSync(DATA_FILE);
  }
}

runTests().catch((err) => {
  console.error(err);
  process.exit(1);
});
