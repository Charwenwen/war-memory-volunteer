$ErrorActionPreference = 'SilentlyContinue'
$root = $PSScriptRoot
$pidFile = Join-Path $root 'backend\logs\backend.pid'
if (Test-Path -LiteralPath $pidFile) {
    $pidValue = Get-Content -LiteralPath $pidFile | Select-Object -First 1
    if ($pidValue) {
        $process = Get-Process -Id ([int]$pidValue) -ErrorAction SilentlyContinue
        if ($process) {
            Stop-Process -Id ([int]$pidValue) -Force
            Write-Output "已停止后端进程：$pidValue"
        }
    }
    Remove-Item -LiteralPath $pidFile -Force
}
Write-Output '项目专属 MySQL 如无其他用途可继续保留；停止它可在任务管理器结束项目目录对应的 mysqld 进程。'
