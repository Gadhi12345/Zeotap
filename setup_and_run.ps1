# Set up paths
$ProjectDir = "d:\Zeotap"
$ToolsDir = "$ProjectDir\tools"
$JdkZip = "$ToolsDir\jdk.zip"
$MvnZip = "$ToolsDir\maven.zip"

# URLs (Using reliable sources)
$JdkUrl = "https://download.java.net/java/GA/jdk21/fd2272bbf8e04c3dbaee13770090416c/35/GPL/openjdk-21_windows-x64_bin.zip"
$MvnUrl = "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"

# Create tools directory
if (!(Test-Path $ToolsDir)) {
    New-Item -ItemType Directory -Force -Path $ToolsDir | Out-Null
}

# 1. Download and Extract JDK if not present
if (!(Test-Path "$ToolsDir\jdk-21")) {
    Write-Host "Downloading OpenJDK 21..."
    Invoke-WebRequest -Uri $JdkUrl -OutFile $JdkZip
    
    Write-Host "Extracting JDK..."
    Expand-Archive -Path $JdkZip -DestinationPath $ToolsDir -Force
    
    # Rename/Move to simple path if needed (OpenJDK zips usually have a versioned folder inside)
    $ExtractedJdk = Get-ChildItem -Path $ToolsDir -Filter "jdk-21*" -Directory | Select-Object -First 1
    if ($ExtractedJdk) {
        Rename-Item -Path $ExtractedJdk.FullName -NewName "jdk-21"
    }
} else {
    Write-Host "JDK already installed."
}

# 2. Download and Extract Maven if not present
if (!(Test-Path "$ToolsDir\maven")) {
    Write-Host "Downloading Maven..."
    Invoke-WebRequest -Uri $MvnUrl -OutFile $MvnZip
    
    Write-Host "Extracting Maven..."
    Expand-Archive -Path $MvnZip -DestinationPath $ToolsDir -Force
    
    # Rename
    $ExtractedMvn = Get-ChildItem -Path $ToolsDir -Filter "apache-maven*" -Directory | Select-Object -First 1
    if ($ExtractedMvn) {
        Rename-Item -Path $ExtractedMvn.FullName -NewName "maven"
    }
} else {
    Write-Host "Maven already installed."
}

# 3. Setup Environment Variables for this session
$env:JAVA_HOME = "$ToolsDir\jdk-21"
$env:M2_HOME = "$ToolsDir\maven"
$env:PATH = "$env:JAVA_HOME\bin;$env:M2_HOME\bin;$env:PATH"

# 4. Verify
Write-Host "Verifying versions..."
java -version
mvn -version

# 5. Build and Run
Write-Host "Building project..."
mvn clean package

if ($LASTEXITCODE -eq 0) {
    Write-Host "Running Application..."
    java -jar "$ProjectDir\target\fanout-engine-1.0-SNAPSHOT.jar" "$ProjectDir\config.yaml"
} else {
    Write-Host "Build failed."
}
