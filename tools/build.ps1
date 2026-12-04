<#
  Offline APK build for UNiNPUT.

  Uses only the Android SDK command line tools that ship with a normal
  Android Studio install -- no Gradle, no network, no third party deps:

      aapt2  ->  resources + manifest  ->  base apk
      javac  ->  .class against android.jar
      d8     ->  classes.dex
      zip    ->  assemble (resources.arsc / classes.dex stored uncompressed)
      zipalign, apksigner -> aligned + signed apk

  Usage:
      pwsh -File tools\build.ps1              # build dist/uninput.apk
      pwsh -File tools\build.ps1 -Install     # build + adb install -r
#>
[CmdletBinding()]
param(
  [string]$SdkRoot = "",
  [switch]$Install,
  [switch]$SkipClean,
  [string]$KeystorePath = $env:UNINPUT_KEYSTORE,
  [string]$KeystorePassword = $env:UNINPUT_KEYSTORE_PASSWORD,
  [string]$KeyAlias = $env:UNINPUT_KEY_ALIAS,
  [string]$KeyPassword = $env:UNINPUT_KEY_PASSWORD
)

$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"

# ---------------------------------------------------------------- paths ----
$ProjectRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$AppDir      = Join-Path $ProjectRoot "app\src\main"
$JavaDir     = Join-Path $AppDir "java"
$ResDir      = Join-Path $AppDir "res"
$Manifest    = Join-Path $AppDir "AndroidManifest.xml"
$BuildDir    = Join-Path $ProjectRoot "build"
$GenDir      = Join-Path $BuildDir "gen"
$ClassDir    = Join-Path $BuildDir "classes"
$DexDir      = Join-Path $BuildDir "dex"
$ApkStageDir = Join-Path $BuildDir "apk-stage"
$DistDir     = Join-Path $ProjectRoot "dist"
$DistApk     = Join-Path $DistDir "uninput.apk"
$Keystore    = $KeystorePath
$KeystorePass = $KeystorePassword
if ([string]::IsNullOrWhiteSpace($KeyAlias)) { $KeyAlias = "uninput" }
if ([string]::IsNullOrWhiteSpace($KeyPassword)) { $KeyPassword = $KeystorePass }

$VersionCode = 1
$VersionName = "1.0.0"
$MinSdk = 21
$TargetSdk = 36

function Fail($msg) { Write-Host "`n[build] ERROR: $msg" -ForegroundColor Red; exit 1 }
function Step($msg) { Write-Host "[build] $msg" -ForegroundColor Cyan }

# ------------------------------------------------------------- sdk probe ----
if (-not $SdkRoot) {
  if ($env:ANDROID_SDK_ROOT)     { $SdkRoot = $env:ANDROID_SDK_ROOT }
  elseif ($env:ANDROID_HOME)     { $SdkRoot = $env:ANDROID_HOME }
  elseif (Test-Path "$env:LOCALAPPDATA\Android\Sdk") { $SdkRoot = "$env:LOCALAPPDATA\Android\Sdk" }
}
if (-not $SdkRoot -or -not (Test-Path $SdkRoot)) { Fail "Android SDK not found. Pass -SdkRoot <path>." }

$BuildTools = Get-ChildItem (Join-Path $SdkRoot "build-tools") -Directory -ErrorAction SilentlyContinue |
  Sort-Object { [version]($_.Name -replace '[^0-9.].*$', '') } -Descending | Select-Object -First 1
if (-not $BuildTools) { Fail "No build-tools found under $SdkRoot\build-tools." }

$Platforms = Get-ChildItem (Join-Path $SdkRoot "platforms") -Directory -ErrorAction SilentlyContinue |
  Sort-Object { [int]($_.Name -replace '^android-', '') } -Descending
$Platform = $Platforms | Where-Object { Test-Path (Join-Path $_.FullName "android.jar") } | Select-Object -First 1
if (-not $Platform) { Fail "No platform with android.jar found under $SdkRoot\platforms." }

