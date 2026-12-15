param(
    [int]$Port = 3307
)

$ErrorActionPreference = 'Stop'
$root = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$mysqlHome = 'C:\Program Files\MySQL\MySQL Server 8.0'
$mysqld = Join-Path $mysqlHome 'bin\mysqld.exe'
$mysql = Join-Path $mysqlHome 'bin\mysql.exe'
$sqlFile = Join-Path $root 'database\init.sql'

if (-not (Test-Path -LiteralPath $mysqld)) {
    throw "未找到 MySQL 8.0：$mysqld"
}

$stateDir = Join-Path $env:LOCALAPPDATA 'MemorySite\mysql'
$dataDir = Join-Path $stateDir 'data'
$iniFile = Join-Path $stateDir 'my.ini'
$pidFile = Join-Path $stateDir 'mysqld.pid'
$logFile = Join-Path $stateDir 'mysql-error.log'
New-Item -ItemType Directory -Path $stateDir -Force | Out-Null

function Test-Port {
    param([int]$TargetPort)
    $client = [Net.Sockets.TcpClient]::new()
    try {
        $async = $client.BeginConnect('127.0.0.1', $TargetPort, $null, $null)
        if (-not $async.AsyncWaitHandle.WaitOne(500)) { return $false }
        $client.EndConnect($async)
        return $true
    } catch {
        return $false
    } finally {
        $client.Dispose()
    }
}

if (-not (Test-Path -LiteralPath (Join-Path $dataDir 'mysql'))) {
    New-Item -ItemType Directory -Path $dataDir -Force | Out-Null
    Write-Output '正在初始化项目专属 MySQL 数据目录...'
    & $mysqld --no-defaults --initialize-insecure "--basedir=$mysqlHome" "--datadir=$dataDir" --console
    if ($LASTEXITCODE -ne 0) { throw 'MySQL 数据目录初始化失败' }
}

if (-not (Test-Path -LiteralPath $iniFile)) {
    $baseForward = $mysqlHome.Replace('\', '/')
    $dataForward = $dataDir.Replace('\', '/')
    $logForward = $logFile.Replace('\', '/')
    $ini = @"
[mysqld]
basedir="$baseForward"
datadir=$dataForward
port=$Port
bind-address=127.0.0.1
character-set-server=utf8mb4
collation-server=utf8mb4_unicode_ci
mysqlx=0
innodb_buffer_pool_size=128M
log-error=$logForward

[client]
host=127.0.0.1
port=$Port
default-character-set=utf8mb4
"@
    [IO.File]::WriteAllText($iniFile, $ini, [Text.UTF8Encoding]::new($false))
}

if (-not (Test-Port $Port)) {
    Write-Output "正在启动项目 MySQL（端口 $Port）..."
    $process = Start-Process -FilePath $mysqld `
        -ArgumentList @("--defaults-file=`"$iniFile`"") `
        -WindowStyle Hidden -PassThru
    [IO.File]::WriteAllText($pidFile, [string]$process.Id, [Text.UTF8Encoding]::new($false))
    $ready = $false
    for ($i = 0; $i -lt 40; $i++) {
        if (Test-Port $Port) { $ready = $true; break }
        Start-Sleep -Milliseconds 500
    }
    if (-not $ready) {
        $tail = if (Test-Path -LiteralPath $logFile) { Get-Content -LiteralPath $logFile -Tail 30 -ErrorAction SilentlyContinue } else { @() }
        throw "MySQL 未能在端口 $Port 启动。`n$($tail -join "`n")"
    }
}

$sql = Get-Content -LiteralPath $sqlFile -Raw -Encoding UTF8
$sql | & $mysql "--protocol=TCP" "--host=127.0.0.1" "--port=$Port" "--user=root" "--default-character-set=utf8mb4"
if ($LASTEXITCODE -ne 0) {
    throw "初始化 memory_site 数据库失败，请确认端口 $Port 是本项目实例"
}

Write-Output "MySQL 已就绪：127.0.0.1:$Port / 数据库 memory_site / 用户 memory_app"
