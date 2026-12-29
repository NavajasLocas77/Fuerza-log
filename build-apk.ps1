param(
    [ValidateSet("debug", "release")]
    [string]$Variant = "debug"
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$toolsRoot = Join-Path $projectRoot ".tools"
$jdkRoot = Join-Path $toolsRoot "jdk"

# Detectar la carpeta dentro de d:\Ejercicio\.tools\jdk que contiene bin\java.exe
$javaExe = Get-ChildItem -Path $jdkRoot -Filter "java.exe" -Recurse -ErrorAction SilentlyContinue |
    Where-Object { $_.Directory.Name -eq "bin" } |
    Select-Object -First 1

if (-not $javaExe) {
    throw "No se encontró bin\java.exe dentro de '$jdkRoot'."
}

$env:JAVA_HOME = $javaExe.Directory.Parent.FullName
$env:ANDROID_HOME = "D:\Ejercicio\.tools\android-sdk"
$env:ANDROID_SDK_ROOT = "D:\Ejercicio\.tools\android-sdk"
$env:GRADLE_USER_HOME = "D:\Ejercicio\.tools\.gradle-home"
$env:PATH = "$env:JAVA_HOME\bin;D:\Ejercicio\.tools\gradle\bin;D:\Ejercicio\.tools\android-sdk\cmdline-tools\latest\bin;$env:PATH"

$gradleBat = "D:\Ejercicio\.tools\gradle\bin\gradle.bat"
if (-not (Test-Path $gradleBat)) {
    throw "No se encontró Gradle en '$gradleBat'."
}

$task = if ($Variant -eq "release") { "assembleRelease" } else { "assembleDebug" }

Write-Host "JAVA_HOME=$env:JAVA_HOME"
Write-Host "ANDROID_HOME=$env:ANDROID_HOME"
Write-Host "GRADLE_USER_HOME=$env:GRADLE_USER_HOME"
Write-Host "Ejecutando Gradle task: $task"

Push-Location $projectRoot
try {
    & $gradleBat $task
    exit $LASTEXITCODE
}
finally {
    Pop-Location
}
