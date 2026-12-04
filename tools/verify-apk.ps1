# Verifies release invariants that JVM tests cannot see: package/version,
# permission surface, bundled OGG compression and license assets.
param(
  [string]$Apk = "",
  [string]$SdkRoot = "",
  [int]$ExpectedVersionCode = 1,
  [string]$ExpectedVersionName = "1.0.0"
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
if (-not $Apk) { $Apk = Join-Path $ProjectRoot "dist\uninput.apk" }
if (-not (Test-Path -LiteralPath $Apk)) { throw "APK not found: $Apk" }
if (-not $SdkRoot) {
  $SdkRoot = $env:ANDROID_HOME
  if (-not $SdkRoot) { $SdkRoot = $env:ANDROID_SDK_ROOT }
  if (-not $SdkRoot) { $SdkRoot = Join-Path $env:LOCALAPPDATA "Android\Sdk" }
}
$aapt2 = Join-Path $SdkRoot "build-tools\36.0.0\aapt2.exe"
if (-not (Test-Path -LiteralPath $aapt2)) { throw "aapt2 not found: $aapt2" }

$badging = & $aapt2 dump badging $Apk 2>&1 | Out-String
$packageLine = ($badging -split "`n" | Where-Object { $_ -like "package:*" } | Select-Object -First 1)
if ($packageLine -notmatch "name='dev.oparlth.uninput'") {
  throw "unexpected package in: $packageLine"
}
if ($packageLine -notmatch "versionCode='$ExpectedVersionCode'") {
  throw "unexpected versionCode in: $packageLine"
}
if ($packageLine -notmatch "versionName='$([regex]::Escape($ExpectedVersionName))'") {
  throw "unexpected versionName in: $packageLine"
}

$permissions = & $aapt2 dump permissions $Apk 2>&1 | Out-String
$permissionLines = @($permissions -split "`n" | Where-Object { $_ -match "uses-permission" })
if ($permissionLines.Count -ne 1 -or $permissionLines[0] -notmatch "android\.permission\.VIBRATE") {
  throw "unexpected permission surface: $($permissionLines -join '; ')"
}
if ($permissions -match "INTERNET|READ_|WRITE_|CAMERA|RECORD_AUDIO") {
  throw "unexpected sensitive permission in: $permissions"
}

Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::OpenRead((Resolve-Path -LiteralPath $Apk))
try {
  $ogg = $zip.Entries | Where-Object { $_.FullName -eq "res/raw/keypress_standard.ogg" }
  if (-not $ogg) { throw "AOSP keypress OGG missing from APK" }
  if ($ogg.CompressionMethod.ToString() -ne 'Stored') {
    throw "AOSP keypress OGG must be Stored, got $($ogg.CompressionMethod)"
  }
  foreach ($asset in @(
      "assets/licenses/Apache-2.0.txt",
      "assets/licenses/AOSP-KeypressStandard-NOTICE.txt",
      "assets/licenses/AbstractGeometricTypeface-NOTICE.txt",
      "assets/licenses/CascadiaMono-OFL.txt")) {
    if (-not ($zip.Entries | Where-Object { $_.FullName -eq $asset })) {
      throw "license asset missing: $asset"
    }
  }
} finally {
  $zip.Dispose()
}

Write-Host "PASS  package=dev.oparlth.uninput version=$ExpectedVersionName ($ExpectedVersionCode), permission=VIBRATE, OGG=Stored, licenses=4"
