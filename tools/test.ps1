<#
  Runs the dependency-free JVM test for the keyboard's Unicode logic.
  Only needs a JDK -- no Android SDK, no Gradle, no network.
#>
$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$OutDir = Join-Path $ProjectRoot "build\test-classes"
if (Test-Path $OutDir) { Remove-Item $OutDir -Recurse -Force }
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

$core = Join-Path $ProjectRoot "app\src\main\java\dev\codepoint\ime\core\Codepoint.java"
$test = Join-Path $ProjectRoot "tools\test\CodepointTest.java"

& javac -encoding UTF-8 --release 11 -d $OutDir $core $test
if ($LASTEXITCODE -ne 0) { Write-Host "[test] javac failed" -ForegroundColor Red; exit 1 }

& java -cp $OutDir CodepointTest
exit $LASTEXITCODE
