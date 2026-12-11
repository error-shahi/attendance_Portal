const API_BASE =
  window.location.hostname === "localhost" ||
  window.location.hostname === "127.0.0.1"
    ? "http://localhost:8080/api/attendance"
    : "https://bcet-cse-attendance-api.onrender.com/api/attendance";

const ROSTER_CACHE_PREFIX = "bcet_cse_roster_v1_";

let currentSubject = "";
let currentSection = "";
let students = [];
let presentSet = new Set();
let activeStudentLogs = {};
let currentCalDate = new Date();
let allMarked = false;

const welcomeStep = document.getElementById("welcomeStep");
const sectionStep = document.getElementById("sectionStep");
const attendanceStep = document.getElementById("attendanceStep");

// Custom Single-Arrow Date Picker Elements
const dateInput = document.getElementById("attendanceDate");
const formattedDateDisplay = document.getElementById("formattedDateDisplay");
const dateArrowBtn = document.getElementById("dateArrowBtn");
const customDatePopover = document.getElementById("customDatePopover");
const cdpMonthYear = document.getElementById("cdpMonthYear");
const cdpDaysGrid = document.getElementById("cdpDaysGrid");
const cdpPrevMonth = document.getElementById("cdpPrevMonth");
const cdpNextMonth = document.getElementById("cdpNextMonth");

function getTodayLocalISO() {
  const now = new Date();
  const offsetMs = now.getTimezoneOffset() * 60000;
  return new Date(now.getTime() - offsetMs).toISOString().split("T")[0];
}

function formatDisplayDate(iso) {
  const [y, m, d] = iso.split("-");
  return `${d}/${m}/${y}`;
}

const todayISO = getTodayLocalISO();
let selectedISO = todayISO;
let pickerViewDate = new Date();

function setSelectedDate(iso) {
  if (iso > getTodayLocalISO()) return;
  selectedISO = iso;
  dateInput.value = iso;
  formattedDateDisplay.textContent = formatDisplayDate(iso);
  renderCustomDatePicker();
  syncSavedAttendance();
}

