let tasks = [];
let students = [];
let attendanceRecords = [];

/* ---------------- FETCH DATA FROM SPRING BACKEND ---------------- */

async function fetchData() {
    try {
        const [tasksRes, studentsRes] = await Promise.all([
            fetch('/api/tasks'),
            fetch('/api/students')
        ]);

        if (!tasksRes.ok) throw new Error("Failed to load data");

        tasks = await tasksRes.json();
        students = await studentsRes.json();

        updateUI();

    } catch (error) {
        console.error("Dashboard error:", error);
        // Silently fail or show a subtle hint instead of crashing
    }
}

/* ---------------- UPDATE DASHBOARD UI ---------------- */

function updateUI() {
    try {
        // Total Students
        const totalStudentsEl = document.getElementById('total-students');
        if (totalStudentsEl) totalStudentsEl.textContent = students.length;

        // Total Tasks
        const totalTasksEl = document.getElementById('total-tasks');
        if (totalTasksEl) totalTasksEl.textContent = tasks.length;

        // Total Attendance (Placeholder or calculated)
        const totalAttendanceEl = document.getElementById('total-attendance');
        if (totalAttendanceEl) {
            totalAttendanceEl.textContent = "Live"; 
        }

        renderTasks();
        renderStudents();
    } catch (e) {
        console.error("UI Update error:", e);
    }
}

/* ---------------- RENDER STUDENTS ---------------- */

function renderStudents() {
    const container = document.getElementById('students-container');
    if (!container) return;

    if (students.length === 0) {
        container.innerHTML = '<div class="card">No students found.</div>';
        return;
    }

    container.innerHTML = students.map(s => `
        <div class="card student-card" style="display:flex; align-items:center; gap:16px;">
            <div class="avatar" style="background:#f1f5f9; color:var(--primary); font-size:18px;">
                ${s.name ? s.name.charAt(0) : '?'}
            </div>
            <div>
                <div style="font-weight:700;">${s.name}</div>
                <div style="font-size:12px; color:var(--text-muted);">${s.email || 'No Email'}</div>
            </div>
        </div>
    `).join('');
}

/* ---------------- RENDER TASKS ---------------- */

function renderTasks() {
    const container = document.getElementById('tasks-container');
    if (!container) return;

    if (tasks.length === 0) {
        container.innerHTML = '<div class="card">No tasks created yet</div>';
        return;
    }

    container.innerHTML = tasks.map(task => `
        <div class="card task-card">
            <div class="card-header">
                <div class="card-title">${task.title}</div>
                <div class="badge">${task.priority || 'Medium'}</div>
            </div>
            <p>${task.description || 'No description'}</p>
            <p><small>Due: ${task.deadline || task.dueDate || 'N/A'}</small></p>
        </div>
    `).join('');
}

/* ---------------- ATTENDANCE MODAL ---------------- */

function openAttendanceModal() {
    const modal = document.getElementById('attendanceModal');
    if (modal) modal.style.display = 'flex';
}

function closeAttendanceModal() {
    const modal = document.getElementById('attendanceModal');
    if (modal) modal.style.display = 'none';
}

function toggleStatus(element, status) {
    let item = element.closest('.attendance-toggle');
    if (!item) return;

    const hiddenInput = item.querySelector('input[type="hidden"]');
    if (hiddenInput) hiddenInput.value = status;

    item.querySelectorAll('label').forEach(lbl => {
        lbl.style.background = "white";
        lbl.style.color = "black";
    });

    element.parentElement.style.background = status === 'Present' ? '#22c55e' : '#ef4444';
    element.parentElement.style.color = "white";
}

/* ---------------- TAB SWITCHING ---------------- */

function switchFacultyTab(tab) {
    document.querySelectorAll('.tab-panel').forEach(panel => panel.classList.remove('active'));
    document.querySelectorAll('.tab-nav-btn').forEach(btn => btn.classList.remove('active'));

    const activePanel = document.getElementById(tab + '-tab');
    if (activePanel) activePanel.classList.add('active');

    const activeBtn = document.querySelector(`[onclick="switchFacultyTab('${tab}')"]`);
    if (activeBtn) activeBtn.classList.add('active');
}

/* ---------------- VIEW SUBMISSIONS ---------------- */

function viewSubmissions(title) {
    if (!title) return;

    fetch("/api/faculty/task-submissions/" + encodeURIComponent(title))
        .then(res => res.json())
        .then(data => {
            const container = document.getElementById("submissionList");
            if (!container) return;

            container.innerHTML = data.length === 0 ? "<p>No submissions yet</p>" : "";

            data.forEach(s => {
                const color = s.status === 'SUBMITTED' ? 'green' : 'orange';
                container.innerHTML += `
                    <div class="student-item" style="padding:10px; border-bottom:1px solid #eee;">
                        <b>${s.studentName}</b> (${s.email})
                        <span style="float:right; color:${color}">${s.status || 'PENDING'}</span>
                    </div>
                `;
            });

            const modal = document.getElementById("submissionModal");
            if (modal) modal.style.display = "flex";
        })
        .catch(err => console.error("Error viewing submissions:", err));
}

function closeSubmissionModal() {
    const modal = document.getElementById("submissionModal");
    if (modal) modal.style.display = "none";
}

/* ---------------- INIT ---------------- */

document.addEventListener("DOMContentLoaded", function () {
    fetchData();
});