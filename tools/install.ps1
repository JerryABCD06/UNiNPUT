<#
  Installs the keyboard, enables it and makes it the current input method,
  then opens the onboarding / test screen.

  Usage:
      pwsh -File tools\install.ps1
#>
[CmdletBinding()]
param(
  [string]$SdkRoot = "",
  [string]$Apk = "",
  [string]$KeystorePath = $env:UNINPUT_KEYSTORE,
  [string]$KeystorePassword = $env:UNINPUT_KEYSTORE_PASSWORD,
  [string]$KeyAlias = $env:UNINPUT_KEY_ALIAS,
  [string]$KeyPassword = $env:UNINPUT_KEY_PASSWORD
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
if (-not $Apk) { $Apk = Join-Path $ProjectRoot "dist\uninput.apk" }
if (-not (Test-Path $Apk)) {
  Write-Host "[install] $Apk not found - building first" -ForegroundColor Yellow
  & (Join-Path $ProjectRoot "tools\build.ps1") -KeystorePath $KeystorePath -KeystorePassword $KeystorePassword -KeyAlias $KeyAlias -KeyPassword $KeyPassword
  if ($LASTEXITCODE -ne 0) { exit 1 }
}

if (-not $SdkRoot) {
  if ($env:ANDROID_SDK_ROOT) { $SdkRoot = $env:ANDROID_SDK_ROOT }
  elseif ($env:ANDROID_HOME) { $SdkRoot = $env:ANDROID_HOME }
  elseif (Test-Path "$env:LOCALAPPDATA\Android\Sdk") { $SdkRoot = "$env:LOCALAPPDATA\Android\Sdk" }
}
$adb = Join-Path $SdkRoot "platform-tools\adb.exe"
if (-not (Test-Path $adb)) { Write-Host "[install] adb not found under $SdkRoot" -ForegroundColor Red; exit 1 }

$imeId = "dev.oparlth.uninput/.CodepointImeService"

Write-Host "[install] adb install -r $Apk" -ForegroundColor Cyan
& $adb install -r $Apk
if ($LASTEXITCODE -ne 0) { exit 1 }

Write-Host "[install] enabling $imeId" -ForegroundColor Cyan
& $adb shell ime enable $imeId
& $adb shell ime set $imeId
& $adb shell settings get secure default_input_method

Write-Host "[install] opening settings screen" -ForegroundColor Cyan
& $adb shell am start -n dev.oparlth.uninput/.SettingsActivity | Out-Null
Write-Host "[install] done. Tap the TEST FIELD to try 4F60 -> 你" -ForegroundColor Green