function renderCustomDatePicker() {
  const latestToday = getTodayLocalISO();
  const year = pickerViewDate.getFullYear();
  const month = pickerViewDate.getMonth();

  cdpMonthYear.textContent = pickerViewDate.toLocaleString("default", {
    month: "long",
    year: "numeric",
  });

  const now = new Date();
  const isCurrentOrFutureMonth =
    year > now.getFullYear() ||
    (year === now.getFullYear() && month >= now.getMonth());
  cdpNextMonth.disabled = isCurrentOrFutureMonth;
  cdpNextMonth.style.opacity = isCurrentOrFutureMonth ? "0.3" : "1";

  const firstDay = new Date(year, month, 1).getDay();
  const daysInMonth = new Date(year, month + 1, 0).getDate();
  cdpDaysGrid.innerHTML = "";

  for (let i = 0; i < firstDay; i++) {
    cdpDaysGrid.appendChild(document.createElement("div"));
  }

  for (let day = 1; day <= daysInMonth; day++) {
    const iso = `${year}-${String(month + 1).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
    const isFuture = iso > latestToday;
    const btn = document.createElement("button");
    btn.type = "button";
    btn.textContent = day;
    btn.className = "cdp-day";

    if (isFuture) {
      btn.classList.add("disabled");
      btn.disabled = true;
    } else {
      if (iso === selectedISO) btn.classList.add("selected");
      btn.addEventListener("click", () => {
        setSelectedDate(iso);
        customDatePopover.classList.add("hidden");
      });
    }
    cdpDaysGrid.appendChild(btn);
  }
}

dateArrowBtn.addEventListener("click", (e) => {
  e.stopPropagation();
  renderCustomDatePicker();
  customDatePopover.classList.toggle("hidden");
});

cdpPrevMonth.addEventListener("click", (e) => {
  e.stopPropagation();
  pickerViewDate.setMonth(pickerViewDate.getMonth() - 1);
  renderCustomDatePicker();
});

cdpNextMonth.addEventListener("click", (e) => {
  e.stopPropagation();
  pickerViewDate.setMonth(pickerViewDate.getMonth() + 1);
  renderCustomDatePicker();
});

document.addEventListener("click", (e) => {
  if (!customDatePopover.contains(e.target) && e.target !== dateArrowBtn) {
    customDatePopover.classList.add("hidden");
  }
});

setSelectedDate(todayISO);

// Background Warm-Up & Prefetch on Page Load
window.addEventListener("DOMContentLoaded", () => {
  ["A", "B", "C"].forEach((sec) => {
    fetch(`${API_BASE}/section/${sec}`)
      .then((res) => (res.ok ? res.json() : null))
      .then((data) => {
        if (Array.isArray(data) && data.length > 0) {
          localStorage.setItem(
            `${ROSTER_CACHE_PREFIX}${sec}`,
            JSON.stringify(data),
          );
        }
      })
      .catch(() => {});
  });
});

// Light / Dark Mode Toggle Switch
const darkToggle = document.getElementById("darkModeToggle");
const savedTheme = localStorage.getItem("bcet_portal_theme") || "light";
document.documentElement.setAttribute("data-theme", savedTheme);
darkToggle.checked = savedTheme === "dark";

darkToggle.addEventListener("change", () => {
  const theme = darkToggle.checked ? "dark" : "light";
  document.documentElement.setAttribute("data-theme", theme);
  localStorage.setItem("bcet_portal_theme", theme);
});

function showStep(stepElement) {
  [welcomeStep, sectionStep, attendanceStep].forEach((el) =>
    el.classList.add("hidden"),
  );
  stepElement.classList.remove("hidden");
  window.scrollTo({ top: 0, behavior: "smooth" });
}

// Step 1: Select Subject
document.querySelectorAll(".subject-card").forEach((card) => {
  card.addEventListener("click", () => {
    currentSubject = card.dataset.subject;
    document.getElementById("step2SubjectChip").textContent = currentSubject;
    showStep(sectionStep);
  });
});

// Step 2: Select Section -> Load Roster + Saved Attendance
document.querySelectorAll(".big-sec-card").forEach((card) => {
  card.addEventListener("click", () => {
    currentSection = card.dataset.sec;
    allMarked = false;
    document.getElementById("markAllBtn").textContent = "Mark All Present";
    document.getElementById("activeSubjectTitle").textContent = currentSubject;
    document.getElementById("activeSectionBadge").textContent =
      `Section ${currentSection}`;
    document.getElementById("submissionResult").classList.add("hidden");
    document.getElementById("searchInput").value = "";
    showStep(attendanceStep);
    loadSectionRoster(currentSection);
  });
});

document
  .getElementById("homeResetBtn")
  .addEventListener("click", () => showStep(welcomeStep));
document
  .getElementById("backToSubjectsBtn")
  .addEventListener("click", () => showStep(welcomeStep));
document
  .getElementById("changeContextBtn")
  .addEventListener("click", () => showStep(sectionStep));

document
  .getElementById("searchInput")
  .addEventListener("input", () => renderTable());

document.getElementById("markAllBtn").addEventListener("click", () => {
  if (!allMarked) {
    students.forEach((s) => presentSet.add(s.id));
    allMarked = true;
    document.getElementById("markAllBtn").textContent = "Reset All Absent";
  } else {
    presentSet.clear();
    allMarked = false;
    document.getElementById("markAllBtn").textContent = "Mark All Present";
  }
  renderTable();
  updateCounters();
});

async function loadSectionRoster(section) {
  const tbody = document.getElementById("studentTableBody");
  const cacheKey = `${ROSTER_CACHE_PREFIX}${section}`;
  const cached = localStorage.getItem(cacheKey);

  // 1. Render immediately from localStorage cache if available (0ms delay)
  if (cached) {
    students = JSON.parse(cached);
    presentSet.clear();
    renderTable();
    updateCounters();
    await syncSavedAttendance();
    return;
  }

  // 2. Otherwise fetch from Render backend and cache it
  tbody.innerHTML = `<tr><td colspan="5" style="text-align:center; padding:1.5rem; font-weight:700; color:var(--muted);">Loading Section ${section} roster...</td></tr>`;

  try {
    const res = await fetch(`${API_BASE}/section/${section}`);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    students = await res.json();
    localStorage.setItem(cacheKey, JSON.stringify(students));
    presentSet.clear();
    renderTable();
    updateCounters();
    await syncSavedAttendance();
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="5" style="text-align:center; padding:1.5rem; font-weight:700; color:var(--absent);">Server was waking up—please tap Section ${section} again.</td></tr>`;
  }
}

