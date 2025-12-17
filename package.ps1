param(
    [string]$Version = '0.1.0',
    [string]$UpgradeUuid = '8b8b2d3a-8f83-4e44-8c58-3b54a2c8f19e'
)

$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $repoRoot

function Assert-Command($name) {
    if (-not (Get-Command $name -ErrorAction SilentlyContinue)) {
        throw "$name not found in PATH. Ensure JDK 21 (with jpackage) is installed and in PATH."
    }
}

function Ensure-Wix {
    if ((Get-Command candle.exe -ErrorAction SilentlyContinue) -and (Get-Command light.exe -ErrorAction SilentlyContinue)) {
        return
    }

    $candidates = @(
        'C:\Program Files (x86)\WiX Toolset v3.11\bin',
        'C:\Program Files\WiX Toolset v3.11\bin',
        'C:\Program Files (x86)\WiX Toolset v3.14\bin',
        'C:\Program Files\WiX Toolset v3.14\bin'
    )

    foreach ($p in $candidates) {
        $candle = Join-Path $p 'candle.exe'
        $light = Join-Path $p 'light.exe'
        if ((Test-Path $candle) -and (Test-Path $light)) {
            $env:PATH = "$p;$env:PATH"
            break
        }
    }

    if (-not (Get-Command candle.exe -ErrorAction SilentlyContinue) -or -not (Get-Command light.exe -ErrorAction SilentlyContinue)) {
        throw 'WiX (candle/light) not found. Install WiX Toolset v3.x and ensure bin is in PATH.'
    }
}

Assert-Command java
Assert-Command jpackage
Ensure-Wix

Write-Host 'Building jars and copying dependencies...'
.\mvnw.cmd -DskipTests package

$jar = Get-ChildItem -Path .\target -Filter 'todoapp2-*.jar' | Where-Object { $_.Name -notmatch 'sources|javadoc' } | Select-Object -First 1
if (-not $jar) {
    throw 'Built jar not found under target/. Run mvn package first.'
}

$inputDir = (Resolve-Path .\target).Path
$libsDir = (Resolve-Path .\target\libs).Path
$outDir = Join-Path $repoRoot 'dist'
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

Write-Host 'Packaging MSI via jpackage...'

jpackage `
  --type msi `
  --name TodoApp2 `
  --app-version $Version `
  --vendor TodoApp2 `
  --input $inputDir `
  --main-jar $jar.Name `
  --main-class com.todoapp2.MainApp `
  --module-path $libsDir `
  --add-modules javafx.controls,javafx.graphics,javafx.base `
  --java-options "-Dspring.profiles.active=packaged" `
  --win-upgrade-uuid $UpgradeUuid `
  --dest $outDir

Write-Host "Done. Output: $outDir"
