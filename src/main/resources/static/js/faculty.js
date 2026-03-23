let tasks = [];
let students = [];
let attendance = [];

/* ---------------- FETCH DATA FROM SPRING BACKEND ---------------- */

async function fetchData() {
    try {
        const [tasksRes, studentsRes, attendanceRes] = await Promise.all([
            fetch('/api/tasks'),
            fetch('/api/students'),
            fetch('/api/attendance')
        ]);

        if (!tasksRes.ok) throw new Error("Failed to load tasks");
        if (!studentsRes.ok) throw new Error("Failed to load students");
        if (!attendanceRes.ok) throw new Error("Failed to load attendance");

        tasks = await tasksRes.json();
        students = await studentsRes.json();
        attendance = await attendanceRes.json();

        updateUI();

    } catch (error) {
        console.error(error);
        alert("Error loading dashboard data");
    }
}

/* ---------------- UPDATE DASHBOARD UI ---------------- */

function updateUI() {

    const totalTasksEl = document.getElementById('total-tasks');
    if (totalTasksEl) {
        totalTasksEl.textContent = tasks.length;
    }

    const totalStudentsEl = document.getElementById('total-students');
    if (totalStudentsEl) {
        totalStudentsEl.textContent = students.length;
    }

    const totalAttendanceEl = document.getElementById('total-attendance');
    if (totalAttendanceEl) {
        totalAttendanceEl.textContent = attendance.length;
    }

    renderTasks();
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
            <h3>${task.title}</h3>
            <p>${task.description}</p>
            <p><strong>Due:</strong> ${task.dueDate}</p>
        </div>
    `).join('');
}

/* ---------------- TAB SWITCHING ---------------- */

function switchFacultyTab(tab) {

    const tasksTab = document.getElementById('tasks-tab');
    const studentsTab = document.getElementById('students-tab');
    const attendanceTab = document.getElementById('attendance-tab');

    document.querySelectorAll('.tab-nav-btn').forEach(btn =>
        btn.classList.remove('active')
    );

    tasksTab.classList.remove('active');
    studentsTab.classList.remove('active');
    attendanceTab.classList.remove('active');

    if (tab === 'tasks') {
        tasksTab.classList.add('active');
    } else if (tab === 'students') {
        studentsTab.classList.add('active');
    } else {
        attendanceTab.classList.add('active');
    }
}

/* ---------------- INIT ---------------- */

document.addEventListener("DOMContentLoaded", function () {
    fetchData();
});
function openAttendanceModal() {
    document.getElementById('attendance-modal').style.display = 'block';
}



document.addEventListener("DOMContentLoaded", function () {

    // Fake working data (for demo)
    const students = 45;
    const tasks = 12;
    const attendancePercent = 87;

    document.getElementById("total-students").textContent = students;
    document.getElementById("total-tasks").textContent = tasks;
    document.getElementById("total-attendance").textContent = attendancePercent + "%";

});

function animateValue(id, start, end, duration) {
    let range = end - start;
    let current = start;
    let increment = end > start ? 1 : -1;
    let stepTime = Math.abs(Math.floor(duration / range));
    let obj = document.getElementById(id);

    let timer = setInterval(function () {
        current += increment;
        obj.textContent = current;
        if (current == end) {
            clearInterval(timer);
        }
    }, stepTime);
}

document.addEventListener("DOMContentLoaded", function () {
    animateValue("total-students", 0, 45, 1000);
    animateValue("total-tasks", 0, 12, 1000);
});
function viewSubmissions(title) {

    fetch("/api/faculty/task-submissions/" + title)
        .then(res => res.json())
        .then(data => {

            let container = document.getElementById("submissionList");
            container.innerHTML = "";

            data.forEach(s => {

                container.innerHTML += `
                    <div class="student-item">
                        <b>${s.studentName}</b> (${s.email})
                        <span style="margin-left:10px;
                                     color:${getStatusColor(s.status)}">
                            ${s.status}
                        </span>
                    </div>
                `;
            });

            document.getElementById("submissionModal").style.display = "flex";
        });
}
function viewSubmissions(title) {

    fetch("/api/faculty/task-submissions/" + title)
        .then(res => res.json())
        .then(data => {

            let container = document.getElementById("submissionList");
            container.innerHTML = "";

            data.forEach(s => {

                container.innerHTML += `
                    <div class="student-item">
                        <b>${s.studentName}</b> (${s.email})
                        <span style="margin-left:10px;
                                     color:${getStatusColor(s.status)}">
                            ${s.status}
                        </span>
                    </div>
                `;
            });

            document.getElementById("submissionModal").style.display = "flex";
        });
}