param(
    [Parameter(Mandatory = $true)]
    [ValidateSet('starter', 'lab1', 'lab2', 'lab3', 'finished')]
    [string]$Stage,
    [string]$Root = '',
    [switch]$Force
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$KitDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$FundamentalsDir = Split-Path -Parent $KitDir
$SourceRepoRoot = Split-Path -Parent (Split-Path -Parent $FundamentalsDir)
$TargetRoot = if ($Root) { [System.IO.Path]::GetFullPath($Root) } else { $SourceRepoRoot }

$InstructionsDest = Join-Path $TargetRoot '.github\copilot-instructions.md'
$AppDest = Join-Path $TargetRoot 'app'

# Non-destructive protection: warn/fail before overwriting learner work unless -Force is passed
if (-not $Force) {
    if ($Stage -eq 'starter' -and ((Test-Path $InstructionsDest) -or (Test-Path $AppDest))) {
        throw "Refusing to delete existing learner files without -Force."
    }
    if ($Stage -in @('lab1', 'lab2', 'lab3', 'finished') -and (Test-Path $InstructionsDest)) {
        throw "'.github/copilot-instructions.md' already exists at '$TargetRoot'. Pass -Force to overwrite learner work."
    }
    if ($Stage -in @('lab2', 'lab3', 'finished') -and (Test-Path $AppDest)) {
        throw "'app/' already exists at '$TargetRoot'. Pass -Force to overwrite learner work."
    }
}

if ($Stage -eq 'starter') {
    if (Test-Path $InstructionsDest) { Remove-Item -Force $InstructionsDest }
    if (Test-Path $AppDest) { Remove-Item -Recurse -Force $AppDest }
    Write-Host "Workspace reset to 'starter' (pre-Lab-1) at: $TargetRoot"
    exit 0
}

# Stage >= lab1: install .github/copilot-instructions.md
New-Item -ItemType Directory -Force -Path (Join-Path $TargetRoot '.github') | Out-Null
Copy-Item -Force `
    -Path (Join-Path $FundamentalsDir 'solutions\lab-01\.github\copilot-instructions.md') `
    -Destination $InstructionsDest

if ($Stage -eq 'lab1') {
    if ($Force -and (Test-Path $AppDest)) { Remove-Item -Recurse -Force $AppDest }
    Write-Host "Caught up to 'lab1' (.github/copilot-instructions.md installed) at: $TargetRoot"
    exit 0
}

# Stage >= lab2: populate app/ from finished sampleapp source (without build caches)
if (Test-Path $AppDest) { Remove-Item -Recurse -Force $AppDest }
New-Item -ItemType Directory -Force -Path $AppDest | Out-Null
Get-ChildItem -Path (Join-Path $SourceRepoRoot 'sampleapp') -Force | Where-Object { $_.Name -ne 'out' } | ForEach-Object {
    Copy-Item -Recurse -Force -Path $_.FullName -Destination (Join-Path $AppDest $_.Name)
}

if ($Stage -eq 'lab2') {
    Write-Host "Caught up to 'lab2' (Java solar scientific calculator in app/) at: $TargetRoot"
    exit 0
}

# Stage lab3 / finished: also copy Playwright UI test suite into app/ui-tests (excluding node_modules/reports)
$UiDest = Join-Path $AppDest 'ui-tests'
New-Item -ItemType Directory -Force -Path $UiDest | Out-Null
$UiSrc = Join-Path $FundamentalsDir 'solutions\lab-03\ui-tests'
Get-ChildItem -Path $UiSrc -Force | Where-Object { $_.Name -notin @('node_modules', 'playwright-report', 'test-results') } | ForEach-Object {
    Copy-Item -Recurse -Force -Path $_.FullName -Destination (Join-Path $UiDest $_.Name)
}

Write-Host "Caught up to '$Stage' (Java calculator + unit tests + Playwright UI tests in app/) at: $TargetRoot"