// Auto-load saved Present/Absent statuses for (currentSection, currentSubject, dateInput.value)
async function syncSavedAttendance() {
  if (
    !currentSection ||
    !currentSubject ||
    !dateInput.value ||
    students.length === 0
  )
    return;

  const banner = document.getElementById("submissionResult");
  try {
    const url = `${API_BASE}/records?section=${encodeURIComponent(currentSection)}&subject=${encodeURIComponent(currentSubject)}&date=${encodeURIComponent(dateInput.value)}`;
    const res = await fetch(url);
    if (!res.ok) return;

    const savedIds = await res.json();
    presentSet = new Set(savedIds);
    allMarked = students.length > 0 && presentSet.size === students.length;
    document.getElementById("markAllBtn").textContent = allMarked
      ? "Reset All Absent"
      : "Mark All Present";

    renderTable();
    updateCounters();

    if (savedIds.length > 0) {
      banner.classList.remove("hidden");
      banner.style.background = "var(--present-bg)";
      banner.style.color = "var(--present)";
      banner.textContent = `Loaded saved record for ${formatDisplayDate(dateInput.value)}: ${savedIds.length} Present, ${students.length - savedIds.length} Absent`;
    } else {
      banner.classList.add("hidden");
    }
  } catch (_) {}
}

function renderTable() {
  const tbody = document.getElementById("studentTableBody");
  const query = document
    .getElementById("searchInput")
    .value.trim()
    .toLowerCase();
  tbody.innerHTML = "";

  const filtered = students.filter(
    (s) =>
      s.name.toLowerCase().includes(query) ||
      s.universityRollNo.toLowerCase().includes(query),
  );

  filtered.forEach((s) => {
    const isPresent = presentSet.has(s.id);
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td class="col-sl">${s.serialNo}</td>
      <td class="col-roll univ-roll">${s.universityRollNo}</td>
      <td class="col-student">
        <div class="student-name">${s.name}</div>
        <div class="student-reg">Reg: ${s.registrationNo}</div>
      </td>
      <td class="col-status">
        <button class="status-toggle ${isPresent ? "is-present" : ""}" onclick="toggleAttendance(${s.id})">
          ${isPresent ? "✓ Present" : "✕ Absent"}
        </button>
      </td>
      <td class="col-history">
        <button class="btn-history" onclick="openStudentDetails(${s.id})">Calendar &amp; %</button>
      </td>
    `;
    tbody.appendChild(tr);
  });
}

function toggleAttendance(studentId) {
  if (presentSet.has(studentId)) {
    presentSet.delete(studentId);
  } else {
    presentSet.add(studentId);
  }
  renderTable();
  updateCounters();
}

function updateCounters() {
  document.getElementById("totalCount").textContent = students.length;
  document.getElementById("presentCount").textContent = presentSet.size;
  document.getElementById("absentCount").textContent =
    students.length - presentSet.size;
}

document.getElementById("submitBtn").addEventListener("click", async () => {
  const submitBtn = document.getElementById("submitBtn");
  const banner = document.getElementById("submissionResult");

  if (!currentSection || !currentSubject || !dateInput.value) return;

  const originalText = submitBtn.textContent;
  submitBtn.disabled = true;
  submitBtn.style.opacity = "0.75";
  submitBtn.textContent = "Submitting...";

  const wakeUpTimer = setTimeout(() => {
    banner.classList.remove("hidden");
    banner.style.background = "#fef3c7";
    banner.style.color = "#92400e";
    banner.textContent = "⏳ Syncing with Render server... Please wait.";
  }, 3000);

  const payload = {
    section: currentSection,
    subject: currentSubject,
    date: dateInput.value,
    presentStudentIds: Array.from(presentSet),
  };

  try {
    const res = await fetch(`${API_BASE}/submit`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });

    clearTimeout(wakeUpTimer);

    if (!res.ok) {
      let errMsg = `Server error (${res.status})`;
      try {
        const err = await res.json();
        if (err.error) errMsg = err.error;
      } catch (_) {}

      banner.classList.remove("hidden");
      banner.style.background = "var(--absent-bg)";
      banner.style.color = "var(--absent)";
      banner.textContent = `✕ ${errMsg}`;
      banner.scrollIntoView({ behavior: "smooth", block: "nearest" });
      return;
    }

    const summary = await res.json();
    banner.classList.remove("hidden");
    banner.style.background = "var(--present-bg)";
    banner.style.color = "var(--present)";
    banner.textContent = `✓ Saved: ${summary.subject} • Sec ${summary.section} (${formatDisplayDate(summary.date)}): ${summary.presentCount} Present, ${summary.absentCount} Absent`;
    banner.scrollIntoView({ behavior: "smooth", block: "nearest" });
  } catch (networkErr) {
    clearTimeout(wakeUpTimer);
    banner.classList.remove("hidden");
    banner.style.background = "var(--absent-bg)";
    banner.style.color = "var(--absent)";
    banner.textContent = "✕ Network error: Could not reach backend API.";
    banner.scrollIntoView({ behavior: "smooth", block: "nearest" });
  } finally {
    submitBtn.disabled = false;
    submitBtn.style.opacity = "1";
    submitBtn.textContent = originalText;
  }
});

async function openStudentDetails(studentId) {
  const res = await fetch(
    `${API_BASE}/student/${studentId}?subject=${encodeURIComponent(currentSubject)}`,
  );
  const data = await res.json();

  document.getElementById("modalHeaderInfo").innerHTML = `
    <h3 style="margin:0; font-size:1.1rem; font-weight:800;">${data.student.name}</h3>
    <p style="margin:0.25rem 0 0; color:var(--muted); font-size:0.8rem;">
      Section ${data.student.section} • Sl. No. ${data.student.serialNo} • Univ Roll: <strong>${data.student.universityRollNo}</strong>
    </p>
  `;

  document.getElementById("modalSubjectTag").textContent =
    `${data.subject} Eligibility`;

  const pct = data.percentage;
  document.getElementById("modalPercentage").textContent = `${pct}%`;
  document.getElementById("attendanceFraction").textContent =
    `${data.presentDays} of ${data.totalDays} Classes Attended`;

  const circle = document.getElementById("progressRingCircle");
  const circumference = 2 * Math.PI * 34;
  circle.style.strokeDashoffset = circumference - (pct / 100) * circumference;
  circle.style.stroke =
    pct >= 80 ? "#10b981" : pct >= 75 ? "#f59e0b" : "#ef4444";

  const badge = document.getElementById("eligibilityBadge");
  badge.textContent = data.eligibilityStatus;
  badge.className =
    "badge " + (pct >= 80 ? "safe" : pct >= 75 ? "warn" : "danger");

  activeStudentLogs = {};
  data.calendarLogs.forEach((log) => {
    activeStudentLogs[log.date] = log.status;
  });

  currentCalDate = new Date(dateInput.value || new Date());
  renderCalendar();
  document.getElementById("studentModal").classList.remove("hidden");
}

function renderCalendar() {
  const year = currentCalDate.getFullYear();
  const month = currentCalDate.getMonth();
  document.getElementById("calendarMonthLabel").textContent =
    currentCalDate.toLocaleString("default", {
      month: "long",
      year: "numeric",
    });

  const firstDay = new Date(year, month, 1).getDay();
  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const grid = document.getElementById("calendarGrid");
  grid.innerHTML = "";

  for (let i = 0; i < firstDay; i++) {
    grid.appendChild(document.createElement("div"));
  }

  for (let day = 1; day <= daysInMonth; day++) {
    const isoDate = `${year}-${String(month + 1).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
    const status = activeStudentLogs[isoDate];
    const cell = document.createElement("div");
    cell.className =
      "cal-day " +
      (status === "PRESENT" ? "present" : status === "ABSENT" ? "absent" : "");
    cell.textContent = day;
    grid.appendChild(cell);
  }
}

document.getElementById("prevMonth").onclick = () => {
  currentCalDate.setMonth(currentCalDate.getMonth() - 1);
  renderCalendar();
};
document.getElementById("nextMonth").onclick = () => {
  currentCalDate.setMonth(currentCalDate.getMonth() + 1);
  renderCalendar();
};
document.getElementById("closeModal").onclick = () => {
  document.getElementById("studentModal").classList.add("hidden");
};
document.getElementById("studentModal").addEventListener("click", (e) => {
  if (e.target.id === "studentModal") {
    document.getElementById("studentModal").classList.add("hidden");
  }
});
