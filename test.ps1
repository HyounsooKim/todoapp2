$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $repoRoot

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw 'java not found in PATH. Install JDK 21 or set PATH/JAVA_HOME.'
}

.\mvnw.cmd test
