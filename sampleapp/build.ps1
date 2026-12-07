# AI Generated
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

function Resolve-JavaBin {
    $javacCmd = Get-Command javac.exe -ErrorAction SilentlyContinue
    if ($javacCmd) {
        return Split-Path -Parent $javacCmd.Source
    }
    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\javac.exe'))) {
        return (Join-Path $env:JAVA_HOME 'bin')
    }
    $searchRoots = @(
        'C:\Program Files\Android\openjdk',
        'C:\Program Files\Eclipse Adoptium',
        'C:\Program Files\Java',
        'C:\Program Files\Amazon Corretto',
        'C:\Program Files\Zulu'
    ) + @(Get-ChildItem -Path 'C:\Program Files\Microsoft' -Directory -Filter 'jdk*' -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName })
    foreach ($root in $searchRoots) {
        if (Test-Path $root) {
            $found = Get-ChildItem -Path $root -Filter 'javac.exe' -Recurse -Depth 4 -ErrorAction SilentlyContinue |
                Sort-Object FullName -Descending |
                Select-Object -First 1
            if ($found) {
                return $found.DirectoryName
            }
        }
    }
    throw 'Could not find javac.exe. Install JDK 21+ or set JAVA_HOME.'
}

$AppRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$JavaBin = Resolve-JavaBin
$Javac = Join-Path $JavaBin 'javac.exe'

$OutMain = Join-Path $AppRoot 'out\main'
$OutTest = Join-Path $AppRoot 'out\test'

if (Test-Path (Join-Path $AppRoot 'out')) {
    Remove-Item -Recurse -Force (Join-Path $AppRoot 'out')
}
New-Item -ItemType Directory -Force -Path $OutMain, $OutTest | Out-Null

$MainSources = @(Get-ChildItem -Path (Join-Path $AppRoot 'src') -Filter '*.java' -Recurse | ForEach-Object { $_.FullName })
& $Javac --release 21 -encoding UTF-8 -d $OutMain $MainSources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

# Copy static web UI assets into classpath resource folder
$WebDest = Join-Path $OutMain 'sampleapp\web'
New-Item -ItemType Directory -Force -Path $WebDest | Out-Null
Copy-Item -Force -Path (Join-Path $AppRoot 'src\sampleapp\web\*') -Destination $WebDest

$TestSources = @(Get-ChildItem -Path (Join-Path $AppRoot 'test') -Filter '*.java' -Recurse | ForEach-Object { $_.FullName })
& $Javac --release 21 -encoding UTF-8 -cp $OutMain -d $OutTest $TestSources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Build succeeded using JDK at: $JavaBin"
