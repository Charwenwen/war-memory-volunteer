param(
    [switch]$SkipBuild
)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$jar = Join-Path $root 'backend\target\memory-site-1.0.0.jar'

& (Join-Path $root 'scripts\init-mysql.ps1')
if ($LASTEXITCODE -ne 0) { throw 'MySQL 初始化失败' }

$logDir = Join-Path $root 'backend\logs'
New-Item -ItemType Directory -Path $logDir -Force | Out-Null
$pidFile = Join-Path $logDir 'backend.pid'
if (Test-Path -LiteralPath $pidFile) {
    $oldPid = Get-Content -LiteralPath $pidFile -ErrorAction SilentlyContinue
    if ($oldPid) {
        $oldProcess = Get-Process -Id ([int]$oldPid) -ErrorAction SilentlyContinue
        if ($oldProcess) {
            Stop-Process -Id ([int]$oldPid) -Force
            Start-Sleep -Milliseconds 500
        }
    }
}
Get-CimInstance Win32_Process -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -eq 'java.exe' -and $_.CommandLine -match 'memory-site-1\.0\.0\.jar' } |
    ForEach-Object {
        Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue
    }
Start-Sleep -Milliseconds 400

if (-not $SkipBuild -or -not (Test-Path -LiteralPath $jar)) {
    & (Join-Path $root 'build.ps1')
    if ($LASTEXITCODE -ne 0) { throw '应用构建失败' }
}

$env:APP_UPLOAD_DIR = Join-Path $root 'backend\uploads'
$env:DB_URL = 'jdbc:mysql://127.0.0.1:3307/memory_site?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false'
$env:DB_USER = 'memory_app'
$env:DB_PASSWORD = 'memory_app_pw'

$outLog = Join-Path $logDir 'backend.out.log'
$errLog = Join-Path $logDir 'backend.err.log'
$process = Start-Process -FilePath 'java' `
    -ArgumentList @('-jar', 'target\memory-site-1.0.0.jar') `
    -WorkingDirectory (Join-Path $root 'backend') `
    -WindowStyle Hidden -PassThru `
    -RedirectStandardOutput $outLog `
    -RedirectStandardError $errLog
[IO.File]::WriteAllText($pidFile, [string]$process.Id, [Text.UTF8Encoding]::new($false))

$ready = $false
for ($i = 0; $i -lt 50; $i++) {
    try {
        $health = Invoke-RestMethod -Uri 'http://127.0.0.1:8088/api/health' -TimeoutSec 2
        if ($health.status -eq 'UP') { $ready = $true; break }
    } catch {}
    Start-Sleep -Milliseconds 400
}

if (-not $ready) {
    Write-Output '后端启动失败，最近日志：'
    if (Test-Path -LiteralPath $outLog) { Get-Content -LiteralPath $outLog -Tail 60 }
    if (Test-Path -LiteralPath $errLog) { Get-Content -LiteralPath $errLog -Tail 60 }
    throw 'Spring Boot 未能在端口 8088 启动'
}

Write-Output ''
Write-Output '抗战记忆与和平志愿者平台已启动：'
Write-Output '  http://127.0.0.1:8088/'
Write-Output ''
Write-Output '默认账号：'
Write-Output '  管理员：admin / 123'
Write-Output '  组织者：organizer_demo / 123456'
Write-Output '  志愿者：volunteer_demo / 123456'
