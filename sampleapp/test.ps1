# AI Generated
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$AppRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
& (Join-Path $AppRoot 'build.ps1')

$JavaCmd = Get-Command java.exe -ErrorAction SilentlyContinue
if ($JavaCmd) {
    $Java = $JavaCmd.Source
} elseif ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    $Java = Join-Path $env:JAVA_HOME 'bin\java.exe'
} else {
    $roots = @('C:\Program Files\Android\openjdk','C:\Program Files\Eclipse Adoptium','C:\Program Files\Java') +
        @(Get-ChildItem -Path 'C:\Program Files\Microsoft' -Directory -Filter 'jdk*' -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName })
    $Java = Get-ChildItem -Path $roots -Filter 'java.exe' -Recurse -Depth 4 -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending |
        Select-Object -First 1 -ExpandProperty FullName
}

$Classpath = "$(Join-Path $AppRoot 'out\main');$(Join-Path $AppRoot 'out\test')"
& $Java -cp $Classpath sampleapp.TestRunner
exit $LASTEXITCODE
