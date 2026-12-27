(() => {
  const STORAGE_KEY = "hadirpro_admin_state_v1";
  const THEME_KEY = "hadirpro_admin_theme";
  const API_BASE = "http://localhost:8080";
  let useRemoteApi = false;

  const defaultState = () => ({
    attendance: [],
    geofences: [],
    approvals: []
  });

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? JSON.parse(raw) : defaultState();
    } catch {
      return defaultState();
    }
  }

  function saveState() {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  }

  let state = loadState();
  let pendingRejectId = null;

  const sidebar = document.getElementById("sidebar");
  const menuToggle = document.getElementById("menuToggle");
  const themeToggle = document.getElementById("themeToggle");
  const pageTitle = document.getElementById("pageTitle");
  const liveClock = document.getElementById("liveClock");
  const navItems = Array.from(document.querySelectorAll(".nav-item"));
  const views = Array.from(document.querySelectorAll(".view"));

  const viewTitles = {
    attendance: "Ringkasan Kehadiran",
    geofence: "Lokasi Geofence & Wi-Fi",
    approvals: "Persetujuan Pengajuan",
    payroll: "Ekspor Rekap Payroll"
  };

  function applyTheme(theme) {
    document.documentElement.setAttribute("data-theme", theme);
    themeToggle.textContent = theme === "dark" ? "Mode Terang" : "Mode Gelap";
    localStorage.setItem(THEME_KEY, theme);
  }

  applyTheme(localStorage.getItem(THEME_KEY) || "light");

  themeToggle.addEventListener("click", () => {
    const current = document.documentElement.getAttribute("data-theme");
    applyTheme(current === "dark" ? "light" : "dark");
  });

  menuToggle.addEventListener("click", () => {
    sidebar.classList.toggle("open");
  });

  navItems.forEach((btn) => {
    btn.addEventListener("click", () => {
      const target = btn.dataset.view;
      navItems.forEach((item) => item.classList.toggle("active", item === btn));
      views.forEach((view) => {
        const isTarget = view.id === `view-${target}`;
        view.hidden = !isTarget;
      });
      pageTitle.textContent = viewTitles[target] || "HadirPro Admin";
      sidebar.classList.remove("open");
    });
  });

  function updateClock() {
    const now = new Date();
    liveClock.textContent = now.toTimeString().slice(0, 8);
  }
  updateClock();
  setInterval(updateClock, 1000);

  function escapeHtml(text) {
    const div = document.createElement("div");
    div.textContent = text;
    return div.innerHTML;
  }

  function renderAttendance() {
    const query = document.getElementById("searchAttendance").value.trim().toLowerCase();
    const statusFilter = document.getElementById("filterStatus").value;
    const tbody = document.getElementById("attendanceTableBody");
    const emptyEl = document.getElementById("attendanceEmpty");

    document.getElementById("statTotal").textContent = String(state.attendance.length);
    document.getElementById("statOnTime").textContent = String(
      state.attendance.filter((r) => r.status === "ON_TIME").length
    );
    document.getElementById("statLate").textContent = String(
      state.attendance.filter((r) => r.status === "LATE").length
    );
    document.getElementById("statRemote").textContent = String(
      state.attendance.filter((r) => r.mode === "WFH" || r.mode === "FIELD").length
    );

    const filtered = state.attendance.filter((row) => {
      const matchesQuery =
        row.name.toLowerCase().includes(query) || row.nik.toLowerCase().includes(query);
      const matchesStatus =
        statusFilter === "ALL" ||
        (statusFilter === "REMOTE" ? row.mode === "WFH" || row.mode === "FIELD" : row.status === statusFilter);
      return matchesQuery && matchesStatus;
    });

    tbody.innerHTML = "";
    emptyEl.hidden = filtered.length > 0;

    filtered.forEach((row) => {
      const tr = document.createElement("tr");
      const badgeClass =
        row.status === "ON_TIME"
          ? "badge-success"
          : row.status === "LATE"
            ? "badge-warning"
            : "badge-info";
      const statusLabel =
        row.status === "ON_TIME"
          ? "Tepat Waktu"
          : row.status === "LATE"
            ? "Terlambat"
            : "Remote";

      tr.innerHTML = `
        <td class="tnum">${escapeHtml(row.nik)}</td>
        <td>${escapeHtml(row.name)}</td>
        <td>${escapeHtml(row.mode)}</td>
        <td class="tnum">${escapeHtml(row.clockIn)}</td>
        <td class="tnum">${escapeHtml(row.clockOut || "--:--")}</td>
        <td><span class="badge ${badgeClass}">${statusLabel}</span></td>
      `;
      tbody.appendChild(tr);
    });
  }

  function renderGeofences() {
    const list = document.getElementById("geofenceList");
    const emptyEl = document.getElementById("geofenceEmpty");
    list.innerHTML = "";
    emptyEl.hidden = state.geofences.length > 0;

    state.geofences.forEach((loc) => {
      const item = document.createElement("div");
      item.className = "list-item";
      item.innerHTML = `
        <div>
          <strong>${escapeHtml(loc.name)}</strong>
          <div class="muted-text tnum">
            Koordinat: ${loc.lat}, ${loc.lng} | Radius: ${loc.radius}m${loc.bssid ? ` | BSSID: ${escapeHtml(loc.bssid)}` : ""}
          </div>
        </div>
        <button type="button" class="btn btn-outline" data-delete-geo="${loc.id}">Hapus</button>
      `;
      item.querySelector("[data-delete-geo]").addEventListener("click", async () => {
        if (useRemoteApi) {
          await fetch(`${API_BASE}/api/v1/geofences/${loc.id}`, { method: "DELETE" }).catch(() => {});
        }
        state.geofences = state.geofences.filter((g) => g.id !== loc.id);
        saveState();
        renderGeofences();
      });
      list.appendChild(item);
    });
  }

  function renderApprovals() {
    const list = document.getElementById("approvalsList");
    const emptyEl = document.getElementById("approvalsEmpty");
    const pendingBadge = document.getElementById("pendingBadge");
    const pendingCount = state.approvals.filter((a) => a.status === "PENDING").length;

    pendingBadge.textContent = String(pendingCount);
    list.innerHTML = "";
    emptyEl.hidden = state.approvals.length > 0;

    state.approvals.forEach((item) => {
      const card = document.createElement("div");
      card.className = "list-item";
      const badgeClass =
        item.status === "APPROVED"
          ? "badge-success"
          : item.status === "REJECTED"
            ? "badge-danger"
            : "badge-warning";
      const statusText =
        item.status === "APPROVED"
          ? "Disetujui"
          : item.status === "REJECTED"
            ? "Ditolak"
            : "Menunggu";

      card.innerHTML = `
        <div>
          <strong>${escapeHtml(item.employee)}</strong> (${escapeHtml(item.type)})
          <div class="muted-text">${escapeHtml(item.date)} | ${escapeHtml(item.reason)}</div>
          ${item.note ? `<div class="muted-text">Catatan: ${escapeHtml(item.note)}</div>` : ""}
        </div>
        <div class="form-actions">
          <span class="badge ${badgeClass}">${statusText}</span>
          ${item.status === "PENDING" ? `
            <button type="button" class="btn btn-outline" data-reject="${item.id}">Tolak</button>
            <button type="button" class="btn btn-primary" data-approve="${item.id}">Setujui</button>
          ` : ""}
        </div>
      `;

      const approveBtn = card.querySelector(`[data-approve="${item.id}"]`);
      const rejectBtn = card.querySelector(`[data-reject="${item.id}"]`);
      if (approveBtn) {
        approveBtn.addEventListener("click", async () => {
          if (useRemoteApi) {
            await fetch(`${API_BASE}/api/v1/approvals/${item.id}`, {
              method: "POST",
              headers: { "Content-Type": "application/json" },
              body: JSON.stringify({ status: "APPROVED" })
            }).catch(() => {});
          }
          item.status = "APPROVED";
          saveState();
          renderApprovals();
        });
      }
      if (rejectBtn) {
        rejectBtn.addEventListener("click", () => {
          pendingRejectId = item.id;
          document.getElementById("rejectReasonInput").value = "";
          document.getElementById("rejectModal").hidden = false;
          document.getElementById("rejectReasonInput").focus();
        });
      }
      list.appendChild(card);
    });
  }

  document.getElementById("searchAttendance").addEventListener("input", renderAttendance);
  document.getElementById("filterStatus").addEventListener("change", renderAttendance);

  document.getElementById("geofenceForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const name = document.getElementById("locName").value.trim();
    const lat = Number(document.getElementById("locLat").value);
    const lng = Number(document.getElementById("locLng").value);
    const radius = Number(document.getElementById("locRadius").value);
    const bssid = document.getElementById("locBssid").value.trim();

    if (!name || Number.isNaN(lat) || Number.isNaN(lng)) return;
    let newEntry = {
      id: `geo_${Date.now()}`,
      name,
      lat,
      lng,
      radius,
      bssid
    };
    if (useRemoteApi) {
      try {
        const res = await fetch(`${API_BASE}/api/v1/geofences`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ name, latitude: lat, longitude: lng, radiusMeters: radius, bssid })
        });
        if (res.ok) {
          const created = await res.json();
          newEntry.id = created.id;
        }
      } catch {}
    }
    state.geofences.push(newEntry);
    saveState();
    e.target.reset();
    document.getElementById("locRadius").value = "150";
    renderGeofences();
  });

  const rejectModal = document.getElementById("rejectModal");
  const closeRejectModal = () => {
    rejectModal.hidden = true;
    pendingRejectId = null;
  };

  document.getElementById("cancelRejectBtn").addEventListener("click", closeRejectModal);
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape" && !rejectModal.hidden) {
      closeRejectModal();
    }
  });

  document.getElementById("rejectForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const note = document.getElementById("rejectReasonInput").value.trim();
    if (!note || !pendingRejectId) return;
    const target = state.approvals.find((a) => a.id === pendingRejectId);
    if (target) {
      if (useRemoteApi) {
        await fetch(`${API_BASE}/api/v1/approvals/${target.id}`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ status: "REJECTED", note })
        }).catch(() => {});
      }
      target.status = "REJECTED";
      target.note = note;
      saveState();
      renderApprovals();
    }
    closeRejectModal();
  });

  document.getElementById("exportCsvBtn").addEventListener("click", () => {
    const feedback = document.getElementById("exportFeedback");
    if (state.attendance.length === 0) {
      feedback.textContent = "Tidak ada data kehadiran untuk diekspor.";
      return;
    }
    const header = "NIK,Nama,Mode,Jam Masuk,Jam Pulang,Status\n";
    const rows = state.attendance
      .map((r) => `"${r.nik}","${r.name}","${r.mode}","${r.clockIn}","${r.clockOut || "--:--"}","${r.status}"`)
      .join("\n");
    const blob = new Blob([header + rows], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = `rekap_hadirpro_${new Date().toISOString().slice(0, 10)}.csv`;
    link.click();
    URL.revokeObjectURL(url);
    feedback.textContent = `Berhasil mengunduh ${state.attendance.length} baris rekap CSV.`;
  });

  document.getElementById("seedDataBtn").addEventListener("click", () => {
    state = {
      attendance: [
        { nik: "SIM-001", name: "[Simulasi] Karyawan A", mode: "WFO", clockIn: "07:55", clockOut: "17:02", status: "ON_TIME" },
        { nik: "SIM-002", name: "[Simulasi] Karyawan B", mode: "WFO", clockIn: "08:18", clockOut: "--:--", status: "LATE" },
        { nik: "SIM-003", name: "[Simulasi] Karyawan C", mode: "WFH", clockIn: "08:00", clockOut: "17:00", status: "ON_TIME" }
      ],
      geofences: [
        { id: "geo_1", name: "[Simulasi] Kantor Pusat", lat: -6.2088, lng: 106.8456, radius: 150, bssid: "00:11:22:33:44:55" }
      ],
      approvals: [
        { id: "apr_1", employee: "[Simulasi] Karyawan B", type: "Cuti", date: "2026-12-28", reason: "Keperluan keluarga", status: "PENDING" }
      ]
    };
    saveState();
    renderAll();
  });

  document.getElementById("clearDataBtn").addEventListener("click", () => {
    state = defaultState();
    saveState();
    renderAll();
  });

  function renderAll() {
    renderAttendance();
    renderGeofences();
    renderApprovals();
  }

  async function syncFromBackendIfAvailable() {
    try {
      const health = await fetch(`${API_BASE}/api/v1/health`);
      if (!health.ok) return;
      useRemoteApi = true;

      const [attRes, geoRes, aprRes] = await Promise.all([
        fetch(`${API_BASE}/api/v1/attendance`),
        fetch(`${API_BASE}/api/v1/geofences`),
        fetch(`${API_BASE}/api/v1/approvals/pending`)
      ]);

      if (attRes.ok) {
        const remoteAtt = await attRes.json();
        state.attendance = remoteAtt.map((r) => ({
          nik: r.clientTransactionId.slice(0, 8).toUpperCase(),
          name: r.type === "CLOCK_IN" ? "Clock In Android" : "Clock Out Android",
          mode: r.verificationMethod || "GPS",
          clockIn: new Date(r.timestampEpochMillis).toTimeString().slice(0, 5),
          clockOut: "--:--",
          status: "ON_TIME"
        }));
      }
      if (geoRes.ok) {
        const remoteGeo = await geoRes.json();
        state.geofences = remoteGeo.map((g) => ({
          id: g.id,
          name: g.name,
          lat: g.latitude,
          lng: g.longitude,
          radius: g.radiusMeters,
          bssid: g.bssid || ""
        }));
      }
      if (aprRes.ok) {
        state.approvals = await aprRes.json();
      }
      saveState();
      renderAll();
    } catch {
      useRemoteApi = false;
    }
  }

  renderAll();
  syncFromBackendIfAvailable();
})();
