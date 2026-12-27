param(
    [switch]$Release,
    [ValidateSet("arm64-v8a")]
    [string]$Abi = "arm64-v8a",
    [int]$Api = 26,
    [string]$NdkHome = $env:ANDROID_NDK_HOME
)

$ErrorActionPreference = "Stop"

if (-not $NdkHome) {
    $NdkHome = "E:\android-ndk-r30"
}
if (-not (Test-Path $NdkHome)) {
    throw "Android NDK not found at '$NdkHome'. Set ANDROID_NDK_HOME or pass -NdkHome."
}

$rustTarget = switch ($Abi) {
    "arm64-v8a" { "aarch64-linux-android" }
}
$targetEnv = $rustTarget -replace '-', '_'
$upperTarget = $targetEnv.ToUpperInvariant()

$ndkBin = Join-Path $NdkHome "toolchains\llvm\prebuilt\windows-x86_64\bin"
$sysrootLib = ($NdkHome -replace '\\', '/') + "/toolchains/llvm/prebuilt/windows-x86_64/sysroot/usr/lib/$rustTarget/$Api"

$env:ANDROID_NDK_HOME = $NdkHome
$env:LIBCLANG_PATH = $ndkBin
$env:PATH = "$ndkBin;$env:PATH"

cargo ndk-env -t $Abi -P $Api | ForEach-Object {
    if ($_ -match '^export ([^=]+)="(.*)"$') {
        $name = $matches[1]
        $val = $matches[2] -replace '\\\\', '\'
        Set-Item -Path "env:$name" -Value $val
    }
}

$bindgenVar = "env:BINDGEN_EXTRA_CLANG_ARGS_$targetEnv"
$curBindgen = (Get-Item $bindgenVar -ErrorAction SilentlyContinue).Value
Set-Item -Path $bindgenVar -Value "$curBindgen -D__ANDROID_MIN_SDK_VERSION__=$Api"
Set-Item -Path "env:CARGO_TARGET_${upperTarget}_LINKER" -Value (Join-Path $ndkBin "${rustTarget}${Api}-clang.cmd")
Set-Item -Path "env:CARGO_TARGET_${upperTarget}_RUSTFLAGS" -Value "-L $sysrootLib"

$repoRoot = Split-Path -Parent $PSScriptRoot
$dotEnv = Join-Path $repoRoot ".env"
if (Test-Path $dotEnv) {
    Get-Content $dotEnv | ForEach-Object {
        if (-not $env:NEON_AUTH_BASE_URL -and $_ -match '^NEON_AUTH_BASE_URL="?([^"\r\n]+)"?') {
            $env:NEON_AUTH_BASE_URL = $matches[1]
        }
        if (-not $env:NDHVPLAY_AUTH_API_URL -and $_ -match '^NDHVPLAY_AUTH_API_URL="?([^"\r\n]+)"?') {
            $env:NDHVPLAY_AUTH_API_URL = $matches[1]
        }
    }
}

$argsList = @("build", "--locked", "--target", $rustTarget, "--lib", "--no-default-features")
$profileDir = "debug"
if ($Release) {
    $argsList += "--release"
    $profileDir = "release"
}

Write-Host "Building ndhvplay ($Abi, API $Api, $profileDir)..."
& cargo @argsList
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

$repoRoot = Split-Path -Parent $PSScriptRoot
$soSrc = Join-Path $repoRoot "target\$rustTarget\$profileDir\libndhvplay.so"
$jniDir = Join-Path $repoRoot "android\app\src\main\jniLibs\$Abi"
New-Item -ItemType Directory -Force -Path $jniDir | Out-Null
Copy-Item -Force $soSrc (Join-Path $jniDir "libndhvplay.so")

$sizeMb = [math]::Round((Get-Item (Join-Path $jniDir "libndhvplay.so")).Length / 1MB, 2)
Write-Host "Copied libndhvplay.so ($sizeMb MB) -> $jniDir"