$AndroidJar = Join-Path $Platform.FullName "android.jar"
$aapt2      = Join-Path $BuildTools.FullName "aapt2.exe"
$zipalign   = Join-Path $BuildTools.FullName "zipalign.exe"
$apksigner  = Join-Path $BuildTools.FullName "apksigner.bat"
$d8         = Join-Path $BuildTools.FullName "d8.bat"
$androidJarCp = $AndroidJar.Replace('\', '/')

if (-not (Get-Command java -ErrorAction SilentlyContinue)) { Fail "java not found on PATH (JDK 17+ required)." }
foreach ($tool in @($aapt2, $zipalign, $apksigner, $d8)) {
  if (-not (Test-Path $tool)) { Fail "Missing SDK tool: $tool" }
}

Step "SDK      $SdkRoot"
Step "tools    $($BuildTools.Name)   platform $(Split-Path -Leaf $Platform.FullName)"

# --------------------------------------------------------------- clean ----
if (-not $SkipClean -and (Test-Path $BuildDir)) { Remove-Item $BuildDir -Recurse -Force }
foreach ($d in @($BuildDir, $GenDir, $ClassDir, $DexDir, $ApkStageDir, $DistDir)) {
  New-Item -ItemType Directory -Force -Path $d | Out-Null
}

# ---------------------------------------------------------- resources ----
Step "aapt2 compile"
& $aapt2 compile --dir $ResDir -o (Join-Path $BuildDir "res.zip")
if ($LASTEXITCODE -ne 0) { Fail "aapt2 compile failed." }

Step "aapt2 link"
& $aapt2 link `
  -o (Join-Path $BuildDir "base.apk") `
  -I $AndroidJar `
  --manifest $Manifest `
  --java $GenDir `
  --min-sdk-version $MinSdk `
  --target-sdk-version $TargetSdk `
  --version-code $VersionCode `
  --version-name $VersionName `
  -0 .ogg `
  --auto-add-overlay `
  -A (Join-Path $AppDir "assets") `
  (Join-Path $BuildDir "res.zip")
if ($LASTEXITCODE -ne 0) { Fail "aapt2 link failed." }

# ------------------------------------------------------------- compile ----
Step "javac"
$sources = Get-ChildItem $JavaDir -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
$sources += Get-ChildItem $GenDir -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
if (-not $sources) { Fail "No Java sources found." }

& javac -encoding UTF-8 --release 11 -nowarn `
  -classpath $AndroidJar `
  -d $ClassDir `
  @($sources)
if ($LASTEXITCODE -ne 0) { Fail "javac failed." }

# -------------------------------------------------------------- dexing ----
Step "d8 (min-api $MinSdk)"
& jar --create --file (Join-Path $BuildDir "classes.jar") -C $ClassDir .
if ($LASTEXITCODE -ne 0) { Fail "jar failed." }

& $d8 --min-api $MinSdk --lib $androidJarCp --output $DexDir (Join-Path $BuildDir "classes.jar")
if ($LASTEXITCODE -ne 0) { Fail "d8 failed." }
$DexFile = Join-Path $DexDir "classes.dex"
if (-not (Test-Path $DexFile)) { Fail "d8 produced no classes.dex." }

# ----------------------------------------------------------- assemble -----
Step "package apk"
Add-Type -AssemblyName System.IO.Compression, System.IO.Compression.FileSystem | Out-Null

# Unpack what aapt2 produced (binary manifest, res/*, resources.arsc).
[System.IO.Compression.ZipFile]::ExtractToDirectory((Join-Path $BuildDir "base.apk"), $ApkStageDir)
Copy-Item $DexFile (Join-Path $ApkStageDir "classes.dex") -Force

$UnsignedApk = Join-Path $BuildDir "unsigned.apk"
if (Test-Path $UnsignedApk) { Remove-Item $UnsignedApk -Force }

$StoredEntries = @("resources.arsc", "classes.dex")
$zipStream = [System.IO.File]::Open($UnsignedApk, [System.IO.FileMode]::CreateNew)
try {
  $zip = New-Object System.IO.Compression.ZipArchive($zipStream, [System.IO.Compression.ZipArchiveMode]::Create)
  try {
    $files = Get-ChildItem $ApkStageDir -Recurse -File
    foreach ($file in $files) {
      $entryName = $file.FullName.Substring($ApkStageDir.Length + 1).Replace('\', '/')
      $isOgg = $entryName.EndsWith(".ogg", [System.StringComparison]::OrdinalIgnoreCase)
      $level = if (($StoredEntries -contains $entryName) -or $isOgg) { [System.IO.Compression.CompressionLevel]::NoCompression } else { [System.IO.Compression.CompressionLevel]::Optimal }
      $entry = $zip.CreateEntry($entryName, $level)
      $entry.LastWriteTime = [DateTimeOffset]::new(2026, 1, 1, 0, 0, 0, [TimeSpan]::Zero)
      $out = $entry.Open()
      try {
        $in = [System.IO.File]::OpenRead($file.FullName)
        try { $in.CopyTo($out) } finally { $in.Dispose() }
      } finally { $out.Dispose() }
    }
  } finally { $zip.Dispose() }
} finally { $zipStream.Dispose() }

Step "zipalign"
$AlignedApk = Join-Path $BuildDir "aligned.apk"
& $zipalign -f -p 4 $UnsignedApk $AlignedApk
if ($LASTEXITCODE -ne 0) { Fail "zipalign failed." }

# --------------------------------------------------------------- sign -----
if ([string]::IsNullOrWhiteSpace($Keystore) -or
    [string]::IsNullOrWhiteSpace($KeystorePass)) {
  Fail "Release keystore not configured. Pass -KeystorePath/-KeystorePassword or set UNINPUT_KEYSTORE/UNINPUT_KEYSTORE_PASSWORD."
}
if (-not (Test-Path -LiteralPath $Keystore)) {
  Fail "Release keystore not found: $Keystore"
}

Step "apksigner"
& $apksigner sign --ks $Keystore --ks-key-alias $KeyAlias `
  --ks-pass "pass:$KeystorePass" --key-pass "pass:$KeystorePass" `
  --out $DistApk $AlignedApk
if ($LASTEXITCODE -ne 0) { Fail "apksigner sign failed." }

& $apksigner verify --print-certs $DistApk | Select-Object -First 3
if ($LASTEXITCODE -ne 0) { Fail "apksigner verify failed." }

$apk = Get-Item $DistApk
Step ("done     {0}  ({1:N0} KB)" -f $apk.FullName, ($apk.Length / 1KB))

if ($Install) {
  $adb = Join-Path $SdkRoot "platform-tools\adb.exe"
  if (-not (Test-Path $adb)) { Fail "adb not found at $adb" }
  Step "adb install -r"
  & $adb install -r $DistApk
  if ($LASTEXITCODE -ne 0) { Fail "adb install failed." }
}

exit 0
