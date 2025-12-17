param(
    [switch]$Packaged
)

$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $repoRoot

function Assert-Java {
    if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
        throw 'java not found in PATH. Install JDK 21 or set PATH/JAVA_HOME.'
    }
}

Assert-Java

if ($Packaged) {
    $env:JAVA_TOOL_OPTIONS = "-Dspring.profiles.active=packaged $env:JAVA_TOOL_OPTIONS"
}

Write-Host "Running TodoApp2 (JavaFX)..."
.\mvnw.cmd -DskipTests javafx:run
