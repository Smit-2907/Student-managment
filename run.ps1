# STUDENT MANAGEMENT SYSTEM - AUTO RUN SCRIPT

# 1. SETUP DATABASE
$MYSQL_PATH = "C:\xampp\mysql\bin\mysql.exe"
if (Test-Path $MYSQL_PATH) {
    Write-Host "Checking database 'student_management'..."
    & $MYSQL_PATH -u root -e "CREATE DATABASE IF NOT EXISTS student_management;"
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Database ready!"
    } else {
        Write-Host "❌ Database error! Make sure XAMPP (MySQL) is running."
    }
}

# 2. CONFIGURE MAVEN (Local Zip Support)
$MVN_DIR = "$(Get-Location)\apache-maven-3.9.6"
$MVN_ZIP = "maven.zip"

if (Get-Command "mvn" -ErrorAction SilentlyContinue) {
    $MVN_BIN = "mvn"
    Write-Host "✅ System Maven detected."
} elseif (Test-Path "$MVN_DIR\bin\mvn.cmd") {
    $MVN_BIN = "$MVN_DIR\bin\mvn.cmd"
    Write-Host "✅ Local Maven detected (Folder)."
} elseif (Test-Path $MVN_ZIP) {
    Write-Host "📦 Local Maven ZIP found! Extracting..."
    Expand-Archive -Path $MVN_ZIP -DestinationPath "." -Force
    $MVN_BIN = "$MVN_DIR\bin\mvn.cmd"
} else {
    Write-Host "📥 Maven missing. Downloading portable version..."
    $MVN_URL = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip"
    Invoke-WebRequest -Uri $MVN_URL -OutFile $MVN_ZIP
    Expand-Archive -Path $MVN_ZIP -DestinationPath "." -Force
    $MVN_BIN = "$MVN_DIR\bin\mvn.cmd"
}

# 3. RUN THE PROJECT
Write-Host "🚀 Starting Scholar Portal..."
& $MVN_BIN spring-boot:run
