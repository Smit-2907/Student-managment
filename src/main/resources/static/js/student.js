let tasks = [];
let attendance = { records: [], percentage: 0 };

/* ---------------- FETCH DATA FROM SPRING BACKEND ---------------- */

async function fetchData() {
    try {

        const [tasksRes, attendanceRes] = await Promise.all([
            fetch('/api/student/tasks'),
            fetch('/api/student/attendance')
        ]);

        if (!tasksRes.ok) throw new Error("Failed to load tasks");
        if (!attendanceRes.ok) throw new Error("Failed to load attendance");

        tasks = await tasksRes.json();
        attendance = await attendanceRes.json();

        updateUI();

    } catch (error) {
        console.error(error);
        alert("Error loading dashboard data");
    }
}

/* ---------------- UPDATE DASHBOARD UI ---------------- */

function updateUI() {

    // Total Tasks
    const totalTasksEl = document.getElementById('total-tasks');
    if (totalTasksEl) totalTasksEl.textContent = tasks.length;

    // Completed Tasks
    const completedTasks = tasks.filter(t => t.status === 'completed').length;
    const completedEl = document.getElementById('completed-tasks');
    if (completedEl) completedEl.textContent = `${completedTasks} completed`;

    // Attendance %
    const attendanceEl = document.getElementById('attendance-percentage');
    if (attendanceEl) attendanceEl.textContent = `${attendance.percentage || 0}%`;

    // Completion Rate
    const completionRateEl = document.getElementById('completion-rate');
    if (completionRateEl) {
        const rate = tasks.length === 0 ? 0 :
            Math.round((completedTasks / tasks.length) * 100);
        completionRateEl.textContent = `${rate}%`;
    }

    renderTasks();
    renderAttendance();
}

/* ---------------- RENDER TASKS ---------------- */

function renderTasks() {

    const container = document.getElementById('tasks-container');
    if (!container) return;

    if (tasks.length === 0) {
        container.innerHTML =
            '<div class="card">No tasks assigned yet</div>';
        return;
    }

    container.innerHTML = tasks.map(task => `
        <div class="card task-card">
            <h3>${task.title}</h3>
            <p>${task.description}</p>
            <p><strong>Status:</strong> ${task.status}</p>
            <p><strong>Due:</strong> ${task.dueDate}</p>
        </div>
    `).join('');
}

/* ---------------- RENDER ATTENDANCE ---------------- */

function renderAttendance() {

    const container = document.getElementById('attendance-container');
    if (!container) return;

    if (!attendance.records || attendance.records.length === 0) {
        container.innerHTML =
            '<div class="card">No attendance records yet</div>';
        return;
    }

    container.innerHTML = attendance.records.map(record => `
        <div class="card">
            <h3>${record.date}</h3>
            ${record.sessions.map(session => `
                <p>${session.sessionName} - ${session.status}</p>
            `).join('')}
        </div>
    `).join('');
}

/* ---------------- TAB SWITCH ---------------- */

function switchDashboardTab(tab) {

    // hide all tabs
    document.querySelectorAll(".tab-panel").forEach(panel => {
        panel.classList.remove("active");
    });

    // remove active from buttons
    document.querySelectorAll(".tab-nav-btn").forEach(btn => {
        btn.classList.remove("active");
    });

    // show selected tab (SAFE CHECK)
    let selectedTab = document.getElementById(tab + "-tab");
    if (selectedTab) {
        selectedTab.classList.add("active");
    }

    // activate button
    let activeBtn = document.querySelector(`[onclick="switchDashboardTab('${tab}')"]`);
    if (activeBtn) {
        activeBtn.classList.add("active");
    }
}

/* ---------------- INIT ---------------- */



document.addEventListener("DOMContentLoaded", function () {

    fetchData();

    /* PIE CHART */

    const pieCanvas = document.getElementById("attendanceChart");

    if (pieCanvas) {

        new Chart(pieCanvas, {
            type: "pie",
            data: {
                labels: ["Present","Absent"],
                datasets: [{
                    data: [34,6],
                    backgroundColor: ["#22c55e","#ef4444"],
                    hoverOffset: 20
                }]
            },
            options:{
                responsive:true,
                animation:{
                    animateRotate:true,
                    animateScale:true,
                    duration:2000
                },
                plugins:{
                    legend:{
                        position:"bottom"
                    }
                }
            }
        });

    }

    /* BAR CHART */

    const barCanvas = document.getElementById("weeklyChart");

    if(barCanvas){

        new Chart(barCanvas,{
            type:"bar",
            data:{
                labels:["Mon","Tue","Wed","Thu","Fri","Sat","Sun"],
                datasets:[{
                    label:"Activity",
                    data:[30,45,28,60,75,50,90],
                    backgroundColor:"#6366f1",
                    borderRadius:8
                }]
            },
            options:{
                responsive:true,
                animation:{
                    duration:2000,
                    easing:"easeOutQuart"
                },
                plugins:{
                    legend:{display:false}
                },
                scales:{
                    y:{beginAtZero:true}
                }
            }
        });

    }

});
function openTaskList() {

    document.getElementById("taskListModal").style.display = "flex";

    loadTaskList(); // 🔥 load tasks
}

function closeTaskList() {
    document.getElementById("taskListModal").style.display = "none";
}

function loadTaskList() {

    fetch("/api/student/tasks")
        .then(res => res.json())
        .then(tasks => {

            let container = document.getElementById("taskListContainer");
            container.innerHTML = "";

            // 🔥 UPDATE TOTAL TASK COUNT
            document.getElementById("total-tasks").innerText = tasks.length;

            if (tasks.length === 0) {
                container.innerHTML = "<p>No tasks assigned</p>";
                return;
            }

            tasks.forEach(task => {

                let item = document.createElement("div");
                item.className = "card";

                item.innerHTML = `
                    <div class="card-header">
                        <div class="card-title">${task.title}</div>
                        <div class="badge">${task.priority}</div>
                    </div>

                    <p>${task.description}</p>

                    <small>Deadline: ${task.deadline}</small>

                    <p>Status: ${task.status}</p>

                    <button class="btn btn-primary"
                        onclick="openTaskDetails('${task.title}', '${task.description}', '${task.status}')">
                        View Details
                    </button>
                `;

                container.appendChild(item);
            });
        });
}
document.addEventListener("DOMContentLoaded", function () {
    loadTaskList(); // 🔥 updates total tasks count
});
function closeNotification() {
    document.getElementById("taskNotification").style.display = "none";
}
function submitTask(taskId) {

    fetch("/student/submit-task/" + taskId)
        .then(() => {
            alert("Task Submitted!");
            location.reload();
        });
}
function openStatusModal() {

    fetch("/api/student/status-summary")
        .then(res => res.json())
        .then(data => {

            document.getElementById("pendingCount").innerText = data.pending;
            document.getElementById("submittedCount").innerText = data.submitted;
            document.getElementById("lateCount").innerText = data.late;

            document.getElementById("statusModal").style.display = "flex";
        });
}

function closeStatus() {
    document.getElementById("statusModal").style.display = "none";
}
