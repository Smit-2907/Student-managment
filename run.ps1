# STUDENT MANAGEMENT SYSTEM - AUTO RUN SCRIPT

# 1. SETUP DATABASE
$MYSQL_PATH = "C:\xampp\mysql\bin\mysql.exe"
if (Test-Path $MYSQL_PATH) {
    Write-Host "Creating/Checking database 'student_management'..."
    & $MYSQL_PATH -u root -e "CREATE DATABASE IF NOT EXISTS student_management;"
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Database ready!"
    } else {
        Write-Host "Database error! Make sure XAMPP (MySQL) is running."
    }
} else {
    Write-Host "XAMPP MySQL not found at $MYSQL_PATH. Please create 'student_management' manually in PHPMyAdmin."
}

# 2. CHECK MAVEN
$MAVEN_PRESENT = (Get-Command "mvn" -ErrorAction SilentlyContinue)
if (-not $MAVEN_PRESENT) {
    Write-Host "Maven not found. Downloading a portable version for you (this may take a minute)..."
    $MVN_URL = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip"
    $MVN_ZIP = "maven.zip"
    Invoke-WebRequest -Uri $MVN_URL -OutFile $MVN_ZIP
    Expand-Archive -Path $MVN_ZIP -DestinationPath "." -Force
    Remove-Item $MVN_ZIP
    $MVN_BIN = "$(Get-Location)\apache-maven-3.9.6\bin\mvn.cmd"
} else {
    $MVN_BIN = "mvn"
}

# 3. RUN THE PROJECT
Write-Host "Starting Scholar Portal..."
& $MVN_BIN spring-boot:run
