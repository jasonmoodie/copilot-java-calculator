param(
    [Parameter(Mandatory = $true)]
    [string]$Target,
    [switch]$Force
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$KitDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$FundamentalsDir = Split-Path -Parent $KitDir
$RepoRoot = Split-Path -Parent (Split-Path -Parent $FundamentalsDir)

if ((Test-Path $Target) -and @(Get-ChildItem -Path $Target -Force -ErrorAction SilentlyContinue).Count -gt 0 -and -not $Force) {
    throw "Target directory '$Target' already exists and is non-empty. Pass -Force to overwrite."
}

New-Item -ItemType Directory -Force -Path $Target | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $Target '.github') | Out-Null

# Copy sampleapp source & scripts (excluding compiled out/ artifacts)
$DestSample = Join-Path $Target 'sampleapp'
New-Item -ItemType Directory -Force -Path $DestSample | Out-Null
Get-ChildItem -Path (Join-Path $RepoRoot 'sampleapp') -Force | Where-Object { $_.Name -ne 'out' } | ForEach-Object {
    Copy-Item -Recurse -Force -Path $_.FullName -Destination (Join-Path $DestSample $_.Name)
}

Copy-Item -Force -Path (Join-Path $RepoRoot '.gitignore') -Destination (Join-Path $Target '.gitignore')
Write-Host "Initialized clean pre-Lab-1 learner workspace at: $Target"
