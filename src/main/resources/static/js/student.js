let tasks = [];
let attendance = { records: [], percentage: 0 };
let subjects = [];

/* ---------------- FETCH DATA FROM SPRING BACKEND ---------------- */

async function fetchData() {
    try {
        const [tasksRes, attendanceRes] = await Promise.all([
            fetch('/api/student/tasks'),
            fetch('/api/student/attendance')
        ]);

        if (!tasksRes.ok) throw new Error("Failed to load dashboard data");

        tasks = await tasksRes.json();
        attendance = await attendanceRes.json();

        updateUI();
        updateCharts();

    } catch (error) {
        console.error("Fetch Error:", error);
    }
}

/* ---------------- UPDATE DASHBOARD UI ---------------- */

function updateUI() {
    try {
        const totalTasksEl = document.getElementById('total-tasks');
        if (totalTasksEl) totalTasksEl.textContent = tasks.length;

        const attendanceEl = document.getElementById('attendance-percentage');
        if (attendanceEl) attendanceEl.textContent = `${attendance.percentage || 0}%`;

        document.getElementById('totalClasses').textContent = attendance.totalCount || 0;
        document.getElementById('presentClasses').textContent = attendance.presentCount || 0;
        document.getElementById('absentClasses').textContent = attendance.absentCount || 0;

        renderTasks();
    } catch (e) {
        console.error("UI Update Error:", e);
    }
}

/* ---------------- RENDER TASKS ---------------- */

function renderTasks() {
    const container = document.getElementById('tasks-container');
    if (!container) return;

    if (tasks.length === 0) {
        container.innerHTML = '<div class="card" style="text-align:center; color:var(--text-muted);">No tasks assigned yet</div>';
        return;
    }

    container.innerHTML = tasks.map(task => `
        <div class="card task-card" style="padding:15px; margin-bottom:12px; border-radius:16px;">
            <div style="display:flex; justify-content:space-between; align-items:center;">
                <div style="font-weight:700; color:var(--primary-dark);">${task.title}</div>
                <div class="badge ${task.status === 'SUBMITTED' ? 'badge-success' : 'badge-danger'}">${task.status}</div>
            </div>
            <p style="font-size:13px; color:var(--text-muted); margin:8px 0;">${task.description || 'No description provided.'}</p>
            <div style="display:flex; justify-content:space-between; align-items:center; margin-top:10px;">
                <small style="font-weight:600;">Due: ${task.deadline || 'N/A'}</small>
                ${task.status === 'PENDING' ? 
                    `<a href="/student/submit-task/${task.id}" class="btn btn-success" style="padding:4px 12px; font-size:12px;">Submit Now</a>` : 
                    `<span style="color:var(--secondary); font-size:12px; font-weight:700;">✓ Completed</span>`
                }
            </div>
        </div>
    `).join('');
}

/* ---------------- CHART RENDERING ---------------- */

function updateCharts() {
    try {
        const ctx = document.getElementById("attendanceChart");
        if (!ctx || !window.Chart) return;

        let existingChart = Chart.getChart("attendanceChart");
        if (existingChart) existingChart.destroy();

        new Chart(ctx, {
            type: "doughnut",
            data: {
                labels: ["Present", "Absent"],
                datasets: [{
                    data: [attendance.presentCount || 0, attendance.absentCount || 0],
                    backgroundColor: ["#10b981", "#ef4444"],
                    borderWidth: 0,
                    hoverOffset: 10
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: '70%',
                plugins: {
                    legend: { display: false }
                }
            }
        });
    } catch (e) {
        console.error("Chart Error:", e);
    }
}

/* ---------------- SUBJECT MANAGEMENT ---------------- */

window.openSubjects = function () {
    const modal = document.getElementById("subjectsModal");
    if (!modal) return;
    
    modal.style.display = "flex";

    fetch("/student/get-my-subjects")
        .then(res => res.json())
        .then(data => {
            const selectionDiv = document.getElementById("subjectSelection");
            const cardsDiv = document.getElementById("subjectCards");

            if (data && data.length > 0) {
                showSubjectCards(data);
                selectionDiv.style.display = "none";
                cardsDiv.style.display = "block";
            } else {
                selectionDiv.style.display = "block";
                cardsDiv.style.display = "none";
            }
        })
        .catch(err => console.error("Error loading subjects:", err));
};

window.closeSubjectModal = function () {
    const modal = document.getElementById("subjectsModal");
    if (modal) modal.style.display = "none";
};

window.saveSubjects = function () {
    const checkboxes = document.querySelectorAll(".subjectCheckbox:checked");
    const selectedIds = Array.from(checkboxes).map(cb => parseInt(cb.value));

    if (selectedIds.length === 0) {
        alert("Please select at least one subject.");
        return;
    }

    fetch("/student/save-subjects", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(selectedIds)
    })
    .then(res => {
        if (!res.ok) throw new Error("Save failed");
        return fetch("/student/get-my-subjects");
    })
    .then(res => res.json())
    .then(data => {
        showSubjectCards(data);
        document.getElementById("subjectSelection").style.display = "none";
        document.getElementById("subjectCards").style.display = "block";
    })
    .catch(err => alert("Error saving subjects: " + err.message));
};

function showSubjectCards(subjectsList) {
    const container = document.getElementById("subjectCardContainer");
    if (!container) return;
    
    container.innerHTML = subjectsList.map(sub => `
        <div class="card" style="padding:15px; border-left:4px solid var(--primary); background:var(--bg-main);">
            <div style="font-weight:800; color:var(--primary-dark);">${sub.name}</div>
            <div style="font-size:12px; color:var(--text-muted); margin-top:4px;">
                Faculty: ${sub.faculty ? sub.faculty.name : 'Not Assigned'}
            </div>
        </div>
    `).join('');
}

/* ---------------- INITIALIZATION ---------------- */

document.addEventListener("DOMContentLoaded", () => {
    fetchData();
});
