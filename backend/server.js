const http = require("node:http");
const fs = require("node:fs");
const path = require("node:path");
const crypto = require("node:crypto");

const PORT = Number(process.env.PORT || 8080);
const DATA_FILE = path.join(__dirname, "data.json");

function loadData() {
  try {
    if (!fs.existsSync(DATA_FILE)) {
      const initial = { users: {}, attendance: [], geofences: [], approvals: [] };
      fs.writeFileSync(DATA_FILE, JSON.stringify(initial, null, 2));
      return initial;
    }
    return JSON.parse(fs.readFileSync(DATA_FILE, "utf8"));
  } catch {
    return { users: {}, attendance: [], geofences: [], approvals: [] };
  }
}

function saveData(data) {
  fs.writeFileSync(DATA_FILE, JSON.stringify(data, null, 2));
}

function sendJson(res, statusCode, payload) {
  const body = JSON.stringify(payload);
  res.writeHead(statusCode, {
    "Content-Type": "application/json; charset=utf-8",
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Methods": "GET, POST, DELETE, OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type, Authorization",
    "Date": new Date().toUTCString()
  });
  res.end(body);
}

function readBody(req) {
  return new Promise((resolve, reject) => {
    let raw = "";
    req.on("data", (chunk) => {
      raw += chunk;
      if (raw.length > 1_000_000) {
        reject(new Error("Payload terlalu besar"));
      }
    });
    req.on("end", () => {
      if (!raw) return resolve({});
      try {
        resolve(JSON.parse(raw));
      } catch {
        reject(new Error("Format JSON tidak valid"));
      }
    });
    req.on("error", reject);
  });
}

function createServer() {
  return http.createServer(async (req, res) => {
    if (req.method === "OPTIONS") {
      res.writeHead(204, {
        "Access-Control-Allow-Origin": "*",
        "Access-Control-Allow-Methods": "GET, POST, DELETE, OPTIONS",
        "Access-Control-Allow-Headers": "Content-Type, Authorization"
      });
      res.end();
      return;
    }

    const url = new URL(req.url, `http://${req.headers.host || "localhost"}`);
    const pathname = url.pathname;
    const data = loadData();

    try {
      if (req.method === "GET" && pathname === "/api/v1/health") {
        return sendJson(res, 200, { status: "ok", serverTime: new Date().toISOString() });
      }

      if (req.method === "POST" && pathname === "/api/v1/auth/login") {
        const body = await readBody(req);
        const { identifier, password, deviceId } = body;
        if (!identifier || !password || String(password).length < 6 || !deviceId) {
          return sendJson(res, 400, { error: "Identifier, password (>= 6 karakter), dan deviceId wajib diisi" });
        }

        const key = String(identifier).trim().toLowerCase();
        const existing = data.users[key];
        if (existing && existing.boundDeviceId && existing.boundDeviceId !== deviceId) {
          return sendJson(res, 403, {
            error: "DEVICE_MISMATCH",
            message: "Akun sudah terikat pada perangkat lain. Ajukan reset perangkat ke HRD."
          });
        }

        const role = key.includes("manager") ? "MANAGER" : "EMPLOYEE";
        const user = existing || {
          userId: `usr_${crypto.createHash("sha1").update(key).digest("hex").slice(0, 8)}`,
          employeeCode: key.toUpperCase(),
          fullName: key.split("@")[0],
          department: "Divisi Operasional",
          role,
          boundDeviceId: deviceId
        };
        data.users[key] = user;
        saveData(data);

        return sendJson(res, 200, {
          accessToken: crypto.randomBytes(24).toString("hex"),
          refreshToken: crypto.randomBytes(24).toString("hex"),
          ...user
        });
      }

      if (req.method === "POST" && pathname === "/api/v1/attendance/sync") {
        const body = await readBody(req);
        if (!body.clientTransactionId || !body.type) {
          return sendJson(res, 400, { error: "clientTransactionId dan type wajib diisi" });
        }

        const exists = data.attendance.some(
          (item) => item.clientTransactionId === body.clientTransactionId
        );
        if (!exists) {
          data.attendance.unshift({
            ...body,
            syncedAtEpochMillis: Date.now()
          });
          saveData(data);
        }
        return sendJson(res, 200, { status: "SYNCED", clientTransactionId: body.clientTransactionId });
      }

      if (req.method === "GET" && pathname === "/api/v1/attendance") {
        return sendJson(res, 200, data.attendance);
      }

      if (req.method === "GET" && pathname === "/api/v1/geofences") {
        return sendJson(res, 200, data.geofences);
      }

      if (req.method === "POST" && pathname === "/api/v1/geofences") {
        const body = await readBody(req);
        if (!body.name || typeof body.latitude !== "number" || typeof body.longitude !== "number") {
          return sendJson(res, 400, { error: "name, latitude, dan longitude wajib diisi" });
        }
        const entry = {
          id: `geo_${Date.now()}`,
          name: body.name,
          latitude: body.latitude,
          longitude: body.longitude,
          radiusMeters: Number(body.radiusMeters || 150),
          bssid: body.bssid || ""
        };
        data.geofences.push(entry);
        saveData(data);
        return sendJson(res, 201, entry);
      }

      if (req.method === "DELETE" && pathname.startsWith("/api/v1/geofences/")) {
        const id = pathname.split("/").pop();
        data.geofences = data.geofences.filter((g) => g.id !== id);
        saveData(data);
        return sendJson(res, 200, { deleted: id });
      }

      if (req.method === "GET" && pathname === "/api/v1/approvals/pending") {
        return sendJson(res, 200, data.approvals.filter((a) => a.status === "PENDING"));
      }

      if (req.method === "POST" && pathname === "/api/v1/approvals") {
        const body = await readBody(req);
        if (!body.employee || !body.type || !body.reason) {
          return sendJson(res, 400, { error: "employee, type, dan reason wajib diisi" });
        }
        const entry = {
          id: `apr_${Date.now()}`,
          employee: body.employee,
          type: body.type,
          date: body.date || new Date().toISOString().slice(0, 10),
          reason: body.reason,
          status: "PENDING"
        };
        data.approvals.unshift(entry);
        saveData(data);
        return sendJson(res, 201, entry);
      }

      if (req.method === "POST" && pathname.startsWith("/api/v1/approvals/")) {
        const id = pathname.split("/").pop();
        const body = await readBody(req);
        const target = data.approvals.find((a) => a.id === id);
        if (!target) {
          return sendJson(res, 404, { error: "Pengajuan tidak ditemukan" });
        }
        if (body.status !== "APPROVED" && body.status !== "REJECTED") {
          return sendJson(res, 400, { error: "Status harus APPROVED atau REJECTED" });
        }
        target.status = body.status;
        if (body.note) target.note = body.note;
        saveData(data);
        return sendJson(res, 200, target);
      }

      return sendJson(res, 404, { error: "Endpoint tidak ditemukan" });
    } catch (err) {
      return sendJson(res, 400, { error: err.message || "Bad Request" });
    }
  });
}

if (require.main === module) {
  const server = createServer();
  server.listen(PORT, () => {
    console.log(`HadirPro Backend berjalan di http://localhost:${PORT}`);
  });
}

module.exports = { createServer };
